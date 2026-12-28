package com.example.papers

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.papers.model.ThemeMode
import com.example.papers.storage.SettingsStore
import com.example.papers.theme.PapersTheme

class MainActivity : ComponentActivity() {

    private var initialDocumentUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIncomingIntent(intent)

        setContent {
            val settingsStore = remember { SettingsStore.getInstance(applicationContext) }
            val appSettings by settingsStore.settings.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDark = when (appSettings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.BLACK -> true
            }
            val isBlack = appSettings.themeMode == ThemeMode.BLACK

            PapersTheme(
                darkTheme = isDark,
                blackMode = isBlack,
                dynamicColor = appSettings.useDynamicColors,
                accentPalette = appSettings.accentPalette,
                fontPreset = appSettings.fontPreset,
                reducedMotion = appSettings.reducedMotion,
                hapticsEnabled = appSettings.hapticFeedback
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    MainNavigation(
                        initialUri = initialDocumentUri,
                        showSplashScreen = appSettings.showSplashScreen
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        if (action == Intent.ACTION_VIEW) {
            intent.data?.let { uri -> initialDocumentUri = uri }
        } else if (action == Intent.ACTION_SEND) {
            val streamUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            streamUri?.let { uri -> initialDocumentUri = uri }
        }
    }
}
