package com.ailab.f5tweaker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ailab.f5tweaker.shizuku.HardwareTelemetry
import com.ailab.f5tweaker.theme.F5TweakerTheme
import com.ailab.f5tweaker.theme.TeOsMotion
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme
import com.ailab.f5tweaker.theme.TeSuccessDark
import com.ailab.f5tweaker.theme.performTeOsDetent
import java.util.Locale

/**
 * Always-dark OLED telemetry monitor card adapted from TE-OS Field Companion (Mobile).
 * Displays active profile, display refresh readout, enabled toggle ratio, live hardware
 * telemetry (CPU prime ceiling, GPU load, thermals, RAM), and a 6-bar hardware meter.
 */
@Composable
fun TeOsOledMonitorCard(
    masterProfile: String,
    refreshRateProfile: String,
    enabledToggleCount: Int,
    totalToggleCount: Int,
    modifier: Modifier = Modifier,
    telemetry: HardwareTelemetry = HardwareTelemetry(),
    isLiveTelemetryEnabled: Boolean = true,
    onToggleLiveTelemetry: () -> Unit = {}
) {
    val ext = TeOsTheme.colors
    val view = LocalView.current

    val targetHz = when (refreshRateProfile) {
        "Performance" -> "120 HZ"
        "Battery" -> "60 HZ"
        else -> "90 HZ"
    }
    val liveHzPrefix = telemetry.activeRefreshHz?.let { "${it} HZ" } ?: targetHz

    val activeBars = if (telemetry.hasLiveReadings) {
        telemetry.loadMeterLevel
    } else {
        when (masterProfile) {
            "Battery" -> 2
            "Balanced" -> 4
            "Performance" -> 6
            else -> 3
        }
    }

    val profileAccent = when (masterProfile) {
        "Battery" -> TeSuccessDark
        "Balanced" -> ext.signalBlue
        "Performance" -> ext.signalOrange
        else -> ext.industrialYellow
    }

    val barHeights = listOf(14.dp, 22.dp, 30.dp, 24.dp, 34.dp, 40.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(TeOsShapes.Default)
            .background(ext.oledSurface)
            .border(1.dp, ext.oledOutline, TeOsShapes.Default)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TeOsLedDot(color = profileAccent, size = 6.dp)
                        Text(
                            text = "MASTER TELEMETRY",
                            style = TeOsTheme.mono.monoSm.copy(fontWeight = FontWeight.Medium),
                            color = ext.oledPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(TeOsShapes.Xs)
                            .background(ext.oledBarInactive.copy(alpha = 0.45f))
                            .border(1.dp, ext.oledOutline, TeOsShapes.Xs)
                            .clickable(
                                role = Role.Button,
                                onClick = {
                                    view.performTeOsDetent()
                                    onToggleLiveTelemetry()
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TeOsLedDot(
                            color = if (isLiveTelemetryEnabled) TeSuccessDark else ext.industrialYellow,
                            size = 5.dp
                        )
                        Text(
                            text = if (isLiveTelemetryEnabled) "LIVE" else "PAUSED",
                            style = TeOsTheme.mono.monoSm,
                            color = ext.oledOnSurface
                        )
                    }
                }

                Text(
                    text = masterProfile.uppercase(),
                    style = TeOsTheme.mono.oledValue,
                    color = ext.oledOnSurface
                )

                val formattedEnabled = enabledToggleCount.toString().padStart(2, '0')
                val formattedTotal = totalToggleCount.toString().padStart(2, '0')
                Text(
                    text = "$liveHzPrefix · $formattedEnabled/$formattedTotal TOGGLES ON",
                    style = TeOsTheme.mono.monoSm,
                    color = ext.oledMuted
                )
            }

            // 6-bar vertical hardware output meter
            Row(
                modifier = Modifier.height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                barHeights.forEachIndexed { index, barHeight ->
                    val isLit = index < activeBars
                    val targetColor = when {
                        !isLit -> ext.oledBarInactive
                        index == 5 -> ext.signalOrange
                        index == 4 -> ext.oledOnSurface
                        else -> profileAccent
                    }
                    val barColor by animateColorAsState(
                        targetValue = targetColor,
                        animationSpec = tween(
                            durationMillis = TeOsMotion.StateChangeDurationMs,
                            easing = TeOsMotion.StateChangeEasing
                        ),
                        label = "oledMeterBar$index"
                    )
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(barHeight)
                            .clip(TeOsShapes.Xs)
                            .background(barColor)
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = ext.oledOutline
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val cpuCur = telemetry.cpuPrimeMhz?.toString() ?: "--"
                val cpuMax = telemetry.cpuPrimeMaxMhz?.toString() ?: "--"
                val cpuLabel = if (telemetry.isPrimeThrottled) "CPU PRIME · CAP" else "CPU PRIME"
                val cpuAccent = when {
                    telemetry.isPrimeThrottled -> ext.industrialYellow
                    telemetry.cpuPrimeMaxMhz != null -> TeSuccessDark
                    else -> ext.oledMuted
                }
                OledMetricCell(
                    label = cpuLabel,
                    value = "$cpuCur / $cpuMax MHZ",
                    ledColor = cpuAccent,
                    modifier = Modifier.weight(1f)
                )

                val gpuLoad = telemetry.gpuLoadPercent?.let { "$it%" } ?: "--%"
                val gpuTemp = telemetry.gpuTempC?.let { "${it.toInt()}°C" } ?: "--°C"
                OledMetricCell(
                    label = "ADRENO GPU",
                    value = "$gpuLoad · $gpuTemp",
                    ledColor = ext.signalBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val cpuTemp = telemetry.cpuTempC?.let { "${it.toInt()}°C" } ?: "--°C"
                val batTemp = telemetry.batteryTempC?.let { "${it.toInt()}°C" } ?: "--°C"
                val thermalLed = when {
                    telemetry.thermalStatus >= 3 -> ext.signalOrange
                    telemetry.thermalStatus in 1..2 -> ext.industrialYellow
                    else -> TeSuccessDark
                }
                OledMetricCell(
                    label = "THERMAL · ${telemetry.thermalLabel}",
                    value = "CPU $cpuTemp · BAT $batTemp",
                    ledColor = thermalLed,
                    modifier = Modifier.weight(1f)
                )

                val freeGb = telemetry.ramAvailableMb?.let {
                    String.format(Locale.US, "%.1f", it / 1024f)
                } ?: "--"
                val totalGb = telemetry.ramTotalMb?.let {
                    String.format(Locale.US, "%.1f", it / 1024f)
                } ?: "--"
                OledMetricCell(
                    label = "FREE MEMORY",
                    value = "$freeGb / $totalGb GB",
                    ledColor = ext.oledPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OledMetricCell(
    label: String,
    value: String,
    ledColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = TeOsTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            TeOsLedDot(color = ledColor, size = 5.dp)
            Text(
                text = label,
                style = TeOsTheme.mono.monoSm,
                color = ext.oledMuted,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = TeOsTheme.mono.monoMd.copy(fontWeight = FontWeight.Medium),
            color = ext.oledOnSurface,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, name = "OLED Monitor Light")
@Composable
private fun PreviewOledMonitorLight() {
    F5TweakerTheme(darkTheme = false) {
        TeOsOledMonitorCard(
            masterProfile = "Performance",
            refreshRateProfile = "Performance",
            enabledToggleCount = 7,
            totalToggleCount = 13,
            telemetry = HardwareTelemetry(
                cpuPrimeMhz = 1881,
                cpuPrimeMaxMhz = 2592,
                cpuPrimeHardwareMaxMhz = 2918,
                gpuLoadPercent = 34,
                cpuTempC = 38.4f,
                gpuTempC = 35.2f,
                batteryTempC = 29.5f,
                ramAvailableMb = 5320,
                ramTotalMb = 11160,
                activeRefreshHz = 120
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "OLED Monitor Dark")
@Composable
private fun PreviewOledMonitorDark() {
    F5TweakerTheme(darkTheme = true) {
        TeOsOledMonitorCard(
            masterProfile = "Balanced",
            refreshRateProfile = "Balanced",
            enabledToggleCount = 4,
            totalToggleCount = 13,
            isLiveTelemetryEnabled = false,
            modifier = Modifier.padding(16.dp)
        )
    }
}
