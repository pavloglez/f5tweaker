package com.ailab.f5tweaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ailab.f5tweaker.theme.F5TweakerTheme
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme
import com.ailab.f5tweaker.theme.performTeOsDetent
import com.ailab.f5tweaker.ui.components.TeOsHairlineDivider
import com.ailab.f5tweaker.ui.components.TeOsIconKeycap
import com.ailab.f5tweaker.ui.components.TeOsKeycapButton
import com.ailab.f5tweaker.ui.components.TeOsKeycapVariant
import com.ailab.f5tweaker.ui.components.TeOsLedDot
import com.ailab.f5tweaker.ui.components.TeOsSegmentedControl
import com.ailab.f5tweaker.ui.components.TeOsStatusBadge

private data class GamePackageEntry(
    val packageName: String,
    val label: String
)

/**
 * Per-app Android 15 GameManager & Adreno GPU downscale dialog (`cmd game`).
 */
@Composable
fun GameTunerSheet(
    installedUserPackages: List<String>,
    selectedGameConfig: GameAppConfig?,
    isLoadingConfig: Boolean,
    onSelectPackage: (String) -> Unit,
    onApplyConfig: (GameAppConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors
    val context = LocalContext.current
    val view = LocalView.current

    var searchQuery by remember { mutableStateOf("") }
    var draftConfig by remember { mutableStateOf<GameAppConfig?>(selectedGameConfig) }

    LaunchedEffect(selectedGameConfig) {
        if (selectedGameConfig != null) {
            draftConfig = selectedGameConfig
        }
    }

    val resolvedEntries = remember(installedUserPackages, context) {
        val pm = context.packageManager
        installedUserPackages.map { pkg ->
            val label = runCatching {
                @Suppress("DEPRECATION")
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString()
            }.getOrDefault(pkg)
            GamePackageEntry(packageName = pkg, label = label)
        }.sortedBy { it.label.lowercase() }
    }

    val filteredEntries = remember(resolvedEntries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            resolvedEntries
        } else {
            resolvedEntries.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }
        }
    }

    val containerBg = if (ext.isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest
    val footerBg = if (ext.isDark) scheme.surfaceContainer else scheme.surfaceContainerLow

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .clip(TeOsShapes.Md)
                .background(containerBg)
                .border(1.dp, scheme.outlineVariant, TeOsShapes.Md)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SportsEsports,
                        contentDescription = null,
                        tint = ext.signalOrange
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Per-App Game Tuner",
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface
                        )
                        Text(
                            text = "CMD GAME · FPS & GPU DOWNSCALE",
                            style = TeOsTheme.mono.monoSm,
                            color = ext.textMuted
                        )
                    }
                }

                TeOsIconKeycap(
                    icon = Icons.Outlined.Close,
                    contentDescription = "Close Game Tuner",
                    onClick = onDismiss,
                    variant = TeOsKeycapVariant.Secondary,
                    size = 38.dp
                )
            }

            TeOsHairlineDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Search field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(TeOsShapes.Sm)
                        .background(scheme.surfaceContainer)
                        .border(1.dp, scheme.outlineVariant, TeOsShapes.Sm)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = ext.textMuted
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Filter user apps or package name...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                            cursorBrush = SolidColor(ext.signalOrange),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Package picker list
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TARGET APPLICATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                        Text(
                            text = "${filteredEntries.size} PACKAGES",
                            style = TeOsTheme.mono.monoSm,
                            color = ext.textMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 180.dp)
                            .clip(TeOsShapes.Default)
                            .background(scheme.surfaceContainer)
                            .border(1.dp, scheme.outlineVariant, TeOsShapes.Default)
                    ) {
                        if (filteredEntries.isEmpty()) {
                            Text(
                                text = if (installedUserPackages.isEmpty()) {
                                    "Loading user packages via Shizuku..."
                                } else {
                                    "No matching packages found."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(16.dp)
                            )
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(filteredEntries, key = { it.packageName }) { entry ->
                                    val isSelected = draftConfig?.packageName == entry.packageName
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 46.dp)
                                            .background(
                                                if (isSelected) ext.keycapSurface else containerBg.copy(alpha = 0f)
                                            )
                                            .clickable(role = Role.RadioButton) {
                                                view.performTeOsDetent()
                                                onSelectPackage(entry.packageName)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TeOsLedDot(
                                            color = if (isSelected) ext.signalOrange else ext.textMuted.copy(alpha = 0.35f),
                                            size = 6.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                                ),
                                                color = scheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = entry.packageName,
                                                style = TeOsTheme.mono.monoSm,
                                                color = ext.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    TeOsHairlineDivider()
                                }
                            }
                        }
                    }
                }

                // Active package controls
                val current = draftConfig
                if (current != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GAME MODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                        TeOsStatusBadge(
                            text = if (isLoadingConfig) "READING..." else current.mode.uppercase(),
                            ledColor = if (current.mode == "custom" || current.mode == "performance") {
                                ext.signalOrange
                            } else {
                                ext.signalBlue
                            }
                        )
                    }

                    TeOsSegmentedControl(
                        options = listOf("standard", "performance", "battery", "custom"),
                        selectedOption = current.mode,
                        onOptionSelected = { selectedMode ->
                            draftConfig = current.copy(mode = selectedMode)
                        },
                        optionLabel = { mode ->
                            when (mode) {
                                "standard" -> "STD"
                                "performance" -> "PERF"
                                "battery" -> "BATT"
                                else -> "CUSTOM"
                            }
                        }
                    )

                    if (current.mode == "custom") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "FPS OVERRIDE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                            val fpsOptions = listOf("0", "60", "90", "120")
                            TeOsSegmentedControl(
                                options = fpsOptions,
                                selectedOption = current.fps.toString(),
                                onOptionSelected = { fpsStr ->
                                    draftConfig = current.copy(fps = fpsStr.toIntOrNull() ?: 0)
                                },
                                optionLabel = { if (it == "0") "AUTO" else "$it HZ" }
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "GPU RESOLUTION DOWNSCALE (ADRENO 725)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                            val scaleOptions = listOf("disable", "0.9", "0.85", "0.75", "0.65")
                            TeOsSegmentedControl(
                                options = scaleOptions,
                                selectedOption = current.downscale,
                                onOptionSelected = { ratio ->
                                    draftConfig = current.copy(downscale = ratio)
                                },
                                optionLabel = { ratio ->
                                    when (ratio) {
                                        "disable" -> "100%"
                                        "0.9" -> "90%"
                                        "0.85" -> "85%"
                                        "0.75" -> "75%"
                                        "0.65" -> "65%"
                                        else -> ratio
                                    }
                                }
                            )
                        }
                    } else {
                        val isNativeModeUnsupported = current.mode in setOf("performance", "battery") &&
                            (current.availableModes.isEmpty() || current.mode !in current.availableModes)
                        val hintText = if (isNativeModeUnsupported) {
                            "This app does not expose native PERF/BATT Game Mode. Use CUSTOM to force FPS & GPU downscale."
                        } else {
                            "Switch to CUSTOM to force FPS limits and Adreno GPU resolution downscaling on any app."
                        }
                        Text(
                            text = hintText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isNativeModeUnsupported) scheme.error else ext.textSecondary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(footerBg)
            ) {
                TeOsHairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeOsKeycapButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        variant = TeOsKeycapVariant.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                    TeOsKeycapButton(
                        text = "Apply Override",
                        onClick = {
                            draftConfig?.let {
                                onApplyConfig(it)
                                onDismiss()
                            }
                        },
                        enabled = draftConfig != null && !isLoadingConfig,
                        variant = TeOsKeycapVariant.Primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Game Tuner Light")
@Composable
private fun PreviewGameTunerLight() {
    F5TweakerTheme(darkTheme = false) {
        GameTunerSheet(
            installedUserPackages = listOf(
                "com.HoYoverse.hkrpgoversea",
                "com.tencent.ig",
                "com.ailab.f5tweaker"
            ),
            selectedGameConfig = GameAppConfig(
                packageName = "com.HoYoverse.hkrpgoversea",
                mode = "custom",
                fps = 90,
                downscale = "0.85"
            ),
            isLoadingConfig = false,
            onSelectPackage = {},
            onApplyConfig = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Game Tuner Dark")
@Composable
private fun PreviewGameTunerDark() {
    F5TweakerTheme(darkTheme = true) {
        GameTunerSheet(
            installedUserPackages = listOf(
                "com.HoYoverse.hkrpgoversea",
                "com.tencent.ig"
            ),
            selectedGameConfig = GameAppConfig(
                packageName = "com.tencent.ig",
                mode = "performance"
            ),
            isLoadingConfig = false,
            onSelectPackage = {},
            onApplyConfig = {},
            onDismiss = {}
        )
    }
}
