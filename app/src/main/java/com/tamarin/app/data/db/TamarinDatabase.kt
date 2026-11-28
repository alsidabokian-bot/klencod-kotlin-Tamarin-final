package com.tamarin.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProgramEntity::class, ExerciseEntity::class, SessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TamarinDatabase : RoomDatabase() {

    abstract fun programDao(): ProgramDao
    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile
        private var instance: TamarinDatabase? = null

        fun get(context: Context): TamarinDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TamarinDatabase::class.java,
                    "tamarin.db"
                ).build().also { instance = it }
            }
    }
}
