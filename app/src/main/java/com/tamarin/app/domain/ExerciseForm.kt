package com.tamarin.app.domain

/** أخطاء نموذج التمرين. كل حقل يحمل true عند وجود خطأ فيه. */
data class ExerciseFormErrors(
    val name: Boolean = false,
    val rounds: Boolean = false,
    val reps: Boolean = false,
    val seconds: Boolean = false,
    val rest: Boolean = false
) {
    val hasAny: Boolean
        get() = name || rounds || reps || seconds || rest
}

/**
 * نموذج إدخال التمرين بصيغته النصية كما يكتبها المستخدم.
 * الحقول غير المستخدمة حسب الوضع (عدات أو وقت) لا تُحسب أخطاؤها.
 */
data class ExerciseForm(
    val name: String = "",
    val rounds: String = "3",
    val mode: ExerciseMode = ExerciseMode.REPS,
    val reps: String = "10",
    val durationSeconds: String = "30",
    val restSeconds: String = "60"
) {
    fun errors(): ExerciseFormErrors = ExerciseFormErrors(
        name = name.isBlank(),
        rounds = !isInRange(rounds, 1, MAX_ROUNDS),
        reps = mode == ExerciseMode.REPS && !isInRange(reps, 1, MAX_REPS),
        seconds = mode == ExerciseMode.DURATION && !isInRange(durationSeconds, 1, MAX_SECONDS),
        rest = !isInRange(restSeconds, 0, MAX_SECONDS)
    )

    /** يعيد التمرين إن كان النموذج صالحاً، وإلا null. */
    fun toExercise(id: Long): Exercise? {
        if (errors().hasAny) return null
        return Exercise(
            id = id,
            name = name.trim(),
            rounds = rounds.toInt(),
            mode = mode,
            reps = reps.toIntOrNull() ?: 0,
            durationSeconds = durationSeconds.toIntOrNull() ?: 0,
            restSeconds = restSeconds.toInt()
        )
    }

    companion object {
        const val MAX_ROUNDS = 999
        const val MAX_REPS = 9999
        const val MAX_SECONDS = 3600

        fun from(exercise: Exercise): ExerciseForm = ExerciseForm(
            name = exercise.name,
            rounds = exercise.rounds.toString(),
            mode = exercise.mode,
            reps = exercise.reps.toString(),
            durationSeconds = exercise.durationSeconds.toString(),
            restSeconds = exercise.restSeconds.toString()
        )

        private fun isInRange(value: String, min: Int, max: Int): Boolean {
            val number = value.toIntOrNull() ?: return false
            return number in min..max
        }
    }
}
