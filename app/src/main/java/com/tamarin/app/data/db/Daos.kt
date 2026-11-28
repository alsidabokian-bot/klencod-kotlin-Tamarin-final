package com.tamarin.app.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class ProgramWithExercises(
    @Embedded val program: ProgramEntity,
    @Relation(parentColumn = "id", entityColumn = "programId")
    val exercises: List<ExerciseEntity>
)

@Dao
interface ProgramDao {

    @Transaction
    @Query("SELECT * FROM programs ORDER BY id ASC")
    fun observeAll(): Flow<List<ProgramWithExercises>>

    @Insert
    suspend fun insertProgram(program: ProgramEntity): Long

    @Query("UPDATE programs SET name = :name WHERE id = :id")
    suspend fun renameProgram(id: Long, name: String)

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun deleteProgram(id: Long)

    @Query("SELECT COUNT(*) FROM exercises WHERE programId = :programId")
    suspend fun countExercises(programId: Long): Int

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getExercise(id: Long): ExerciseEntity?

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)
}

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM sessions ORDER BY endedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>
}
