package com.tamarin.app.domain

/** طريقة تنفيذ التمرين: بعدد العدات أو بالوقت. */
enum class ExerciseMode { REPS, DURATION }

data class Exercise(
    val id: Long,
    val name: String,
    val rounds: Int,
    val mode: ExerciseMode,
    val reps: Int,
    val durationSeconds: Int,
    val restSeconds: Int
)

data class Program(
    val id: Long,
    val name: String,
    val exercises: List<Exercise>
)

/** جلسة تدريب منتهية أو متوقفة، تُحفظ في السجل. */
data class WorkoutSession(
    val id: Long,
    val programId: Long?,
    val programName: String,
    val startedAt: Long,
    val endedAt: Long,
    val activeSeconds: Int,
    val roundsCompleted: Int,
    val totalRounds: Int,
    val completed: Boolean
)
