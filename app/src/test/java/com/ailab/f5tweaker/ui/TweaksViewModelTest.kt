package com.ailab.f5tweaker.ui

import com.ailab.f5tweaker.shizuku.CommandRunner
import com.ailab.f5tweaker.shizuku.DeviceTelemetryParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TweaksViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updateShizukuStatus_authorized_fetchesBatchedSystemStateAndTelemetry() = runTest(testDispatcher) {
        val batchedState = """
            PEAK_HZ=120
            LOW_POWER=0
            PERF_MODE=performance
            WIFI_PS=0
            ANIM_SCALE=0.5
            APP_STANDBY=0
            SF_BP=1
            BLUR_SET=1
            BLUR_WIN=false
            TOUCH_BOOST=true
            JOYOSE_PKG=
            ANALYTICS_PKG=package:com.miui.analytics
            MULTICORE=1
            TELEMETRY=0
            SKIAVK=skiavk
            DOZE_DEEP=false
            RESIZABLE=1
            HARMAN=0
            SPEED_MODE=1
            SPEED_MODE_EN=1
            FREEZER=enabled
            COMPACTION=true
        """.trimIndent()

        val telemetryOutput = """
            CPU0_CUR=1804800
            CPU4_CUR=2496000
            CPU7_CUR=2592000
            CPU7_MAX=2592000
            CPU7_HWMAX=2918400
            GPU_BUSY=250000 1000000
            CPU_TEMP=34200
            GPU_TEMP=32800
            BATT_TEMP=27500
            MEM_TOTAL=11427864
            MEM_AVAIL=5242880
            THERMAL_STATUS=0
            ACTIVE_HZ=120.00001
        """.trimIndent()

        val runner = FakeCommandRunner(
            responses = mapOf(
                TweaksViewModel.FETCH_STATE_SCRIPT to batchedState,
                DeviceTelemetryParser.TELEMETRY_SCRIPT to telemetryOutput
            )
        )
        val viewModel = TweaksViewModel(runner)

        viewModel.updateShizukuStatus(available = true, authorized = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isShizukuAvailable)
        assertTrue(state.isShizukuAuthorized)
        assertEquals("Performance", state.masterProfile)
        assertEquals("Performance", state.refreshRateProfile)
        assertEquals("Performance", state.performanceProfile)
        assertEquals("Performance", state.networkProfile)
        assertEquals("Performance", state.animationProfile)
        assertEquals("Performance", state.appsRamProfile)
        assertEquals("Performance", state.miscProfile)
        assertTrue(state.touchBoostEnabled)
        assertTrue(state.joyoseDisabled)
        assertFalse(state.debloatEnabled)
        assertTrue(state.multicorePacketEnabled)
        assertTrue(state.telemetryDisabled)
        assertTrue(state.skiaVkEnabled)
        assertTrue(state.dozeDisabled)
        assertTrue(state.resizableWindowsEnabled)
        assertFalse(state.harmanKardonEnabled)
        assertTrue(state.speedModeEnabled)
        assertTrue(state.windowBlursDisabled)
        assertTrue(state.cachedAppsFreezerEnabled)
        assertTrue(state.memoryCompactionEnabled)

        assertEquals(2592, state.telemetry.cpuPrimeMhz)
        assertEquals(2592, state.telemetry.cpuPrimeMaxMhz)
        assertEquals(2918, state.telemetry.cpuPrimeHardwareMaxMhz)
        assertTrue(state.telemetry.isPrimeThrottled)
        assertEquals(25, state.telemetry.gpuLoadPercent)
        assertEquals(120, state.telemetry.activeRefreshHz)
        assertEquals(5120, state.telemetry.ramAvailableMb)
    }

    @Test
    fun setMasterProfile_performance_executesRealPowerAndDisplayCommandsWithoutBlockedShellCalls() = runTest(testDispatcher) {
        val runner = FakeCommandRunner()
        val viewModel = TweaksViewModel(runner)

        viewModel.setMasterProfile("Performance")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Performance", state.masterProfile)
        assertTrue(state.touchBoostEnabled)
        assertTrue(state.dozeDisabled)
        assertTrue(state.windowBlursDisabled)
        assertTrue(state.cachedAppsFreezerEnabled)
        assertTrue(state.memoryCompactionEnabled)
        assertNull(state.lastError)

        assertTrue(runner.executedCommands.none { it.startsWith("cmd display ") })
        assertTrue(runner.executedCommands.none { it.startsWith("cmd window ") })

        assertTrue(runner.executedCommands.contains("settings put system peak_refresh_rate 120"))
        assertTrue(runner.executedCommands.contains("settings put global user_preferred_refresh_rate 120"))
        assertTrue(runner.executedCommands.contains("cmd power set-fixed-performance-mode-enabled true"))
        assertTrue(runner.executedCommands.contains("settings put global animator_duration_scale 0.5"))
        assertTrue(runner.executedCommands.contains("settings put system miui_home_animation_rate 2"))
        assertTrue(runner.executedCommands.contains("settings put global disable_window_blurs 1"))
        assertTrue(runner.executedCommands.contains("settings put global cached_apps_freezer enabled"))
        assertTrue(runner.executedCommands.contains("cmd device_config put activity_manager use_compaction true"))
    }

    @Test
    fun setRefreshRateProfile_afterMasterProfile_switchesMasterToCustom() = runTest(testDispatcher) {
        val runner = FakeCommandRunner()
        val viewModel = TweaksViewModel(runner)

        viewModel.setMasterProfile("Performance")
        viewModel.setRefreshRateProfile("Battery")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Battery", state.refreshRateProfile)
        assertEquals("Custom", state.masterProfile)
        assertTrue(runner.executedCommands.contains("settings put system peak_refresh_rate 60"))
        assertTrue(runner.executedCommands.contains("settings put global user_preferred_refresh_rate 60"))
    }

    @Test
    fun unescapedInterpolation_verifiesExactCommandsForTogglesAndProfiles() = runTest(testDispatcher) {
        val runner = FakeCommandRunner()
        val viewModel = TweaksViewModel(runner)

        viewModel.setAnimationProfile("Balanced")
        viewModel.toggleDoze(true)
        viewModel.toggleDebloat(true)
        viewModel.toggleMulticorePacket(true)
        viewModel.toggleTelemetry(true)
        viewModel.toggleSkiaVk(false)
        viewModel.toggleResizableWindows(true)
        viewModel.toggleHarmanKardon(true)
        viewModel.toggleSpeedMode(true)
        viewModel.toggleWindowBlursDisabled(true)
        viewModel.toggleCachedAppsFreezer(true)
        viewModel.toggleMemoryCompaction(true)
        advanceUntilIdle()

        assertTrue(runner.executedCommands.none { it.contains("\$") })
        assertTrue(runner.executedCommands.contains("settings put global animator_duration_scale 0.75"))
        assertTrue(runner.executedCommands.contains("dumpsys deviceidle disable"))
        assertTrue(runner.executedCommands.contains("pm uninstall --user 0 com.miui.analytics"))
        assertTrue(runner.executedCommands.contains("pm uninstall --user 0 com.bsp.catchlog"))
        assertTrue(runner.executedCommands.contains("settings put system multicore_packet_scheduler 1"))
        assertTrue(runner.executedCommands.contains("settings put global activity_starts_logging_enabled 0"))
        assertTrue(runner.executedCommands.contains("setprop debug.hwui.renderer skiagl"))
        assertTrue(runner.executedCommands.contains("settings put global force_resizable_activities 1"))
        assertTrue(runner.executedCommands.contains("settings put global enable_non_resizable_multi_window 1"))
        assertTrue(runner.executedCommands.contains("settings put system settings_system_harman_kardon_enable 1"))
        assertTrue(runner.executedCommands.contains("settings put system speed_mode 1"))
        assertTrue(runner.executedCommands.contains("settings put secure speed_mode_enable 1"))
        assertTrue(runner.executedCommands.contains("settings put global disable_window_blurs 1"))
        assertTrue(runner.executedCommands.contains("settings put global cached_apps_freezer enabled"))
        assertTrue(runner.executedCommands.contains("cmd device_config put activity_manager use_compaction true"))
    }

    @Test
    fun toggleDebloat_skipsBenignMissingAndNameNotFoundErrorsWithoutReverting() = runTest(testDispatcher) {
        val runner = FakeCommandRunner(
            failingCommandsWithMessages = mapOf(
                "pm uninstall --user 0 com.miui.analytics" to "Command failed (exit 1): Failure [not installed for 0]",
                "pm install-existing --user 0 com.miui.daemon" to "Command failed (exit 1): NameNotFoundException: Package com.miui.daemon doesn't exist"
            )
        )
        val viewModel = TweaksViewModel(runner)

        viewModel.toggleDebloat(true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.debloatEnabled)
        assertNull(viewModel.uiState.value.lastError)

        viewModel.toggleDebloat(false)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.debloatEnabled)
        assertNull(viewModel.uiState.value.lastError)
    }

    @Test
    fun commandFailure_setsLastErrorAndRevertsToggleState() = runTest(testDispatcher) {
        val runner = FakeCommandRunner(
            failingCommands = setOf("settings put global disable_window_blurs 1")
        )
        val viewModel = TweaksViewModel(runner)

        viewModel.toggleWindowBlursDisabled(true)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.windowBlursDisabled)
        assertNotNull(viewModel.uiState.value.lastError)

        viewModel.clearError()
        assertNull(viewModel.uiState.value.lastError)
    }

    @Test
    fun gameTunerAndMaintenance_executeExpectedCommandsAndHandleUnsupportedMode() = runTest(testDispatcher) {
        val runner = FakeCommandRunner(
            responses = mapOf(
                "pm list packages -3 --user 0" to "package:com.tencent.ig\npackage:com.HoYoverse.hkrpgoversea",
                "cmd game list-modes com.tencent.ig" to "com.tencent.ig current mode: custom, available game modes: [standard, custom]",
                "cmd game list-configs com.tencent.ig" to "[Name:com.tencent.ig Modes: {4=[Game Mode:4,Scaling:0.85,Use Angle:false,Fps:90,Loading Boost Duration:-1]}]"
            ),
            failingCommandsWithMessages = mapOf(
                "cmd game mode performance com.tencent.ig" to "Command failed (exit 255): Game mode: performance not supported by com.tencent.ig"
            )
        )
        val viewModel = TweaksViewModel(runner)

        viewModel.loadInstalledUserPackages()
        viewModel.selectGamePackage("com.tencent.ig")
        advanceUntilIdle()

        assertEquals(
            listOf("com.HoYoverse.hkrpgoversea", "com.tencent.ig"),
            viewModel.uiState.value.installedUserPackages
        )
        assertEquals(
            GameAppConfig(
                packageName = "com.tencent.ig",
                mode = "custom",
                fps = 90,
                downscale = "0.85",
                availableModes = setOf("standard", "custom")
            ),
            viewModel.uiState.value.selectedGameConfig
        )

        viewModel.applyGameConfig(GameAppConfig("com.tencent.ig", mode = "performance"))
        advanceUntilIdle()
        assertEquals(
            "com.tencent.ig does not support native PERFORMANCE mode. Use CUSTOM for FPS & GPU downscale.",
            viewModel.uiState.value.lastError
        )
        viewModel.clearError()

        viewModel.applyGameConfig(GameAppConfig("com.tencent.ig", mode = "custom", fps = 120, downscale = "0.75"))
        viewModel.runMemoryAndCacheMaintenance()
        advanceUntilIdle()

        assertTrue(runner.executedCommands.contains("cmd game set --downscale 0.75 --fps 120 com.tencent.ig"))
        assertTrue(runner.executedCommands.contains("cmd game mode custom com.tencent.ig"))
        assertTrue(runner.executedCommands.contains("cmd activity compact system"))
        assertTrue(runner.executedCommands.contains("pm trim-caches 4G"))
        assertEquals("RAM COMPACTED · CACHES TRIMMED", viewModel.uiState.value.maintenanceStatus)
    }

    @Test
    fun telemetryParser_handlesUnlockedAndPartialOutputsGracefully() {
        val unlocked = DeviceTelemetryParser.parse(
            """
            CPU7_CUR=2918400
            CPU7_MAX=2918400
            CPU7_HWMAX=2918400
            GPU_BUSY=0 0
            CPU_TEMP=51200
            THERMAL_STATUS=2
            """.trimIndent()
        )
        assertFalse(unlocked.isPrimeThrottled)
        assertEquals(0, unlocked.gpuLoadPercent)
        assertEquals("THROTTLED", unlocked.thermalLabel)
        assertEquals(6, unlocked.loadMeterLevel)

        val empty = DeviceTelemetryParser.parse("")
        assertFalse(empty.hasLiveReadings)
        assertNull(empty.cpuPrimeMhz)
        assertEquals("NOMINAL", empty.thermalLabel)
    }

    private class FakeCommandRunner(
        private val responses: Map<String, String> = emptyMap(),
        private val failingCommands: Set<String> = emptySet(),
        private val failingCommandsWithMessages: Map<String, String> = emptyMap()
    ) : CommandRunner {
        val executedCommands = mutableListOf<String>()

        override suspend fun execute(command: String): Result<String> {
            executedCommands.add(command)
            failingCommandsWithMessages[command]?.let { msg ->
                return Result.failure(Exception(msg))
            }
            if (failingCommands.contains(command)) {
                return Result.failure(Exception("Mock failure for $command"))
            }
            return Result.success(responses[command] ?: "")
        }
    }
}
