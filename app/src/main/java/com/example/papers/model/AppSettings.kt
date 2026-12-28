package com.example.papers.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode"),
    BLACK("Black Mode")
}

enum class AccentPalette(val label: String) {
    LIME("Signature Lime"),
    INDIGO("Indigo Violet"),
    TEAL("Ocean Teal"),
    EMERALD("Forest Emerald"),
    CORAL("Terracotta Coral")
}

enum class FontPreset(val label: String, val description: String) {
    GOOGLE_SANS_FLEX_ROUNDED(
        "Google Sans Flex Rounded",
        "Rounded expressive UI font (default)"
    ),
    PAPERS_CURATED(
        "Plus Jakarta Sans & Inter",
        "Editorial headings with Inter body and JetBrains Mono"
    ),
    SYSTEM(
        "System Font",
        "Use your device default typeface"
    )
}

enum class ViewerLayout(val label: String) {
    GRID("Grid"),
    LIST("List")
}

@Immutable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColors: Boolean = false,
    val accentPalette: AccentPalette = AccentPalette.LIME,
    val fontPreset: FontPreset = FontPreset.GOOGLE_SANS_FLEX_ROUNDED,
    val reducedMotion: Boolean = false,
    val hapticFeedback: Boolean = true,
    val showSplashScreen: Boolean = true,
    val defaultFormat: ImageFormat = ImageFormat.PNG,
    val defaultQuality: ExportQuality = ExportQuality.HIGH,
    val defaultJpegQuality: Int = 90,
    val defaultScalePercent: Int = 100,
    val defaultSubfolder: String = "",
    val defaultGrayscale: Boolean = false,
    val zeroPadPageNumbers: Boolean = true,
    val defaultViewerLayout: ViewerLayout = ViewerLayout.GRID,
    val autoSelectAllPages: Boolean = true,
    val paperStyle: PaperStyle = PaperStyle.CRISP_WHITE,
    val textFontSizeSp: Int = 14
)
