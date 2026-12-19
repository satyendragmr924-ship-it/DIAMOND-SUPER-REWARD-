package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardsDao {
    // Users
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY quizCoinsTotal DESC, totalCoins DESC LIMIT 15")
    fun observeLeaderboard(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE UPPER(referralCode) = UPPER(:code) LIMIT 1")
    suspend fun getUserByReferralCode(code: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Offers
    @Query("SELECT * FROM offers WHERE isActive = 1 ORDER BY isFeatured DESC, id DESC")
    fun observeActiveOffers(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers ORDER BY id DESC")
    fun observeAllOffers(): Flow<List<OfferEntity>>

    @Query("SELECT COUNT(*) FROM offers")
    suspend fun getOfferCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: OfferEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<OfferEntity>)

    @Update
    suspend fun updateOffer(offer: OfferEntity)

    // Submissions
    @Query("SELECT * FROM offer_submissions WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeSubmissionsForUser(userId: Int): Flow<List<OfferSubmissionEntity>>

    @Query("SELECT * FROM offer_submissions ORDER BY updatedAt DESC")
    fun observeAllSubmissions(): Flow<List<OfferSubmissionEntity>>

    @Query("SELECT * FROM offer_submissions WHERE userId = :userId AND offerId = :offerId LIMIT 1")
    suspend fun getSubmission(userId: Int, offerId: Int): OfferSubmissionEntity?

    @Query("SELECT * FROM offer_submissions WHERE id = :id LIMIT 1")
    suspend fun getSubmissionById(id: Int): OfferSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubmission(submission: OfferSubmissionEntity): Long

    @Update
    suspend fun updateSubmission(submission: OfferSubmissionEntity)

    // Wallet Transactions
    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeTransactions(userId: Int): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC LIMIT 40")
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)

    // Daily Check-in
    @Query("SELECT * FROM checkin_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeCheckIns(userId: Int): Flow<List<CheckInHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(entry: CheckInHistoryEntity)

    // Time Wall
    @Query("SELECT * FROM timewall_tasks ORDER BY durationSeconds ASC")
    fun observeTimeWallTasks(): Flow<List<TimeWallTaskEntity>>

    @Query("SELECT COUNT(*) FROM timewall_tasks")
    suspend fun getTimeWallCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeWallTasks(tasks: List<TimeWallTaskEntity>)

    @Query("SELECT * FROM timewall_progress WHERE userId = :userId")
    fun observeTimeWallProgress(userId: Int): Flow<List<TimeWallProgressEntity>>

    @Query("SELECT * FROM timewall_progress WHERE userId = :userId AND taskId = :taskId LIMIT 1")
    suspend fun getTimeWallProgress(userId: Int, taskId: Int): TimeWallProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimeWallProgress(progress: TimeWallProgressEntity)

    // Quizzes
    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    fun observeQuizQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun getQuizCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Query("SELECT * FROM quiz_attempts WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeQuizAttempts(userId: Int): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    // Redeem Requests
    @Query("SELECT * FROM redeem_requests WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeRedeemRequestsForUser(userId: Int): Flow<List<RedeemRequestEntity>>

    @Query("SELECT * FROM redeem_requests ORDER BY timestamp DESC")
    fun observeAllRedeemRequests(): Flow<List<RedeemRequestEntity>>

    @Query("SELECT * FROM redeem_requests WHERE id = :id LIMIT 1")
    suspend fun getRedeemRequestById(id: Int): RedeemRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedeemRequest(request: RedeemRequestEntity)

    @Update
    suspend fun updateRedeemRequest(request: RedeemRequestEntity)
}
