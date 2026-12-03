package com.ailab.f5tweaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BlurOff
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ailab.f5tweaker.shizuku.HardwareTelemetry
import com.ailab.f5tweaker.theme.F5TweakerTheme
import com.ailab.f5tweaker.theme.TeOsTheme
import com.ailab.f5tweaker.theme.TeSuccess
import com.ailab.f5tweaker.theme.TeSuccessDark
import com.ailab.f5tweaker.theme.ThemeMode
import com.ailab.f5tweaker.ui.components.TeOsAlertBanner
import com.ailab.f5tweaker.ui.components.TeOsAlertDialog
import com.ailab.f5tweaker.ui.components.TeOsBottomBar
import com.ailab.f5tweaker.ui.components.TeOsBottomNavItem
import com.ailab.f5tweaker.ui.components.TeOsHairlineDivider
import com.ailab.f5tweaker.ui.components.TeOsHardwareSwitch
import com.ailab.f5tweaker.ui.components.TeOsIconKeycap
import com.ailab.f5tweaker.ui.components.TeOsIconWell
import com.ailab.f5tweaker.ui.components.TeOsKeycapButton
import com.ailab.f5tweaker.ui.components.TeOsKeycapVariant
import com.ailab.f5tweaker.ui.components.TeOsLedDot
import com.ailab.f5tweaker.ui.components.TeOsOledMonitorCard
import com.ailab.f5tweaker.ui.components.TeOsPanelCard
import com.ailab.f5tweaker.ui.components.TeOsSectionFooter
import com.ailab.f5tweaker.ui.components.TeOsSectionHeader
import com.ailab.f5tweaker.ui.components.TeOsSegmentedControl
import com.ailab.f5tweaker.ui.components.TeOsSelectableKeycapCard
import com.ailab.f5tweaker.ui.components.TeOsStatusBadge
import kotlinx.coroutines.delay

enum class TweakCategory(val label: String) {
    ALL("All"),
    PRESET("Presets"),
    TUNING("Tuning"),
    SYSTEM("System")
}

@Immutable
data class TweaksActions(
    val onSelectMasterProfile: (String) -> Unit,
    val onSelectRefreshRateProfile: (String) -> Unit,
    val onSelectPerformanceProfile: (String) -> Unit,
    val onSelectNetworkProfile: (String) -> Unit,
    val onSelectAnimationProfile: (String) -> Unit,
    val onSelectAppsRamProfile: (String) -> Unit,
    val onSelectMiscProfile: (String) -> Unit,
    val onToggleTouchBoost: (Boolean) -> Unit,
    val onToggleDoze: (Boolean) -> Unit,
    val onToggleJoyose: (Boolean) -> Unit,
    val onToggleMulticorePacket: (Boolean) -> Unit,
    val onToggleTelemetry: (Boolean) -> Unit,
    val onToggleDebloat: (Boolean) -> Unit,
    val onToggleSkiaVk: (Boolean) -> Unit,
    val onToggleResizableWindows: (Boolean) -> Unit,
    val onToggleHarmanKardon: (Boolean) -> Unit,
    val onToggleSpeedMode: (Boolean) -> Unit,
    val onToggleWindowBlursDisabled: (Boolean) -> Unit,
    val onToggleCachedAppsFreezer: (Boolean) -> Unit,
    val onToggleMemoryCompaction: (Boolean) -> Unit,
    val onRunArtOptimization: () -> Unit,
    val onCancelArtOptimization: () -> Unit,
    val onRunMemoryMaintenance: () -> Unit,
    val onRefreshTelemetry: () -> Unit,
    val onToggleLiveTelemetry: (Boolean) -> Unit,
    val onOpenGameTuner: () -> Unit,
    val onSelectGamePackage: (String) -> Unit,
    val onApplyGameConfig: (GameAppConfig) -> Unit,
    val onDismissError: () -> Unit
)

