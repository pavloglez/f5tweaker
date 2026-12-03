package com.ailab.f5tweaker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme

/**
 * Primary structural container card using 6.dp corners, 1.dp hairline border,
 * and stepped solid anodized/obsidian surfaces with zero drop shadows.
 */
@Composable
fun TeOsPanelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = if (TeOsTheme.colors.isDark) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    },
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(TeOsShapes.Default)
            .background(containerColor)
            .border(1.dp, borderColor, TeOsShapes.Default),
        content = content
    )
}

/**
 * Full-bleed 1.dp hairline structural divider matching TE-OS grid brutalism.
 */
@Composable
fun TeOsHairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = color
    )
}

/**
 * Indexed uppercase monospace section header with bottom hairline rule.
 */
@Composable
fun TeOsSectionHeader(
    index: String,
    title: String,
    modifier: Modifier = Modifier,
    metadata: String? = null
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$index · $title",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (metadata != null) {
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    maxLines = 1
                )
            }
        }
        TeOsHairlineDivider()
    }
}

@Composable
fun TeOsSectionFooter(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = TeOsTheme.colors.textMuted,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun TeOsLedDot(
    color: Color,
    size: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Crisp 2.dp-radius technical status badge with a hardware LED dot and uppercase mono label.
 */
@Composable
fun TeOsStatusBadge(
    text: String,
    ledColor: Color,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val bgColor = if (isError) scheme.errorContainer else scheme.surfaceContainerLow
    val borderColor = if (isError) scheme.error else scheme.outlineVariant
    val textColor = if (isError) scheme.onErrorContainer else scheme.onSurface

    Row(
        modifier = modifier
            .clip(TeOsShapes.Xs)
            .background(bgColor)
            .border(1.dp, borderColor, TeOsShapes.Xs)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TeOsLedDot(color = ledColor, size = 6.dp)
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Recessed 4.dp-radius machined square well housing a 20.dp outlined symbol.
 */
@Composable
fun TeOsIconWell(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(TeOsShapes.Sm)
            .background(ext.iconWellContainer)
            .border(
                width = 1.dp,
                color = if (isActive) tint.copy(alpha = 0.55f) else scheme.outlineVariant,
                shape = TeOsShapes.Sm
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
