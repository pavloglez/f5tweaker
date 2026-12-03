package com.ailab.f5tweaker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ailab.f5tweaker.theme.TeOsShapes
import com.ailab.f5tweaker.theme.TeOsTheme

/**
 * Structural alert banner matching TE-OS `components/alert.html`.
 */
@Composable
fun TeOsAlertBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    isError: Boolean = true,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    val containerColor = if (isError) scheme.errorContainer else scheme.surfaceContainerLow
    val borderColor = if (isError) scheme.error else scheme.outlineVariant
    val titleColor = if (isError) scheme.onErrorContainer else scheme.onSurface
    val bodyColor = if (isError) scheme.onErrorContainer.copy(alpha = 0.88f) else ext.textSecondary
    val iconColor = if (isError) scheme.error else ext.warning

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(TeOsShapes.Default)
            .background(containerColor)
            .border(1.dp, borderColor, TeOsShapes.Default)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
        }

        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = bodyColor
        )

        if (actionLabel != null && onActionClick != null) {
            TeOsKeycapButton(
                text = actionLabel,
                onClick = onActionClick,
                variant = TeOsKeycapVariant.Primary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Architectural alert modal matching TE-OS `components/modal.html`.
 */
@Composable
fun TeOsAlertDialog(
    title: String,
    body: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val ext = TeOsTheme.colors

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TeOsShapes.Md)
                .background(
                    if (ext.isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest
                )
                .border(1.dp, scheme.outlineVariant, TeOsShapes.Md)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = if (isDestructive) scheme.error else ext.warning,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface
                )
            }

            TeOsHairlineDivider()

            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
                modifier = Modifier.padding(20.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (ext.isDark) scheme.surfaceContainer else scheme.surfaceContainerLow)
            ) {
                TeOsHairlineDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeOsKeycapButton(
                        text = dismissLabel,
                        onClick = onDismiss,
                        variant = TeOsKeycapVariant.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                    TeOsKeycapButton(
                        text = confirmLabel,
                        onClick = onConfirm,
                        variant = if (isDestructive) TeOsKeycapVariant.Destructive else TeOsKeycapVariant.Primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
