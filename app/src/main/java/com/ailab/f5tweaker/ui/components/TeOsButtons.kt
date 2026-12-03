package com.ailab.f5tweaker.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ailab.f5tweaker.theme.TeNeutral10
import com.ailab.f5tweaker.theme.TeOsCornerRadius
import com.ailab.f5tweaker.theme.TeOsMotion
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme
import com.ailab.f5tweaker.theme.performTeOsDetent

enum class TeOsKeycapVariant {
    Primary,
    Secondary,
    Tertiary,
    Destructive,
    Warning
}

@Immutable
internal data class KeycapPalette(
    val faceColor: Color,
    val contentColor: Color,
    val borderColor: Color,
    val lipColor: Color
)

@Composable
internal fun resolveKeycapPalette(
    variant: TeOsKeycapVariant,
    enabled: Boolean
): KeycapPalette {
    val ext = TeOsTheme.colors
    val scheme = MaterialTheme.colorScheme
    if (!enabled) {
        return KeycapPalette(
            faceColor = scheme.surfaceContainerHigh,
            contentColor = ext.textMuted,
            borderColor = scheme.outlineVariant,
            lipColor = scheme.outlineVariant
        )
    }

    return when (variant) {
        TeOsKeycapVariant.Primary -> KeycapPalette(
            faceColor = scheme.primary,
            contentColor = scheme.onPrimary,
            borderColor = scheme.primary,
            lipColor = ext.keycapPrimaryLip
        )
        TeOsKeycapVariant.Secondary -> KeycapPalette(
            faceColor = ext.keycapSurface,
            contentColor = scheme.onSurface,
            borderColor = ext.keycapBorder,
            lipColor = ext.keycapLip
        )
        TeOsKeycapVariant.Tertiary -> KeycapPalette(
            faceColor = ext.keycapTertiarySurface,
            contentColor = scheme.onSurface,
            borderColor = scheme.outlineVariant,
            lipColor = ext.keycapTertiaryLip
        )
        TeOsKeycapVariant.Destructive -> KeycapPalette(
            faceColor = scheme.error,
            contentColor = scheme.onError,
            borderColor = scheme.error,
            lipColor = ext.keycapErrorLip
        )
        TeOsKeycapVariant.Warning -> KeycapPalette(
            faceColor = ext.industrialYellow,
            contentColor = TeNeutral10,
            borderColor = ext.warning,
            lipColor = ext.keycapWarningLip
        )
    }
}

/**
 * 3D tactile keycap button with a 1.dp machined bevel and solid 4.dp bottom lip
 * that physically depresses 3.dp over 90ms on press.
 */
@Composable
fun TeOsKeycapButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: TeOsKeycapVariant = TeOsKeycapVariant.Primary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    minHeight: Dp = 44.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val palette = resolveKeycapPalette(variant = variant, enabled = enabled)

    val lipHeight = if (enabled) 4.dp else 2.dp
    val pressOffset by animateDpAsState(
        targetValue = if (enabled && isPressed) 3.dp else 0.dp,
        animationSpec = tween(
            durationMillis = TeOsMotion.MicroFeedbackDurationMs,
            easing = TeOsMotion.MicroFeedbackEasing
        ),
        label = "keycapPressOffset"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight + lipHeight)
            .padding(bottom = lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    view.performTeOsDetent()
                    onClick()
                }
            )
    ) {
        // Extruded 3D bottom lip anchored below the keycap face
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(TeOsShapes.Default)
                .background(palette.lipColor)
        )

        // Tactile keycap face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .offset(y = pressOffset)
                .clip(TeOsShapes.Default)
                .background(palette.faceColor)
                .border(1.dp, palette.borderColor, TeOsShapes.Default)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = TeOsTheme.mono.monoButton,
                color = palette.contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Square 3D tactile icon keycap for compact toolbar actions.
 */
@Composable
fun TeOsIconKeycap(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: TeOsKeycapVariant = TeOsKeycapVariant.Secondary,
    enabled: Boolean = true,
    size: Dp = 44.dp
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val palette = resolveKeycapPalette(variant = variant, enabled = enabled)

    val lipHeight = if (enabled) 3.dp else 2.dp
    val pressOffset by animateDpAsState(
        targetValue = if (enabled && isPressed) 2.dp else 0.dp,
        animationSpec = tween(
            durationMillis = TeOsMotion.MicroFeedbackDurationMs,
            easing = TeOsMotion.MicroFeedbackEasing
        ),
        label = "iconKeycapPressOffset"
    )
    val shape = TeOsShapes.Default

    Box(
        modifier = modifier
            .size(width = size, height = size + lipHeight)
            .padding(bottom = lipHeight)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    view.performTeOsDetent()
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(palette.lipColor)
        )

        Box(
            modifier = Modifier
                .size(size)
                .offset(y = pressOffset)
                .clip(shape)
                .background(palette.faceColor)
                .border(1.dp, palette.borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Selectable 3D keycap card used in multi-column preset grids.
 */
@Composable
fun TeOsSelectableKeycapCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val ext = TeOsTheme.colors
    val scheme = MaterialTheme.colorScheme

    val lipHeight = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = when {
            isPressed -> 3.dp
            selected -> 1.dp
            else -> 0.dp
        },
        animationSpec = tween(
            durationMillis = TeOsMotion.MicroFeedbackDurationMs,
            easing = TeOsMotion.MicroFeedbackEasing
        ),
        label = "cardKeycapOffset"
    )

    val faceColor = if (selected) {
        if (ext.isDark) scheme.surfaceContainerHigh else scheme.surfaceContainerLowest
    } else {
        if (ext.isDark) scheme.surfaceContainer else scheme.surfaceContainerLow
    }
    val borderColor = if (selected) accentColor else scheme.outlineVariant
    val lipColor = if (selected) {
        accentColor.copy(alpha = if (ext.isDark) 0.55f else 0.7f)
    } else {
        ext.keycapTertiaryLip
    }

    Box(
        modifier = modifier
            .padding(bottom = lipHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    view.performTeOsDetent()
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(TeOsShapes.Default)
                .background(lipColor)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(TeOsShapes.Default)
                .background(faceColor)
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = TeOsShapes.Default
                )
                .padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
