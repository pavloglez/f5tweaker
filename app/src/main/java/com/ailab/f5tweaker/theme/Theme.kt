package com.ailab.f5tweaker.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class TeOsExtendedColors(
    val isDark: Boolean,
    val signalOrange: Color,
    val signalBlue: Color,
    val industrialYellow: Color,
    val success: Color,
    val warning: Color,
    val info: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconWellContainer: Color,
    val keycapSurface: Color,
    val keycapSurfacePressed: Color,
    val keycapBorder: Color,
    val keycapLip: Color,
    val keycapTertiarySurface: Color,
    val keycapTertiaryLip: Color,
    val keycapPrimaryLip: Color,
    val keycapErrorLip: Color,
    val keycapWarningLip: Color,
    val oledSurface: Color,
    val oledOnSurface: Color,
    val oledOutline: Color,
    val oledPrimary: Color,
    val oledMuted: Color,
    val oledBarInactive: Color
)

private val LightTeOsExtendedColors = TeOsExtendedColors(
    isDark = false,
    signalOrange = TeSignalOrange,
    signalBlue = TeSignalBlue,
    industrialYellow = TeIndustrialYellow,
    success = TeSuccess,
    warning = TeWarning,
    info = TeInfo,
    textSecondary = TeNeutral30,
    textMuted = TeNeutral50,
    iconWellContainer = TeLightSurfaceContainer,
    keycapSurface = TeLightSurfaceContainerLowest,
    keycapSurfacePressed = TeLightSurfaceContainerLow,
    keycapBorder = TeLightOutline,
    keycapLip = TeKeycapLipNeutralLight,
    keycapTertiarySurface = TeLightSurfaceContainerLow,
    keycapTertiaryLip = TeKeycapLipTertiaryLight,
    keycapPrimaryLip = TeKeycapLipPrimary,
    keycapErrorLip = TeKeycapLipErrorLight,
    keycapWarningLip = TeKeycapLipWarning,
    oledSurface = TeDarkSurface,
    oledOnSurface = TeDarkOnSurface,
    oledOutline = TeDarkOutlineVariant,
    oledPrimary = TeDarkPrimary,
    oledMuted = TeNeutral60,
    oledBarInactive = TeNeutral30
)

private val DarkTeOsExtendedColors = TeOsExtendedColors(
    isDark = true,
    signalOrange = TeSignalOrange,
    signalBlue = TeSignalBlue,
    industrialYellow = TeIndustrialYellow,
    success = TeSuccessDark,
    warning = TeWarning,
    info = TeDarkSecondary,
    textSecondary = TeNeutral80,
    textMuted = TeNeutral60,
    iconWellContainer = TeDarkSurfaceContainer,
    keycapSurface = TeDarkSurfaceContainerHigh,
    keycapSurfacePressed = TeDarkSurfaceContainerHighest,
    keycapBorder = TeDarkOutline,
    keycapLip = TeKeycapLipNeutralDark,
    keycapTertiarySurface = TeDarkSurfaceContainer,
    keycapTertiaryLip = TeKeycapLipNeutralDark,
    keycapPrimaryLip = TeKeycapLipPrimary,
    keycapErrorLip = TeKeycapLipErrorDark,
    keycapWarningLip = TeKeycapLipWarning,
    oledSurface = TeDarkSurface,
    oledOnSurface = TeDarkOnSurface,
    oledOutline = TeDarkOutlineVariant,
    oledPrimary = TeDarkPrimary,
    oledMuted = TeNeutral60,
    oledBarInactive = TeNeutral30
)

val LocalTeOsColors = staticCompositionLocalOf { LightTeOsExtendedColors }
val LocalTeOsMonoTypography = staticCompositionLocalOf { TeOsMonoTextStyles() }

