package com.example.papers.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.papers.model.AccentPalette

/**
 * Extended semantic tokens for Papers (Signature Lime design system).
 */
@Immutable
data class PapersSemanticColors(
    val bgCanvas: Color,
    val bgSurface: Color,
    val bgElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val limeAccent: Color,
    val limeHover: Color,
    val limeText: Color,
    val limeSoft: Color,
    val onLime: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

val LightSemanticColors = PapersSemanticColors(
    bgCanvas = Color(0xFFF7F9F4),
    bgSurface = Color(0xFFFFFFFF),
    bgElevated = Color(0xFFEFF4E8),
    border = Color(0xFFD8E2CA),
    textPrimary = Color(0xFF141F0D),
    textSecondary = Color(0xFF4A5A3E),
    limeAccent = Color(0xFFB8F229),
    limeHover = Color(0xFFA3E018),
    limeText = Color(0xFF3B6300),
    limeSoft = Color(0xFFE9F9C6),
    onLime = Color(0xFF141F0D),
    success = Color(0xFF1E7E34),
    warning = Color(0xFFB45309),
    danger = Color(0xFFC62828)
)

val DarkSemanticColors = PapersSemanticColors(
    bgCanvas = Color(0xFF0D110A),
    bgSurface = Color(0xFF151C10),
    bgElevated = Color(0xFF1F2918),
    border = Color(0xFF2C3B22),
    textPrimary = Color(0xFFF1F6EA),
    textSecondary = Color(0xFF9DB08E),
    limeAccent = Color(0xFFC3FF38),
    limeHover = Color(0xFFD2FF66),
    limeText = Color(0xFFC3FF38),
    limeSoft = Color(0xFF253614),
    onLime = Color(0xFF0D110A),
    success = Color(0xFF5CE07B),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFFF6B6B)
)

val BlackSemanticColors = PapersSemanticColors(
    bgCanvas = Color(0xFF000000),
    bgSurface = Color(0xFF0A0A0A),
    bgElevated = Color(0xFF141414),
    border = Color(0xFF262626),
    textPrimary = Color(0xFFF5F5F5),
    textSecondary = Color(0xFFA3A3A3),
    limeAccent = Color(0xFFC3FF38),
    limeHover = Color(0xFFD2FF66),
    limeText = Color(0xFFC3FF38),
    limeSoft = Color(0xFF1A240E),
    onLime = Color(0xFF000000),
    success = Color(0xFF5CE07B),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFFF6B6B)
)

val LocalPapersSemanticColors = staticCompositionLocalOf { LightSemanticColors }

// =============================================================================
// 1. Signature Lime (Default Palette) — Light / Dark / Black (AMOLED)
// =============================================================================
val LimeLightColorScheme = lightColorScheme(
    primary = Color(0xFFB8F229),
    onPrimary = Color(0xFF141F0D),
    primaryContainer = Color(0xFFE9F9C6),
    onPrimaryContainer = Color(0xFF141F0D),
    inversePrimary = Color(0xFFC3FF38),
    secondary = Color(0xFF3B6300),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFF4E8),
    onSecondaryContainer = Color(0xFF141F0D),
    tertiary = Color(0xFF1E7E34),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD9F5DF),
    onTertiaryContainer = Color(0xFF0B2F14),
    background = Color(0xFFF7F9F4),
    onBackground = Color(0xFF141F0D),
    surface = Color(0xFFF7F9F4),
    onSurface = Color(0xFF141F0D),
    surfaceVariant = Color(0xFFEFF4E8),
    onSurfaceVariant = Color(0xFF4A5A3E),
    outline = Color(0xFF7B8C6C),
    outlineVariant = Color(0xFFD8E2CA),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F6EE),
    surfaceContainer = Color(0xFFEFF4E8),
    surfaceContainerHigh = Color(0xFFE6EDDC),
    surfaceContainerHighest = Color(0xFFDDE6D0)
)

val LimeDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC3FF38),
    onPrimary = Color(0xFF0D110A),
    primaryContainer = Color(0xFF253614),
    onPrimaryContainer = Color(0xFFC3FF38),
    inversePrimary = Color(0xFF3B6300),
    secondary = Color(0xFF9DB08E),
    onSecondary = Color(0xFF0D110A),
    secondaryContainer = Color(0xFF1F2918),
    onSecondaryContainer = Color(0xFFF1F6EA),
    tertiary = Color(0xFF5CE07B),
    onTertiary = Color(0xFF07210D),
    tertiaryContainer = Color(0xFF12381C),
    onTertiaryContainer = Color(0xFFB5F5C4),
    background = Color(0xFF0D110A),
    onBackground = Color(0xFFF1F6EA),
    surface = Color(0xFF0D110A),
    onSurface = Color(0xFFF1F6EA),
    surfaceVariant = Color(0xFF1F2918),
    onSurfaceVariant = Color(0xFF9DB08E),
    outline = Color(0xFF4C5E3F),
    outlineVariant = Color(0xFF2C3B22),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2D0000),
    errorContainer = Color(0xFF521313),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = Color(0xFF090C07),
    surfaceContainerLow = Color(0xFF11160D),
    surfaceContainer = Color(0xFF151C10),
    surfaceContainerHigh = Color(0xFF1F2918),
    surfaceContainerHighest = Color(0xFF283520)
)

val LimeBlackColorScheme = darkColorScheme(
    primary = Color(0xFFC3FF38),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A240E),
    onPrimaryContainer = Color(0xFFC3FF38),
    inversePrimary = Color(0xFF3B6300),
    secondary = Color(0xFFA3A3A3),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF141414),
    onSecondaryContainer = Color(0xFFF5F5F5),
    tertiary = Color(0xFF5CE07B),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF0F2615),
    onTertiaryContainer = Color(0xFFB5F5C4),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF141414),
    onSurfaceVariant = Color(0xFFA3A3A3),
    outline = Color(0xFF4D4D4D),
    outlineVariant = Color(0xFF262626),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFF3B0D0D),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF060606),
    surfaceContainer = Color(0xFF0A0A0A),
    surfaceContainerHigh = Color(0xFF141414),
    surfaceContainerHighest = Color(0xFF1E1E1E)
)

// =============================================================================
// 2. Indigo Violet
// =============================================================================
val IndigoLightColorScheme = lightColorScheme(
    primary = Color(0xFF4F378B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF3EDF7),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0E9)
)

val IndigoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B)
)

// =============================================================================
// 3. Ocean Teal
// =============================================================================
val TealLightColorScheme = lightColorScheme(
    primary = Color(0xFF006874),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF97F0FF),
    onPrimaryContainer = Color(0xFF001F24),
    secondary = Color(0xFF4A6267),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE7EC),
    onSecondaryContainer = Color(0xFF051F23),
    tertiary = Color(0xFF525E7D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDAE2FF),
    onTertiaryContainer = Color(0xFF0E1B37),
    surface = Color(0xFFF5FAFB),
    onSurface = Color(0xFF171D1E),
    surfaceVariant = Color(0xFFDBE4E6),
    onSurfaceVariant = Color(0xFF3F484A),
    outline = Color(0xFF6F797B),
    outlineVariant = Color(0xFFBFC8CA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5F6),
    surfaceContainer = Color(0xFFE9EFF0),
    surfaceContainerHigh = Color(0xFFE3E9EA),
    surfaceContainerHighest = Color(0xFFDDE4E5)
)

val TealDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4FD8EB),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF004F58),
    onPrimaryContainer = Color(0xFF97F0FF),
    secondary = Color(0xFFB1CBD0),
    onSecondary = Color(0xFF1C3438),
    secondaryContainer = Color(0xFF334B4F),
    onSecondaryContainer = Color(0xFFCDE7EC),
    tertiary = Color(0xFFBAC6EA),
    onTertiary = Color(0xFF24304D),
    tertiaryContainer = Color(0xFF3B4664),
    onTertiaryContainer = Color(0xFFDAE2FF),
    surface = Color(0xFF0E1415),
    onSurface = Color(0xFFDDE4E5),
    surfaceVariant = Color(0xFF3F484A),
    onSurfaceVariant = Color(0xFFBFC8CA),
    outline = Color(0xFF899294),
    outlineVariant = Color(0xFF3F484A),
    surfaceContainerLowest = Color(0xFF090F10),
    surfaceContainerLow = Color(0xFF171D1E),
    surfaceContainer = Color(0xFF1B2122),
    surfaceContainerHigh = Color(0xFF252B2C),
    surfaceContainerHighest = Color(0xFF303637)
)

