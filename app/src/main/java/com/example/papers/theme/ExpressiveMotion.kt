package com.example.papers.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.compositionLocalOf

val LocalReducedMotion = compositionLocalOf { false }
val LocalHapticsEnabled = compositionLocalOf { true }

/**
 * Official Material 3 Expressive Motion Spring Tokens (tokens.md).
 * - Spatial springs: position, bounds, scale, rotation, shape (damping 0.6–0.8 for expressive bounce).
 * - Effects springs: color, opacity (damping 1.0, never overshoots).
 * Supports reduced motion via [LocalReducedMotion] by falling back to snap/non-overshooting specs.
 */
object ExpressiveMotion {
    fun <T> defaultSpatialSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else spring(dampingRatio = 0.8f, stiffness = 380f)

    fun <T> fastSpatialSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else spring(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> slowSpatialSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else spring(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> defaultEffectsSpec(): SpringSpec<T> = spring(
        dampingRatio = 1.0f,
        stiffness = 1600f
    )

    fun <T> fastEffectsSpec(): SpringSpec<T> = spring(
        dampingRatio = 1.0f,
        stiffness = 3800f
    )

    fun <T> slowEffectsSpec(): SpringSpec<T> = spring(
        dampingRatio = 1.0f,
        stiffness = 800f
    )
}
