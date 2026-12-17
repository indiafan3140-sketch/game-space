package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameProfile
import com.example.data.GameSpaceDatabase
import com.example.data.GameSpaceRepository
import com.example.data.GlobalSpaceSettings
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceMode
import com.example.data.PreferencesRepository
import com.example.data.VisionFilter
import com.example.overlay.GameOverlayService
import com.example.system.BoostResult
import com.example.system.DeviceTelemetry
import com.example.system.DeviceTelemetryManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class FreeFirePreset(
    val title: String,
    val badge: String,
    val description: String,
    val swipeSens: Float,
    val tapSens: Float,
    val samplingBoost: Int,
    val swipeAccel: Int,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniper: Int,
    val freeLook: Int,
    val fireButtonSize: Int,
    val recommendedDpi: Int
) {
    ONE_TAP_HEADSHOT(
        title = "1-Tap Headshot",
        badge = "M1887 / Desert Eagle",
        description = "Ultra-fast vertical drag & crisp stop for instant head locks",
        swipeSens = 1.65f,
        tapSens = 1.45f,
        samplingBoost = 96,
        swipeAccel = 88,
        general = 195,
        redDot = 182,
        scope2x = 165,
        scope4x = 148,
        sniper = 115,
        freeLook = 160,
        fireButtonSize = 44,
        recommendedDpi = 600
    ),
    FOUR_FINGER_CLAW(
        title = "4-Finger Claw Rush",
        badge = "Clash Squad Pro",
        description = "Balanced 360° gloo-wall speed with high tap fire precision",
        swipeSens = 1.45f,
        tapSens = 1.55f,
        samplingBoost = 92,
        swipeAccel = 76,
        general = 185,
        redDot = 172,
        scope2x = 158,
        scope4x = 142,
        sniper = 120,
        freeLook = 170,
        fireButtonSize = 48,
        recommendedDpi = 540
    ),
    SNIPER_AWM(
        title = "Double Sniper AWM",
        badge = "Quick Switch",
        description = "Controlled micro-aim with snappy quick-switch tap response",
        swipeSens = 1.20f,
        tapSens = 1.60f,
        samplingBoost = 90,
        swipeAccel = 60,
        general = 168,
        redDot = 156,
        scope2x = 145,
        scope4x = 132,
        sniper = 148,
        freeLook = 140,
        fireButtonSize = 52,
        recommendedDpi = 480
    ),
    LOW_END_SMOOTH(
        title = "Low-End 2GB/3GB Boost",
        badge = "Zero Frame Drop",
        description = "Compensates touch lag on 60Hz budget devices with low heat",
        swipeSens = 1.85f,
        tapSens = 1.50f,
        samplingBoost = 100,
        swipeAccel = 92,
        general = 200,
        redDot = 190,
        scope2x = 178,
        scope4x = 160,
        sniper = 128,
        freeLook = 165,
        fireButtonSize = 50,
        recommendedDpi = 440
    )
}