// =============================================================================
// 4. Forest Emerald
// =============================================================================
val EmeraldLightColorScheme = lightColorScheme(
    primary = Color(0xFF2B6B46),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFAEF2C4),
    onPrimaryContainer = Color(0xFF002111),
    secondary = Color(0xFF4E6355),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D6),
    onSecondaryContainer = Color(0xFF0C1F14),
    tertiary = Color(0xFF3C6472),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBFE9FA),
    onTertiaryContainer = Color(0xFF001F28),
    surface = Color(0xFFF6FBF5),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDDE5DC),
    onSurfaceVariant = Color(0xFF414942),
    outline = Color(0xFF717972),
    outlineVariant = Color(0xFFC1C9C0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EF),
    surfaceContainer = Color(0xFFEAFFEA),
    surfaceContainerHigh = Color(0xFFE5EAE4),
    surfaceContainerHighest = Color(0xFFDFE4DE)
)

val EmeraldDarkColorScheme = darkColorScheme(
    primary = Color(0xFF93D6A9),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0C5230),
    onPrimaryContainer = Color(0xFFAEF2C4),
    secondary = Color(0xFFB5CCBA),
    onSecondary = Color(0xFF213528),
    secondaryContainer = Color(0xFF374B3E),
    onSecondaryContainer = Color(0xFFD1E8D6),
    tertiary = Color(0xFFA3CDDE),
    onTertiary = Color(0xFF053542),
    tertiaryContainer = Color(0xFF234C5A),
    onTertiaryContainer = Color(0xFFBFE9FA),
    surface = Color(0xFF101511),
    onSurface = Color(0xFFDFE4DE),
    surfaceVariant = Color(0xFF414942),
    onSurfaceVariant = Color(0xFFC1C9C0),
    outline = Color(0xFF8B938B),
    outlineVariant = Color(0xFF414942),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF181D19),
    surfaceContainer = Color(0xFF1C211D),
    surfaceContainerHigh = Color(0xFF262B27),
    surfaceContainerHighest = Color(0xFF313632)
)

// =============================================================================
// 5. Terracotta Coral
// =============================================================================
val CoralLightColorScheme = lightColorScheme(
    primary = Color(0xFF9C4234),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD4),
    onPrimaryContainer = Color(0xFF400200),
    secondary = Color(0xFF775651),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDAD4),
    onSecondaryContainer = Color(0xFF2C1512),
    tertiary = Color(0xFF705C2E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFCDFA6),
    onTertiaryContainer = Color(0xFF251A00),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF231917),
    surfaceVariant = Color(0xFFF5DDD9),
    onSurfaceVariant = Color(0xFF534340),
    outline = Color(0xFF857370),
    outlineVariant = Color(0xFFD8C2BE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0EE),
    surfaceContainer = Color(0xFFFCEAE7),
    surfaceContainerHigh = Color(0xFFF6E4E1),
    surfaceContainerHighest = Color(0xFFF0DFDC)
)

val CoralDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4A8),
    onPrimary = Color(0xFF5F140B),
    primaryContainer = Color(0xFF7D2B1F),
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = Color(0xFFE7BDB6),
    onSecondary = Color(0xFF442925),
    secondaryContainer = Color(0xFF5D3F3A),
    onSecondaryContainer = Color(0xFFFFDAD4),
    tertiary = Color(0xFFDFC38C),
    onTertiary = Color(0xFF3E2E04),
    tertiaryContainer = Color(0xFF574419),
    onTertiaryContainer = Color(0xFFFCDFA6),
    surface = Color(0xFF1A1110),
    onSurface = Color(0xFFF0DFDC),
    surfaceVariant = Color(0xFF534340),
    onSurfaceVariant = Color(0xFFD8C2BE),
    outline = Color(0xFFA08C89),
    outlineVariant = Color(0xFF534340),
    surfaceContainerLowest = Color(0xFF140C0B),
    surfaceContainerLow = Color(0xFF231917),
    surfaceContainer = Color(0xFF271D1B),
    surfaceContainerHigh = Color(0xFF322826),
    surfaceContainerHighest = Color(0xFF3D3230)
)

fun paletteColorScheme(
    palette: AccentPalette,
    darkTheme: Boolean,
    blackMode: Boolean = false
): ColorScheme {
    val base = when (palette) {
        AccentPalette.LIME -> when {
            blackMode -> LimeBlackColorScheme
            darkTheme -> LimeDarkColorScheme
            else -> LimeLightColorScheme
        }
        AccentPalette.INDIGO -> if (darkTheme) IndigoDarkColorScheme else IndigoLightColorScheme
        AccentPalette.TEAL -> if (darkTheme) TealDarkColorScheme else TealLightColorScheme
        AccentPalette.EMERALD -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        AccentPalette.CORAL -> if (darkTheme) CoralDarkColorScheme else CoralLightColorScheme
    }
    return if (blackMode && palette != AccentPalette.LIME) {
        base.copy(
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
        base
    }
}
