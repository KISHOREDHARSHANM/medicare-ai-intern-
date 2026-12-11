package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, AssessmentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MedicareDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun assessmentDao(): AssessmentDao

    companion object {
        @Volatile
        private var INSTANCE: MedicareDatabase? = null

        fun getInstance(context: Context): MedicareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedicareDatabase::class.java,
                    "medicare_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
