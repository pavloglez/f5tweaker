package com.ailab.f5tweaker.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object TeOsCornerRadius {
    val None = 0.dp
    val Xs = 2.dp
    val Sm = 4.dp
    val Default = 6.dp
    val Md = 8.dp
    val Lg = 12.dp
}

object TeOsShapes {
    val None = RoundedCornerShape(TeOsCornerRadius.None)
    val Xs = RoundedCornerShape(TeOsCornerRadius.Xs)
    val Sm = RoundedCornerShape(TeOsCornerRadius.Sm)
    val Default = RoundedCornerShape(TeOsCornerRadius.Default)
    val Md = RoundedCornerShape(TeOsCornerRadius.Md)
    val Lg = RoundedCornerShape(TeOsCornerRadius.Lg)

    val MaterialShapes = Shapes(
        extraSmall = Xs,
        small = Sm,
        medium = Default,
        large = Md,
        extraLarge = Lg
    )
}