@Composable
fun TweaksScreen(
    uiState: TweaksState,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onRequestShizukuPermission: () -> Unit,
    viewModel: TweaksViewModel
) {
    val actions = remember(viewModel) {
        TweaksActions(
            onSelectMasterProfile = { viewModel.setMasterProfile(it) },
            onSelectRefreshRateProfile = { viewModel.setRefreshRateProfile(it) },
            onSelectPerformanceProfile = { viewModel.setPerformanceProfile(it) },
            onSelectNetworkProfile = { viewModel.setNetworkProfile(it) },
            onSelectAnimationProfile = { viewModel.setAnimationProfile(it) },
            onSelectAppsRamProfile = { viewModel.setAppsRamProfile(it) },
            onSelectMiscProfile = { viewModel.setMiscProfile(it) },
            onToggleTouchBoost = { viewModel.toggleTouchBoost(it) },
            onToggleDoze = { viewModel.toggleDoze(it) },
            onToggleJoyose = { viewModel.toggleJoyose(it) },
            onToggleMulticorePacket = { viewModel.toggleMulticorePacket(it) },
            onToggleTelemetry = { viewModel.toggleTelemetry(it) },
            onToggleDebloat = { viewModel.toggleDebloat(it) },
            onToggleSkiaVk = { viewModel.toggleSkiaVk(it) },
            onToggleResizableWindows = { viewModel.toggleResizableWindows(it) },
            onToggleHarmanKardon = { viewModel.toggleHarmanKardon(it) },
            onToggleSpeedMode = { viewModel.toggleSpeedMode(it) },
            onToggleWindowBlursDisabled = { viewModel.toggleWindowBlursDisabled(it) },
            onToggleCachedAppsFreezer = { viewModel.toggleCachedAppsFreezer(it) },
            onToggleMemoryCompaction = { viewModel.toggleMemoryCompaction(it) },
            onRunArtOptimization = { viewModel.runArtOptimization() },
            onCancelArtOptimization = { viewModel.cancelArtOptimization() },
            onRunMemoryMaintenance = { viewModel.runMemoryAndCacheMaintenance() },
            onRefreshTelemetry = { viewModel.refreshTelemetry() },
            onToggleLiveTelemetry = { viewModel.toggleLiveTelemetry(it) },
            onOpenGameTuner = { viewModel.loadInstalledUserPackages() },
            onSelectGamePackage = { viewModel.selectGamePackage(it) },
            onApplyGameConfig = { viewModel.applyGameConfig(it) },
            onDismissError = { viewModel.clearError() }
        )
    }

    TweaksScreenContent(
        uiState = uiState,
        themeMode = themeMode,
        onToggleTheme = onToggleTheme,
        onRequestShizukuPermission = onRequestShizukuPermission,
        actions = actions
    )
}

