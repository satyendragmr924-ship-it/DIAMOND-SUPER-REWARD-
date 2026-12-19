package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true), Index(value = ["referralCode"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String = "USER", // USER | ADMIN
    val referralCode: String,
    val referredByCode: String = "",
    val totalCoins: Int = 0,
    val earnedCoins: Int = 0,
    val pendingCoins: Int = 0,
    val streakDay: Int = 0, // 0..7
    val lastCheckInDate: String = "",
    val quizCoinsTotal: Int = 0,
    val quizzesCompleted: Int = 0,
    val notificationsEnabled: Boolean = true,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val category: String, // SUPER | MEGA
    val rewardCoins: Int,
    val bonusCoins: Int = 0,
    val stepsTotal: Int = 3,
    val isFeatured: Boolean = false,
    val verificationType: String = "Admin Review",
    val iconType: String = "diamond", // diamond | bolt | shield | trophy | timer | star
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "offer_submissions",
    indices = [Index(value = ["userId", "offerId"], unique = true)]
)
data class OfferSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String,
    val offerId: Int,
    val offerTitle: String,
    val rewardCoins: Int,
    val progress: Int = 0,
    val stepsTotal: Int = 3,
    val status: String = "IN_PROGRESS", // IN_PROGRESS | PENDING | APPROVED | REJECTED
    val proofNote: String = "",
    val adminNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val titleEn: String,
    val titleHi: String,
    val amount: Int,
    val type: String, // EARNED | BONUS | PENDING | DEBIT | ADMIN_ADJUST
    val status: String, // COMPLETED | PENDING | CANCELLED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "checkin_history")
data class CheckInHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val dayNumber: Int,
    val rewardCoins: Int,
    val dateKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "timewall_tasks")
data class TimeWallTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val durationSeconds: Int,
    val rewardCoins: Int,
    val iconType: String = "timer"
)

@Entity(
    tableName = "timewall_progress",
    indices = [Index(value = ["userId", "taskId"], unique = true)]
)
data class TimeWallProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val taskId: Int,
    val elapsedSeconds: Int = 0,
    val completed: Boolean = false,
    val claimed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val questionEn: String,
    val questionHi: String,
    val optionAEn: String,
    val optionBEn: String,
    val optionCEn: String,
    val optionDEn: String,
    val optionAHi: String,
    val optionBHi: String,
    val optionCHi: String,
    val optionDHi: String,
    val correctIndex: Int,
    val difficulty: String = "PRO", // ROOKIE | PRO | ACE
    val rewardCoins: Int = 30
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String,
    val score: Int,
    val totalQuestions: Int,
    val earnedCoins: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "redeem_requests")
data class RedeemRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String,
    val provider: String, // GOOGLE_PLAY | AMAZON | UPI | GPAY
    val targetLabel: String,
    val maskedAccount: String,
    val coinsCost: Int,
    val demoValueInr: Int,
    val status: String = "DEMO_PENDING", // DEMO_PENDING | DEMO_APPROVED | DEMO_REJECTED
    val timestamp: Long = System.currentTimeMillis()
)
