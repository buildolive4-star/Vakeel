package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccount::class,
        ActiveSession::class,
        AppPricingConfig::class,
        ManagedServiceEntity::class,
        ProfessionalProfileEntity::class,
        UserProfile::class,
        ServiceApplication::class,
        ClientReview::class,
        ExpertConsultation::class,
        ComplianceTask::class,
        TrackedCaseEntity::class,
        AppContentConfig::class,
        DynamicResourceEntity::class,
        BroadcastNotificationEntity::class,
        VisitingCardEntity::class
    ],
    version = 11,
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
                    "vakeeldesk_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