@Composable
fun TweaksScreenContent(
    uiState: TweaksState,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onRequestShizukuPermission: () -> Unit,
    actions: TweaksActions
) {
    var selectedCategory by rememberSaveable { mutableStateOf(TweakCategory.ALL) }
    var showJoyoseWarningDialog by remember { mutableStateOf(false) }
    var showGameTunerDialog by remember { mutableStateOf(false) }

    val isShizukuReady = uiState.isShizukuAvailable && uiState.isShizukuAuthorized

    LaunchedEffect(isShizukuReady, uiState.isLiveTelemetryEnabled) {
        if (isShizukuReady && uiState.isLiveTelemetryEnabled) {
            while (true) {
                actions.onRefreshTelemetry()
                delay(2000L)
            }
        }
    }

    val navItems = remember {
        listOf(
            TeOsBottomNavItem(
                id = TweakCategory.ALL,
                label = "All",
                outlinedIcon = Icons.Outlined.GridView,
                filledIcon = Icons.Filled.GridView
            ),
            TeOsBottomNavItem(
                id = TweakCategory.PRESET,
                label = "Presets",
                outlinedIcon = Icons.Outlined.Tune,
                filledIcon = Icons.Filled.Tune
            ),
            TeOsBottomNavItem(
                id = TweakCategory.TUNING,
                label = "Tuning",
                outlinedIcon = Icons.Outlined.Speed,
                filledIcon = Icons.Filled.Speed
            ),
            TeOsBottomNavItem(
                id = TweakCategory.SYSTEM,
                label = "System",
                outlinedIcon = Icons.Outlined.Memory,
                filledIcon = Icons.Filled.Memory
            )
        )
    }

    if (showJoyoseWarningDialog) {
        TeOsAlertDialog(
            title = "Disable Thermal Throttling?",
            body = "Disabling Joyose removes MIUI thermal guardrails. Hardware temperatures can rise rapidly under sustained load. Active external cooling is recommended.",
            confirmLabel = "Disable Joyose",
            dismissLabel = "Keep Enabled",
            onConfirm = {
                actions.onToggleJoyose(true)
                showJoyoseWarningDialog = false
            },
            onDismiss = { showJoyoseWarningDialog = false },
            isDestructive = true
        )
    }

    if (showGameTunerDialog) {
        GameTunerSheet(
            installedUserPackages = uiState.installedUserPackages,
            selectedGameConfig = uiState.selectedGameConfig,
            isLoadingConfig = uiState.isLoadingGameConfig,
            onSelectPackage = actions.onSelectGamePackage,
            onApplyConfig = actions.onApplyGameConfig,
            onDismiss = { showGameTunerDialog = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TeOsTopAppBar(
                isShizukuReady = isShizukuReady,
                themeMode = themeMode,
                onToggleTheme = onToggleTheme
            )
        },
        bottomBar = {
            if (isShizukuReady) {
                TeOsBottomBar(
                    items = navItems,
                    selectedItem = selectedCategory,
                    onItemSelected = { selectedCategory = it }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (uiState.lastError != null) {
                TeOsAlertBanner(
                    title = "Command Execution Error",
                    body = uiState.lastError,
                    isError = true,
                    actionLabel = "Dismiss",
                    onActionClick = actions.onDismissError,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    MobileDisplayHero(
                        refreshRateProfile = uiState.refreshRateProfile,
                        activeRefreshHz = uiState.telemetry.activeRefreshHz,
                        isShizukuReady = isShizukuReady
                    )
                }

                if (!isShizukuReady) {
                item {
                    val title = if (!uiState.isShizukuAvailable) {
                        "Shizuku Service Not Running"
                    } else {
                        "Shizuku Authorization Required"
                    }
                    val body = if (!uiState.isShizukuAvailable) {
                        "Launch Shizuku and start the service via Wireless Debugging or Root before applying system tweaks."
                    } else {
                        "Grant Shizuku shell access to read device state and execute system configuration commands."
                    }
                    TeOsAlertBanner(
                        title = title,
                        body = body,
                        isError = true,
                        actionLabel = if (uiState.isShizukuAvailable) "Grant Shizuku Access" else null,
                        onActionClick = if (uiState.isShizukuAvailable) onRequestShizukuPermission else null
                    )
                }
            }

            if (isShizukuReady) {
                if (selectedCategory == TweakCategory.ALL || selectedCategory == TweakCategory.PRESET) {
                    item {
                        val enabledCount = countEnabledToggles(uiState)
                        TeOsOledMonitorCard(
                            masterProfile = uiState.masterProfile,
                            refreshRateProfile = uiState.refreshRateProfile,
                            enabledToggleCount = enabledCount,
                            totalToggleCount = TOTAL_TOGGLE_COUNT,
                            telemetry = uiState.telemetry,
                            isLiveTelemetryEnabled = uiState.isLiveTelemetryEnabled,
                            onToggleLiveTelemetry = {
                                actions.onToggleLiveTelemetry(!uiState.isLiveTelemetryEnabled)
                            }
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TeOsSectionHeader(
                                index = "01",
                                title = "GLOBAL PRESET",
                                metadata = "ONE-TAP OVERRIDE"
                            )
                            MasterProfilePanel(
                                currentProfile = uiState.masterProfile,
                                onProfileSelected = actions.onSelectMasterProfile
                            )
                            TeOsSectionFooter(
                                text = "Applies unified display mode, Power HAL state, radio scans, and doze parameters."
                            )
                        }
                    }
                }

                if (selectedCategory == TweakCategory.ALL || selectedCategory == TweakCategory.TUNING) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TeOsSectionHeader(
                                index = "02",
                                title = "PERFORMANCE & DISPLAY",
                                metadata = "6 PROFILES + GAME TUNER"
                            )
                            TeOsPanelCard {
                                TeOsTuningRow(
                                    icon = Icons.Outlined.Refresh,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "Display Refresh Rate",
                                    description = "Preferred Display Mode & Smart FPS (60 HZ, 90 HZ, or locked 120 HZ).",
                                    selectedOption = uiState.refreshRateProfile,
                                    onOptionSelected = actions.onSelectRefreshRateProfile
                                )
                                TeOsHairlineDivider()
                                TeOsTuningRow(
                                    icon = Icons.Outlined.Speed,
                                    iconTint = TeOsTheme.colors.signalOrange,
                                    title = "CPU & GPU Power",
                                    description = "Fixed Performance Power HAL, adaptive saver, and system power mode.",
                                    selectedOption = uiState.performanceProfile,
                                    onOptionSelected = actions.onSelectPerformanceProfile
                                )
                                TeOsHairlineDivider()
                                TeOsTuningRow(
                                    icon = Icons.Outlined.Wifi,
                                    iconTint = TeOsTheme.colors.success,
                                    title = "Network & Radio Scans",
                                    description = "Wi-Fi / BLE background scan throttling and Wi-Fi power save.",
                                    selectedOption = uiState.networkProfile,
                                    onOptionSelected = actions.onSelectNetworkProfile
                                )
                                TeOsHairlineDivider()
                                TeOsTuningRow(
                                    icon = Icons.Outlined.Animation,
                                    iconTint = MaterialTheme.colorScheme.secondary,
                                    title = "Animations Scale",
                                    description = "System scales (0.0X, 0.75X, 0.5X) plus HyperOS launcher speed.",
                                    selectedOption = uiState.animationProfile,
                                    onOptionSelected = actions.onSelectAnimationProfile
                                )
                                TeOsHairlineDivider()
                                TeOsTuningRow(
                                    icon = Icons.Outlined.Memory,
                                    iconTint = MaterialTheme.colorScheme.tertiary,
                                    title = "Apps & Memory Freezer",
                                    description = "Cached apps freezer, ActivityManager compaction, and app standby.",
                                    selectedOption = uiState.appsRamProfile,
                                    onOptionSelected = actions.onSelectAppsRamProfile
                                )
                                TeOsHairlineDivider()
                                TeOsTuningRow(
                                    icon = Icons.Outlined.SettingsSuggest,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "SurfaceFlinger & Blurs",
                                    description = "Backpressure latch timing and HyperOS compositor blur toggle.",
                                    selectedOption = uiState.miscProfile,
                                    onOptionSelected = actions.onSelectMiscProfile
                                )
                                TeOsHairlineDivider()
                                TeOsActionRow(
                                    icon = Icons.Outlined.SportsEsports,
                                    iconTint = TeOsTheme.colors.signalOrange,
                                    title = "Per-App Game Mode & GPU Scale",
                                    description = "Force per-app FPS overrides and Adreno 725 resolution downscaling.",
                                    buttonLabel = "Open Game Tuner",
                                    onActionClick = {
                                        actions.onOpenGameTuner()
                                        showGameTunerDialog = true
                                    }
                                )
                            }
                        }
                    }
                }

                if (selectedCategory == TweakCategory.ALL || selectedCategory == TweakCategory.SYSTEM) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TeOsSectionHeader(
                                index = "03",
                                title = "HARDWARE & SYSTEM TOGGLES",
                                metadata = "$TOTAL_TOGGLE_COUNT TOGGLES"
                            )
                            TeOsPanelCard {
                                TeOsToggleRow(
                                    icon = Icons.Outlined.TouchApp,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "TurboSched Speed Touch",
                                    description = "Enables HyperOS TurboSched v4 fast-touch scheduling.",
                                    checked = uiState.touchBoostEnabled,
                                    onCheckedChange = actions.onToggleTouchBoost
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.BlurOff,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "Disable Window Blurs",
                                    description = "Turns off HyperOS real-time SurfaceFlinger blur passes for smoother 120 HZ.",
                                    checked = uiState.windowBlursDisabled,
                                    onCheckedChange = actions.onToggleWindowBlursDisabled
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.AcUnit,
                                    iconTint = TeOsTheme.colors.success,
                                    title = "Cached Apps Freezer",
                                    description = "Freezes background apps in cgroup v2 for zero idle CPU drain.",
                                    checked = uiState.cachedAppsFreezerEnabled,
                                    onCheckedChange = actions.onToggleCachedAppsFreezer
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.Compress,
                                    iconTint = MaterialTheme.colorScheme.tertiary,
                                    title = "Memory Compaction",
                                    description = "Enables Android ActivityManager background page compaction.",
                                    checked = uiState.memoryCompactionEnabled,
                                    onCheckedChange = actions.onToggleMemoryCompaction
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.BatteryChargingFull,
                                    iconTint = TeOsTheme.colors.signalOrange,
                                    title = "Disable Doze Standby",
                                    description = "Prevents deep idle sleep during standby windows.",
                                    checked = uiState.dozeDisabled,
                                    onCheckedChange = actions.onToggleDoze
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.WarningAmber,
                                    iconTint = MaterialTheme.colorScheme.error,
                                    title = "Disable Joyose",
                                    description = "Removes MIUI thermal guardrails. Active cooling recommended.",
                                    badge = "CAUTION",
                                    checked = uiState.joyoseDisabled,
                                    switchActiveColor = MaterialTheme.colorScheme.error,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            showJoyoseWarningDialog = true
                                        } else {
                                            actions.onToggleJoyose(false)
                                        }
                                    }
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.AutoMirrored.Outlined.AltRoute,
                                    iconTint = TeOsTheme.colors.success,
                                    title = "Multicore Packet Scheduler",
                                    description = "Distributes network packet interrupts across CPU cores.",
                                    checked = uiState.multicorePacketEnabled,
                                    onCheckedChange = actions.onToggleMulticorePacket
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.Security,
                                    iconTint = MaterialTheme.colorScheme.secondary,
                                    title = "Disable System Telemetry",
                                    description = "Blocks background analytics, bug reports, and activity uploaders.",
                                    checked = uiState.telemetryDisabled,
                                    onCheckedChange = actions.onToggleTelemetry
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.CleaningServices,
                                    iconTint = MaterialTheme.colorScheme.tertiary,
                                    title = "Debloat MIUI Packages",
                                    description = "Uninstalls MSA, catchlog, analytics, and ad daemons for User 0.",
                                    checked = uiState.debloatEnabled,
                                    onCheckedChange = actions.onToggleDebloat
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.ViewInAr,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "Vulkan UI Renderer (SKIAVK)",
                                    description = "Routes HWUI composition through Skia Vulkan instead of SkiaGL.",
                                    checked = uiState.skiaVkEnabled,
                                    onCheckedChange = actions.onToggleSkiaVk
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.OpenInFull,
                                    iconTint = TeOsTheme.colors.signalOrange,
                                    title = "Force Resizable Windows",
                                    description = "Enables freeform multi-window resizing across all installed apps.",
                                    checked = uiState.resizableWindowsEnabled,
                                    onCheckedChange = actions.onToggleResizableWindows
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.Headphones,
                                    iconTint = MaterialTheme.colorScheme.secondary,
                                    title = "Harman Kardon Audio Engine",
                                    description = "Activates enhanced DSP audio profile and spatial clarity.",
                                    checked = uiState.harmanKardonEnabled,
                                    onCheckedChange = actions.onToggleHarmanKardon
                                )
                                TeOsHairlineDivider()
                                TeOsToggleRow(
                                    icon = Icons.Outlined.RocketLaunch,
                                    iconTint = TeOsTheme.colors.success,
                                    title = "Launcher Speed Mode",
                                    description = "Prioritizes MIUI/HyperOS launcher animation thread scheduling.",
                                    checked = uiState.speedModeEnabled,
                                    onCheckedChange = actions.onToggleSpeedMode
                                )
                            }
                            TeOsSectionFooter(
                                text = "Applied immediately via Shizuku ADB. Volatile system properties reset on reboot."
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TeOsSectionHeader(
                                index = "04",
                                title = "RUNTIME MAINTENANCE",
                                metadata = "ART & MEMORY"
                            )
                            TeOsPanelCard {
                                TeOsActionRow(
                                    icon = Icons.Outlined.Build,
                                    iconTint = TeOsTheme.colors.signalOrange,
                                    title = "ART AOT App Compilation",
                                    description = "Runs background dexopt (`bg-dexopt-job`) to compile hot code paths.",
                                    buttonLabel = if (uiState.isArtOptimizeRunning) "Cancel Compilation" else "Optimize Apps (ART)",
                                    buttonVariant = if (uiState.isArtOptimizeRunning) TeOsKeycapVariant.Destructive else TeOsKeycapVariant.Primary,
                                    onActionClick = {
                                        if (uiState.isArtOptimizeRunning) {
                                            actions.onCancelArtOptimization()
                                        } else {
                                            actions.onRunArtOptimization()
                                        }
                                    }
                                )
                                TeOsHairlineDivider()
                                TeOsActionRow(
                                    icon = Icons.Outlined.Compress,
                                    iconTint = TeOsTheme.colors.signalBlue,
                                    title = "Compact RAM & Trim Caches",
                                    description = "Compacts background process pages and trims stale app caches.",
                                    buttonLabel = "Compact & Trim RAM",
                                    buttonVariant = TeOsKeycapVariant.Secondary,
                                    onActionClick = actions.onRunMemoryMaintenance
                                )
                                if (uiState.maintenanceStatus != null) {
                                    TeOsHairlineDivider()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TeOsLedDot(
                                            color = if (uiState.isArtOptimizeRunning) {
                                                TeOsTheme.colors.industrialYellow
                                            } else {
                                                TeOsTheme.colors.success
                                            },
                                            size = 6.dp
                                        )
                                        Text(
                                            text = uiState.maintenanceStatus,
                                            style = TeOsTheme.mono.monoSm,
                                            color = TeOsTheme.colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        }
    }
}

@Composable
private fun TeOsTopAppBar(
    isShizukuReady: Boolean,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors
    val barColor = if (ext.isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest

    val themeIcon = when (themeMode) {
        ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
        ThemeMode.LIGHT -> Icons.Outlined.LightMode
        ThemeMode.DARK -> Icons.Outlined.DarkMode
    }
    val themeDescription = when (themeMode) {
        ThemeMode.SYSTEM -> "Theme: System (tap to switch)"
        ThemeMode.LIGHT -> "Theme: Light (tap to switch)"
        ThemeMode.DARK -> "Theme: Dark (tap to switch)"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barColor)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeOsLedDot(color = ext.signalOrange, size = 10.dp)
                Text(
                    text = "F5 Tweaker",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeOsStatusBadge(
                    text = if (isShizukuReady) "SHIZUKU" else "OFFLINE",
                    ledColor = if (isShizukuReady) ext.success else ext.signalOrange,
                    isError = !isShizukuReady
                )
                TeOsIconKeycap(
                    icon = themeIcon,
                    contentDescription = themeDescription,
                    onClick = onToggleTheme,
                    variant = TeOsKeycapVariant.Secondary,
                    size = 38.dp
                )
            }
        }
        TeOsHairlineDivider()
    }
}

@Composable
private fun MobileDisplayHero(
    refreshRateProfile: String,
    activeRefreshHz: Int?,
    isShizukuReady: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    val refreshHz = activeRefreshHz?.let { "$it HZ" } ?: when (refreshRateProfile) {
        "Performance" -> "120 HZ"
        "Battery" -> "60 HZ"
        else -> "90 HZ"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "POCO F5 · MARBLE",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textMuted
            )
            Text(
                text = "Hardware Console",
                style = MaterialTheme.typography.displayMedium,
                color = scheme.onBackground
            )
        }

        if (isShizukuReady) {
            Text(
                text = refreshHz,
                style = TeOsTheme.mono.monoMd,
                color = scheme.primary
            )
        }
    }
}

@Composable
private fun MasterProfilePanel(
    currentProfile: String,
    onProfileSelected: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    val profiles = listOf(
        Triple("Battery", "60 HZ", if (ext.isDark) TeSuccessDark else TeSuccess),
        Triple("Balanced", "90 HZ", ext.signalBlue),
        Triple("Performance", "120 HZ", ext.signalOrange)
    )

    TeOsPanelCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Master Profile Override",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "ACTIVE: ${currentProfile.uppercase()}",
                        style = TeOsTheme.mono.monoSm,
                        color = ext.textMuted
                    )
                }

                val activeLed = when (currentProfile) {
                    "Battery" -> if (ext.isDark) TeSuccessDark else TeSuccess
                    "Balanced" -> ext.signalBlue
                    "Performance" -> ext.signalOrange
                    else -> ext.industrialYellow
                }
                TeOsStatusBadge(
                    text = currentProfile.uppercase(),
                    ledColor = activeLed
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                profiles.forEach { (name, spec, accent) ->
                    val isSelected = currentProfile == name
                    val displayLabel = if (name == "Performance") "PERF" else name.uppercase()

                    TeOsSelectableKeycapCard(
                        selected = isSelected,
                        onClick = { onProfileSelected(name) },
                        accentColor = accent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                TeOsLedDot(
                                    color = if (isSelected) accent else ext.textMuted.copy(alpha = 0.4f),
                                    size = 6.dp
                                )
                                Text(
                                    text = displayLabel,
                                    style = TeOsTheme.mono.monoMd.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) scheme.onSurface else ext.textSecondary,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = spec,
                                style = TeOsTheme.mono.monoSm,
                                color = ext.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeOsTuningRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors
    val options = listOf("Battery", "Balanced", "Performance")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeOsIconWell(icon = icon, tint = iconTint)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
        }

        TeOsSegmentedControl(
            options = options,
            selectedOption = selectedOption,
            onOptionSelected = onOptionSelected,
            optionLabel = { option ->
                when (option) {
                    "Battery" -> "BATTERY"
                    "Balanced" -> "BALANCED"
                    "Performance" -> "PERF"
                    else -> option.uppercase()
                }
            }
        )
    }
}