data class GameSpaceUiState(
    val profiles: List<GameProfile> = emptyList(),
    val activeProfile: GameProfile = GameProfile(packageName = "com.dts.freefireth", displayName = "Free Fire"),
    val isActiveGameInstalled: Boolean = false,
    val settings: GlobalSpaceSettings = GlobalSpaceSettings(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isScanningApps: Boolean = false,
    val isBoosting: Boolean = false,
    val lastBoostResult: BoostResult? = null,
    val isOverlayActive: Boolean = false,
    val statusBannerMessage: String? = null
)

class GameSpaceViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = GameSpaceDatabase.getInstance(application).gameSpaceDao()
    private val prefs = PreferencesRepository(application)
    private val repository = GameSpaceRepository(application, dao, prefs)
    private val telemetryManager = DeviceTelemetryManager(application)

    private val _telemetry = MutableStateFlow(telemetryManager.readSnapshot())
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isScanningApps = MutableStateFlow(false)
    private val _isBoosting = MutableStateFlow(false)
    private val _lastBoostResult = MutableStateFlow<BoostResult?>(null)
    private val _statusBannerMessage = MutableStateFlow<String?>(null)

    private val baseDataFlow = combine(
        repository.profilesFlow,
        repository.settingsFlow,
        _telemetry,
        _installedApps,
        GameOverlayService.isRunning
    ) { profiles, settings, telemetry, apps, overlayRunning ->
        val active = profiles.find { it.packageName == settings.selectedPackage }
            ?: profiles.firstOrNull()
            ?: GameProfile(packageName = "com.dts.freefireth", displayName = "Free Fire")
        GameSpaceUiState(
            profiles = profiles,
            activeProfile = active,
            isActiveGameInstalled = repository.isPackageInstalled(active.packageName),
            settings = settings,
            telemetry = telemetry,
            installedApps = apps,
            isOverlayActive = overlayRunning
        )
    }

    val uiState: StateFlow<GameSpaceUiState> = combine(
        baseDataFlow,
        _isScanningApps,
        _isBoosting,
        _lastBoostResult,
        _statusBannerMessage
    ) { base, scanning, boosting, boostResult, statusMsg ->
        base.copy(
            isScanningApps = scanning,
            isBoosting = boosting,
            lastBoostResult = boostResult,
            statusBannerMessage = statusMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameSpaceUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedProfiles()
            refreshInstalledApps()
        }
        startTelemetryPolling()
    }

    private fun startTelemetryPolling() {
        viewModelScope.launch {
            while (isActive) {
                val ping = telemetryManager.measureLivePingMs()
                val currentPings = _telemetry.value.pingHistory
                _telemetry.value = telemetryManager.readSnapshot(currentPings, ping)
                delay(2500L)
            }
        }
    }

    fun refreshTelemetryNow() {
        viewModelScope.launch {
            val ping = telemetryManager.measureLivePingMs()
            _telemetry.value = telemetryManager.readSnapshot(_telemetry.value.pingHistory, ping)
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isScanningApps.value = true
            val existing = uiState.value.profiles.map { it.packageName }.toSet()
            _installedApps.value = repository.scanLauncherApps(existing)
            _isScanningApps.value = false
        }
    }

    fun selectGame(packageName: String) {
        viewModelScope.launch {
            repository.selectGame(packageName)
            GameOverlayService.refresh(getApplication(), packageName)
        }
    }

    fun addAppToSpace(app: InstalledAppInfo) {
        viewModelScope.launch {
            val profile = GameProfile(
                packageName = app.packageName,
                displayName = app.label,
                category = if (app.isLikelyGame) "Action Game" else "App Profile",
                isPinned = true
            )
            repository.upsertProfile(profile)
            repository.selectGame(app.packageName)
            refreshInstalledApps()
            showStatus("${app.label} added to Game Space")
        }
    }

    fun removeGameFromSpace(packageName: String) {
        viewModelScope.launch {
            repository.deleteProfile(packageName)
            refreshInstalledApps()
            showStatus("Profile removed from Game Space")
        }
    }

    fun updateActiveProfile(transform: (GameProfile) -> GameProfile) {
        val updated = transform(uiState.value.activeProfile)
        viewModelScope.launch {
            repository.upsertProfile(updated)
            GameOverlayService.refresh(getApplication(), updated.packageName)
        }
    }

    fun applyFreeFirePreset(preset: FreeFirePreset) {
        updateActiveProfile { current ->
            current.copy(
                swipeSensitivity = preset.swipeSens,
                tapSensitivity = preset.tapSens,
                touchSamplingBoost = preset.samplingBoost,
                swipeAcceleration = preset.swipeAccel,
                ffGeneral = preset.general,
                ffRedDot = preset.redDot,
                ffScope2x = preset.scope2x,
                ffScope4x = preset.scope4x,
                ffSniperScope = preset.sniper,
                ffFreeLook = preset.freeLook,
                ffFireButtonSize = preset.fireButtonSize,
                ffRecommendedDpi = preset.recommendedDpi
            )
        }
        showStatus("Applied ${preset.title} sensitivity matrix")
    }

    fun setPerformanceMode(mode: PerformanceMode) {
        updateActiveProfile { it.copy(performanceMode = mode.id) }
        showStatus("${mode.label} engine activated")
    }

    fun setVisionFilter(filter: VisionFilter) {
        updateActiveProfile { it.copy(visionFilter = filter.id) }
    }

    fun triggerBoost() {
        viewModelScope.launch {
            _isBoosting.value = true
            val result = telemetryManager.boostDeviceMemory()
            _lastBoostResult.value = result
            _telemetry.value = telemetryManager.readSnapshot(_telemetry.value.pingHistory, _telemetry.value.pingMs)
            _isBoosting.value = false
            showStatus("Memory stabilized • RAM at ${result.afterPercent}% (+${result.freedMb} MB freed)")
        }
    }

    fun launchActiveGame() {
        val profile = uiState.value.activeProfile
        viewModelScope.launch {
            if (profile.autoBoostOnLaunch || uiState.value.settings.autoCleanRamOnLaunch) {
                _isBoosting.value = true
                telemetryManager.boostDeviceMemory()
                _isBoosting.value = false
            }
            if (profile.dndShield && telemetryManager.readSnapshot().hasDndPolicyAccess) {
                telemetryManager.toggleDndShield(true)
            }
            if (profile.showFloatingSidebar && telemetryManager.readSnapshot().canDrawOverlays) {
                GameOverlayService.start(getApplication(), profile.packageName)
            }
            repository.upsertProfile(profile.copy(lastPlayedAt = System.currentTimeMillis()))
            val launched = telemetryManager.launchGameOrStore(profile.packageName)
            if (!launched) {
                showStatus("Opening Play Store for ${profile.displayName}")
            }
        }
    }

    fun toggleFloatingOverlay(enable: Boolean) {
        val canOverlay = telemetryManager.readSnapshot().canDrawOverlays
        if (enable && !canOverlay) {
            telemetryManager.openOverlayPermissionSettings()
            showStatus("Grant 'Display over other apps' to enable Floating Sidebar")
            return
        }
        if (enable) {
            GameOverlayService.start(getApplication(), uiState.value.activeProfile.packageName)
            showStatus("Floating Sidebar & HUD activated")
        } else {
            GameOverlayService.stop(getApplication())
            showStatus("Floating Sidebar hidden")
        }
    }

    fun toggleDndShield(enable: Boolean) {
        val snapshot = telemetryManager.readSnapshot()
        updateActiveProfile { it.copy(dndShield = enable) }
        if (snapshot.hasDndPolicyAccess) {
            telemetryManager.toggleDndShield(enable)
            _telemetry.value = telemetryManager.readSnapshot(_telemetry.value.pingHistory, _telemetry.value.pingMs)
            showStatus(if (enable) "DND Game Shield ON" else "DND Game Shield OFF")
        } else if (enable) {
            telemetryManager.openDndPolicySettings()
            showStatus("Allow Do Not Disturb access to silence notifications while gaming")
        }
    }

    fun openOverlayPermissionSettings() = telemetryManager.openOverlayPermissionSettings()
    fun openDndPolicySettings() = telemetryManager.openDndPolicySettings()
    fun openDeveloperDpiSettings() = telemetryManager.openDeveloperOptionsOrDisplaySettings()

    fun updateGlobalBoolean(key: String, value: Boolean) {
        viewModelScope.launch {
            repository.updateBooleanSetting(key, value)
        }
    }

    fun updateSidebarOpacity(opacity: Int) {
        viewModelScope.launch {
            repository.setSidebarOpacity(opacity)
        }
    }

    fun copyFreeFireConfigToClipboard() {
        val p = uiState.value.activeProfile
        val text = buildString {
            appendLine("=== GAME SPACE // ${p.displayName} Pro Config ===")
            appendLine("Performance Mode: ${PerformanceMode.fromId(p.performanceMode).label}")
            appendLine("Swipe/Drag Sency: ${String.format(java.util.Locale.US, "%.2fx", p.swipeSensitivity)} | Tap Sency: ${String.format(java.util.Locale.US, "%.2fx", p.tapSensitivity)}")
            appendLine("Touch Boost: ${p.touchSamplingBoost}% | Swipe Accel: ${p.swipeAcceleration}%")
            appendLine("--- Free Fire Sensitivity (0-200) ---")
            appendLine("General: ${p.ffGeneral}")
            appendLine("Red Dot: ${p.ffRedDot}")
            appendLine("2x Scope: ${p.ffScope2x}")
            appendLine("4x Scope: ${p.ffScope4x}")
            appendLine("Sniper Scope: ${p.ffSniperScope}")
            appendLine("Free Look: ${p.ffFreeLook}")
            appendLine("Fire Button Size: ${p.ffFireButtonSize}% | Target DPI: ${p.ffRecommendedDpi}")
        }
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Game Space Config", text))
        showStatus("Free Fire sensitivity card copied to clipboard!")
    }

    fun loadAppDrawable(packageName: String) = repository.loadAppIcon(packageName)

    fun dismissStatus() {
        _statusBannerMessage.value = null
    }

    private fun showStatus(msg: String) {
        _statusBannerMessage.value = msg
    }
}
