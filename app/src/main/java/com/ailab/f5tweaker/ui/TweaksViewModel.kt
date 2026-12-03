package com.ailab.f5tweaker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ailab.f5tweaker.shizuku.CommandRunner
import com.ailab.f5tweaker.shizuku.DeviceTelemetryParser
import com.ailab.f5tweaker.shizuku.HardwareTelemetry
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TweaksState(
    val isShizukuAvailable: Boolean = false,
    val isShizukuAuthorized: Boolean = false,

    val masterProfile: String = "Custom", // Battery, Balanced, Performance, Custom

    val refreshRateProfile: String = "Balanced",
    val performanceProfile: String = "Balanced",
    val networkProfile: String = "Balanced",
    val appsRamProfile: String = "Balanced",
    val animationProfile: String = "Balanced",
    val miscProfile: String = "Balanced",
    val touchBoostEnabled: Boolean = false,

    val joyoseDisabled: Boolean = false,
    val debloatEnabled: Boolean = false,
    val multicorePacketEnabled: Boolean = false,
    val telemetryDisabled: Boolean = false,
    val skiaVkEnabled: Boolean = false,
    val dozeDisabled: Boolean = false,
    val resizableWindowsEnabled: Boolean = false,
    val harmanKardonEnabled: Boolean = false,
    val speedModeEnabled: Boolean = false,
    val windowBlursDisabled: Boolean = false,
    val cachedAppsFreezerEnabled: Boolean = false,
    val memoryCompactionEnabled: Boolean = false,

    val isArtOptimizeRunning: Boolean = false,
    val maintenanceStatus: String? = null,

    val installedUserPackages: List<String> = emptyList(),
    val selectedGameConfig: GameAppConfig? = null,
    val isLoadingGameConfig: Boolean = false,

    val telemetry: HardwareTelemetry = HardwareTelemetry(),
    val isLiveTelemetryEnabled: Boolean = true,
    val lastError: String? = null
)

class TweaksViewModel(private val commandRunner: CommandRunner) : ViewModel() {

    private val _uiState = MutableStateFlow(TweaksState())
    val uiState: StateFlow<TweaksState> = _uiState.asStateFlow()

    private var artJob: Job? = null

    fun updateShizukuStatus(available: Boolean, authorized: Boolean) {
        val wasAuthorized = _uiState.value.isShizukuAuthorized
        _uiState.update { it.copy(isShizukuAvailable = available, isShizukuAuthorized = authorized) }

        if (authorized && !wasAuthorized) {
            fetchSystemState()
            refreshTelemetry()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(lastError = null) }
    }