@Composable
private fun TeOsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    buttonLabel: String,
    onActionClick: () -> Unit,
    buttonVariant: TeOsKeycapVariant = TeOsKeycapVariant.Secondary
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeOsIconWell(icon = icon, tint = iconTint)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
        }

        TeOsKeycapButton(
            text = buttonLabel,
            onClick = onActionClick,
            variant = buttonVariant,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TeOsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badge: String? = null,
    switchActiveColor: Color = TeOsTheme.colors.signalOrange
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TeOsIconWell(
            icon = icon,
            tint = iconTint,
            isActive = checked
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (badge != null) {
                    TeOsStatusBadge(
                        text = badge,
                        ledColor = scheme.error,
                        isError = true
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary
            )
        }

        TeOsHardwareSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeColor = switchActiveColor
        )
    }
}

private const val TOTAL_TOGGLE_COUNT = 13

private fun countEnabledToggles(state: TweaksState): Int {
    val flags = listOf(
        state.touchBoostEnabled,
        state.windowBlursDisabled,
        state.cachedAppsFreezerEnabled,
        state.memoryCompactionEnabled,
        state.dozeDisabled,
        state.joyoseDisabled,
        state.multicorePacketEnabled,
        state.telemetryDisabled,
        state.debloatEnabled,
        state.skiaVkEnabled,
        state.resizableWindowsEnabled,
        state.harmanKardonEnabled,
        state.speedModeEnabled
    )
    return flags.count { it }
}

