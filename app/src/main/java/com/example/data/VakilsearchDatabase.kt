package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        ServiceApplication::class,
        ExpertConsultation::class,
        ComplianceTask::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VakilsearchDatabase : RoomDatabase() {
    abstract fun vakilsearchDao(): VakilsearchDao

    companion object {
        @Volatile
        private var INSTANCE: VakilsearchDatabase? = null

        fun getInstance(context: Context): VakilsearchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VakilsearchDatabase::class.java,
                    "vakilsearch_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
