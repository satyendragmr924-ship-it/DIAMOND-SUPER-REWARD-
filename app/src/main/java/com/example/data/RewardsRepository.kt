package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class RewardsRepository(
    private val db: AppDatabase,
    private val dao: RewardsDao = db.rewardsDao()
) {
    companion object {
        val CHECK_IN_REWARDS = listOf(25, 40, 60, 80, 100, 150, 300)
        const val DEMO_PLAYER_EMAIL = "player@diamond.demo"
        const val DEMO_PLAYER_PASS = "Player@123"
        const val DEMO_ADMIN_EMAIL = "admin@diamond.demo"
        const val DEMO_ADMIN_PASS = "Admin@123"
        const val REFERRAL_BONUS = 150
    }

    suspend fun ensureSeedData() {
        if (dao.getUserCount() == 0) {
            val playerId = dao.insertUser(
                UserEntity(
                    name = "Aarav Sharma",
                    email = DEMO_PLAYER_EMAIL,
                    passwordHash = SecurityUtils.hashPassword(DEMO_PLAYER_PASS),
                    role = "USER",
                    referralCode = "DIAMOND250",
                    totalCoins = 1250,
                    earnedCoins = 1650,
                    pendingCoins = 300,
                    streakDay = 2,
                    quizCoinsTotal = 320,
                    quizzesCompleted = 3
                )
            ).toInt()

            dao.insertUser(
                UserEntity(
                    name = "Vault Admin",
                    email = DEMO_ADMIN_EMAIL,
                    passwordHash = SecurityUtils.hashPassword(DEMO_ADMIN_PASS),
                    role = "ADMIN",
                    referralCode = "ADMIN999",
                    totalCoins = 5000,
                    earnedCoins = 5000,
                    pendingCoins = 0,
                    streakDay = 5,
                    quizCoinsTotal = 540,
                    quizzesCompleted = 5
                )
            )

            dao.insertUser(
                UserEntity(
                    name = "Rohan Verma",
                    email = "rohan.gamer@diamond.demo",
                    passwordHash = SecurityUtils.hashPassword("Demo@999"),
                    role = "USER",
                    referralCode = "ROHN4821",
                    totalCoins = 2140,
                    earnedCoins = 2400,
                    pendingCoins = 150,
                    streakDay = 6,
                    quizCoinsTotal = 680,
                    quizzesCompleted = 7
                )
            )

            dao.insertUser(
                UserEntity(
                    name = "Priya Nair",
                    email = "priya.ace@diamond.demo",
                    passwordHash = SecurityUtils.hashPassword("Demo@999"),
                    role = "USER",
                    referralCode = "PRIY7712",
                    totalCoins = 1780,
                    earnedCoins = 1880,
                    pendingCoins = 0,
                    streakDay = 4,
                    quizCoinsTotal = 490,
                    quizzesCompleted = 5
                )
            )

            val now = System.currentTimeMillis()
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = playerId,
                    titleEn = "Welcome Vault Demo Bonus",
                    titleHi = "स्वागत वॉल्ट डेमो बोनस",
                    amount = 500,
                    type = "BONUS",
                    status = "COMPLETED",
                    timestamp = now - 86_400_000L * 3
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = playerId,
                    titleEn = "Day 2 Check-in Streak",
                    titleHi = "दिन 2 चेक-इन स्ट्रीक",
                    amount = 40,
                    type = "EARNED",
                    status = "COMPLETED",
                    timestamp = now - 86_400_000L
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = playerId,
                    titleEn = "Super Offer Pending Verification",
                    titleHi = "सुपर ऑफ़र पेंडिंग वेरिफ़िकेशन",
                    amount = 300,
                    type = "PENDING",
                    status = "PENDING",
                    timestamp = now - 7_200_000L
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = playerId,
                    titleEn = "PUBG Skill Quiz Victory",
                    titleHi = "PUBG स्किल क्विज़ जीत",
                    amount = 180,
                    type = "EARNED",
                    status = "COMPLETED",
                    timestamp = now - 3_600_000L
                )
            )
            dao.insertCheckIn(
                CheckInHistoryEntity(
                    userId = playerId,
                    dayNumber = 1,
                    rewardCoins = 25,
                    dateKey = "Day 1",
                    timestamp = now - 86_400_000L * 2
                )
            )
            dao.insertCheckIn(
                CheckInHistoryEntity(
                    userId = playerId,
                    dayNumber = 2,
                    rewardCoins = 40,
                    dateKey = "Day 2",
                    timestamp = now - 86_400_000L
                )
            )
        }

        if (dao.getOfferCount() == 0) {
            dao.insertOffers(
                listOf(
                    OfferEntity(
                        titleEn = "Vault Starter Survey",
                        titleHi = "वॉल्ट स्टार्टर सर्वे",
                        descEn = "Answer 3 quick preference steps in this demo activity to submit for review.",
                        descHi = "इस डेमो एक्टिविटी में 3 आसान स्टेप पूरे करें और रिव्यू के लिए भेजें।",
                        category = "SUPER",
                        rewardCoins = 180,
                        bonusCoins = 20,
                        stepsTotal = 3,
                        isFeatured = true,
                        verificationType = "Admin Review",
                        iconType = "star"
                    ),
                    OfferEntity(
                        titleEn = "Daily App Explorer",
                        titleHi = "डेली ऐप एक्सप्लोरर",
                        descEn = "Browse 2 featured sections and log your checkpoint note to earn demo coins.",
                        descHi = "2 फ़ीचर्ड सेक्शन देखें और डेमो कॉइन पाने के लिए अपना नोट दर्ज करें।",
                        category = "SUPER",
                        rewardCoins = 140,
                        bonusCoins = 0,
                        stepsTotal = 2,
                        isFeatured = false,
                        verificationType = "Admin Review",
                        iconType = "bolt"
                    ),
                    OfferEntity(
                        titleEn = "Community Feedback Quest",
                        titleHi = "कम्युनिटी फ़ीडबैक क्वेस्ट",
                        descEn = "Share ideas on upcoming skill quizzes and submit verification.",
                        descHi = "आगामी स्किल क्विज़ पर सुझाव साझा करें और वेरिफ़िकेशन भेजें।",
                        category = "SUPER",
                        rewardCoins = 220,
                        bonusCoins = 30,
                        stepsTotal = 3,
                        isFeatured = false,
                        verificationType = "Admin Review",
                        iconType = "shield"
                    ),
                    OfferEntity(
                        titleEn = "Diamond Champion Mission",
                        titleHi = "डायमंड चैंपियन मिशन",
                        descEn = "Complete the 4-stage featured demo mission for our biggest bonus coin pack.",
                        descHi = "सबसे बड़े बोनस कॉइन पैक के लिए 4-स्टेप फ़ीचर्ड डेमो मिशन पूरा करें।",
                        category = "MEGA",
                        rewardCoins = 600,
                        bonusCoins = 150,
                        stepsTotal = 4,
                        isFeatured = true,
                        verificationType = "Priority Admin Verification",
                        iconType = "diamond"
                    ),
                    OfferEntity(
                        titleEn = "Weekend Esports Sprint",
                        titleHi = "वीकेंड ईस्पोर्ट्स स्प्रिंट",
                        descEn = "Finish 3 skill steps and submit your demo score note for verification.",
                        descHi = "3 स्किल स्टेप पूरे करें और वेरिफ़िकेशन के लिए डेमो स्कोर नोट भेजें।",
                        category = "MEGA",
                        rewardCoins = 450,
                        bonusCoins = 100,
                        stepsTotal = 3,
                        isFeatured = true,
                        verificationType = "Proof Verification",
                        iconType = "trophy"
                    ),
                    OfferEntity(
                        titleEn = "Royal Vault Milestone",
                        titleHi = "रॉयल वॉल्ट माइलस्टोन",
                        descEn = "Reach streak milestones and confirm the special mission checklist.",
                        descHi = "स्ट्रीक माइलस्टोन तक पहुँचें और विशेष मिशन चेकलिस्ट कन्फ़र्म करें।",
                        category = "MEGA",
                        rewardCoins = 500,
                        bonusCoins = 120,
                        stepsTotal = 4,
                        isFeatured = false,
                        verificationType = "Priority Admin Verification",
                        iconType = "star"
                    )
                )
            )
            // Seed one pending submission for Admin review demo
            val seededPlayer = dao.getUserByEmail(DEMO_PLAYER_EMAIL)
            if (seededPlayer != null) {
                dao.upsertSubmission(
                    OfferSubmissionEntity(
                        userId = seededPlayer.id,
                        userName = seededPlayer.name,
                        offerId = 1,
                        offerTitle = "Vault Starter Survey",
                        rewardCoins = 200,
                        progress = 3,
                        stepsTotal = 3,
                        status = "PENDING",
                        proofNote = "Completed all 3 demo survey steps."
                    )
                )
            }
        }

        if (dao.getTimeWallCount() == 0) {
            dao.insertTimeWallTasks(
                listOf(
                    TimeWallTaskEntity(
                        titleEn = "Quick Vault Focus",
                        titleHi = "क्विक वॉल्ट फ़ोकस",
                        descEn = "Stay on this activity for 15 seconds to claim instant demo coins.",
                        descHi = "तुरंत डेमो कॉइन लेने के लिए इस एक्टिविटी पर 15 सेकंड रुकें।",
                        durationSeconds = 15,
                        rewardCoins = 45,
                        iconType = "bolt"
                    ),
                    TimeWallTaskEntity(
                        titleEn = "Strategy Tip Study",
                        titleHi = "स्ट्रैटेजी टिप स्टडी",
                        descEn = "Complete a 30-second countdown session inside Time Wall.",
                        descHi = "टाइम वॉल में 30-सेकंड का काउंटडाउन सेशन पूरा करें।",
                        durationSeconds = 30,
                        rewardCoins = 90,
                        iconType = "timer"
                    ),
                    TimeWallTaskEntity(
                        titleEn = "Diamond Deep Session",
                        titleHi = "डायमंड डीप सेशन",
                        descEn = "Hold focus for 60 seconds to unlock the highest Time Wall bonus.",
                        descHi = "सबसे बड़ा टाइम वॉल बोनस अनलॉक करने के लिए 60 सेकंड का सेशन पूरा करें।",
                        durationSeconds = 60,
                        rewardCoins = 160,
                        iconType = "diamond"
                    )
                )
            )
        }

        if (dao.getQuizCount() == 0) {
            dao.insertQuizQuestions(
                listOf(
                    QuizQuestionEntity(
                        questionEn = "Which classic map in PUBG Mobile features Pochinki and School?",
                        questionHi = "PUBG Mobile के किस क्लासिक मैप में पोचिंकी और स्कूल हैं?",
                        optionAEn = "Miramar", optionBEn = "Erangel", optionCEn = "Sanhok", optionDEn = "Vikendi",
                        optionAHi = "मिरामार", optionBHi = "इरांगल", optionCHi = "सैनहॉक", optionDHi = "विकेंडी",
                        correctIndex = 1, difficulty = "ROOKIE", rewardCoins = 40
                    ),
                    QuizQuestionEntity(
                        questionEn = "How many total players normally drop into a standard Classic Battle Royale match?",
                        questionHi = "एक सामान्य क्लासिक बैटल रॉयल मैच में कुल कितने खिलाड़ी उतरते हैं?",
                        optionAEn = "60", optionBEn = "80", optionCEn = "100", optionDEn = "120",
                        optionAHi = "60", optionBHi = "80", optionCHi = "100", optionDHi = "120",
                        correctIndex = 2, difficulty = "ROOKIE", rewardCoins = 40
                    ),
                    QuizQuestionEntity(
                        questionEn = "Which ammo type is most commonly used by the M416 assault rifle?",
                        questionHi = "M416 असॉल्ट राइफल में आमतौर पर कौन-सी एमो उपयोग होती है?",
                        optionAEn = "5.56mm", optionBEn = "7.62mm", optionCEn = "9mm", optionDEn = ".45 ACP",
                        optionAHi = "5.56mm", optionBHi = "7.62mm", optionCHi = "9mm", optionDHi = ".45 ACP",
                        correctIndex = 0, difficulty = "PRO", rewardCoins = 50
                    ),
                    QuizQuestionEntity(
                        questionEn = "What does the item 'Med Kit' restore when used?",
                        questionHi = "'मेड किट' उपयोग करने पर क्या रीस्टोर होता है?",
                        optionAEn = "50% Health", optionBEn = "100% Health", optionCEn = "Boost bar only", optionDEn = "Armor durability",
                        optionAHi = "50% हेल्थ", optionBHi = "100% हेल्थ", optionCHi = "केवल बूस्ट बार", optionDHi = "आर्मर ड्यूरेबिलिटी",
                        correctIndex = 1, difficulty = "PRO", rewardCoins = 50
                    ),
                    QuizQuestionEntity(
                        questionEn = "Which desert map is known for long-range sniper battles and Hacienda del Patrón?",
                        questionHi = "कौन-सा रेगिस्तानी मैप लॉन्ग-रेंज स्नाइपर लड़ाई के लिए प्रसिद्ध है?",
                        optionAEn = "Livik", optionBEn = "Miramar", optionCEn = "Karakin", optionDEn = "Erangel",
                        optionAHi = "लिविक", optionBHi = "मिरामार", optionCHi = "काराकिन", optionDHi = "इरांगल",
                        correctIndex = 1, difficulty = "ACE", rewardCoins = 60
                    ),
                    QuizQuestionEntity(
                        questionEn = "Which attachment reduces horizontal & vertical recoil most effectively on ARs?",
                        questionHi = "AR गन पर रीकॉइल कम करने में कौन-सा मज़ल अटैचमेंट सबसे उपयोगी होता है?",
                        optionAEn = "Flash Hider", optionBEn = "Suppressor", optionCEn = "Compensator", optionDEn = "Choke",
                        optionAHi = "फ़्लैश हाइडर", optionBHi = "सप्रेसर", optionCHi = "कंपेनसेटर", optionDHi = "चोक",
                        correctIndex = 2, difficulty = "ACE", rewardCoins = 60
                    )
                )
            )
        }
    }

    // Flows
    fun observeUser(userId: Int): Flow<UserEntity?> = dao.observeUser(userId)
    fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()
    fun observeLeaderboard(): Flow<List<UserEntity>> = dao.observeLeaderboard()
    fun observeActiveOffers(): Flow<List<OfferEntity>> = dao.observeActiveOffers()
    fun observeAllOffers(): Flow<List<OfferEntity>> = dao.observeAllOffers()
    fun observeSubmissionsForUser(userId: Int): Flow<List<OfferSubmissionEntity>> = dao.observeSubmissionsForUser(userId)
    fun observeAllSubmissions(): Flow<List<OfferSubmissionEntity>> = dao.observeAllSubmissions()
    fun observeTransactions(userId: Int): Flow<List<WalletTransactionEntity>> = dao.observeTransactions(userId)
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>> = dao.observeAllTransactions()
    fun observeCheckIns(userId: Int): Flow<List<CheckInHistoryEntity>> = dao.observeCheckIns(userId)
    fun observeTimeWallTasks(): Flow<List<TimeWallTaskEntity>> = dao.observeTimeWallTasks()
    fun observeTimeWallProgress(userId: Int): Flow<List<TimeWallProgressEntity>> = dao.observeTimeWallProgress(userId)
    fun observeQuizQuestions(): Flow<List<QuizQuestionEntity>> = dao.observeQuizQuestions()
    fun observeQuizAttempts(userId: Int): Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts(userId)
    fun observeRedeemRequestsForUser(userId: Int): Flow<List<RedeemRequestEntity>> = dao.observeRedeemRequestsForUser(userId)
    fun observeAllRedeemRequests(): Flow<List<RedeemRequestEntity>> = dao.observeAllRedeemRequests()

    // Auth
    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both email and password."))
        }
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No local account found with that email."))
        if (!user.isActive) {
            return Result.failure(IllegalStateException("This demo account has been disabled by Admin."))
        }
        if (!SecurityUtils.verifyPassword(password, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Try again."))
        }
        return Result.success(user)
    }

    suspend fun register(name: String, email: String, password: String, referralCode: String): Result<UserEntity> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val cleanRef = referralCode.trim().uppercase()
        val validReferrer = if (cleanRef.isNotBlank()) dao.getUserByReferralCode(cleanRef) else null
        val welcomeBonus = 200 + if (validReferrer != null) REFERRAL_BONUS else 0

        val createdUser = db.withTransaction {
            val newUserId = dao.insertUser(
                UserEntity(
                    name = cleanName,
                    email = cleanEmail,
                    passwordHash = SecurityUtils.hashPassword(password),
                    role = "USER",
                    referralCode = SecurityUtils.generateReferralCode(cleanName),
                    referredByCode = if (validReferrer != null) cleanRef else "",
                    totalCoins = welcomeBonus,
                    earnedCoins = welcomeBonus
                )
            ).toInt()

            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = newUserId,
                    titleEn = "Welcome Demo Bonus",
                    titleHi = "स्वागत डेमो बोनस",
                    amount = 200,
                    type = "BONUS",
                    status = "COMPLETED"
                )
            )

            if (validReferrer != null) {
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = newUserId,
                        titleEn = "Referral Demo Bonus ($cleanRef)",
                        titleHi = "रेफरल डेमो बोनस ($cleanRef)",
                        amount = REFERRAL_BONUS,
                        type = "BONUS",
                        status = "COMPLETED"
                    )
                )
                dao.updateUser(
                    validReferrer.copy(
                        totalCoins = validReferrer.totalCoins + REFERRAL_BONUS,
                        earnedCoins = validReferrer.earnedCoins + REFERRAL_BONUS
                    )
                )
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = validReferrer.id,
                        titleEn = "Friend Joined Demo Bonus",
                        titleHi = "दोस्त जुड़ने पर डेमो बोनस",
                        amount = REFERRAL_BONUS,
                        type = "BONUS",
                        status = "COMPLETED"
                    )
                )
            }
            dao.getUserById(newUserId)!!
        }
        return Result.success(createdUser)
    }

    // Profile
    suspend fun updateDisplayName(userId: Int, newName: String): Result<Unit> {
        val clean = newName.trim()
        if (clean.length < 2) return Result.failure(IllegalArgumentException("Name is too short."))
        val user = dao.getUserById(userId) ?: return Result.failure(IllegalStateException("User not found."))
        dao.updateUser(user.copy(name = clean))
        return Result.success(Unit)
    }

    suspend fun toggleNotifications(userId: Int, enabled: Boolean) {
        val user = dao.getUserById(userId) ?: return
        dao.updateUser(user.copy(notificationsEnabled = enabled))
    }

    // Offers & Submissions
    suspend fun advanceOfferStep(userId: Int, offer: OfferEntity): Result<OfferSubmissionEntity> {
        val user = dao.getUserById(userId) ?: return Result.failure(IllegalStateException("User missing"))
        val existing = dao.getSubmission(userId, offer.id)
        val nextProgress = ((existing?.progress ?: 0) + 1).coerceAtMost(offer.stepsTotal)
        val updated = existing?.copy(
            progress = nextProgress,
            status = if (existing.status == "REJECTED") "IN_PROGRESS" else existing.status,
            updatedAt = System.currentTimeMillis()
        ) ?: OfferSubmissionEntity(
            userId = userId,
            userName = user.name,
            offerId = offer.id,
            offerTitle = offer.titleEn,
            rewardCoins = offer.rewardCoins + offer.bonusCoins,
            progress = nextProgress,
            stepsTotal = offer.stepsTotal,
            status = "IN_PROGRESS"
        )
        dao.upsertSubmission(updated)
        return Result.success(updated)
    }

    suspend fun submitOfferForReview(userId: Int, offer: OfferEntity, proofNote: String): Result<Unit> {
        val note = proofNote.trim()
        if (note.length < 3) return Result.failure(IllegalArgumentException("Please enter a short verification note."))
        val totalReward = offer.rewardCoins + offer.bonusCoins
        return db.withTransaction {
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            val existing = dao.getSubmission(userId, offer.id)
            if (existing?.status == "PENDING" || existing?.status == "APPROVED") {
                return@withTransaction Result.failure(IllegalStateException("Already submitted or completed."))
            }
            val submission = existing?.copy(
                progress = offer.stepsTotal,
                status = "PENDING",
                proofNote = note,
                updatedAt = System.currentTimeMillis()
            ) ?: OfferSubmissionEntity(
                userId = userId,
                userName = user.name,
                offerId = offer.id,
                offerTitle = offer.titleEn,
                rewardCoins = totalReward,
                progress = offer.stepsTotal,
                stepsTotal = offer.stepsTotal,
                status = "PENDING",
                proofNote = note
            )
            dao.upsertSubmission(submission)
            dao.updateUser(user.copy(pendingCoins = user.pendingCoins + totalReward))
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    titleEn = "Pending: ${offer.titleEn}",
                    titleHi = "पेंडिंग: ${offer.titleHi}",
                    amount = totalReward,
                    type = "PENDING",
                    status = "PENDING"
                )
            )
            Result.success(Unit)
        }
    }

    // Daily Check-in
    suspend fun claimDailyCheckIn(userId: Int): Result<Int> {
        val today = SecurityUtils.todayKey()
        return db.withTransaction {
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            if (user.lastCheckInDate == today) {
                return@withTransaction Result.failure(IllegalStateException("Daily reward already claimed today."))
            }
            val nextDay = if (user.streakDay >= 7) 1 else user.streakDay + 1
            val reward = CHECK_IN_REWARDS[(nextDay - 1).coerceIn(0, 6)]
            dao.updateUser(
                user.copy(
                    streakDay = nextDay,
                    lastCheckInDate = today,
                    totalCoins = user.totalCoins + reward,
                    earnedCoins = user.earnedCoins + reward
                )
            )
            dao.insertCheckIn(
                CheckInHistoryEntity(
                    userId = userId,
                    dayNumber = nextDay,
                    rewardCoins = reward,
                    dateKey = today
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    titleEn = "Day $nextDay Daily Check-in",
                    titleHi = "दिन $nextDay डेली चेक-इन",
                    amount = reward,
                    type = "EARNED",
                    status = "COMPLETED"
                )
            )
            Result.success(reward)
        }
    }

    // Time Wall
    suspend fun saveTimeWallProgress(userId: Int, task: TimeWallTaskEntity, elapsedSeconds: Int) {
        val existing = dao.getTimeWallProgress(userId, task.id)
        if (existing?.claimed == true) return
        val capped = elapsedSeconds.coerceIn(0, task.durationSeconds)
        val completed = capped >= task.durationSeconds
        dao.upsertTimeWallProgress(
            existing?.copy(
                elapsedSeconds = capped,
                completed = completed,
                updatedAt = System.currentTimeMillis()
            ) ?: TimeWallProgressEntity(
                userId = userId,
                taskId = task.id,
                elapsedSeconds = capped,
                completed = completed
            )
        )
    }

    suspend fun claimTimeWallReward(userId: Int, task: TimeWallTaskEntity): Result<Int> {
        return db.withTransaction {
            val progress = dao.getTimeWallProgress(userId, task.id)
                ?: return@withTransaction Result.failure(IllegalStateException("Complete the timer first."))
            if (!progress.completed) {
                return@withTransaction Result.failure(IllegalStateException("Activity timer is not complete yet."))
            }
            if (progress.claimed) {
                return@withTransaction Result.failure(IllegalStateException("Reward already claimed."))
            }
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            dao.upsertTimeWallProgress(progress.copy(claimed = true, updatedAt = System.currentTimeMillis()))
            dao.updateUser(
                user.copy(
                    totalCoins = user.totalCoins + task.rewardCoins,
                    earnedCoins = user.earnedCoins + task.rewardCoins
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    titleEn = "Time Wall: ${task.titleEn}",
                    titleHi = "टाइम वॉल: ${task.titleHi}",
                    amount = task.rewardCoins,
                    type = "EARNED",
                    status = "COMPLETED"
                )
            )
            Result.success(task.rewardCoins)
        }
    }

    // PUBG Skill Zone Quiz
    suspend fun recordQuizCompletion(userId: Int, score: Int, totalQuestions: Int, earnedCoins: Int): Result<Unit> {
        return db.withTransaction {
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            dao.insertQuizAttempt(
                QuizAttemptEntity(
                    userId = userId,
                    userName = user.name,
                    score = score,
                    totalQuestions = totalQuestions,
                    earnedCoins = earnedCoins
                )
            )
            dao.updateUser(
                user.copy(
                    totalCoins = user.totalCoins + earnedCoins,
                    earnedCoins = user.earnedCoins + earnedCoins,
                    quizCoinsTotal = user.quizCoinsTotal + earnedCoins,
                    quizzesCompleted = user.quizzesCompleted + 1
                )
            )
            if (earnedCoins > 0) {
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = userId,
                        titleEn = "PUBG Skill Quiz ($score/$totalQuestions)",
                        titleHi = "PUBG स्किल क्विज़ ($score/$totalQuestions)",
                        amount = earnedCoins,
                        type = "EARNED",
                        status = "COMPLETED"
                    )
                )
            }
            Result.success(Unit)
        }
    }

    // Referral
    suspend fun applyReferralCode(userId: Int, code: String): Result<Int> {
        val clean = code.trim().uppercase()
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Enter a referral code."))
        return db.withTransaction {
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            if (user.referredByCode.isNotBlank()) {
                return@withTransaction Result.failure(IllegalStateException("Referral bonus already applied on this account."))
            }
            if (user.referralCode.equals(clean, ignoreCase = true)) {
                return@withTransaction Result.failure(IllegalArgumentException("You cannot use your own referral code."))
            }
            val referrer = dao.getUserByReferralCode(clean)
                ?: return@withTransaction Result.failure(IllegalArgumentException("Code not found. Try DIAMOND250."))

            dao.updateUser(
                user.copy(
                    referredByCode = clean,
                    totalCoins = user.totalCoins + REFERRAL_BONUS,
                    earnedCoins = user.earnedCoins + REFERRAL_BONUS
                )
            )
            dao.updateUser(
                referrer.copy(
                    totalCoins = referrer.totalCoins + REFERRAL_BONUS,
                    earnedCoins = referrer.earnedCoins + REFERRAL_BONUS
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    titleEn = "Referral Demo Bonus ($clean)",
                    titleHi = "रेफरल डेमो बोनस ($clean)",
                    amount = REFERRAL_BONUS,
                    type = "BONUS",
                    status = "COMPLETED"
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = referrer.id,
                    titleEn = "Referral Invite Demo Bonus",
                    titleHi = "रेफरल आमंत्रण डेमो बोनस",
                    amount = REFERRAL_BONUS,
                    type = "BONUS",
                    status = "COMPLETED"
                )
            )
            Result.success(REFERRAL_BONUS)
        }
    }

    // Redeem Center (STRICTLY DEMO ONLY)
    suspend fun submitDemoRedeem(
        userId: Int,
        provider: String,
        targetLabel: String,
        accountInput: String,
        coinsCost: Int,
        demoValueInr: Int
    ): Result<Unit> {
        val cleanAccount = accountInput.trim()
        if (cleanAccount.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid demo handle (at least 4 characters)."))
        }
        return db.withTransaction {
            val user = dao.getUserById(userId) ?: return@withTransaction Result.failure(IllegalStateException("User not found"))
            if (user.totalCoins < coinsCost) {
                return@withTransaction Result.failure(IllegalStateException("Insufficient demo coins for this request."))
            }
            dao.updateUser(user.copy(totalCoins = user.totalCoins - coinsCost))
            dao.insertRedeemRequest(
                RedeemRequestEntity(
                    userId = userId,
                    userName = user.name,
                    provider = provider,
                    targetLabel = targetLabel,
                    maskedAccount = SecurityUtils.maskAccount(cleanAccount),
                    coinsCost = coinsCost,
                    demoValueInr = demoValueInr,
                    status = "DEMO_PENDING"
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    titleEn = "Demo Redeem Request: $targetLabel",
                    titleHi = "डेमो रिडीम रिक्वेस्ट: $targetLabel",
                    amount = -coinsCost,
                    type = "DEBIT",
                    status = "PENDING"
                )
            )
            Result.success(Unit)
        }
    }

    // Admin Panel operations (role-checked)
    private suspend fun requireAdmin(adminId: Int): UserEntity {
        val admin = dao.getUserById(adminId) ?: throw IllegalStateException("Admin session invalid.")
        if (admin.role != "ADMIN") throw SecurityException("Admin role required.")
        return admin
    }

    suspend fun adminToggleUserActive(adminId: Int, targetUserId: Int): Result<Unit> = runCatching {
        requireAdmin(adminId)
        val user = dao.getUserById(targetUserId) ?: error("User not found")
        if (user.role == "ADMIN") error("Cannot disable another admin account.")
        dao.updateUser(user.copy(isActive = !user.isActive))
    }

    suspend fun adminAdjustCoins(adminId: Int, targetUserId: Int, delta: Int, reason: String): Result<Unit> = runCatching {
        requireAdmin(adminId)
        if (delta == 0) error("Enter a non-zero coin amount.")
        db.withTransaction {
            val user = dao.getUserById(targetUserId) ?: error("User not found")
            val newTotal = (user.totalCoins + delta).coerceAtLeast(0)
            val newEarned = if (delta > 0) user.earnedCoins + delta else user.earnedCoins
            dao.updateUser(user.copy(totalCoins = newTotal, earnedCoins = newEarned))
            dao.insertTransaction(
                WalletTransactionEntity(
                    userId = targetUserId,
                    titleEn = "Admin Adjustment: ${reason.ifBlank { "Demo Update" }}",
                    titleHi = "एडमिन अपडेट: ${reason.ifBlank { "डेमो समायोजन" }}",
                    amount = delta,
                    type = "ADMIN_ADJUST",
                    status = "COMPLETED"
                )
            )
        }
    }

    suspend fun adminCreateOffer(
        adminId: Int,
        titleEn: String,
        titleHi: String,
        descEn: String,
        category: String,
        rewardCoins: Int,
        bonusCoins: Int,
        stepsTotal: Int
    ): Result<Unit> = runCatching {
        requireAdmin(adminId)
        if (titleEn.isBlank() || descEn.isBlank()) error("Title and description are required.")
        if (rewardCoins <= 0) error("Reward coins must be positive.")
        dao.insertOffer(
            OfferEntity(
                titleEn = titleEn.trim(),
                titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                descEn = descEn.trim(),
                descHi = descEn.trim(),
                category = if (category == "MEGA") "MEGA" else "SUPER",
                rewardCoins = rewardCoins,
                bonusCoins = bonusCoins.coerceAtLeast(0),
                stepsTotal = stepsTotal.coerceIn(1, 5),
                isFeatured = category == "MEGA",
                iconType = if (category == "MEGA") "diamond" else "star"
            )
        )
    }

    suspend fun adminToggleOffer(adminId: Int, offer: OfferEntity): Result<Unit> = runCatching {
        requireAdmin(adminId)
        dao.updateOffer(offer.copy(isActive = !offer.isActive))
    }

    suspend fun adminReviewSubmission(adminId: Int, submissionId: Int, approve: Boolean): Result<Unit> = runCatching {
        requireAdmin(adminId)
        db.withTransaction {
            val sub = dao.getSubmissionById(submissionId) ?: error("Submission not found")
            if (sub.status != "PENDING") error("Submission already reviewed.")
            val user = dao.getUserById(sub.userId) ?: error("User not found")
            val newPending = (user.pendingCoins - sub.rewardCoins).coerceAtLeast(0)
            if (approve) {
                dao.updateSubmission(sub.copy(status = "APPROVED", adminNote = "Approved by Admin", updatedAt = System.currentTimeMillis()))
                dao.updateUser(
                    user.copy(
                        totalCoins = user.totalCoins + sub.rewardCoins,
                        earnedCoins = user.earnedCoins + sub.rewardCoins,
                        pendingCoins = newPending
                    )
                )
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = user.id,
                        titleEn = "Approved: ${sub.offerTitle}",
                        titleHi = "स्वीकृत: ${sub.offerTitle}",
                        amount = sub.rewardCoins,
                        type = "EARNED",
                        status = "COMPLETED"
                    )
                )
            } else {
                dao.updateSubmission(sub.copy(status = "REJECTED", adminNote = "Needs retry", updatedAt = System.currentTimeMillis()))
                dao.updateUser(user.copy(pendingCoins = newPending))
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = user.id,
                        titleEn = "Rejected: ${sub.offerTitle}",
                        titleHi = "अस्वीकृत: ${sub.offerTitle}",
                        amount = 0,
                        type = "PENDING",
                        status = "CANCELLED"
                    )
                )
            }
        }
    }

    suspend fun adminReviewRedeem(adminId: Int, requestId: Int, approve: Boolean): Result<Unit> = runCatching {
        requireAdmin(adminId)
        db.withTransaction {
            val req = dao.getRedeemRequestById(requestId) ?: error("Request not found")
            if (req.status != "DEMO_PENDING") error("Request already reviewed.")
            val user = dao.getUserById(req.userId) ?: error("User not found")
            if (approve) {
                dao.updateRedeemRequest(req.copy(status = "DEMO_APPROVED"))
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = user.id,
                        titleEn = "Demo Approved: ${req.targetLabel}",
                        titleHi = "डेमो स्वीकृत: ${req.targetLabel}",
                        amount = 0,
                        type = "BONUS",
                        status = "COMPLETED"
                    )
                )
            } else {
                dao.updateRedeemRequest(req.copy(status = "DEMO_REJECTED"))
                dao.updateUser(user.copy(totalCoins = user.totalCoins + req.coinsCost))
                dao.insertTransaction(
                    WalletTransactionEntity(
                        userId = user.id,
                        titleEn = "Refunded Demo: ${req.targetLabel}",
                        titleHi = "डेमो रिफंड: ${req.targetLabel}",
                        amount = req.coinsCost,
                        type = "ADMIN_ADJUST",
                        status = "COMPLETED"
                    )
                )
            }
        }
    }
}
