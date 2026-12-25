package com.example.ui

import android.app.Activity
import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockHourHelper
import com.example.data.JapSessionEntity
import com.example.data.NaamJapperDatabase
import com.example.data.PreferencesRepository
import com.example.data.SadhanaStats
import com.example.data.SessionRepository
import com.example.data.UserPreferences
import com.example.system.EnforcementStatus
import com.example.system.HourlyScheduler
import com.example.system.InstalledAppsHelper
import com.example.system.LaunchableApp
import com.example.system.LockTaskHelper
import com.example.system.NotificationHelper
import com.example.system.SoundAndHapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    SADHANA,
    STATS,
    THEMES,
    SETTINGS,
}

enum class SubScreen {
    NONE,
    HISTORY,
    ALLOWED_APPS,
    ENFORCEMENT_GUIDE,
}

data class NaamUiState(
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val currentHourKey: String = ClockHourHelper.sessionKeyFor(System.currentTimeMillis()),
    val currentSession: JapSessionEntity? = null,
    val allSessions: List<JapSessionEntity> = emptyList(),
    val stats: SadhanaStats = SadhanaStats(),
    val preferences: UserPreferences = UserPreferences(),
    val enforcementStatus: EnforcementStatus = EnforcementStatus(
        isDeviceOwner = false,
        isAdminActive = false,
        isLockTaskActive = false,
        hasUsageAccess = false,
        hasNotifications = false,
        canScheduleExactAlarms = false,
        ignoringBatteryOptimizations = false,
    ),
    val installedApps: List<LaunchableApp> = emptyList(),
    val justCompletedPulse: Long = 0L,
    val tapPulse: Long = 0L,
    val snackbarMessage: String? = null,
) {
    val count: Int get() = currentSession?.count ?: 0
    val targetCount: Int get() = currentSession?.targetCount ?: ClockHourHelper.TARGET_JAP
    val isCurrentHourScheduled: Boolean
        get() = preferences.hourlyEnabled &&
            ClockHourHelper.isHourScheduled(ClockHourHelper.currentHour(currentTimeMillis), preferences.startHour)
    val isSessionPending: Boolean
        get() = isCurrentHourScheduled && (currentSession == null || !currentSession.isCompleted)
    val isSessionCompleted: Boolean
        get() = currentSession?.isCompleted == true
}

class NaamJapperViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NaamJapperDatabase.getInstance(application)
    private val sessionRepo = SessionRepository(db.japSessionDao())
    private val prefsRepo = PreferencesRepository(application)
    private val soundAndHaptics = SoundAndHapticHelper(application)

    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    private val _enforcementStatus = MutableStateFlow(LockTaskHelper.readStatus(application))
    private val _installedApps = MutableStateFlow<List<LaunchableApp>>(emptyList())
    private val _justCompletedPulse = MutableStateFlow(0L)
    private val _tapPulse = MutableStateFlow(0L)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val _currentTab = MutableStateFlow(AppTab.SADHANA)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    // Debounce guard to prevent accidental multi-taps (< 115ms)
    private var lastTapElapsedMs = 0L

    private data class PulseBundle(
        val justCompleted: Long,
        val tapPulse: Long,
        val snackbar: String?,
        val installedApps: List<LaunchableApp>,
    )

    private val pulseFlow = combine(
        _justCompletedPulse,
        _tapPulse,
        _snackbarMessage,
        _installedApps,
    ) { completed, tap, msg, apps ->
        PulseBundle(completed, tap, msg, apps)
    }

    val uiState: StateFlow<NaamUiState> = combine(
        _currentTimeMillis,
        sessionRepo.allSessions,
        prefsRepo.preferencesFlow,
        _enforcementStatus,
        pulseFlow,
    ) { now, sessions, prefs, status, pulses ->
        val hourKey = ClockHourHelper.sessionKeyFor(now)
        val currentSession = sessions.firstOrNull { it.sessionKey == hourKey }
        val stats = ClockHourHelper.computeStats(sessions, now)
        NaamUiState(
            currentTimeMillis = now,
            currentHourKey = hourKey,
            currentSession = currentSession,
            allSessions = sessions,
            stats = stats,
            preferences = prefs,
            enforcementStatus = status,
            installedApps = pulses.installedApps,
            justCompletedPulse = pulses.justCompleted,
            tapPulse = pulses.tapPulse,
            snackbarMessage = pulses.snackbar,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NaamUiState(),
    )

    init {
        refreshSystemState()
        startClockTicker()
        loadInstalledApps()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            var lastHourKey = ClockHourHelper.sessionKeyFor(System.currentTimeMillis())
            ensureSessionAndSchedule()
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _currentTimeMillis.value = now
                val newHourKey = ClockHourHelper.sessionKeyFor(now)
                if (newHourKey != lastHourKey) {
                    lastHourKey = newHourKey
                    ensureSessionAndSchedule()
                }
            }
        }
    }

    fun ensureSessionAndSchedule() {
        viewModelScope.launch(Dispatchers.IO) {
            val prefs = prefsRepo.preferencesFlow.first()
            val now = System.currentTimeMillis()
            val session = sessionRepo.ensureCurrentSession(
                nowMillis = now,
                mantraText = prefs.mantraText,
                hourlyEnabled = prefs.hourlyEnabled,
                startHour = prefs.startHour,
            )
            HourlyScheduler.scheduleNextClockHour(
                context = getApplication(),
                startHour = prefs.startHour,
                enabled = prefs.hourlyEnabled,
            )
            if (session?.isCompleted == true) {
                NotificationHelper.cancelPendingReminder(getApplication())
            }
            refreshSystemState()
        }
    }

    fun refreshSystemState() {
        _enforcementStatus.value = LockTaskHelper.readStatus(getApplication())
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = InstalledAppsHelper.loadLaunchableApps(getApplication())
        }
    }

    fun selectTab(tab: AppTab) {
        _subScreen.value = SubScreen.NONE
        _currentTab.value = tab
        if (tab == AppTab.SETTINGS) {
            refreshSystemState()
        }
    }

    fun openSubScreen(screen: SubScreen) {
        _subScreen.value = screen
        if (screen == SubScreen.ALLOWED_APPS) {
            loadInstalledApps()
        } else if (screen == SubScreen.ENFORCEMENT_GUIDE) {
            refreshSystemState()
        }
    }

    fun closeSubScreen() {
        _subScreen.value = SubScreen.NONE
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun onJapTap(activity: Activity? = null) {
        val elapsed = SystemClock.elapsedRealtime()
        if (elapsed - lastTapElapsedMs < 115L) return
        lastTapElapsedMs = elapsed

        val snapshot = uiState.value
        if (snapshot.isSessionCompleted) return

        viewModelScope.launch {
            val prefs = snapshot.preferences
            val prevCount = snapshot.count
            val updated = sessionRepo.recordTap(
                nowMillis = System.currentTimeMillis(),
                mantraText = prefs.mantraText,
            )

            _tapPulse.value = System.nanoTime()

            val justCompleted = prevCount < updated.targetCount && updated.isCompleted
            if (justCompleted) {
                _justCompletedPulse.value = System.nanoTime()
                if (prefs.hapticsEnabled) soundAndHaptics.performCompletionHaptic()
                if (prefs.soundEnabled) soundAndHaptics.playCompletionChord()
                NotificationHelper.cancelPendingReminder(getApplication())
                activity?.let { LockTaskHelper.exitLockTaskIfActive(it) }
                refreshSystemState()
            } else {
                if (prefs.hapticsEnabled) soundAndHaptics.performTapHaptic()
                if (prefs.soundEnabled) soundAndHaptics.playTapChime()
            }
        }
    }

    fun onUndoTap() {
        val snapshot = uiState.value
        if (snapshot.count <= 0) return
        viewModelScope.launch {
            sessionRepo.undoLastTap(System.currentTimeMillis())
            if (snapshot.preferences.hapticsEnabled) soundAndHaptics.performTapHaptic()
            _snackbarMessage.value = "Undid last repetition"
        }
    }

    fun syncLockTaskState(activity: Activity) {
        val snapshot = uiState.value
        if (snapshot.enforcementStatus.isDeviceOwner &&
            snapshot.preferences.strictFocusEnabled &&
            snapshot.isSessionPending
        ) {
            LockTaskHelper.applyAllowlistAndEnterLockTask(activity, snapshot.preferences.allowedPackages)
        } else if (!snapshot.isSessionPending) {
            LockTaskHelper.exitLockTaskIfActive(activity)
        }
        refreshSystemState()
    }

    // Preference mutations with mindful active-session guard on schedule disabling
    fun setHourlyEnabled(enabled: Boolean) {
        val snapshot = uiState.value
        if (!enabled && snapshot.isSessionPending) {
            _snackbarMessage.value = "Complete your current 108 Jap before pausing hourly sadhana."
            return
        }
        viewModelScope.launch {
            prefsRepo.setHourlyEnabled(enabled)
            HourlyScheduler.scheduleNextClockHour(
                context = getApplication(),
                startHour = snapshot.preferences.startHour,
                enabled = enabled,
            )
            if (!enabled) NotificationHelper.cancelPendingReminder(getApplication())
            else ensureSessionAndSchedule()
        }
    }

    fun setStartHour(hour: Int) {
        val snapshot = uiState.value
        if (snapshot.isSessionPending && hour > ClockHourHelper.currentHour(System.currentTimeMillis())) {
            _snackbarMessage.value = "Finish the active session before shifting the schedule start hour."
            return
        }
        viewModelScope.launch {
            prefsRepo.setStartHour(hour)
            HourlyScheduler.scheduleNextClockHour(
                context = getApplication(),
                startHour = hour,
                enabled = snapshot.preferences.hourlyEnabled,
            )
            ensureSessionAndSchedule()
        }
    }

    fun setThemeId(id: String) = viewModelScope.launch { prefsRepo.setThemeId(id) }
    fun setCustomWallpaperUri(uri: String?) = viewModelScope.launch { prefsRepo.setCustomWallpaperUri(uri) }
    fun setCustomBgColor(hex: Long?) = viewModelScope.launch { prefsRepo.setCustomBgColor(hex) }
    fun setCustomRingColor(hex: Long?) = viewModelScope.launch { prefsRepo.setCustomRingColor(hex) }
    fun setCustomButtonColor(hex: Long?) = viewModelScope.launch { prefsRepo.setCustomButtonColor(hex) }
    fun setFontStyleId(id: String) = viewModelScope.launch { prefsRepo.setFontStyleId(id) }
    fun setCounterStyleId(id: String) = viewModelScope.launch { prefsRepo.setCounterStyleId(id) }
    fun setMantraText(text: String) = viewModelScope.launch { prefsRepo.setMantraText(text) }
    fun setSubtitleText(text: String) = viewModelScope.launch { prefsRepo.setSubtitleText(text) }
    fun setFlowerAnimationEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setFlowerAnimationEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    fun setStrictFocusEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setStrictFocusEnabled(enabled) }
    fun setPackageAllowed(pkg: String, allowed: Boolean) = viewModelScope.launch { prefsRepo.setPackageAllowed(pkg, allowed) }
}
