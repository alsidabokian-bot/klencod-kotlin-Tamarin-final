package com.tamarin.app.workout

import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.ExerciseMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutStepsTest {

    private fun exercise(id: Long, rounds: Int, rest: Int) = Exercise(
        id = id,
        name = "exercise $id",
        rounds = rounds,
        mode = ExerciseMode.REPS,
        reps = 10,
        durationSeconds = 30,
        restSeconds = rest
    )

    @Test
    fun singleRoundHasNoRest() {
        val steps = buildWorkoutSteps(listOf(exercise(1, 1, 60)))
        assertEquals(1, steps.size)
        assertTrue(steps[0] is WorkoutStep.Work)
    }

    @Test
    fun restComesBetweenRoundsOnly() {
        val steps = buildWorkoutSteps(listOf(exercise(1, 3, 60)))
        assertEquals(5, steps.size)
        assertTrue(steps[1] is WorkoutStep.Rest)
        assertTrue(steps[3] is WorkoutStep.Rest)
        assertTrue(steps.last() is WorkoutStep.Work)
    }

    @Test
    fun zeroRestSkipsRestSteps() {
        assertEquals(3, buildWorkoutSteps(listOf(exercise(1, 3, 0))).size)
    }

    @Test
    fun restKnowsNextRound() {
        val rest = buildWorkoutSteps(listOf(exercise(1, 2, 45)))[1] as WorkoutStep.Rest
        assertEquals(2, rest.nextRound)
        assertEquals(45, rest.seconds)
    }

    @Test
    fun exercisesAreSequential() {
        val steps = buildWorkoutSteps(listOf(exercise(1, 1, 0), exercise(2, 1, 0)))
        assertEquals(0, steps[0].exerciseIndex)
        assertEquals(1, steps[1].exerciseIndex)
    }

    @Test
    fun formatSecondsPadsValues() {
        assertEquals("01:05", formatSeconds(65))
        assertEquals("00:00", formatSeconds(0))
    }
}
