package com.example.papers.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.papers.model.AccentPalette
import com.example.papers.model.AppSettings
import com.example.papers.model.ExportQuality
import com.example.papers.model.FontPreset
import com.example.papers.model.ImageFormat
import com.example.papers.model.PaperStyle
import com.example.papers.model.ThemeMode
import com.example.papers.model.ViewerLayout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("papers_settings_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = loadSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
        prefs.edit().apply {
            putString("key_theme_mode", newSettings.themeMode.name)
            putBoolean("key_dynamic_colors", newSettings.useDynamicColors)
            putString("key_accent_palette", newSettings.accentPalette.name)
            putString("key_font_preset", newSettings.fontPreset.name)
            putBoolean("key_reduced_motion", newSettings.reducedMotion)
            putBoolean("key_haptic_feedback", newSettings.hapticFeedback)
            putBoolean("key_show_splash", newSettings.showSplashScreen)
            putString("key_default_format", newSettings.defaultFormat.name)
            putString("key_default_quality", newSettings.defaultQuality.name)
            putInt("key_default_jpeg_quality", newSettings.defaultJpegQuality)
            putInt("key_default_scale_percent", newSettings.defaultScalePercent)
            putString("key_default_subfolder", newSettings.defaultSubfolder)
            putBoolean("key_default_grayscale", newSettings.defaultGrayscale)
            putBoolean("key_zero_pad_pages", newSettings.zeroPadPageNumbers)
            putString("key_default_viewer_layout", newSettings.defaultViewerLayout.name)
            putBoolean("key_auto_select_all", newSettings.autoSelectAllPages)
            putString("key_paper_style", newSettings.paperStyle.name)
            putInt("key_text_font_size", newSettings.textFontSizeSp)
            apply()
        }
    }

    fun resetToDefaults() {
        updateSettings(AppSettings())
    }

    private fun loadSettings(): AppSettings {
        val themeMode = enumOrDefault(prefs.getString("key_theme_mode", null), ThemeMode.SYSTEM)
        val dynamicColors = prefs.getBoolean("key_dynamic_colors", false)
        val accentPalette = enumOrDefault(prefs.getString("key_accent_palette", null), AccentPalette.LIME)
        val fontPreset = enumOrDefault(
            prefs.getString("key_font_preset", null),
            FontPreset.GOOGLE_SANS_FLEX_ROUNDED
        )
        val reducedMotion = prefs.getBoolean("key_reduced_motion", false)
        val hapticFeedback = prefs.getBoolean("key_haptic_feedback", true)
        val showSplash = prefs.getBoolean("key_show_splash", true)
        val format = enumOrDefault(prefs.getString("key_default_format", null), ImageFormat.PNG)
        val quality = enumOrDefault(prefs.getString("key_default_quality", null), ExportQuality.HIGH)
        val jpegQuality = prefs.getInt("key_default_jpeg_quality", 90).coerceIn(50, 100)
        val scalePercent = prefs.getInt("key_default_scale_percent", 100).coerceIn(25, 100)
        val subfolder = prefs.getString("key_default_subfolder", "") ?: ""
        val defaultGrayscale = prefs.getBoolean("key_default_grayscale", false)
        val zeroPad = prefs.getBoolean("key_zero_pad_pages", true)
        val viewerLayout = enumOrDefault(prefs.getString("key_default_viewer_layout", null), ViewerLayout.GRID)
        val autoSelectAll = prefs.getBoolean("key_auto_select_all", true)
        val paperStyle = enumOrDefault(prefs.getString("key_paper_style", null), PaperStyle.CRISP_WHITE)
        val textFontSize = prefs.getInt("key_text_font_size", 14).coerceIn(10, 22)

        return AppSettings(
            themeMode = themeMode,
            useDynamicColors = dynamicColors,
            accentPalette = accentPalette,
            fontPreset = fontPreset,
            reducedMotion = reducedMotion,
            hapticFeedback = hapticFeedback,
            showSplashScreen = showSplash,
            defaultFormat = format,
            defaultQuality = quality,
            defaultJpegQuality = jpegQuality,
            defaultScalePercent = scalePercent,
            defaultSubfolder = subfolder,
            defaultGrayscale = defaultGrayscale,
            zeroPadPageNumbers = zeroPad,
            defaultViewerLayout = viewerLayout,
            autoSelectAllPages = autoSelectAll,
            paperStyle = paperStyle,
            textFontSizeSp = textFontSize
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw == null) return fallback
        return try {
            enumValueOf<T>(raw)
        } catch (_: Exception) {
            fallback
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingsStore? = null

        fun getInstance(context: Context): SettingsStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
