package com.ailab.f5tweaker.theme

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut

object TeOsMotion {
    const val MicroFeedbackDurationMs = 90
    val MicroFeedbackEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    const val StateChangeDurationMs = 140
    val StateChangeEasing = EaseOut

    const val SurfaceEnterDurationMs = 220
    val SurfaceEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    const val SurfaceExitDurationMs = 150
    val SurfaceExitEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
}

fun View.performTeOsDetent() {
    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
}