    fun fetchSystemState() {
        viewModelScope.launch {
            val result = commandRunner.execute(FETCH_STATE_SCRIPT)
            val raw = result.getOrNull()
            if (raw == null) {
                val err = result.exceptionOrNull()?.message ?: "Failed to read device state"
                _uiState.update { it.copy(lastError = err) }
                return@launch
            }

            val values = DeviceTelemetryParser.parseKeyValues(raw)

            val peakRefresh = values["PEAK_HZ"]?.substringBefore(".")
            val lowPower = values["LOW_POWER"]
            val perfMarker = values["PERF_MODE"]
            val wifiPowerSave = values["WIFI_PS"]
            val animScale = values["ANIM_SCALE"]
            val appStandby = values["APP_STANDBY"]
            val sfBackpressure = values["SF_BP"]
            val blurSetting = values["BLUR_SET"]
            val blurWindow = values["BLUR_WIN"]
            val touchBoost = values["TOUCH_BOOST"]
            val joyosePkg = values["JOYOSE_PKG"]
            val analyticsPkg = values["ANALYTICS_PKG"]
            val multicore = values["MULTICORE"]
            val telemetry = values["TELEMETRY"]
            val skiavk = values["SKIAVK"]
            val dozeDeep = values["DOZE_DEEP"]
            val resizable = values["RESIZABLE"]
            val harman = values["HARMAN"]
            val speedMode = values["SPEED_MODE"]
            val speedModeEnable = values["SPEED_MODE_EN"]
            val freezer = values["FREEZER"]
            val compaction = values["COMPACTION"]

            val blurDisabled = blurSetting == "1" || blurWindow == "false"

            val refresh = when (peakRefresh) {
                "120" -> "Performance"
                "60" -> "Battery"
                else -> "Balanced"
            }
            val perf = when {
                lowPower == "1" -> "Battery"
                perfMarker == "performance" -> "Performance"
                perfMarker == "battery" -> "Battery"
                else -> "Balanced"
            }
            val net = when (wifiPowerSave) {
                "0" -> "Performance"
                "120" -> "Battery"
                else -> "Balanced"
            }
            val anim = when (animScale) {
                "0.5" -> "Performance"
                "0.0", "0" -> "Battery"
                else -> "Balanced"
            }
            val apps = when {
                appStandby == "0" -> "Performance"
                compaction == "true" -> "Battery"
                else -> "Balanced"
            }
            val misc = when {
                sfBackpressure == "1" && blurDisabled -> "Performance"
                sfBackpressure == "0" -> "Battery"
                else -> "Balanced"
            }

            val master = if (
                refresh == perf &&
                perf == net &&
                net == anim &&
                anim == apps &&
                apps == misc
            ) {
                refresh
            } else {
                "Custom"
            }

            _uiState.update {
                it.copy(
                    masterProfile = master,
                    refreshRateProfile = refresh,
                    performanceProfile = perf,
                    networkProfile = net,
                    animationProfile = anim,
                    appsRamProfile = apps,
                    miscProfile = misc,
                    touchBoostEnabled = touchBoost == "true",
                    joyoseDisabled = joyosePkg == null || !joyosePkg.contains("com.xiaomi.joyose"),
                    debloatEnabled = analyticsPkg == null || !analyticsPkg.contains("com.miui.analytics"),
                    multicorePacketEnabled = multicore == "1",
                    telemetryDisabled = telemetry == "0",
                    skiaVkEnabled = skiavk == "skiavk",
                    dozeDisabled = dozeDeep == "false",
                    resizableWindowsEnabled = resizable == "1",
                    harmanKardonEnabled = harman == "1",
                    speedModeEnabled = speedMode == "1" || speedModeEnable == "1",
                    windowBlursDisabled = blurDisabled,
                    cachedAppsFreezerEnabled = freezer == "enabled",
                    memoryCompactionEnabled = compaction == "true"
                )
            }
        }
    }

    private fun checkMasterProfile() {
        _uiState.update { state ->
            val profiles = listOf(
                state.refreshRateProfile,
                state.performanceProfile,
                state.networkProfile,
                state.animationProfile,
                state.appsRamProfile,
                state.miscProfile
            )
            val isAllSame = profiles.all { it == profiles.first() }
            state.copy(masterProfile = if (isAllSame) profiles.first() else "Custom")
        }
    }

    fun setMasterProfile(profile: String) {
        if (profile == "Custom") return
        val previousState = _uiState.value
        val prevAppsBlurFreezer = profile != "Balanced"

        _uiState.update {
            it.copy(
                masterProfile = profile,
                refreshRateProfile = profile,
                performanceProfile = profile,
                networkProfile = profile,
                animationProfile = profile,
                appsRamProfile = profile,
                miscProfile = profile,
                touchBoostEnabled = profile != "Battery",
                dozeDisabled = profile != "Battery",
                cachedAppsFreezerEnabled = true,
                memoryCompactionEnabled = prevAppsBlurFreezer,
                windowBlursDisabled = prevAppsBlurFreezer
            )
        }

        viewModelScope.launch {
            applyRefreshRateProfile(profile, previousState.refreshRateProfile, skipCheck = true)
            applyPerformanceProfile(profile, previousState.performanceProfile, skipCheck = true)
            applyNetworkProfile(profile, previousState.networkProfile, skipCheck = true)
            applyAnimationProfile(profile, previousState.animationProfile, skipCheck = true)
            applyAppsRamProfile(
                profile = profile,
                previousProfile = previousState.appsRamProfile,
                previousFreezer = previousState.cachedAppsFreezerEnabled,
                previousCompaction = previousState.memoryCompactionEnabled,
                skipCheck = true
            )
            applyMiscProfile(
                profile = profile,
                previousProfile = previousState.miscProfile,
                previousBlur = previousState.windowBlursDisabled,
                skipCheck = true
            )
            applyTouchBoost(profile != "Battery", previousState.touchBoostEnabled)
            applyDoze(profile != "Battery", previousState.dozeDisabled)
            checkMasterProfile()
        }
    }

