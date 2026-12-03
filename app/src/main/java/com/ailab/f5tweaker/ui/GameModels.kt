package com.ailab.f5tweaker.ui

import androidx.compose.runtime.Immutable

/**
 * Per-package Android 15 GameManager override configuration (`cmd game`).
 */
@Immutable
data class GameAppConfig(
    val packageName: String,
    val mode: String = "standard",
    val fps: Int = 0,
    val downscale: String = "disable",
    val availableModes: Set<String> = emptySet()
)

private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z0-9._]+$")

fun isValidPackageName(pkg: String): Boolean = pkg.isNotEmpty() && PACKAGE_NAME_REGEX.matches(pkg)
