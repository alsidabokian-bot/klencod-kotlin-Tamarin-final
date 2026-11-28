package com.tamarin.app.workout

import android.os.SystemClock
import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.ExerciseMode
import com.tamarin.app.domain.Program
import com.tamarin.app.domain.WorkoutSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TICK_MILLIS = 200L
private const val COUNTDOWN_FROM = 3

enum class WorkoutPhase { WORK, REST, FINISHED }

/** الحالة المعروضة للمستخدم في أي لحظة من التدريب. */
data class WorkoutState(
    val hasSession: Boolean = false,
    val programId: Long? = null,
    val programName: String = "",
    val phase: WorkoutPhase = WorkoutPhase.WORK,
    val isPaused: Boolean = false,
    val exerciseNumber: Int = 0,
    val exerciseCount: Int = 0,
    val exerciseName: String = "",
    val round: Int = 0,
    val totalRounds: Int = 0,
    val isRepsStep: Boolean = false,
    val reps: Int = 0,
    val repsDone: Int = 0,
    val remainingSeconds: Int = 0,
    val progress: Float = 1f,
    val nextExerciseName: String? = null
)

/** خطوة واحدة في التدريب: جولة عمل أو فترة راحة بين جولتين. */
sealed interface WorkoutStep {
    val exerciseIndex: Int
    val exercise: Exercise

    /** هل الخطوة جولة عدات (تُعدّ صوتياً ويمكن إنهاؤها بزر "تم"). */
    val isRepsWork: Boolean
        get() = this is Work && exercise.mode == ExerciseMode.REPS

    data class Work(
        override val exerciseIndex: Int,
        override val exercise: Exercise,
        val round: Int
    ) : WorkoutStep

    data class Rest(
        override val exerciseIndex: Int,
        override val exercise: Exercise,
        val seconds: Int,
        val nextRound: Int
    ) : WorkoutStep
}

/** أحداث التدريب التي تُرسل إلى نظام الأصوات. */
sealed interface WorkoutEvent {
    data class WorkStarted(val exerciseName: String, val round: Int, val totalRounds: Int) : WorkoutEvent
    data class RestStarted(val seconds: Int) : WorkoutEvent
    data class RepCounted(val count: Int, val total: Int) : WorkoutEvent
    data class Countdown(val seconds: Int) : WorkoutEvent
    data object Finished : WorkoutEvent
}

/** يحوّل التمارين إلى سلسلة خطوات: جولة ثم راحة بين الجولات، دون راحة بعد آخر جولة. */
fun buildWorkoutSteps(exercises: List<Exercise>): List<WorkoutStep> {
    val steps = mutableListOf<WorkoutStep>()
    exercises.forEachIndexed { index, exercise ->
        for (round in 1..exercise.rounds) {
            steps += WorkoutStep.Work(index, exercise, round)
            val needsRest = round < exercise.rounds && exercise.restSeconds > 0
            if (needsRest) {
                steps += WorkoutStep.Rest(index, exercise, exercise.restSeconds, round + 1)
            }
        }
    }
    return steps
}

fun formatSeconds(totalSeconds: Int): String =
    "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

/**
 * محرك التدريب. مصدر الحقيقة الوحيد لحالة الجلسة.
 * جولات العدات تُحسب بإيقاع ثابت: كل عدة تستغرق مدة "سرعة العدّ".
 * المؤقت يعتمد على ساعة النظام (elapsedRealtime) فلا يتأخر مع الوقت.
 * عند انتهاء الجلسة أو إيقافها تُرسل ملخصها إلى [sessionSink] لحفظه.
 */
object WorkoutEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var steps: List<WorkoutStep> = emptyList()
    private var stepIndex = 0
    private var programId: Long? = null
    private var programName = ""
    private var exerciseCount = 0
    private var repTempoMillis = 3000L

    private var timerJob: Job? = null
    private var endAtMillis = 0L
    private var remainingMillis = 0L
    private var totalMillis = 0L
    private var paused = false

    private var repsDone = 0
    private var lastCountdown = Int.MAX_VALUE

    private var sessionStartedAt = 0L
    private var pausedTotalMillis = 0L
    private var pauseStartedAt = 0L
    private var roundsCompleted = 0
    private var totalRounds = 0

    private val _state = MutableStateFlow(WorkoutState())
    val state: StateFlow<WorkoutState> = _state.asStateFlow()

    /** مستقبِل أحداث الصوت. يُضبط مرة واحدة عند بدء التطبيق. */
    var eventSink: ((WorkoutEvent) -> Unit)? = null

    /** مستقبِل ملخص الجلسة عند انتهائها أو إيقافها. */
    var sessionSink: ((WorkoutSession) -> Unit)? = null

    private fun emit(event: WorkoutEvent) {
        eventSink?.invoke(event)
    }

    fun hasActiveSessionFor(programId: Long): Boolean {
        val current = _state.value
        return current.hasSession &&
            current.phase != WorkoutPhase.FINISHED &&
            current.programId == programId
    }

    fun start(program: Program, repTempoSeconds: Int) {
        val built = buildWorkoutSteps(program.exercises)
        if (built.isEmpty()) return
        if (isSessionRunning()) stop()

        steps = built
        stepIndex = 0
        this.programId = program.id
        programName = program.name
        exerciseCount = program.exercises.size
        repTempoMillis = repTempoSeconds.coerceIn(1, 10) * 1000L
        sessionStartedAt = System.currentTimeMillis()
        pausedTotalMillis = 0L
        pauseStartedAt = 0L
        roundsCompleted = 0
        totalRounds = built.count { it is WorkoutStep.Work }
        enterCurrentStep()
    }

    fun togglePause() {
        if (steps.getOrNull(stepIndex) == null) return
        if (paused) resumeTimer() else pauseTimer()
    }

    /** إنهاء جولة العدات مبكراً بضغط "تم". */
    fun completeReps() {
        if (steps.getOrNull(stepIndex)?.isRepsWork == true) advance()
    }

    /** إيقاف الجلسة يدوياً. تُسجَّل الجلسة كغير مكتملة إن كانت جارية. */
    fun stop() {
        if (isSessionRunning()) recordSession(completed = false)
        cancelTimer()
        steps = emptyList()
        stepIndex = 0
        programId = null
        programName = ""
        exerciseCount = 0
        paused = false
        pauseStartedAt = 0L
        repsDone = 0
        _state.value = WorkoutState()
    }

    private fun isSessionRunning(): Boolean {
        val current = _state.value
        return current.hasSession && current.phase != WorkoutPhase.FINISHED
    }

    private fun recordSession(completed: Boolean) {
        val now = System.currentTimeMillis()
        val currentPause = if (pauseStartedAt > 0L) now - pauseStartedAt else 0L
        val activeMillis = (now - sessionStartedAt - pausedTotalMillis - currentPause).coerceAtLeast(0L)
        sessionSink?.invoke(
            WorkoutSession(
                id = 0L,
                programId = programId,
                programName = programName,
                startedAt = sessionStartedAt,
                endedAt = now,
                activeSeconds = (activeMillis / 1000L).toInt(),
                roundsCompleted = roundsCompleted,
                totalRounds = totalRounds,
                completed = completed
            )
        )
    }

    private fun enterCurrentStep() {
        paused = false
        repsDone = 0
        lastCountdown = Int.MAX_VALUE
        val step = steps.getOrNull(stepIndex)
        if (step == null) {
            finish()
            return
        }
        when (step) {
            is WorkoutStep.Work -> {
                emit(WorkoutEvent.WorkStarted(step.exercise.name, step.round, step.exercise.rounds))
                val duration = if (step.exercise.mode == ExerciseMode.DURATION) {
                    step.exercise.durationSeconds * 1000L
                } else {
                    step.exercise.reps * repTempoMillis
                }
                startTimer(duration)
            }
            is WorkoutStep.Rest -> {
                emit(WorkoutEvent.RestStarted(step.seconds))
                startTimer(step.seconds * 1000L)
            }
        }
    }

    private fun startTimer(durationMillis: Long) {
        totalMillis = durationMillis
        remainingMillis = durationMillis
        resumeTimer()
    }

    private fun resumeTimer() {
        if (pauseStartedAt > 0L) {
            pausedTotalMillis += SystemClock.elapsedRealtime() - pauseStartedAt
            pauseStartedAt = 0L
        }
        paused = false
        endAtMillis = SystemClock.elapsedRealtime() + remainingMillis
        cancelTimer()
        timerJob = scope.launch {
            while (true) {
                val left = endAtMillis - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    remainingMillis = 0L
                    timerJob = null
                    advance()
                    return@launch
                }
                remainingMillis = left
                publish()
                delay(TICK_MILLIS)
            }
        }
        publish()
    }

    private fun pauseTimer() {
        remainingMillis = (endAtMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        paused = true
        pauseStartedAt = SystemClock.elapsedRealtime()
        cancelTimer()
        publish()
    }

    private fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun advance() {
        cancelTimer()
        if (steps.getOrNull(stepIndex) is WorkoutStep.Work) roundsCompleted++
        stepIndex++
        enterCurrentStep()
    }

    private fun finish() {
        cancelTimer()
        recordSession(completed = true)
        paused = false
        pauseStartedAt = 0L
        _state.value = WorkoutState(
            hasSession = true,
            programId = programId,
            programName = programName,
            phase = WorkoutPhase.FINISHED,
            exerciseCount = exerciseCount
        )
        emit(WorkoutEvent.Finished)
    }

    private fun publish() {
        val step = steps.getOrNull(stepIndex) ?: return
        val exercise = step.exercise
        val isRepsStep = step.isRepsWork
        val elapsedMillis = (totalMillis - remainingMillis).coerceAtLeast(0L)
        val remainingSeconds = ((remainingMillis + 999L) / 1000L).toInt()

        if (isRepsStep) {
            val count = minOf(elapsedMillis / repTempoMillis + 1, exercise.reps.toLong()).toInt()
            if (count > repsDone) {
                repsDone = count
                emit(WorkoutEvent.RepCounted(count, exercise.reps))
            }
        }

        val shouldCountDown = step is WorkoutStep.Work &&
            !isRepsStep &&
            !paused &&
            remainingSeconds in 1..COUNTDOWN_FROM &&
            remainingSeconds < lastCountdown
        if (shouldCountDown) {
            lastCountdown = remainingSeconds
            emit(WorkoutEvent.Countdown(remainingSeconds))
        }

        val progress = if (isRepsStep || totalMillis <= 0L) {
            1f
        } else {
            (remainingMillis.toFloat() / totalMillis).coerceIn(0f, 1f)
        }

        val nextName = steps
            .drop(stepIndex + 1)
            .firstOrNull { it is WorkoutStep.Work && it.exerciseIndex != step.exerciseIndex }
            ?.exercise?.name
        val round = when (step) {
            is WorkoutStep.Work -> step.round
            is WorkoutStep.Rest -> step.nextRound
        }

        _state.value = WorkoutState(
            hasSession = true,
            programId = programId,
            programName = programName,
            phase = if (step is WorkoutStep.Rest) WorkoutPhase.REST else WorkoutPhase.WORK,
            isPaused = paused,
            exerciseNumber = step.exerciseIndex + 1,
            exerciseCount = exerciseCount,
            exerciseName = exercise.name,
            round = round,
            totalRounds = exercise.rounds,
            isRepsStep = isRepsStep,
            reps = exercise.reps,
            repsDone = if (isRepsStep) repsDone else 0,
            remainingSeconds = remainingSeconds,
            progress = progress,
            nextExerciseName = nextName
        )
    }
}
