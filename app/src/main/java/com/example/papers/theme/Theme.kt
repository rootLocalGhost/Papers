package com.example.papers.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.papers.model.AccentPalette

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    val effectsSpec = ExpressiveMotion.defaultEffectsSpec<Color>()
    return target.copy(
        primary = animateColorAsState(target.primary, effectsSpec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, effectsSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, effectsSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, effectsSpec, label = "onPrimaryContainer").value,
        inversePrimary = animateColorAsState(target.inversePrimary, effectsSpec, label = "inversePrimary").value,
        secondary = animateColorAsState(target.secondary, effectsSpec, label = "secondary").value,
        onSecondary = animateColorAsState(target.onSecondary, effectsSpec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(target.secondaryContainer, effectsSpec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(target.onSecondaryContainer, effectsSpec, label = "onSecondaryContainer").value,
        tertiary = animateColorAsState(target.tertiary, effectsSpec, label = "tertiary").value,
        onTertiary = animateColorAsState(target.onTertiary, effectsSpec, label = "onTertiary").value,
        tertiaryContainer = animateColorAsState(target.tertiaryContainer, effectsSpec, label = "tertiaryContainer").value,
        onTertiaryContainer = animateColorAsState(target.onTertiaryContainer, effectsSpec, label = "onTertiaryContainer").value,
        background = animateColorAsState(target.background, effectsSpec, label = "background").value,
        onBackground = animateColorAsState(target.onBackground, effectsSpec, label = "onBackground").value,
        surface = animateColorAsState(target.surface, effectsSpec, label = "surface").value,
        onSurface = animateColorAsState(target.onSurface, effectsSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, effectsSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, effectsSpec, label = "onSurfaceVariant").value,
        surfaceTint = animateColorAsState(target.surfaceTint, effectsSpec, label = "surfaceTint").value,
        inverseSurface = animateColorAsState(target.inverseSurface, effectsSpec, label = "inverseSurface").value,
        inverseOnSurface = animateColorAsState(target.inverseOnSurface, effectsSpec, label = "inverseOnSurface").value,
        error = animateColorAsState(target.error, effectsSpec, label = "error").value,
        onError = animateColorAsState(target.onError, effectsSpec, label = "onError").value,
        errorContainer = animateColorAsState(target.errorContainer, effectsSpec, label = "errorContainer").value,
        onErrorContainer = animateColorAsState(target.onErrorContainer, effectsSpec, label = "onErrorContainer").value,
        outline = animateColorAsState(target.outline, effectsSpec, label = "outline").value,
        outlineVariant = animateColorAsState(target.outlineVariant, effectsSpec, label = "outlineVariant").value,
        scrim = animateColorAsState(target.scrim, effectsSpec, label = "scrim").value,
        surfaceContainerLowest = animateColorAsState(target.surfaceContainerLowest, effectsSpec, label = "surfaceContainerLowest").value,
        surfaceContainerLow = animateColorAsState(target.surfaceContainerLow, effectsSpec, label = "surfaceContainerLow").value,
        surfaceContainer = animateColorAsState(target.surfaceContainer, effectsSpec, label = "surfaceContainer").value,
        surfaceContainerHigh = animateColorAsState(target.surfaceContainerHigh, effectsSpec, label = "surfaceContainerHigh").value,
        surfaceContainerHighest = animateColorAsState(target.surfaceContainerHighest, effectsSpec, label = "surfaceContainerHighest").value
    )
}

@Composable
fun PapersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    accentPalette: AccentPalette = AccentPalette.INDIGO,
    reducedMotion: Boolean = false,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val targetColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> paletteColorScheme(accentPalette, darkTheme)
    }

    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        LocalHapticsEnabled provides hapticsEnabled
    ) {
        MaterialTheme(
            colorScheme = animateColorScheme(targetColorScheme),
            shapes = ExpressiveShapes,
            typography = Typography,
            content = content
        )
    }
}
