package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CheckInHistoryEntity
import com.example.data.OfferEntity
import com.example.data.OfferSubmissionEntity
import com.example.data.QuizAttemptEntity
import com.example.data.QuizQuestionEntity
import com.example.data.RedeemRequestEntity
import com.example.data.RewardsRepository
import com.example.data.TimeWallProgressEntity
import com.example.data.TimeWallTaskEntity
import com.example.data.UserEntity
import com.example.data.WalletTransactionEntity
import com.example.localization.AppLanguage
import com.example.ui.navigation.AppRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimeWallTickerState(
    val runningTaskId: Int? = null,
    val liveElapsedByTask: Map<Int, Int> = emptyMap()
)

data class FeedbackMessage(
    val text: String,
    val isError: Boolean = false,
    val id: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class RewardsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("diamond_rewards_prefs", Context.MODE_PRIVATE)
    private val repository = RewardsRepository(AppDatabase.getInstance(application))

    private val _language = MutableStateFlow(
        if (prefs.getString("lang", "en") == "hi") AppLanguage.HINDI else AppLanguage.ENGLISH
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _sessionUserId = MutableStateFlow(prefs.getInt("session_user_id", -1).takeIf { it > 0 })
    val sessionUserId: StateFlow<Int?> = _sessionUserId.asStateFlow()

    private val _currentRoute = MutableStateFlow(AppRoute.HOME)
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private val _routeStack = MutableStateFlow(listOf(AppRoute.HOME))

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _feedback = MutableStateFlow<FeedbackMessage?>(null)
    val feedback: StateFlow<FeedbackMessage?> = _feedback.asStateFlow()

    private val _tickerState = MutableStateFlow(TimeWallTickerState())
    val tickerState: StateFlow<TimeWallTickerState> = _tickerState.asStateFlow()
    private var tickerJob: Job? = null

    val currentUser: StateFlow<UserEntity?> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeUser(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeOffers: StateFlow<List<OfferEntity>> = repository.observeActiveOffers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOffers: StateFlow<List<OfferEntity>> = repository.observeAllOffers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSubmissions: StateFlow<List<OfferSubmissionEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeSubmissionsForUser(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubmissions: StateFlow<List<OfferSubmissionEntity>> = repository.observeAllSubmissions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<WalletTransactionEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeTransactions(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<WalletTransactionEntity>> = repository.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val checkInHistory: StateFlow<List<CheckInHistoryEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeCheckIns(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timeWallTasks: StateFlow<List<TimeWallTaskEntity>> = repository.observeTimeWallTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timeWallProgress: StateFlow<List<TimeWallProgressEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeTimeWallProgress(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizQuestions: StateFlow<List<QuizQuestionEntity>> = repository.observeQuizQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeQuizAttempts(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<UserEntity>> = repository.observeLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRedeemRequests: StateFlow<List<RedeemRequestEntity>> = _sessionUserId
        .flatMapLatest { id -> if (id != null) repository.observeRedeemRequestsForUser(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRedeemRequests: StateFlow<List<RedeemRequestEntity>> = repository.observeAllRedeemRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            _isInitializing.value = false
        }
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        _language.value = next
        prefs.edit().putString("lang", next.code).apply()
    }

    fun navigateTo(route: AppRoute) {
        if (route == _currentRoute.value) return
        if (route.isTopLevel) {
            _routeStack.value = if (route == AppRoute.HOME) listOf(AppRoute.HOME) else listOf(AppRoute.HOME, route)
        } else {
            _routeStack.update { it + route }
        }
        _currentRoute.value = route
    }

    fun navigateBack() {
        val stack = _routeStack.value
        if (stack.size > 1) {
            val next = stack.dropLast(1)
            _routeStack.value = next
            _currentRoute.value = next.last()
        } else {
            _currentRoute.value = AppRoute.HOME
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    private fun postMessage(text: String, isError: Boolean = false) {
        _feedback.value = FeedbackMessage(text = text, isError = isError)
    }

    fun showInfoMessage(text: String) = postMessage(text, isError = false)

    // Auth
    fun signIn(email: String, password: String) {
        _authError.value = null
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess { user ->
                    prefs.edit().putInt("session_user_id", user.id).apply()
                    _sessionUserId.value = user.id
                    _currentRoute.value = AppRoute.HOME
                    _routeStack.value = listOf(AppRoute.HOME)
                }
                .onFailure { _authError.value = it.message ?: "Sign in failed." }
        }
    }

    fun signUp(name: String, email: String, password: String, referralCode: String) {
        _authError.value = null
        viewModelScope.launch {
            repository.register(name, email, password, referralCode)
                .onSuccess { user ->
                    prefs.edit().putInt("session_user_id", user.id).apply()
                    _sessionUserId.value = user.id
                    _currentRoute.value = AppRoute.HOME
                    _routeStack.value = listOf(AppRoute.HOME)
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "डेमो खाता तैयार है! +200 स्वागत कॉइन जोड़े गए।"
                        else "Demo account ready! +200 welcome coins credited."
                    )
                }
                .onFailure { _authError.value = it.message ?: "Registration failed." }
        }
    }

    fun signOut() {
        stopTimeWallTimer()
        prefs.edit().remove("session_user_id").apply()
        _sessionUserId.value = null
        _currentRoute.value = AppRoute.HOME
        _routeStack.value = listOf(AppRoute.HOME)
        _authError.value = null
    }

    // Offers
    fun advanceOfferStep(offer: OfferEntity) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.advanceOfferStep(uid, offer)
                .onSuccess { sub ->
                    val msg = if (sub.progress >= offer.stepsTotal) {
                        if (_language.value == AppLanguage.HINDI) "सभी स्टेप पूरे! अब रिव्यू के लिए भेजें।"
                        else "All steps complete! Submit for verification."
                    } else {
                        if (_language.value == AppLanguage.HINDI) "स्टेप ${sub.progress}/${offer.stepsTotal} पूरा हुआ!"
                        else "Step ${sub.progress}/${offer.stepsTotal} completed!"
                    }
                    postMessage(msg)
                }
                .onFailure { postMessage(it.message ?: "Unable to update task.", true) }
        }
    }

    fun submitOfferVerification(offer: OfferEntity, proofNote: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.submitOfferForReview(uid, offer, proofNote)
                .onSuccess {
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "वेरिफ़िकेशन के लिए सबमिट किया गया! पेंडिंग कॉइन देखें।"
                        else "Submitted for admin review! Added to Pending Coins."
                    )
                }
                .onFailure { postMessage(it.message ?: "Submission failed.", true) }
        }
    }

    // Daily Check-In
    fun claimDailyCheckIn() {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.claimDailyCheckIn(uid)
                .onSuccess { coins ->
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "बधाई! +$coins डेमो कॉइन चेक-इन बोनस मिला।"
                        else "Checked in! +$coins demo coins credited."
                    )
                }
                .onFailure { postMessage(it.message ?: "Already claimed.", true) }
        }
    }

    // Time Wall live countdown
    fun toggleTimeWallTask(task: TimeWallTaskEntity, savedElapsed: Int) {
        val uid = _sessionUserId.value ?: return
        val currentRunning = _tickerState.value.runningTaskId
        if (currentRunning == task.id) {
            stopTimeWallTimer()
            return
        }
        stopTimeWallTimer()
        val startElapsed = _tickerState.value.liveElapsedByTask[task.id] ?: savedElapsed
        if (startElapsed >= task.durationSeconds) return

        _tickerState.update {
            it.copy(
                runningTaskId = task.id,
                liveElapsedByTask = it.liveElapsedByTask + (task.id to startElapsed)
            )
        }
        tickerJob = viewModelScope.launch {
            var elapsed = startElapsed
            while (elapsed < task.durationSeconds) {
                delay(1000L)
                elapsed += 1
                _tickerState.update {
                    it.copy(liveElapsedByTask = it.liveElapsedByTask + (task.id to elapsed))
                }
                if (elapsed % 3 == 0 || elapsed >= task.durationSeconds) {
                    repository.saveTimeWallProgress(uid, task, elapsed)
                }
            }
            _tickerState.update { it.copy(runningTaskId = null) }
            postMessage(
                if (_language.value == AppLanguage.HINDI) "एक्टिविटी पूरी! अब +${task.rewardCoins} कॉइन क्लेम करें।"
                else "Activity complete! Claim your +${task.rewardCoins} demo coins."
            )
        }
    }

    private fun stopTimeWallTimer() {
        tickerJob?.cancel()
        tickerJob = null
        val uid = _sessionUserId.value
        val runningId = _tickerState.value.runningTaskId
        if (uid != null && runningId != null) {
            val task = timeWallTasks.value.firstOrNull { it.id == runningId }
            val elapsed = _tickerState.value.liveElapsedByTask[runningId]
            if (task != null && elapsed != null) {
                viewModelScope.launch { repository.saveTimeWallProgress(uid, task, elapsed) }
            }
        }
        _tickerState.update { it.copy(runningTaskId = null) }
    }

    fun claimTimeWallReward(task: TimeWallTaskEntity) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.claimTimeWallReward(uid, task)
                .onSuccess { reward ->
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "+$reward डेमो कॉइन वॉलेट में जोड़े गए!"
                        else "+$reward demo coins added to your wallet!"
                    )
                }
                .onFailure { postMessage(it.message ?: "Unable to claim reward.", true) }
        }
    }

    // PUBG Skill Zone
    fun submitQuizResult(score: Int, total: Int, earnedCoins: Int) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.recordQuizCompletion(uid, score, total, earnedCoins)
                .onSuccess {
                    if (earnedCoins > 0) {
                        postMessage(
                            if (_language.value == AppLanguage.HINDI) "क्विज़ पूरा! +$earnedCoins डेमो कॉइन मिले।"
                            else "Quiz complete! +$earnedCoins demo coins awarded."
                        )
                    }
                }
        }
    }

    // Referral
    fun applyReferralCode(code: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.applyReferralCode(uid, code)
                .onSuccess { bonus ->
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "रेफरल लागू! +$bonus डेमो कॉइन जोड़े गए।"
                        else "Referral applied! +$bonus demo coins credited."
                    )
                }
                .onFailure { postMessage(it.message ?: "Invalid referral code.", true) }
        }
    }

    // Redeem (DEMO ONLY)
    fun submitDemoRedeem(
        provider: String,
        targetLabel: String,
        accountInput: String,
        coinsCost: Int,
        demoValueInr: Int
    ) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.submitDemoRedeem(uid, provider, targetLabel, accountInput, coinsCost, demoValueInr)
                .onSuccess {
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "डेमो अनुरोध दर्ज! यह असली भुगतान नहीं है।"
                        else "Demo request logged (DEMO ONLY — no real payment issued)."
                    )
                }
                .onFailure { postMessage(it.message ?: "Redeem request failed.", true) }
        }
    }

    // Profile
    fun updateDisplayName(newName: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.updateDisplayName(uid, newName)
                .onSuccess {
                    postMessage(
                        if (_language.value == AppLanguage.HINDI) "प्रोफ़ाइल नाम अपडेट हो गया।"
                        else "Display name updated."
                    )
                }
                .onFailure { postMessage(it.message ?: "Update failed.", true) }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch { repository.toggleNotifications(uid, enabled) }
    }

    // Admin actions
    fun adminToggleUserActive(targetUserId: Int) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminToggleUserActive(adminId, targetUserId)
                .onSuccess { postMessage("User status updated.") }
                .onFailure { postMessage(it.message ?: "Action denied.", true) }
        }
    }

    fun adminAdjustCoins(targetUserId: Int, delta: Int, reason: String) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminAdjustCoins(adminId, targetUserId, delta, reason)
                .onSuccess { postMessage("Demo coins adjusted (${if (delta > 0) "+$delta" else "$delta"}).").also { } }
                .onFailure { postMessage(it.message ?: "Adjustment failed.", true) }
        }
    }

    fun adminCreateOffer(
        titleEn: String,
        titleHi: String,
        descEn: String,
        category: String,
        rewardCoins: Int,
        bonusCoins: Int,
        stepsTotal: Int
    ) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminCreateOffer(adminId, titleEn, titleHi, descEn, category, rewardCoins, bonusCoins, stepsTotal)
                .onSuccess { postMessage("New offer created & live!") }
                .onFailure { postMessage(it.message ?: "Create offer failed.", true) }
        }
    }

    fun adminToggleOffer(offer: OfferEntity) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminToggleOffer(adminId, offer)
                .onSuccess { postMessage("Offer visibility updated.") }
                .onFailure { postMessage(it.message ?: "Update failed.", true) }
        }
    }

    fun adminReviewSubmission(submissionId: Int, approve: Boolean) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminReviewSubmission(adminId, submissionId, approve)
                .onSuccess { postMessage(if (approve) "Task approved & coins credited." else "Task rejected.") }
                .onFailure { postMessage(it.message ?: "Review failed.", true) }
        }
    }

    fun adminReviewRedeem(requestId: Int, approve: Boolean) {
        val adminId = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.adminReviewRedeem(adminId, requestId, approve)
                .onSuccess { postMessage(if (approve) "Demo request marked DEMO APPROVED." else "Demo request rejected & coins refunded.") }
                .onFailure { postMessage(it.message ?: "Review failed.", true) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
