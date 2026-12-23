package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAnalysisRepository
import com.example.ai.LocalPlaceholderAiRepository
import com.example.ai.StatisticalSnapshot
import com.example.ai.toEntity
import com.example.data.ActivityLogEntity
import com.example.data.AiAnalysisEntity
import com.example.data.AnnouncementEntity
import com.example.data.ApkReleaseEntity
import com.example.data.AppDatabase
import com.example.data.AppSettingsEntity
import com.example.data.GameMode
import com.example.data.MembershipPlanEntity
import com.example.data.NotificationEntity
import com.example.data.PaymentRequestEntity
import com.example.data.SkVipRepository
import com.example.data.UserEntity
import com.example.data.WingoResultEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class AppTab(val label: String) {
    HOME("Home"),
    AI_BOT("AI Bot"),
    RESULTS("Results"),
    PLANS("Plans"),
    ACCOUNT("Account")
}

data class LivePeriodState(
    val period30s: String = "",
    val remaining30s: Int = 30,
    val period1m: String = "",
    val remaining1m: Int = 60
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = SkVipRepository(database.appDao())
    private val aiRepository: AiAnalysisRepository = LocalPlaceholderAiRepository()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _showAdminPanel = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showAdminPanel.asStateFlow()

    private val _showApkCenter = MutableStateFlow(false)
    val showApkCenter: StateFlow<Boolean> = _showApkCenter.asStateFlow()

    private val _selectedGameMode = MutableStateFlow(GameMode.WINGO_30S)
    val selectedGameMode: StateFlow<String> = _selectedGameMode.asStateFlow()

    private val _aiBotEnabled = MutableStateFlow(true)
    val aiBotEnabled: StateFlow<Boolean> = _aiBotEnabled.asStateFlow()

    private val _aiAutoRefresh = MutableStateFlow(true)
    val aiAutoRefresh: StateFlow<Boolean> = _aiAutoRefresh.asStateFlow()

    private val _aiRefreshCountdown = MutableStateFlow(30)
    val aiRefreshCountdown: StateFlow<Int> = _aiRefreshCountdown.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _snapshot30s = MutableStateFlow<StatisticalSnapshot?>(null)
    val snapshot30s: StateFlow<StatisticalSnapshot?> = _snapshot30s.asStateFlow()

    private val _snapshot1m = MutableStateFlow<StatisticalSnapshot?>(null)
    val snapshot1m: StateFlow<StatisticalSnapshot?> = _snapshot1m.asStateFlow()

    private val _livePeriod = MutableStateFlow(computePeriodState())
    val livePeriod: StateFlow<LivePeriodState> = _livePeriod.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    // Reactive Room flows
    val settings: StateFlow<AppSettingsEntity> = repository.settingsFlow
        .flatMapLatest { flowOf(it ?: AppSettingsEntity()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val currentUser: StateFlow<UserEntity?> = repository.sessionFlow
        .flatMapLatest { session ->
            val uid = session?.loggedInUserId
            if (uid != null && uid > 0L) repository.observeUser(uid) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val adminCount: StateFlow<Int> = repository.adminCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlans: StateFlow<List<MembershipPlanEntity>> = repository.allPlansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentRequests: StateFlow<List<PaymentRequestEntity>> = repository.allPaymentRequestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myPaymentRequests: StateFlow<List<PaymentRequestEntity>> = repository.sessionFlow
        .flatMapLatest { session ->
            val uid = session?.loggedInUserId
            if (uid != null && uid > 0L) repository.observePaymentRequestsForUser(uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allResults: StateFlow<List<WingoResultEntity>> = repository.allResultsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allApkReleases: StateFlow<List<ApkReleaseEntity>> = repository.allApkReleasesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnalyses: StateFlow<List<AiAnalysisEntity>> = repository.allAnalysesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivityLogs: StateFlow<List<ActivityLogEntity>> = repository.allActivityLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.sessionFlow
        .flatMapLatest { session ->
            val uid = session?.loggedInUserId
            if (uid != null && uid > 0L) {
                repository.observeNotificationsForUser(uid)
            } else {
                repository.observeBroadcastNotifications()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var lastPeriod30s: String = ""
    private var lastPeriod1m: String = ""

    init {
        viewModelScope.launch {
            repository.initializeSeedData()
            val s = settings.value
            _aiBotEnabled.value = s.aiBotDefaultOn
            _aiAutoRefresh.value = s.aiAutoRefreshEnabled
            _aiRefreshCountdown.value = s.aiRefreshSeconds
            runAnalysis(GameMode.WINGO_30S, saveToHistory = true)
            runAnalysis(GameMode.WINGO_1M, saveToHistory = true)
        }
        startTickerLoop()
    }

    private fun startTickerLoop() {
        viewModelScope.launch {
            val initial = computePeriodState()
            lastPeriod30s = initial.period30s
            lastPeriod1m = initial.period1m
            _livePeriod.value = initial

            while (isActive) {
                delay(1000L)
                val next = computePeriodState()
                _livePeriod.value = next

                val currentSettings = settings.value
                if (next.period30s != lastPeriod30s) {
                    val finished = lastPeriod30s
                    lastPeriod30s = next.period30s
                    if (currentSettings.autoRecordPracticeRounds && finished.isNotBlank()) {
                        repository.recordPracticeRound(GameMode.WINGO_30S, finished, Random.nextInt(0, 10))
                    }
                    if (_aiBotEnabled.value) {
                        runAnalysis(GameMode.WINGO_30S, saveToHistory = false)
                    }
                }
                if (next.period1m != lastPeriod1m) {
                    val finished = lastPeriod1m
                    lastPeriod1m = next.period1m
                    if (currentSettings.autoRecordPracticeRounds && finished.isNotBlank()) {
                        repository.recordPracticeRound(GameMode.WINGO_1M, finished, Random.nextInt(0, 10))
                    }
                    if (_aiBotEnabled.value) {
                        runAnalysis(GameMode.WINGO_1M, saveToHistory = false)
                    }
                }

                if (_aiBotEnabled.value && _aiAutoRefresh.value) {
                    val left = _aiRefreshCountdown.value - 1
                    if (left <= 0) {
                        _aiRefreshCountdown.value = currentSettings.aiRefreshSeconds.coerceIn(10, 120)
                        runAnalysis(_selectedGameMode.value, saveToHistory = true)
                    } else {
                        _aiRefreshCountdown.value = left
                    }
                }
            }
        }
    }

    private fun computePeriodState(): LivePeriodState {
        val nowMillis = System.currentTimeMillis()
        val totalSeconds = nowMillis / 1000L
        val secondsInDay = (totalSeconds % 86400L).toInt()
        val datePrefix = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(nowMillis))

        val slot30 = secondsInDay / 30 + 1
        val rem30 = 30 - (secondsInDay % 30)
        val slot1m = secondsInDay / 60 + 1
        val rem1m = 60 - (secondsInDay % 60)

        return LivePeriodState(
            period30s = "${datePrefix}30${slot30.toString().padStart(4, '0')}",
            remaining30s = rem30,
            period1m = "${datePrefix}60${slot1m.toString().padStart(4, '0')}",
            remaining1m = rem1m
        )
    }

    // ---------- Navigation & UI Controls ----------

    fun selectTab(tab: AppTab) {
        _showAdminPanel.value = false
        _showApkCenter.value = false
        _activeTab.value = tab
    }

    fun openApkCenter() {
        _showAdminPanel.value = false
        _showApkCenter.value = true
    }

    fun closeApkCenter() {
        _showApkCenter.value = false
    }

    fun openAdminPanel() {
        val user = currentUser.value
        if (user?.role == "ADMIN" && user.accountStatus == "ACTIVE") {
            _showApkCenter.value = false
            _showAdminPanel.value = true
        } else {
            showMessage("Admin access required.")
        }
    }

    fun closeAdminPanel() {
        _showAdminPanel.value = false
    }

    fun selectGameMode(mode: String) {
        _selectedGameMode.value = mode
        viewModelScope.launch {
            runAnalysis(mode, saveToHistory = false)
        }
    }

    fun toggleAiBot(enabled: Boolean) {
        _aiBotEnabled.value = enabled
        if (enabled) {
            viewModelScope.launch {
                runAnalysis(_selectedGameMode.value, saveToHistory = true)
            }
        }
    }

    fun toggleAiAutoRefresh(enabled: Boolean) {
        _aiAutoRefresh.value = enabled
        if (enabled) {
            _aiRefreshCountdown.value = settings.value.aiRefreshSeconds.coerceIn(10, 120)
        }
    }

    fun refreshAnalysisNow(saveToHistory: Boolean = true) {
        viewModelScope.launch {
            runAnalysis(_selectedGameMode.value, saveToHistory = saveToHistory)
            _aiRefreshCountdown.value = settings.value.aiRefreshSeconds.coerceIn(10, 120)
            showMessage("Statistical summary refreshed.")
        }
    }

    private suspend fun runAnalysis(mode: String, saveToHistory: Boolean) {
        _isAnalyzing.value = true
        try {
            val history = repository.getRecentResults(mode)
            val period = if (mode == GameMode.WINGO_30S) _livePeriod.value.period30s else _livePeriod.value.period1m
            val snapshot = aiRepository.analyzeHistoricalData(mode, period, history)
            if (mode == GameMode.WINGO_30S) {
                _snapshot30s.value = snapshot
            } else {
                _snapshot1m.value = snapshot
            }
            if (saveToHistory) {
                repository.saveAnalysis(snapshot.toEntity())
            }
        } finally {
            _isAnalyzing.value = false
        }
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    private fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    // ---------- Auth Actions ----------

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            val res = repository.registerUser(name, email, password)
            _authBusy.value = false
            res.onSuccess { showMessage("Account created! Welcome, ${it.name}.") }
                .onFailure { showMessage(it.message ?: "Registration failed.") }
        }
    }

    fun claimFirstAdmin(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            val res = repository.claimFirstAdmin(name, email, password)
            _authBusy.value = false
            res.onSuccess { showMessage("Admin account ready. First-run setup is now locked.") }
                .onFailure { showMessage(it.message ?: "Admin setup failed.") }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            val res = repository.login(email, password)
            _authBusy.value = false
            res.onSuccess { showMessage("Signed in as ${it.name}.") }
                .onFailure { showMessage(it.message ?: "Sign in failed.") }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _showAdminPanel.value = false
            repository.logout()
            showMessage("Signed out safely.")
        }
    }

    fun updateProfileName(newName: String) {
        viewModelScope.launch {
            repository.updateProfileName(newName)
                .onSuccess { showMessage("Profile name updated.") }
                .onFailure { showMessage(it.message ?: "Update failed.") }
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch { repository.markAllNotificationsRead(uid) }
    }

    // ---------- Membership Verification ----------

    fun submitAccessVerification(planId: Long, upiRef: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.submitAccessVerificationRequest(planId, upiRef)
                .onSuccess {
                    showMessage("Verification request submitted! Pending admin review.")
                    onSuccess()
                }
                .onFailure { showMessage(it.message ?: "Could not submit request.") }
        }
    }

    // ---------- Admin Panel Actions ----------

    fun adminSavePlan(plan: MembershipPlanEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminSavePlan(plan)
                .onSuccess {
                    showMessage("Plan saved.")
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "Failed to save plan.") }
        }
    }

    fun adminDeletePlan(plan: MembershipPlanEntity) {
        viewModelScope.launch {
            repository.adminDeletePlan(plan)
                .onSuccess { showMessage("Plan deleted.") }
                .onFailure { showMessage(it.message ?: "Delete failed.") }
        }
    }

    fun adminToggleUserStatus(userId: Long) {
        viewModelScope.launch {
            repository.adminToggleUserStatus(userId)
                .onSuccess { showMessage("User account status updated.") }
                .onFailure { showMessage(it.message ?: "Status update failed.") }
        }
    }

    fun adminAssignMembership(userId: Long, plan: MembershipPlanEntity) {
        viewModelScope.launch {
            repository.adminAssignMembership(userId, plan)
                .onSuccess { showMessage("${plan.name} activated.") }
                .onFailure { showMessage(it.message ?: "Assignment failed.") }
        }
    }

    fun adminRevokeMembership(userId: Long) {
        viewModelScope.launch {
            repository.adminRevokeMembership(userId)
                .onSuccess { showMessage("Membership revoked.") }
                .onFailure { showMessage(it.message ?: "Revoke failed.") }
        }
    }

    fun adminProcessPayment(requestId: Long, approve: Boolean, note: String) {
        viewModelScope.launch {
            repository.adminProcessPaymentRequest(requestId, approve, note)
                .onSuccess {
                    showMessage(if (approve) "Verified & membership activated!" else "Request rejected.")
                }
                .onFailure { showMessage(it.message ?: "Processing failed.") }
        }
    }

    fun adminAddResult(mode: String, period: String, number: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminAddResult(mode, period, number)
                .onSuccess {
                    showMessage("Result entry added.")
                    runAnalysis(mode, saveToHistory = false)
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "Could not add result.") }
        }
    }

    fun adminUpdateResult(result: WingoResultEntity, newPeriod: String, newNumber: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminUpdateResult(result, newPeriod, newNumber)
                .onSuccess {
                    showMessage("Result updated.")
                    runAnalysis(result.gameMode, saveToHistory = false)
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "Could not update result.") }
        }
    }

    fun adminDeleteResult(result: WingoResultEntity) {
        viewModelScope.launch {
            repository.adminDeleteResult(result)
                .onSuccess {
                    showMessage("Result deleted.")
                    runAnalysis(result.gameMode, saveToHistory = false)
                }
                .onFailure { showMessage(it.message ?: "Could not delete result.") }
        }
    }

    fun adminUpdateSettings(updated: AppSettingsEntity) {
        viewModelScope.launch {
            repository.adminUpdateSettings(updated)
                .onSuccess {
                    _aiRefreshCountdown.value = updated.aiRefreshSeconds.coerceIn(10, 120)
                    showMessage("Panel & AI settings saved.")
                }
                .onFailure { showMessage(it.message ?: "Could not save settings.") }
        }
    }

    fun adminSaveAnnouncement(title: String, message: String, isActive: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminSaveAnnouncement(title, message, isActive)
                .onSuccess {
                    showMessage("Announcement published.")
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "Could not post announcement.") }
        }
    }

    fun adminToggleAnnouncement(item: AnnouncementEntity) {
        viewModelScope.launch {
            repository.adminToggleAnnouncement(item)
                .onFailure { showMessage(it.message ?: "Toggle failed.") }
        }
    }

    fun adminDeleteAnnouncement(item: AnnouncementEntity) {
        viewModelScope.launch {
            repository.adminDeleteAnnouncement(item)
                .onSuccess { showMessage("Announcement deleted.") }
                .onFailure { showMessage(it.message ?: "Delete failed.") }
        }
    }

    fun adminSaveApkRelease(release: ApkReleaseEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminSaveApkRelease(release)
                .onSuccess {
                    showMessage("APK release v${release.versionName} saved.")
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "Could not save APK release.") }
        }
    }

    fun adminDeleteApkRelease(release: ApkReleaseEntity) {
        viewModelScope.launch {
            repository.adminDeleteApkRelease(release)
                .onSuccess { showMessage("APK release deleted.") }
                .onFailure { showMessage(it.message ?: "Could not delete release.") }
        }
    }

    fun showInfoMessage(message: String) {
        showMessage(message)
    }
}
