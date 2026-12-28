package com.example.papers.ui.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterBAndW
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import android.content.ClipData
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.papers.BuildConfig
import com.example.papers.model.AccentPalette
import com.example.papers.model.FontPreset
import com.example.papers.ui.components.ChangelogDialog
import com.example.papers.model.ExportQuality
import com.example.papers.model.ImageFormat
import com.example.papers.model.PaperStyle
import com.example.papers.model.ThemeMode
import com.example.papers.model.ViewerLayout
import com.example.papers.theme.EmphasizedTypography
import com.example.papers.theme.ExpressiveCookieShape
import com.example.papers.theme.ExpressiveMotion
import com.example.papers.theme.ExpressiveShapeTokens
import com.example.papers.theme.LocalHapticsEnabled
import com.example.papers.ui.components.DynamicAppIcon
import kotlinx.coroutines.launch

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
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var showChangelogDialog by remember { mutableStateOf(false) }

    fun performHaptic() {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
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
                        FilledTonalIconButton(
                            onClick = {
                                performHaptic()
                                onBack()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Settings",
                            style = EmphasizedTypography.displaySmall
                        )
                        Text(
                            text = "Theme, Expressive Motion, Export & Viewer",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Single Hero Banner at top
            item(key = "hero_banner") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DynamicAppIcon(
                                modifier = Modifier.size(64.dp),
                                animate = !settings.reducedMotion,
                                showContainer = true
                            )

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                Text(
                                    text = if (settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        "Dynamic Color"
                                    } else {
                                        settings.accentPalette.label
                                    },
                                    style = EmphasizedTypography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Papers Preferences",
                            style = EmphasizedTypography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tailor Material 3 Expressive visuals, document rendering, export defaults, and storage.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Active Palette:",
                                style = EmphasizedTypography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            ).forEach { color ->
                                val animatedColor by animateColorAsState(
                                    targetValue = color,
                                    animationSpec = ExpressiveMotion.defaultEffectsSpec(),
                                    label = "palette_dot"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(animatedColor)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Appearance & Expressive Theme
            item(key = "appearance_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader(
                        title = "Appearance & Expressive",
                        icon = Icons.Default.Palette,
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )

                    Surface(
                        shape = ExpressiveShapeTokens.LargeIncreased,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Theme Mode",
                                style = EmphasizedTypography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                ThemeMode.entries.forEachIndexed { index, mode ->
                                    SegmentedButton(
                                        selected = settings.themeMode == mode,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(themeMode = mode))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = ThemeMode.entries.size
                                        ),
                                        icon = {
                                            Icon(
                                                imageVector = when (mode) {
                                                    ThemeMode.SYSTEM -> Icons.Default.SettingsSuggest
                                                    ThemeMode.LIGHT -> Icons.Default.WbSunny
                                                    ThemeMode.DARK -> Icons.Default.NightsStay
                                                    ThemeMode.BLACK -> Icons.Default.DarkMode
                                                },
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = when (mode) {
                                                    ThemeMode.SYSTEM -> "System"
                                                    ThemeMode.LIGHT -> "Light"
                                                    ThemeMode.DARK -> "Dark"
                                                    ThemeMode.BLACK -> "Black"
                                                }
                                            )
                                        }
                                    )
                                }
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )

                                ListItem(
                                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                    leadingContent = {
                                        Icon(
                                            imageVector = Icons.Default.ColorLens,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    headlineContent = {
                                        Text(
                                            text = "Dynamic Colors",
                                            style = EmphasizedTypography.titleSmall
                                        )
                                    },
                                    supportingContent = {
                                        Text("Harmonize palette with system wallpaper")
                                    },
                                    trailingContent = {
                                        Switch(
                                            checked = settings.useDynamicColors,
                                            onCheckedChange = {
                                                performHaptic()
                                                viewModel.updateSettings(settings.copy(useDynamicColors = it))
                                            }
                                        )
                                    }
                                )
                            }

                            // Accent Palette picker (active when Dynamic Colors is off or pre-Android 12)
                            AnimatedVisibility(
                                visible = !settings.useDynamicColors || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                                enter = fadeIn(ExpressiveMotion.defaultEffectsSpec()) + expandVertically(),
                                exit = fadeOut(ExpressiveMotion.defaultEffectsSpec()) + shrinkVertically()
                            ) {
                                Column {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = "Expressive Accent Palette",
                                        style = EmphasizedTypography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                                    .weight(1f)
                                                    .clip(MaterialTheme.shapes.medium)
                                                    .clickable {
                                                        performHaptic()
                                                        viewModel.updateSettings(settings.copy(accentPalette = palette))
                                                    }
                                                    .padding(vertical = 8.dp),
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
                                                                    2.dp,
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
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = palette.label,
                                                            tint = if (palette == AccentPalette.LIME) Color(0xFF141F0D) else Color.White,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = palette.label.substringBefore(" "),
                                                    style = if (selected) EmphasizedTypography.labelSmall else MaterialTheme.typography.labelSmall,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Text(
                                text = "Font Family",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                FontPreset.entries.forEachIndexed { index, preset ->
                                    SegmentedButton(
                                        selected = settings.fontPreset == preset,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(fontPreset = preset))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = FontPreset.entries.size
                                        ),
                                        label = {
                                            Text(
                                                text = when (preset) {
                                                    FontPreset.GOOGLE_SANS_FLEX_ROUNDED -> "Google"
                                                    FontPreset.PAPERS_CURATED -> "Jakarta"
                                                    FontPreset.SYSTEM -> "System"
                                                },
                                                maxLines = 1
                                            )
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = settings.fontPreset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.AccessibilityNew,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                },
                                headlineContent = {
                                    Text("Reduced Motion", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Disable spring bounce & decorative motion")
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.reducedMotion,
                                        onCheckedChange = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(reducedMotion = it))
                                        }
                                    )
                                }
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.Vibration,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                },
                                headlineContent = {
                                    Text("Haptic Feedback", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Tactile response on buttons and selections")
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.hapticFeedback,
                                        onCheckedChange = {
                                            viewModel.updateSettings(settings.copy(hapticFeedback = it))
                                        }
                                    )
                                }
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.Animation,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                },
                                headlineContent = {
                                    Text("Show Launch Splash", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Display animated brand intro on startup")
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.showSplashScreen,
                                        onCheckedChange = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(showSplashScreen = it))
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Section 2: Conversion & Export Defaults
            item(key = "conversion_defaults_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader(
                        title = "Conversion & Export Defaults",
                        icon = Icons.Default.Tune,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Surface(
                        shape = ExpressiveShapeTokens.LargeIncreased,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Default Image Format",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                ImageFormat.entries.forEachIndexed { index, format ->
                                    SegmentedButton(
                                        selected = settings.defaultFormat == format,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(defaultFormat = format))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = ImageFormat.entries.size
                                        ),
                                        label = { Text(format.name) }
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = settings.defaultFormat != ImageFormat.PNG,
                                enter = fadeIn(ExpressiveMotion.defaultEffectsSpec()) + expandVertically(),
                                exit = fadeOut(ExpressiveMotion.defaultEffectsSpec()) + shrinkVertically()
                            ) {
                                Column(modifier = Modifier.padding(top = 16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${settings.defaultFormat.name} Compression Quality",
                                            style = EmphasizedTypography.titleSmall
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${settings.defaultJpegQuality}%",
                                                style = EmphasizedTypography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Slider(
                                        value = settings.defaultJpegQuality.toFloat(),
                                        onValueChange = {
                                            viewModel.updateSettings(settings.copy(defaultJpegQuality = it.toInt()))
                                        },
                                        valueRange = 50f..100f,
                                        steps = 9
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Text(
                                text = "Default Resolution & Quality",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            ExportQuality.entries.forEach { quality ->
                                val selected = settings.defaultQuality == quality
                                ListItem(
                                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(defaultQuality = quality))
                                        },
                                    leadingContent = {
                                        RadioButton(
                                            selected = selected,
                                            onClick = {
                                                performHaptic()
                                                viewModel.updateSettings(settings.copy(defaultQuality = quality))
                                            }
                                        )
                                    },
                                    headlineContent = {
                                        Text(
                                            text = quality.label,
                                            style = if (selected) EmphasizedTypography.bodyMedium else MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    supportingContent = {
                                        Text(
                                            text = when (quality) {
                                                ExportQuality.STANDARD -> "150 DPI • Balanced performance & file size"
                                                ExportQuality.HIGH -> "200 DPI • High quality details"
                                                ExportQuality.ULTRA -> "300 DPI • Crisp typography & details"
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Text(
                                text = "Default Dimension Scale",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val scaleOptions = listOf(100 to "100%", 75 to "75%", 50 to "50%")
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                scaleOptions.forEachIndexed { index, (scale, label) ->
                                    SegmentedButton(
                                        selected = settings.defaultScalePercent == scale,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(defaultScalePercent = scale))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = scaleOptions.size
                                        ),
                                        label = { Text(label) }
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.FilterBAndW,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                headlineContent = {
                                    Text("Grayscale Export by Default", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Ideal for receipts, text documents & ink saving")
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.defaultGrayscale,
                                        onCheckedChange = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(defaultGrayscale = it))
                                        }
                                    )
                                }
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.FormatListNumbered,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                },
                                headlineContent = {
                                    Text("Zero-Padded Page Numbers", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text(
                                        if (settings.zeroPadPageNumbers) "Filename: document_p001.png"
                                        else "Filename: document_page_1.png"
                                    )
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.zeroPadPageNumbers,
                                        onCheckedChange = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(zeroPadPageNumbers = it))
                                        }
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = settings.defaultSubfolder,
                                onValueChange = { viewModel.updateSettings(settings.copy(defaultSubfolder = it)) },
                                label = { Text("Default Export Subfolder") },
                                placeholder = { Text("e.g. Receipts, Documents") },
                                leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
                                trailingIcon = {
                                    if (settings.defaultSubfolder.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.updateSettings(settings.copy(defaultSubfolder = "")) }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Section 3: Viewer & Document Rendering
            item(key = "viewer_rendering_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader(
                        title = "Viewer & Text Rendering",
                        icon = Icons.AutoMirrored.Filled.Article,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Surface(
                        shape = ExpressiveShapeTokens.LargeIncreased,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Default Viewer Layout",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                ViewerLayout.entries.forEachIndexed { index, layout ->
                                    SegmentedButton(
                                        selected = settings.defaultViewerLayout == layout,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(defaultViewerLayout = layout))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = ViewerLayout.entries.size
                                        ),
                                        label = { Text(layout.label) }
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.SelectAll,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                headlineContent = {
                                    Text("Auto-Select All Pages", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Select all pages automatically when opening a file")
                                },
                                trailingContent = {
                                    Switch(
                                        checked = settings.autoSelectAllPages,
                                        onCheckedChange = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(autoSelectAllPages = it))
                                        }
                                    )
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Text(
                                text = "Text, Markdown & HTML Paper Style",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                PaperStyle.entries.forEachIndexed { index, style ->
                                    SegmentedButton(
                                        selected = settings.paperStyle == style,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(paperStyle = style))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = PaperStyle.entries.size
                                        ),
                                        label = { Text(style.label.substringBefore(" ")) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Text & Code Font Size",
                                style = EmphasizedTypography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val fontSizes = listOf(12 to "Compact", 14 to "Normal", 16 to "Large")
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                fontSizes.forEachIndexed { index, (sizeSp, label) ->
                                    SegmentedButton(
                                        selected = settings.textFontSizeSp == sizeSp,
                                        onClick = {
                                            performHaptic()
                                            viewModel.updateSettings(settings.copy(textFontSizeSp = sizeSp))
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = fontSizes.size
                                        ),
                                        label = { Text("$label (${sizeSp}sp)") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Storage, Cache & History
            item(key = "storage_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader(
                        title = "Storage, Cache & Reset",
                        icon = Icons.Default.Storage,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    val subfolderPath = if (settings.defaultSubfolder.isNotBlank()) "/${settings.defaultSubfolder}" else ""
                    val fullPath = "Pictures/Papers$subfolderPath"

                    Surface(
                        shape = ExpressiveShapeTokens.LargeIncreased,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.FolderSpecial,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                },
                                headlineContent = {
                                    Text("Export Directory", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = { Text(fullPath) },
                                trailingContent = {
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                clipboard.setClipEntry(ClipData.newPlainText("Export Directory", fullPath).toClipEntry())
                                                snackbarHostState.showSnackbar("Directory path copied to clipboard")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy export path",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.Cached,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                headlineContent = {
                                    Text("Clear Thumbnail Cache", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Free in-memory rendered page previews")
                                },
                                trailingContent = {
                                    FilledTonalButton(
                                        onClick = {
                                            performHaptic()
                                            viewModel.clearThumbnailCache()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Thumbnail cache cleared")
                                            }
                                        },
                                        shape = CircleShape
                                    ) {
                                        Text("Flush")
                                    }
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                headlineContent = {
                                    Text("Clear Recent History", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Wipe recent files list and thumbnail cache")
                                },
                                trailingContent = {
                                    FilledTonalButton(
                                        onClick = {
                                            performHaptic()
                                            showClearConfirmDialog = true
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    ) {
                                        Text("Clear")
                                    }
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                leadingContent = {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                headlineContent = {
                                    Text("Reset All Settings", style = EmphasizedTypography.titleSmall)
                                },
                                supportingContent = {
                                    Text("Restore theme, export, and viewer defaults")
                                },
                                trailingContent = {
                                    OutlinedButton(
                                        onClick = {
                                            performHaptic()
                                            showResetConfirmDialog = true
                                        },
                                        shape = CircleShape
                                    ) {
                                        Text("Reset")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Section 5: About Papers
            item(key = "about_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader(
                        title = "About Papers",
                        icon = Icons.Default.Info,
                        iconContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        iconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = ExpressiveShapeTokens.LargeIncreased,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DynamicAppIcon(
                                    modifier = Modifier.size(52.dp),
                                    animate = false,
                                    showContainer = true
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Papers",
                                        style = EmphasizedTypography.titleLarge
                                    )
                                    Text(
                                        text = "Version ${BuildConfig.VERSION_NAME} • Material 3 Expressive",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable { showChangelogDialog = true }
                                ) {
                                    Text(
                                        text = "What's New",
                                        style = EmphasizedTypography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(
                                    "100% Offline",
                                    "PDF & Word",
                                    "Text, MD & HTML",
                                    "Images",
                                    "PNG / JPEG / WEBP",
                                    "Material 3 Expressive"
                                ).forEach { tag ->
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = tag,
                                            style = EmphasizedTypography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "A fast, privacy-focused Android document & image converter supporting PDF, DOCX, TXT/MD, HTML, and raster image formats.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "100% Local processing • Zero data leaves device",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Export Path: Pictures/Papers/",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = {
                                    performHaptic()
                                    val appInfo = "Papers v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})\nAndroid SDK: ${Build.VERSION.SDK_INT}\nDevice: ${Build.MANUFACTURER} ${Build.MODEL}"
                                    coroutineScope.launch {
                                        clipboard.setClipEntry(ClipData.newPlainText("App Info", appInfo).toClipEntry())
                                        snackbarHostState.showSnackbar("App & device info copied to clipboard")
                                    }
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Copy App & Device Info")
                            }
                        }
                    }
                }
            }

            item(key = "bottom_space") { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Clear Recent History",
                    style = EmphasizedTypography.headlineSmall
                )
            },
            text = {
                Text("Are you sure you want to clear the list of recently opened documents? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        performHaptic()
                        viewModel.clearHistory()
                        showClearConfirmDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Recent document history cleared")
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    shape = CircleShape
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text("Reset All Settings?", style = EmphasizedTypography.headlineSmall)
            },
            text = {
                Text("Restore all appearance, conversion, and viewer preferences to their factory defaults?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        performHaptic()
                        viewModel.resetToDefaults()
                        showResetConfirmDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("All settings restored to defaults")
                        }
                    },
                    shape = CircleShape
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirmDialog = false },
                    shape = CircleShape
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showChangelogDialog) {
        ChangelogDialog(onDismiss = { showChangelogDialog = false })
    }
}

@Composable
fun SettingsSectionHeader(
    title: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconContentColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(ExpressiveCookieShape())
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconContentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = EmphasizedTypography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
