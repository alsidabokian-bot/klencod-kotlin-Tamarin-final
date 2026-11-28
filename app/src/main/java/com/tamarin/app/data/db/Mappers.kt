package com.tamarin.app.data.db

import com.tamarin.app.domain.Exercise
import com.tamarin.app.domain.ExerciseMode
import com.tamarin.app.domain.Program
import com.tamarin.app.domain.WorkoutSession

fun ProgramWithExercises.toDomain(): Program = Program(
    id = program.id,
    name = program.name,
    exercises = exercises.sortedBy { it.position }.map { it.toDomain() }
)

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    rounds = rounds,
    mode = ExerciseMode.valueOf(mode),
    reps = reps,
    durationSeconds = durationSeconds,
    restSeconds = restSeconds
)

fun Exercise.toEntity(programId: Long, position: Int): ExerciseEntity = ExerciseEntity(
    id = id,
    programId = programId,
    position = position,
    name = name,
    rounds = rounds,
    mode = mode.name,
    reps = reps,
    durationSeconds = durationSeconds,
    restSeconds = restSeconds
)

fun SessionEntity.toDomain(): WorkoutSession = WorkoutSession(
    id = id,
    programId = programId,
    programName = programName,
    startedAt = startedAt,
    endedAt = endedAt,
    activeSeconds = activeSeconds,
    roundsCompleted = roundsCompleted,
    totalRounds = totalRounds,
    completed = completed
)

fun WorkoutSession.toEntity(): SessionEntity = SessionEntity(
    id = id,
    programId = programId,
    programName = programName,
    startedAt = startedAt,
    endedAt = endedAt,
    activeSeconds = activeSeconds,
    roundsCompleted = roundsCompleted,
    totalRounds = totalRounds,
    completed = completed
)
