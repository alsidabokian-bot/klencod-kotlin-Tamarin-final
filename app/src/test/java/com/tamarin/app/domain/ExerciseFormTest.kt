package com.tamarin.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseFormTest {

    @Test
    fun validRepsFormProducesExercise() {
        val form = ExerciseForm(name = "  Push ups  ", rounds = "3", reps = "12", restSeconds = "60")
        val exercise = form.toExercise(id = 0L)
        assertNotNull(exercise)
        assertEquals("Push ups", exercise!!.name)
        assertEquals(3, exercise.rounds)
        assertEquals(12, exercise.reps)
        assertEquals(60, exercise.restSeconds)
    }

    @Test
    fun blankNameIsRejected() {
        val form = ExerciseForm(name = "   ")
        assertTrue(form.errors().name)
        assertNull(form.toExercise(0L))
    }

    @Test
    fun zeroRoundsIsRejected() {
        assertTrue(ExerciseForm(name = "x", rounds = "0").errors().rounds)
    }

    @Test
    fun repsModeRequiresReps() {
        assertTrue(ExerciseForm(name = "x", reps = "").errors().reps)
    }

    @Test
    fun durationModeIgnoresRepsField() {
        val form = ExerciseForm(name = "x", mode = ExerciseMode.DURATION, reps = "", durationSeconds = "30")
        assertFalse(form.errors().reps)
        assertFalse(form.errors().hasAny)
        assertNotNull(form.toExercise(0L))
    }

    @Test
    fun durationModeRequiresSeconds() {
        assertTrue(ExerciseForm(name = "x", mode = ExerciseMode.DURATION, durationSeconds = "0").errors().seconds)
    }

    @Test
    fun zeroRestIsAllowed() {
        assertFalse(ExerciseForm(name = "x", restSeconds = "0").errors().rest)
    }
}
