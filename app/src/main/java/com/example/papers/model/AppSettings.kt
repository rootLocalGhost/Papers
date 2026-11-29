package com.example.papers.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class AccentPalette(val label: String) {
    INDIGO("Indigo Violet"),
    TEAL("Ocean Teal"),
    EMERALD("Forest Emerald"),
    CORAL("Terracotta Coral")
}

enum class ViewerLayout(val label: String) {
    GRID("Grid"),
    LIST("List")
}

@Immutable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColors: Boolean = true,
    val accentPalette: AccentPalette = AccentPalette.INDIGO,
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
