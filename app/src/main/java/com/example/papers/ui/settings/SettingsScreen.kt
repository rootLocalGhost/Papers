package com.example.papers.ui.settings

import android.content.ClipData
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.papers.BuildConfig
import com.example.papers.engine.ThumbnailCache
import com.example.papers.model.AccentPalette
import com.example.papers.model.ExportQuality
import com.example.papers.model.FontPreset
import com.example.papers.model.ImageFormat
import com.example.papers.model.PaperStyle
import com.example.papers.model.ThemeMode
import com.example.papers.model.ViewerLayout
import com.example.papers.theme.ExpressiveCookieShape
import com.example.papers.theme.GoogleSansFlexRoundedFamily
import com.example.papers.theme.LocalHapticsEnabled
import com.example.papers.theme.PlusJakartaSansFamily
import com.example.papers.ui.components.ChangelogDialog
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val clipboard = LocalClipboard.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    fun tick() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = { tick(); onBack() }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Visual Theme Mode Cards (banner-free)
            item(key = "theme_modes") {
                SectionBlock(title = "Theme", icon = Icons.Rounded.Palette) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            ThemePreviewTile(
                                mode = mode,
                                selected = selected,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    tick()
                                    viewModel.updateSettings(settings.copy(themeMode = mode))
                                }
                            )
                        }
                    }
                }
            }

            // 2. Color & Accent
            item(key = "color_palette") {
                TonalCardGroup {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        ModernSwitchRow(
                            title = "Dynamic colors",
                            subtitle = "Use wallpaper accent colors",
                            checked = settings.useDynamicColors,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(useDynamicColors = it))
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = !settings.useDynamicColors || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                GroupDivider()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AccentPalette.entries.forEach { palette ->
                                    val selected = settings.accentPalette == palette
                                    val swatchColor = when (palette) {
                                        AccentPalette.LIME -> Color(0xFFB8F229)
                                        AccentPalette.INDIGO -> Color(0xFF4F378B)
                                        AccentPalette.TEAL -> Color(0xFF006874)
                                        AccentPalette.EMERALD -> Color(0xFF2B6B46)
                                        AccentPalette.CORAL -> Color(0xFF9C4234)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                tick()
                                                viewModel.updateSettings(settings.copy(accentPalette = palette))
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(ExpressiveCookieShape())
                                                .background(swatchColor)
                                                .then(
                                                    if (selected) {
                                                        Modifier.border(
                                                            2.5.dp,
                                                            MaterialTheme.colorScheme.onSurface,
                                                            ExpressiveCookieShape()
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = palette.label,
                                                    tint = if (palette == AccentPalette.LIME) Color(0xFF141F0D) else Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (palette == AccentPalette.LIME) "Lime" else palette.label.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Live Typeface Selector Cards
            item(key = "typography") {
                SectionBlock(title = "Typography", icon = Icons.Rounded.AutoAwesome) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FontPreset.entries.forEach { preset ->
                            val selected = settings.fontPreset == preset
                            val previewFamily = when (preset) {
                                FontPreset.GOOGLE_SANS_FLEX_ROUNDED -> GoogleSansFlexRoundedFamily
                                FontPreset.PAPERS_CURATED -> PlusJakartaSansFamily
                                FontPreset.SYSTEM -> FontFamily.Default
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        tick()
                                        viewModel.updateSettings(settings.copy(fontPreset = preset))
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = previewFamily),
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = preset.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Experience Toggles
            item(key = "experience") {
                SectionBlock(title = "Experience", icon = Icons.Rounded.Tune) {
                    TonalCardGroup {
                        ModernSwitchRow(
                            title = "Reduced motion",
                            subtitle = "Minimize spring animations",
                            checked = settings.reducedMotion,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(reducedMotion = it))
                            }
                        )
                        GroupDivider()
                        ModernSwitchRow(
                            title = "Haptic feedback",
                            subtitle = "Subtle touch vibration",
                            checked = settings.hapticFeedback,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(hapticFeedback = it))
                            }
                        )
                        GroupDivider()
                        ModernSwitchRow(
                            title = "Startup splash",
                            subtitle = "Play icon animation on launch",
                            checked = settings.showSplashScreen,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(showSplashScreen = it))
                            }
                        )
                    }
                }
            }

            // 5. Export Defaults using Pill FilterChips
            item(key = "export_defaults") {
                SectionBlock(title = "Export defaults", icon = Icons.Rounded.Folder) {
                    TonalCardGroup {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text("Format", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ImageFormat.entries.forEach { fmt ->
                                    FilterChip(
                                        selected = settings.defaultFormat == fmt,
                                        onClick = {
                                            tick()
                                            viewModel.updateSettings(settings.copy(defaultFormat = fmt))
                                        },
                                        label = { Text(fmt.name) },
                                        shape = CircleShape
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Resolution", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExportQuality.entries.forEach { quality ->
                                    FilterChip(
                                        selected = settings.defaultQuality == quality,
                                        onClick = {
                                            tick()
                                            viewModel.updateSettings(settings.copy(defaultQuality = quality))
                                        },
                                        label = { Text("${quality.dpi} DPI") },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }

                        if (settings.defaultFormat != ImageFormat.PNG) {
                            GroupDivider()
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Compression quality", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${settings.defaultJpegQuality}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Slider(
                                    value = settings.defaultJpegQuality.toFloat(),
                                    onValueChange = {
                                        viewModel.updateSettings(
                                            settings.copy(defaultJpegQuality = it.roundToInt().coerceIn(50, 100))
                                        )
                                    },
                                    valueRange = 50f..100f
                                )
                            }
                        }

                        GroupDivider()
                        ModernSwitchRow(
                            title = "Grayscale by default",
                            subtitle = "Save black-and-white images",
                            checked = settings.defaultGrayscale,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(defaultGrayscale = it))
                            }
                        )
                        GroupDivider()
                        ModernSwitchRow(
                            title = "Zero-pad page numbers",
                            subtitle = "Sort files cleanly (01, 02, 03)",
                            checked = settings.zeroPadPageNumbers,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(zeroPadPageNumbers = it))
                            }
                        )
                        GroupDivider()
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            OutlinedTextField(
                                value = settings.defaultSubfolder,
                                onValueChange = {
                                    viewModel.updateSettings(settings.copy(defaultSubfolder = it))
                                },
                                label = { Text("Subfolder in Pictures/Papers") },
                                placeholder = { Text("Optional") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 6. Reader Preferences
            item(key = "reader") {
                SectionBlock(title = "Reader", icon = Icons.Rounded.AutoAwesome) {
                    TonalCardGroup {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text("Default layout", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ViewerLayout.entries.forEach { layout ->
                                    FilterChip(
                                        selected = settings.defaultViewerLayout == layout,
                                        onClick = {
                                            tick()
                                            viewModel.updateSettings(settings.copy(defaultViewerLayout = layout))
                                        },
                                        label = { Text(layout.label) },
                                        shape = CircleShape
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Paper style", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PaperStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = settings.paperStyle == style,
                                        onClick = {
                                            tick()
                                            viewModel.updateSettings(settings.copy(paperStyle = style))
                                        },
                                        label = { Text(style.label.substringAfter(" ")) },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }

                        GroupDivider()
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Text size", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${settings.textFontSizeSp} sp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Slider(
                                value = settings.textFontSizeSp.toFloat(),
                                onValueChange = {
                                    viewModel.updateSettings(
                                        settings.copy(textFontSizeSp = it.roundToInt().coerceIn(10, 22))
                                    )
                                },
                                valueRange = 10f..22f,
                                steps = 11
                            )
                        }

                        GroupDivider()
                        ModernSwitchRow(
                            title = "Auto-select all pages",
                            subtitle = "Select every page in extract mode",
                            checked = settings.autoSelectAllPages,
                            onCheckedChange = {
                                tick()
                                viewModel.updateSettings(settings.copy(autoSelectAllPages = it))
                            }
                        )
                    }
                }
            }

            // 7. Storage
            item(key = "storage") {
                SectionBlock(title = "Storage", icon = Icons.Rounded.DeleteSweep) {
                    TonalCardGroup {
                        ActionRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "Clear thumbnail cache",
                            subtitle = "Free cached page previews",
                            onClick = {
                                tick()
                                showClearConfirmDialog = true
                            }
                        )
                        GroupDivider()
                        ActionRow(
                            icon = Icons.Rounded.Restore,
                            title = "Reset settings",
                            subtitle = "Restore default preferences",
                            onClick = {
                                tick()
                                showResetConfirmDialog = true
                            }
                        )
                    }
                }
            }

            // 8. About — clean flat rows (no banner, no tag cloud)
            item(key = "about") {
                SectionBlock(title = "About", icon = Icons.Rounded.NewReleases) {
                    TonalCardGroup {
                        ActionRow(
                            icon = Icons.Rounded.NewReleases,
                            title = "Version ${BuildConfig.VERSION_NAME}",
                            subtitle = "Open release notes",
                            onClick = {
                                tick()
                                showChangelogDialog = true
                            }
                        )
                        GroupDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                IconBadge(Icons.Rounded.Shield)
                            },
                            headlineContent = { Text("Privacy") },
                            supportingContent = { Text("100% offline • Zero permissions") }
                        )
                        GroupDivider()
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = {
                                IconBadge(Icons.Rounded.Folder)
                            },
                            headlineContent = { Text("Export folder") },
                            supportingContent = { Text("Pictures/Papers/") }
                        )
                        GroupDivider()
                        ActionRow(
                            icon = Icons.Rounded.ContentCopy,
                            title = "Copy device info",
                            subtitle = "Version, build, and Android SDK",
                            onClick = {
                                tick()
                                val info = "Papers v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})\nAndroid SDK: ${Build.VERSION.SDK_INT}\nDevice: ${Build.MANUFACTURER} ${Build.MODEL}"
                                coroutineScope.launch {
                                    clipboard.setClipEntry(ClipData.newPlainText("App Info", info).toClipEntry())
                                    snackbarHostState.showSnackbar("Copied device info")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Clear cache?") },
            text = { Text("Remove all cached page thumbnails from memory.") },
            confirmButton = {
                Button(
                    onClick = {
                        tick()
                        ThumbnailCache.clear()
                        showClearConfirmDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Thumbnail cache cleared")
                        }
                    },
                    shape = CircleShape
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Reset all settings?") },
            text = { Text("Restore theme, font, export, and reader settings to defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        tick()
                        viewModel.resetToDefaults()
                        showResetConfirmDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Settings reset")
                        }
                    },
                    shape = CircleShape
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChangelogDialog) {
        ChangelogDialog(onDismiss = { showChangelogDialog = false })
    }
}

@Composable
private fun ThemePreviewTile(
    mode: ThemeMode,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val swatchBg = when (mode) {
        ThemeMode.SYSTEM -> MaterialTheme.colorScheme.surfaceContainerHighest
        ThemeMode.LIGHT -> Color(0xFFF7F9F4)
        ThemeMode.DARK -> Color(0xFF0D110A)
        ThemeMode.BLACK -> Color(0xFF000000)
    }
    val swatchIconColor = when (mode) {
        ThemeMode.SYSTEM -> MaterialTheme.colorScheme.onSurface
        ThemeMode.LIGHT -> Color(0xFF141F0D)
        ThemeMode.DARK -> Color(0xFFC3FF38)
        ThemeMode.BLACK -> Color(0xFFC3FF38)
    }
    val icon = when (mode) {
        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
        ThemeMode.LIGHT -> Icons.Rounded.LightMode
        ThemeMode.DARK -> Icons.Rounded.DarkMode
        ThemeMode.BLACK -> Icons.Rounded.DarkMode
    }
    val label = when (mode) {
        ThemeMode.SYSTEM -> "Auto"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
        ThemeMode.BLACK -> "Black"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (selected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(ExpressiveCookieShape())
                    .background(swatchBg)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), ExpressiveCookieShape()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = swatchIconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        content()
    }
}

@Composable
private fun TonalCardGroup(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun IconBadge(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(ExpressiveCookieShape())
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Composable
private fun ModernSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = { Text(title, style = MaterialTheme.typography.bodyLarge) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    )
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { IconBadge(icon) },
        headlineContent = { Text(title, style = MaterialTheme.typography.bodyLarge) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        trailingContent = {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}
