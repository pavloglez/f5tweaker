package com.ailab.f5tweaker.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.ailab.f5tweaker.shizuku.HardwareTelemetry
import com.ailab.f5tweaker.theme.F5TweakerTheme
import com.ailab.f5tweaker.theme.ThemeMode
import org.junit.Rule
import org.junit.Test

class TweaksScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val noOpActions = TweaksActions(
        onSelectMasterProfile = {},
        onSelectRefreshRateProfile = {},
        onSelectPerformanceProfile = {},
        onSelectNetworkProfile = {},
        onSelectAnimationProfile = {},
        onSelectAppsRamProfile = {},
        onSelectMiscProfile = {},
        onToggleTouchBoost = {},
        onToggleDoze = {},
        onToggleJoyose = {},
        onToggleMulticorePacket = {},
        onToggleTelemetry = {},
        onToggleDebloat = {},
        onToggleSkiaVk = {},
        onToggleResizableWindows = {},
        onToggleHarmanKardon = {},
        onToggleSpeedMode = {},
        onToggleWindowBlursDisabled = {},
        onToggleCachedAppsFreezer = {},
        onToggleMemoryCompaction = {},
        onRunArtOptimization = {},
        onCancelArtOptimization = {},
        onRunMemoryMaintenance = {},
        onRefreshTelemetry = {},
        onToggleLiveTelemetry = {},
        onOpenGameTuner = {},
        onSelectGamePackage = {},
        onApplyGameConfig = {},
        onDismissError = {}
    )

    @Test
    fun unauthorizedState_showsShizukuAlertBanner() {
        composeTestRule.setContent {
            F5TweakerTheme(darkTheme = false) {
                TweaksScreenContent(
                    uiState = TweaksState(
                        isShizukuAvailable = true,
                        isShizukuAuthorized = false
                    ),
                    themeMode = ThemeMode.LIGHT,
                    onToggleTheme = {},
                    onRequestShizukuPermission = {},
                    actions = noOpActions
                )
            }
        }

        composeTestRule.onNodeWithText("Shizuku Authorization Required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Grant Shizuku Access").assertIsDisplayed()
    }

    @Test
    fun authorizedState_showsOledMonitorTelemetryAndGlobalPreset() {
        composeTestRule.setContent {
            F5TweakerTheme(darkTheme = true) {
                TweaksScreenContent(
                    uiState = TweaksState(
                        isShizukuAvailable = true,
                        isShizukuAuthorized = true,
                        masterProfile = "Balanced",
                        refreshRateProfile = "Balanced",
                        isLiveTelemetryEnabled = false,
                        telemetry = HardwareTelemetry(
                            cpuPrimeMhz = 1881,
                            cpuPrimeMaxMhz = 2592,
                            cpuPrimeHardwareMaxMhz = 2918,
                            gpuLoadPercent = 20,
                            cpuTempC = 34f,
                            gpuTempC = 32f,
                            batteryTempC = 26f,
                            ramAvailableMb = 5120,
                            ramTotalMb = 11160,
                            activeRefreshHz = 90
                        )
                    ),
                    themeMode = ThemeMode.DARK,
                    onToggleTheme = {},
                    onRequestShizukuPermission = {},
                    actions = noOpActions
                )
            }
        }

        composeTestRule.onNodeWithText("MASTER TELEMETRY").assertIsDisplayed()
        composeTestRule.onNodeWithText("1881 / 2592 MHZ").assertIsDisplayed()
        composeTestRule.onNodeWithText("Master Profile Override").assertIsDisplayed()
        composeTestRule.onNodeWithText("Presets").assertIsDisplayed()
    }
}
