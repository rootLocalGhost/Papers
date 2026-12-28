package com.example.papers.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.papers.model.AccentPalette
import com.example.papers.model.FontPreset

/**
 * Root Material 3 Expressive theme for Papers.
 *
 * Performance note: This intentionally applies the resolved ColorScheme directly
 * instead of animating all 35 color tokens with animateColorAsState on every frame.
 */
@Composable
fun PapersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    blackMode: Boolean = false,
    dynamicColor: Boolean = false,
    accentPalette: AccentPalette = AccentPalette.LIME,
    fontPreset: FontPreset = FontPreset.GOOGLE_SANS_FLEX_ROUNDED,
    reducedMotion: Boolean = false,
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val resolvedColorScheme = remember(darkTheme, blackMode, dynamicColor, accentPalette, context) {
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val dynamic = if (darkTheme) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
                if (blackMode) {
                    dynamic.copy(
                        background = Color(0xFF000000),
                        surface = Color(0xFF000000),
                        surfaceContainerLowest = Color(0xFF000000),
                        surfaceContainerLow = Color(0xFF060606),
                        surfaceContainer = Color(0xFF0A0A0A),
                        surfaceContainerHigh = Color(0xFF141414),
                        surfaceContainerHighest = Color(0xFF1E1E1E),
                        outlineVariant = Color(0xFF262626)
                    )
                } else {
                    dynamic
                }
            }
            else -> paletteColorScheme(accentPalette, darkTheme, blackMode)
        }
    }

    val semanticColors = when {
        blackMode -> BlackSemanticColors
        darkTheme -> DarkSemanticColors
        else -> LightSemanticColors
    }

    val typography = remember(fontPreset) { buildTypography(fontPreset) }

    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalPapersSemanticColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = resolvedColorScheme,
            shapes = ExpressiveShapes,
            typography = typography,
            content = content
        )
    }
}