private val PreviewActions = TweaksActions(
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

@Preview(showBackground = true, name = "TE-OS Light (Authorized)")
@Composable
private fun PreviewTweaksLight() {
    F5TweakerTheme(darkTheme = false) {
        TweaksScreenContent(
            uiState = TweaksState(
                isShizukuAvailable = true,
                isShizukuAuthorized = true,
                masterProfile = "Performance",
                refreshRateProfile = "Performance",
                performanceProfile = "Performance",
                touchBoostEnabled = true,
                skiaVkEnabled = true,
                windowBlursDisabled = true,
                cachedAppsFreezerEnabled = true,
                telemetry = HardwareTelemetry(
                    cpuPrimeMhz = 1881,
                    cpuPrimeMaxMhz = 2592,
                    cpuPrimeHardwareMaxMhz = 2918,
                    gpuLoadPercent = 32,
                    cpuTempC = 37.5f,
                    gpuTempC = 35.0f,
                    batteryTempC = 28.4f,
                    ramAvailableMb = 5420,
                    ramTotalMb = 11160,
                    activeRefreshHz = 120
                )
            ),
            themeMode = ThemeMode.LIGHT,
            onToggleTheme = {},
            onRequestShizukuPermission = {},
            actions = PreviewActions
        )
    }
}

@Preview(showBackground = true, name = "TE-OS Dark (Authorized)")
@Composable
private fun PreviewTweaksDark() {
    F5TweakerTheme(darkTheme = true) {
        TweaksScreenContent(
            uiState = TweaksState(
                isShizukuAvailable = true,
                isShizukuAuthorized = true,
                masterProfile = "Balanced",
                refreshRateProfile = "Balanced",
                multicorePacketEnabled = true,
                telemetryDisabled = true,
                maintenanceStatus = "RAM COMPACTED · CACHES TRIMMED"
            ),
            themeMode = ThemeMode.DARK,
            onToggleTheme = {},
            onRequestShizukuPermission = {},
            actions = PreviewActions
        )
    }
}

@Preview(showBackground = true, name = "TE-OS Offline Banner")
@Composable
private fun PreviewTweaksUnauthorized() {
    F5TweakerTheme(darkTheme = false) {
        TweaksScreenContent(
            uiState = TweaksState(
                isShizukuAvailable = true,
                isShizukuAuthorized = false
            ),
            themeMode = ThemeMode.SYSTEM,
            onToggleTheme = {},
            onRequestShizukuPermission = {},
            actions = PreviewActions
        )
    }
}