private val DarkColorScheme = darkColorScheme(
    primary = TeDarkPrimary,
    onPrimary = TeDarkOnPrimary,
    primaryContainer = TeDarkPrimaryContainer,
    onPrimaryContainer = TeDarkOnPrimaryContainer,
    secondary = TeDarkSecondary,
    onSecondary = TeDarkOnSecondary,
    secondaryContainer = TeDarkSecondaryContainer,
    onSecondaryContainer = TeDarkOnSecondaryContainer,
    tertiary = TeDarkTertiary,
    onTertiary = TeDarkOnTertiary,
    tertiaryContainer = TeDarkTertiaryContainer,
    onTertiaryContainer = TeDarkOnTertiaryContainer,
    error = TeDarkError,
    onError = TeDarkOnError,
    errorContainer = TeDarkErrorContainer,
    onErrorContainer = TeDarkOnErrorContainer,
    background = TeDarkBackground,
    onBackground = TeDarkOnBackground,
    surface = TeDarkSurface,
    onSurface = TeDarkOnSurface,
    surfaceVariant = TeDarkSurfaceVariant,
    onSurfaceVariant = TeDarkOnSurfaceVariant,
    surfaceDim = TeDarkSurfaceDim,
    surfaceBright = TeDarkSurfaceBright,
    surfaceContainerLowest = TeDarkSurfaceContainerLowest,
    surfaceContainerLow = TeDarkSurfaceContainerLow,
    surfaceContainer = TeDarkSurfaceContainer,
    surfaceContainerHigh = TeDarkSurfaceContainerHigh,
    surfaceContainerHighest = TeDarkSurfaceContainerHighest,
    outline = TeDarkOutline,
    outlineVariant = TeDarkOutlineVariant,
    inverseSurface = TeDarkInverseSurface,
    inverseOnSurface = TeDarkInverseOnSurface,
    inversePrimary = TeDarkInversePrimary
)

private val LightColorScheme = lightColorScheme(
    primary = TeLightPrimary,
    onPrimary = TeLightOnPrimary,
    primaryContainer = TeLightPrimaryContainer,
    onPrimaryContainer = TeLightOnPrimaryContainer,
    secondary = TeLightSecondary,
    onSecondary = TeLightOnSecondary,
    secondaryContainer = TeLightSecondaryContainer,
    onSecondaryContainer = TeLightOnSecondaryContainer,
    tertiary = TeLightTertiary,
    onTertiary = TeLightOnTertiary,
    tertiaryContainer = TeLightTertiaryContainer,
    onTertiaryContainer = TeLightOnTertiaryContainer,
    error = TeLightError,
    onError = TeLightOnError,
    errorContainer = TeLightErrorContainer,
    onErrorContainer = TeLightOnErrorContainer,
    background = TeLightBackground,
    onBackground = TeLightOnBackground,
    surface = TeLightSurface,
    onSurface = TeLightOnSurface,
    surfaceVariant = TeLightSurfaceVariant,
    onSurfaceVariant = TeLightOnSurfaceVariant,
    surfaceDim = TeLightSurfaceDim,
    surfaceBright = TeLightSurfaceBright,
    surfaceContainerLowest = TeLightSurfaceContainerLowest,
    surfaceContainerLow = TeLightSurfaceContainerLow,
    surfaceContainer = TeLightSurfaceContainer,
    surfaceContainerHigh = TeLightSurfaceContainerHigh,
    surfaceContainerHighest = TeLightSurfaceContainerHighest,
    outline = TeLightOutline,
    outlineVariant = TeLightOutlineVariant,
    inverseSurface = TeLightInverseSurface,
    inverseOnSurface = TeLightInverseOnSurface,
    inversePrimary = TeLightInversePrimary
)

object TeOsTheme {
    val colors: TeOsExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTeOsColors.current

    val mono: TeOsMonoTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalTeOsMonoTypography.current
}

@Composable
fun F5TweakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkTeOsExtendedColors else LightTeOsExtendedColors
    val monoStyles = TeOsMonoTextStyles()

    CompositionLocalProvider(
        LocalTeOsColors provides extendedColors,
        LocalTeOsMonoTypography provides monoStyles
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TeOsTypography,
            shapes = TeOsShapes.MaterialShapes,
            content = content
        )
    }
}
