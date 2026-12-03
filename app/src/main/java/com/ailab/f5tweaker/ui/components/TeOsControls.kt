package com.ailab.f5tweaker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailab.f5tweaker.theme.TeOsMotion
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme
import com.ailab.f5tweaker.theme.performTeOsDetent

/**
 * TE-OS recessed track segmented selector where the active option rises
 * as a 4.dp-radius 3D tactile keycap with a 3.dp lip.
 */
@Composable
fun TeOsSegmentedControl(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    optionLabel: (String) -> String = { it }
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TeOsShapes.Default)
            .background(scheme.surfaceContainer)
            .border(1.dp, scheme.outlineVariant, TeOsShapes.Default)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val pressOffset by animateDpAsState(
                targetValue = if (isSelected && isPressed) 2.dp else 0.dp,
                animationSpec = tween(
                    durationMillis = TeOsMotion.MicroFeedbackDurationMs,
                    easing = TeOsMotion.MicroFeedbackEasing
                ),
                label = "segmentPressOffset"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 42.dp)
                    .padding(bottom = 3.dp)
                    .semantics { selected = isSelected }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = {
                            if (!isSelected) {
                                view.performTeOsDetent()
                                onOptionSelected(option)
                            }
                        }
                    )
            ) {
                if (isSelected) {
                    // 3D bottom lip for the active keycap segment
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                            .clip(TeOsShapes.Sm)
                            .background(ext.keycapLip)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 39.dp)
                        .offset(y = pressOffset)
                        .clip(TeOsShapes.Sm)
                        .background(if (isSelected) ext.keycapSurface else Color.Transparent)
                        .then(
                            if (isSelected) {
                                Modifier.border(1.dp, ext.keycapBorder, TeOsShapes.Sm)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(ext.signalOrange)
                        )
                    }
                    Text(
                        text = optionLabel(option),
                        style = TeOsTheme.mono.monoSm.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) scheme.onSurface else ext.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Machined rectangular rocker switch (52.dp x 30.dp housing inside a 48.dp touch target)
 * with a sliding beveled thumb and Signal Orange (or custom) active track.
 */
@Composable
fun TeOsHardwareSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = TeOsTheme.colors.signalOrange,
    enabled: Boolean = true
) {
    val view = LocalView.current
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> scheme.surfaceContainerHigh
            checked -> activeColor
            else -> scheme.surfaceContainerHighest
        },
        animationSpec = tween(
            durationMillis = TeOsMotion.StateChangeDurationMs,
            easing = TeOsMotion.StateChangeEasing
        ),
        label = "switchTrackColor"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> scheme.outlineVariant
            checked -> activeColor
            else -> scheme.outline
        },
        animationSpec = tween(
            durationMillis = TeOsMotion.StateChangeDurationMs,
            easing = TeOsMotion.StateChangeEasing
        ),
        label = "switchBorderColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = tween(
            durationMillis = TeOsMotion.StateChangeDurationMs,
            easing = TeOsMotion.StateChangeEasing
        ),
        label = "switchThumbOffset"
    )

    val thumbFaceColor = if (ext.isDark && !checked) {
        scheme.onSurface
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onClick = {
                    view.performTeOsDetent()
                    onCheckedChange(!checked)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(TeOsShapes.Sm)
                .background(trackColor)
                .border(1.dp, borderColor, TeOsShapes.Sm)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(TeOsShapes.Xs)
                    .background(thumbFaceColor)
                    .border(
                        width = 1.dp,
                        color = if (checked) activeColor.copy(alpha = 0.4f) else scheme.outlineVariant,
                        shape = TeOsShapes.Xs
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Machined vertical grip ridge on the switch slider
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .clip(TeOsShapes.Xs)
                        .background(
                            if (checked) activeColor.copy(alpha = 0.65f) else scheme.outlineVariant
                        )
                )
            }
        }
    }
}
