package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        OfferEntity::class,
        OfferSubmissionEntity::class,
        WalletTransactionEntity::class,
        CheckInHistoryEntity::class,
        TimeWallTaskEntity::class,
        TimeWallProgressEntity::class,
        QuizQuestionEntity::class,
        QuizAttemptEntity::class,
        RedeemRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rewardsDao(): RewardsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "diamond_super_rewards.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
