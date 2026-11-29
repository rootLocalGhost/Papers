package com.example.papers.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.papers.engine.ThumbnailCache
import com.example.papers.model.AppSettings
import com.example.papers.storage.RecentDocumentsStore
import com.example.papers.storage.SettingsStore
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore.getInstance(application)
    private val recentStore = RecentDocumentsStore.getInstance(application)

    val settings: StateFlow<AppSettings> = settingsStore.settings

    fun updateSettings(newSettings: AppSettings) {
        settingsStore.updateSettings(newSettings)
    }

    fun clearThumbnailCache() {
        ThumbnailCache.clear()
    }

    fun clearHistory() {
        recentStore.clearRecentDocuments()
        ThumbnailCache.clear()
    }

    fun resetToDefaults() {
        settingsStore.resetToDefaults()
    }
}