    fun setRefreshRateProfile(profile: String, skipCheck: Boolean = false) {
        val previous = _uiState.value.refreshRateProfile
        _uiState.update { it.copy(refreshRateProfile = profile) }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyRefreshRateProfile(profile, previous, skipCheck)
        }
    }

    private suspend fun applyRefreshRateProfile(profile: String, previous: String, skipCheck: Boolean) {
        val commands = when (profile) {
            "Performance" -> listOf(
                "settings put system peak_refresh_rate 120",
                "settings put system min_refresh_rate 120",
                "settings put global refresh_rate_mode 0",
                "settings put secure miui_refresh_rate 120",
                "settings put secure user_refresh_rate 120",
                "settings put global user_preferred_refresh_rate 120",
                "settings put system is_smart_fps 0"
            )
            "Balanced" -> listOf(
                "settings put system peak_refresh_rate 90",
                "settings put system min_refresh_rate 60",
                "settings put global refresh_rate_mode 0",
                "settings put global low_power_refresh_rate 90",
                "settings put secure miui_refresh_rate 90",
                "settings put secure user_refresh_rate 90",
                "settings put global user_preferred_refresh_rate 90",
                "settings put system is_smart_fps 1"
            )
            "Battery" -> listOf(
                "settings put system peak_refresh_rate 60",
                "settings put system min_refresh_rate 60",
                "settings put global refresh_rate_mode 0",
                "settings put global low_power_refresh_rate 60",
                "settings put secure miui_refresh_rate 60",
                "settings put secure user_refresh_rate 60",
                "settings put global user_preferred_refresh_rate 60",
                "settings put system is_smart_fps 0"
            )
            else -> emptyList()
        }
        executeAndReport(commands) {
            _uiState.update { it.copy(refreshRateProfile = previous) }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun setPerformanceProfile(profile: String, skipCheck: Boolean = false) {
        val previous = _uiState.value.performanceProfile
        _uiState.update { it.copy(performanceProfile = profile) }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyPerformanceProfile(profile, previous, skipCheck)
        }
    }

    private suspend fun applyPerformanceProfile(profile: String, previous: String, skipCheck: Boolean) {
        val commands = when (profile) {
            "Performance" -> listOf(
                "cmd power set-mode 0",
                "cmd power set-adaptive-power-saver-enabled false",
                "cmd power set-fixed-performance-mode-enabled true",
                "settings put global f5tweaker_perf_mode performance"
            )
            "Balanced" -> listOf(
                "cmd power set-mode 0",
                "cmd power set-fixed-performance-mode-enabled false",
                "cmd power set-adaptive-power-saver-enabled false",
                "settings put global f5tweaker_perf_mode balanced"
            )
            "Battery" -> listOf(
                "cmd power set-fixed-performance-mode-enabled false",
                "cmd power set-adaptive-power-saver-enabled true",
                "cmd power set-mode 1",
                "settings put global f5tweaker_perf_mode battery"
            )
            else -> emptyList()
        }
        executeAndReport(commands) {
            _uiState.update { it.copy(performanceProfile = previous) }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun setNetworkProfile(profile: String, skipCheck: Boolean = false) {
        val previous = _uiState.value.networkProfile
        _uiState.update { it.copy(networkProfile = profile) }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyNetworkProfile(profile, previous, skipCheck)
        }
    }

    private suspend fun applyNetworkProfile(profile: String, previous: String, skipCheck: Boolean) {
        val commands = when (profile) {
            "Performance" -> listOf(
                "cmd wifi set-scan-always-available disabled",
                "settings put global wifi_scan_always_enabled 0",
                "settings put global ble_scan_always_enabled 0",
                "settings put global wifi_scan_throttle_enabled 0",
                "settings put global wifi_power_save 0"
            )
            "Balanced" -> listOf(
                "cmd wifi set-scan-always-available disabled",
                "settings put global wifi_scan_always_enabled 0",
                "settings put global ble_scan_always_enabled 0",
                "settings put global wifi_scan_throttle_enabled 1",
                "settings put global wifi_power_save 60"
            )
            "Battery" -> listOf(
                "cmd wifi set-scan-always-available disabled",
                "settings put global wifi_scan_always_enabled 0",
                "settings put global ble_scan_always_enabled 0",
                "settings put global wifi_scan_throttle_enabled 1",
                "settings put global wifi_power_save 120"
            )
            else -> emptyList()
        }
        executeAndReport(commands) {
            _uiState.update { it.copy(networkProfile = previous) }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun setAnimationProfile(profile: String, skipCheck: Boolean = false) {
        val previous = _uiState.value.animationProfile
        _uiState.update { it.copy(animationProfile = profile) }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyAnimationProfile(profile, previous, skipCheck)
        }
    }

    private suspend fun applyAnimationProfile(profile: String, previous: String, skipCheck: Boolean) {
        val (scale, launcherRate) = when (profile) {
            "Performance" -> "0.5" to "2"
            "Balanced" -> "0.75" to "1"
            "Battery" -> "0.0" to "0"
            else -> "1.0" to "1"
        }
        val commands = listOf(
            "settings put global animator_duration_scale $scale",
            "settings put global transition_animation_scale $scale",
            "settings put global window_animation_scale $scale",
            "settings put system miui_home_animation_rate $launcherRate"
        )
        executeAndReport(commands) {
            _uiState.update { it.copy(animationProfile = previous) }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun setAppsRamProfile(profile: String, skipCheck: Boolean = false) {
        val prevProfile = _uiState.value.appsRamProfile
        val prevFreezer = _uiState.value.cachedAppsFreezerEnabled
        val prevCompaction = _uiState.value.memoryCompactionEnabled
        val compactionEnabled = profile != "Balanced"

        _uiState.update {
            it.copy(
                appsRamProfile = profile,
                cachedAppsFreezerEnabled = true,
                memoryCompactionEnabled = compactionEnabled
            )
        }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyAppsRamProfile(profile, prevProfile, prevFreezer, prevCompaction, skipCheck)
        }
    }

    private suspend fun applyAppsRamProfile(
        profile: String,
        previousProfile: String,
        previousFreezer: Boolean,
        previousCompaction: Boolean,
        skipCheck: Boolean
    ) {
        val compactionEnabled = profile != "Balanced"
        val standby = if (profile == "Performance") "0" else "1"
        val commands = listOf(
            "settings put global cached_apps_freezer enabled",
            "cmd device_config put activity_manager use_compaction $compactionEnabled",
            "settings put global app_standby_enabled $standby"
        )
        executeAndReport(commands) {
            _uiState.update {
                it.copy(
                    appsRamProfile = previousProfile,
                    cachedAppsFreezerEnabled = previousFreezer,
                    memoryCompactionEnabled = previousCompaction
                )
            }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun setMiscProfile(profile: String, skipCheck: Boolean = false) {
        val prevProfile = _uiState.value.miscProfile
        val prevBlur = _uiState.value.windowBlursDisabled
        val blurDisabled = profile != "Balanced"

        _uiState.update {
            it.copy(
                miscProfile = profile,
                windowBlursDisabled = blurDisabled
            )
        }
        if (!skipCheck) checkMasterProfile()
        viewModelScope.launch {
            applyMiscProfile(profile, prevProfile, prevBlur, skipCheck)
        }
    }

    private suspend fun applyMiscProfile(
        profile: String,
        previousProfile: String,
        previousBlur: Boolean,
        skipCheck: Boolean
    ) {
        val commands = when (profile) {
            "Performance" -> listOf(
                "setprop debug.sf.disable_backpressure 1",
                "setprop debug.sf.latch_unsignaled 1",
                "settings put global disable_window_blurs 1"
            )
            "Balanced" -> listOf(
                "setprop debug.sf.disable_backpressure 1",
                "setprop debug.sf.latch_unsignaled 1",
                "settings put global disable_window_blurs 0"
            )
            "Battery" -> listOf(
                "setprop debug.sf.disable_backpressure 0",
                "setprop debug.sf.latch_unsignaled 0",
                "settings put global disable_window_blurs 1"
            )
            else -> emptyList()
        }
        executeAndReport(commands) {
            _uiState.update {
                it.copy(
                    miscProfile = previousProfile,
                    windowBlursDisabled = previousBlur
                )
            }
            if (!skipCheck) checkMasterProfile()
        }
    }

    fun toggleTouchBoost(enabled: Boolean, skipCheck: Boolean = false) {
        val previous = _uiState.value.touchBoostEnabled
        _uiState.update { it.copy(touchBoostEnabled = enabled) }
        if (!skipCheck) _uiState.update { it.copy(masterProfile = "Custom") }
        viewModelScope.launch {
            applyTouchBoost(enabled, previous)
        }
    }

    private suspend fun applyTouchBoost(enabled: Boolean, previous: Boolean) {
        val value = if (enabled) "true" else "false"
        executeAndReport(
            listOf("settings put system cloud_turbo_sched_enable_speed_touch $value")
        ) {
            _uiState.update { it.copy(touchBoostEnabled = previous) }
        }
    }

    fun toggleDoze(disabled: Boolean, skipCheck: Boolean = false) {
        val previous = _uiState.value.dozeDisabled
        _uiState.update { it.copy(dozeDisabled = disabled) }
        if (!skipCheck) _uiState.update { it.copy(masterProfile = "Custom") }
        viewModelScope.launch {
            applyDoze(disabled, previous)
        }
    }

    private suspend fun applyDoze(disabled: Boolean, previous: Boolean) {
        val command = if (disabled) "dumpsys deviceidle disable" else "dumpsys deviceidle enable"
        executeAndReport(listOf(command)) {
            _uiState.update { it.copy(dozeDisabled = previous) }
        }
    }

    fun toggleJoyose(disabled: Boolean) {
        val previous = _uiState.value.joyoseDisabled
        _uiState.update { it.copy(joyoseDisabled = disabled) }
        val command = if (disabled) {
            "pm uninstall --user 0 com.xiaomi.joyose"
        } else {
            "pm install-existing --user 0 com.xiaomi.joyose"
        }
        viewModelScope.launch {
            val res = commandRunner.execute(command)
            if (res.isFailure) {
                val msg = res.exceptionOrNull()?.message.orEmpty()
                val alreadyUninstalled = disabled && isBenignPackageError(msg)
                if (!alreadyUninstalled) {
                    _uiState.update {
                        it.copy(
                            joyoseDisabled = previous,
                            lastError = msg.ifEmpty { "Failed to update Joyose" }
                        )
                    }
                }
            }
        }
    }

    fun toggleDebloat(enabled: Boolean) {
        val previous = _uiState.value.debloatEnabled
        _uiState.update { it.copy(debloatEnabled = enabled) }
        viewModelScope.launch {
            val listCmd = if (enabled) "pm list packages --user 0" else "pm list packages -u"
            val listedPackages = commandRunner.execute(listCmd).getOrNull()
                ?.lineSequence()
                ?.map { it.trim().removePrefix("package:") }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                .orEmpty()

            val targetPackages = if (listedPackages.isNotEmpty()) {
                DEBLOAT_PACKAGES.filter { it in listedPackages }
            } else {
                DEBLOAT_PACKAGES
            }

            var hardFailure: String? = null
            for (pkg in targetPackages) {
                val cmd = if (enabled) {
                    "pm uninstall --user 0 $pkg"
                } else {
                    "pm install-existing --user 0 $pkg"
                }
                val res = commandRunner.execute(cmd)
                if (res.isFailure) {
                    val msg = res.exceptionOrNull()?.message.orEmpty()
                    if (!isBenignPackageError(msg)) {
                        hardFailure = msg.ifEmpty { "Failed to update package $pkg" }
                        break
                    }
                }
            }
            if (hardFailure != null) {
                _uiState.update { it.copy(debloatEnabled = previous, lastError = hardFailure) }
            }
        }
    }

    fun toggleMulticorePacket(enabled: Boolean) {
        val previous = _uiState.value.multicorePacketEnabled
        _uiState.update { it.copy(multicorePacketEnabled = enabled) }
        val v = if (enabled) 1 else 0
        viewModelScope.launch {
            executeAndReport(listOf("settings put system multicore_packet_scheduler $v")) {
                _uiState.update { it.copy(multicorePacketEnabled = previous) }
            }
        }
    }

    fun toggleTelemetry(disabled: Boolean) {
        val previous = _uiState.value.telemetryDisabled
        _uiState.update { it.copy(telemetryDisabled = disabled) }
        val v = if (disabled) "0" else "1"
        val commands = listOf(
            "settings put system send_security_reports $v",
            "settings put secure send_action_app_error $v",
            "settings put global activity_starts_logging_enabled $v",
            "settings put global network_watchlist_enabled $v"
        )
        viewModelScope.launch {
            executeAndReport(commands) {
                _uiState.update { it.copy(telemetryDisabled = previous) }
            }
        }
    }

    fun toggleSkiaVk(enabled: Boolean) {
        val previous = _uiState.value.skiaVkEnabled
        _uiState.update { it.copy(skiaVkEnabled = enabled) }
        val renderer = if (enabled) "skiavk" else "skiagl"
        viewModelScope.launch {
            executeAndReport(listOf("setprop debug.hwui.renderer $renderer")) {
                _uiState.update { it.copy(skiaVkEnabled = previous) }
            }
        }
    }

    fun toggleResizableWindows(enabled: Boolean) {
        val previous = _uiState.value.resizableWindowsEnabled
        _uiState.update { it.copy(resizableWindowsEnabled = enabled) }
        val v = if (enabled) 1 else 0
        val commands = listOf(
            "settings put global force_resizable_activities $v",
            "settings put global enable_non_resizable_multi_window $v"
        )
        viewModelScope.launch {
            executeAndReport(commands) {
                _uiState.update { it.copy(resizableWindowsEnabled = previous) }
            }
        }
    }

    fun toggleHarmanKardon(enabled: Boolean) {
        val previous = _uiState.value.harmanKardonEnabled
        _uiState.update { it.copy(harmanKardonEnabled = enabled) }
        val v = if (enabled) 1 else 0
        viewModelScope.launch {
            executeAndReport(listOf("settings put system settings_system_harman_kardon_enable $v")) {
                _uiState.update { it.copy(harmanKardonEnabled = previous) }
            }
        }
    }

    fun toggleSpeedMode(enabled: Boolean) {
        val previous = _uiState.value.speedModeEnabled
        _uiState.update { it.copy(speedModeEnabled = enabled) }
        val v = if (enabled) 1 else 0
        val commands = listOf(
            "settings put system speed_mode $v",
            "settings put secure speed_mode_enable $v"
        )
        viewModelScope.launch {
            executeAndReport(commands) {
                _uiState.update { it.copy(speedModeEnabled = previous) }
            }
        }
    }

    fun toggleWindowBlursDisabled(disabled: Boolean) {
        val previous = _uiState.value.windowBlursDisabled
        _uiState.update { it.copy(windowBlursDisabled = disabled) }
        val v = if (disabled) 1 else 0
        viewModelScope.launch {
            executeAndReport(listOf("settings put global disable_window_blurs $v")) {
                _uiState.update { it.copy(windowBlursDisabled = previous) }
            }
        }
    }

    fun toggleCachedAppsFreezer(enabled: Boolean) {
        val previous = _uiState.value.cachedAppsFreezerEnabled
        _uiState.update { it.copy(cachedAppsFreezerEnabled = enabled) }
        val mode = if (enabled) "enabled" else "disabled"
        viewModelScope.launch {
            executeAndReport(listOf("settings put global cached_apps_freezer $mode")) {
                _uiState.update { it.copy(cachedAppsFreezerEnabled = previous) }
            }
        }
    }

    fun toggleMemoryCompaction(enabled: Boolean) {
        val previous = _uiState.value.memoryCompactionEnabled
        _uiState.update { it.copy(memoryCompactionEnabled = enabled) }
        viewModelScope.launch {
            executeAndReport(listOf("cmd device_config put activity_manager use_compaction $enabled")) {
                _uiState.update { it.copy(memoryCompactionEnabled = previous) }
            }
        }
    }

    fun runArtOptimization() {
        if (_uiState.value.isArtOptimizeRunning) return
        _uiState.update {
            it.copy(
                isArtOptimizeRunning = true,
                maintenanceStatus = "COMPILING USER APPS (ART AOT)..."
            )
        }
        artJob = viewModelScope.launch {
            val res = commandRunner.execute("cmd package bg-dexopt-job")
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        isArtOptimizeRunning = false,
                        maintenanceStatus = "ART OPTIMIZATION COMPLETE"
                    )
                }
            } else {
                val msg = res.exceptionOrNull()?.message ?: "ART optimization failed"
                _uiState.update {
                    it.copy(
                        isArtOptimizeRunning = false,
                        maintenanceStatus = "ART OPTIMIZATION FAILED",
                        lastError = msg
                    )
                }
            }
        }
    }

    fun cancelArtOptimization() {
        artJob?.cancel()
        artJob = null
        _uiState.update {
            it.copy(
                isArtOptimizeRunning = false,
                maintenanceStatus = "ART OPTIMIZATION CANCELLED"
            )
        }
        viewModelScope.launch {
            commandRunner.execute("cmd package bg-dexopt-job --cancel")
        }
    }

    fun runMemoryAndCacheMaintenance() {
        _uiState.update { it.copy(maintenanceStatus = "COMPACTING RAM & TRIMMING CACHES...") }
        viewModelScope.launch {
            val ok = executeAndReport(
                listOf(
                    "cmd activity compact system",
                    "pm trim-caches 4G"
                )
            ) {
                _uiState.update { it.copy(maintenanceStatus = "RAM MAINTENANCE FAILED") }
            }
            if (ok) {
                _uiState.update { it.copy(maintenanceStatus = "RAM COMPACTED · CACHES TRIMMED") }
                refreshTelemetry()
            }
        }
    }

    fun loadInstalledUserPackages() {
        viewModelScope.launch {
            val res = commandRunner.execute("pm list packages -3 --user 0")
            res.onSuccess { output ->
                val pkgs = output.lineSequence()
                    .map { it.trim().removePrefix("package:") }
                    .filter { isValidPackageName(it) }
                    .sorted()
                    .toList()
                _uiState.update { it.copy(installedUserPackages = pkgs) }
            }.onFailure { err ->
                _uiState.update { it.copy(lastError = err.message ?: "Failed to list user packages") }
            }
        }
    }

    fun selectGamePackage(packageName: String) {
        if (!isValidPackageName(packageName)) return
        _uiState.update { it.copy(isLoadingGameConfig = true) }
        viewModelScope.launch {
            val modesOut = commandRunner.execute("cmd game list-modes $packageName").getOrNull().orEmpty()
            val configsOut = commandRunner.execute("cmd game list-configs $packageName").getOrNull().orEmpty()

            val availableModes = Regex("available game modes:\\s*\\[([^\\]]*)]")
                .find(modesOut)
                ?.groupValues
                ?.getOrNull(1)
                ?.split(",")
                ?.map { it.trim().lowercase() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                .orEmpty()

            val rawMode = Regex("current mode:\\s*([a-zA-Z]+)")
                .find(modesOut)
                ?.groupValues
                ?.getOrNull(1)
                ?.lowercase()

            val downscale = Regex("Scaling:([0-9.]+)")
                .find(configsOut)
                ?.groupValues
                ?.getOrNull(1)
                ?: "disable"

            val fps = Regex("Fps:([0-9]+)")
                .find(configsOut)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
                ?: 0

            val resolvedMode = when {
                rawMode in setOf("standard", "performance", "battery", "custom") -> rawMode!!
                downscale != "disable" || fps > 0 -> "custom"
                availableModes.isEmpty() -> "custom"
                else -> "standard"
            }

            _uiState.update {
                it.copy(
                    isLoadingGameConfig = false,
                    selectedGameConfig = GameAppConfig(
                        packageName = packageName,
                        mode = resolvedMode,
                        fps = fps,
                        downscale = downscale,
                        availableModes = availableModes
                    )
                )
            }
        }
    }

    fun applyGameConfig(config: GameAppConfig) {
        if (!isValidPackageName(config.packageName)) return
        val commands = when (config.mode) {
            "custom" -> listOf(
                "cmd game set --downscale ${config.downscale} --fps ${config.fps} ${config.packageName}",
                "cmd game mode custom ${config.packageName}"
            )
            "standard" -> listOf("cmd game reset ${config.packageName}")
            else -> listOf("cmd game mode ${config.mode} ${config.packageName}")
        }
        viewModelScope.launch {
            for (cmd in commands) {
                val res = commandRunner.execute(cmd)
                if (res.isFailure) {
                    val rawMsg = res.exceptionOrNull()?.message.orEmpty()
                    val friendly = if (rawMsg.contains("not supported", ignoreCase = true)) {
                        "${config.packageName} does not support native ${config.mode.uppercase()} mode. Use CUSTOM for FPS & GPU downscale."
                    } else {
                        rawMsg.ifEmpty { "Failed to apply game configuration" }
                    }
                    _uiState.update { it.copy(lastError = friendly) }
                    return@launch
                }
            }
            _uiState.update { it.copy(selectedGameConfig = config) }
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            val res = commandRunner.execute(DeviceTelemetryParser.TELEMETRY_SCRIPT)
            res.onSuccess { raw ->
                val parsed = DeviceTelemetryParser.parse(raw)
                _uiState.update { it.copy(telemetry = parsed) }
            }
        }
    }

    fun toggleLiveTelemetry(enabled: Boolean) {
        _uiState.update { it.copy(isLiveTelemetryEnabled = enabled) }
        if (enabled && _uiState.value.isShizukuAuthorized) {
            refreshTelemetry()
        }
    }

    private suspend fun executeAndReport(
        commands: List<String>,
        onFailure: () -> Unit = {}
    ): Boolean {
        for (cmd in commands) {
            val result = commandRunner.execute(cmd)
            if (result.isFailure) {
                val message = result.exceptionOrNull()?.message ?: "Command failed: $cmd"
                _uiState.update { it.copy(lastError = message) }
                onFailure()
                return false
            }
        }
        return true
    }

    private fun isBenignPackageError(message: String): Boolean {
        return message.contains("not installed", ignoreCase = true) ||
            message.contains("Unknown package", ignoreCase = true) ||
            message.contains("NameNotFoundException", ignoreCase = true) ||
            message.contains("doesn't exist", ignoreCase = true)
    }

    companion object {
        val DEBLOAT_PACKAGES = listOf(
            "com.miui.analytics",
            "com.miui.daemon",
            "com.miui.msa.global",
            "com.xiaomi.mipicks",
            "com.mi.globalbrowser",
            "com.miui.bugreport",
            "com.miui.extraphoto",
            "com.xiaomi.payment",
            "com.miui.yellowpage",
            "com.bsp.catchlog",
            "com.miui.miservice",
            "com.google.android.feedback"
        )

        const val FETCH_STATE_SCRIPT =
            "echo \"PEAK_HZ=$(settings get system peak_refresh_rate 2>/dev/null)\"; " +
            "echo \"LOW_POWER=$(settings get global low_power 2>/dev/null)\"; " +
            "echo \"PERF_MODE=$(settings get global f5tweaker_perf_mode 2>/dev/null)\"; " +
            "echo \"WIFI_PS=$(settings get global wifi_power_save 2>/dev/null)\"; " +
            "echo \"ANIM_SCALE=$(settings get global animator_duration_scale 2>/dev/null)\"; " +
            "echo \"APP_STANDBY=$(settings get global app_standby_enabled 2>/dev/null)\"; " +
            "echo \"SF_BP=$(getprop debug.sf.disable_backpressure 2>/dev/null)\"; " +
            "echo \"BLUR_SET=$(settings get global disable_window_blurs 2>/dev/null)\"; " +
            "echo \"BLUR_WIN=$(dumpsys window 2>/dev/null | grep -m1 'mBlurEnabled=' | sed -n 's/.*mBlurEnabled=\\([a-z]*\\).*/\\1/p')\"; " +
            "echo \"TOUCH_BOOST=$(settings get system cloud_turbo_sched_enable_speed_touch 2>/dev/null)\"; " +
            "echo \"JOYOSE_PKG=$(pm list packages --user 0 com.xiaomi.joyose 2>/dev/null)\"; " +
            "echo \"ANALYTICS_PKG=$(pm list packages --user 0 com.miui.analytics 2>/dev/null)\"; " +
            "echo \"MULTICORE=$(settings get system multicore_packet_scheduler 2>/dev/null)\"; " +
            "echo \"TELEMETRY=$(settings get global activity_starts_logging_enabled 2>/dev/null)\"; " +
            "echo \"SKIAVK=$(getprop debug.hwui.renderer 2>/dev/null)\"; " +
            "echo \"DOZE_DEEP=$(dumpsys deviceidle 2>/dev/null | grep -m1 'mDeepEnabled=' | sed -n 's/.*mDeepEnabled=\\([a-z]*\\).*/\\1/p')\"; " +
            "echo \"RESIZABLE=$(settings get global force_resizable_activities 2>/dev/null)\"; " +
            "echo \"HARMAN=$(settings get system settings_system_harman_kardon_enable 2>/dev/null)\"; " +
            "echo \"SPEED_MODE=$(settings get system speed_mode 2>/dev/null)\"; " +
            "echo \"SPEED_MODE_EN=$(settings get secure speed_mode_enable 2>/dev/null)\"; " +
            "echo \"FREEZER=$(settings get global cached_apps_freezer 2>/dev/null)\"; " +
            "echo \"COMPACTION=$(cmd device_config get activity_manager use_compaction 2>/dev/null)\""
    }
}
