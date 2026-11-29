package com.example.papers

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.papers.theme.EmphasizedTypography
import com.example.papers.theme.ExpressiveMotion
import com.example.papers.theme.LocalHapticsEnabled
import com.example.papers.theme.LocalReducedMotion
import com.example.papers.ui.exports.ExportsScreen
import com.example.papers.ui.exports.ExportsViewModel
import com.example.papers.ui.home.HomeScreen
import com.example.papers.ui.home.HomeScreenViewModel
import com.example.papers.ui.settings.SettingsScreen
import com.example.papers.ui.settings.SettingsViewModel
import com.example.papers.ui.splash.SplashScreen
import com.example.papers.ui.viewer.DocumentViewerScreen
import com.example.papers.ui.viewer.DocumentViewerViewModel

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DOCUMENTS("Documents", Icons.Filled.Description, Icons.Outlined.Description),
    EXPORTS("Exports", Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun MainNavigation(
    initialUri: Uri? = null,
    showSplashScreen: Boolean = true
) {
    val startKey = if (showSplashScreen) SplashKey else HomeKey
    val backStack = rememberNavBackStack(startKey)
    val reducedMotion = LocalReducedMotion.current

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(ExpressiveMotion.defaultEffectsSpec()) togetherWith
                    fadeOut(ExpressiveMotion.defaultEffectsSpec())
            } else {
                (slideInHorizontally(
                    animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                    initialOffsetX = { fullWidth -> fullWidth / 3 }
                ) + fadeIn(ExpressiveMotion.defaultEffectsSpec())) togetherWith
                    (slideOutHorizontally(
                        animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                        targetOffsetX = { fullWidth -> -fullWidth / 5 }
                    ) + fadeOut(ExpressiveMotion.defaultEffectsSpec()))
            }
        },
        popTransitionSpec = {
            if (reducedMotion) {
                fadeIn(ExpressiveMotion.defaultEffectsSpec()) togetherWith
                    fadeOut(ExpressiveMotion.defaultEffectsSpec())
            } else {
                (slideInHorizontally(
                    animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                    initialOffsetX = { fullWidth -> -fullWidth / 5 }
                ) + fadeIn(ExpressiveMotion.defaultEffectsSpec())) togetherWith
                    (slideOutHorizontally(
                        animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                        targetOffsetX = { fullWidth -> fullWidth / 3 }
                    ) + fadeOut(ExpressiveMotion.defaultEffectsSpec()))
            }
        },
        entryProvider = entryProvider {
            entry<SplashKey> {
                SplashScreen(
                    onSplashFinished = {
                        backStack.removeAt(0)
                        backStack.add(HomeKey)
                        if (initialUri != null) {
                            backStack.add(ViewerKey(initialUri.toString()))
                        }
                    }
                )
            }
            entry<HomeKey> {
                MainTabShell(
                    onDocumentSelected = { uri ->
                        backStack.add(ViewerKey(uri.toString()))
                    }
                )
            }
            entry<SettingsKey> {
                val settingsViewModel: SettingsViewModel = viewModel()
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }
                )
            }
            entry<ViewerKey> { key ->
                val viewerViewModel: DocumentViewerViewModel = viewModel()
                DocumentViewerScreen(
                    viewModel = viewerViewModel,
                    documentUri = Uri.parse(key.uriString),
                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }
                )
            }
        }
    )
}

@Composable
private fun MainTabShell(
    onDocumentSelected: (Uri) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.DOCUMENTS) }
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val reducedMotion = LocalReducedMotion.current

    val homeViewModel: HomeScreenViewModel = viewModel()
    val exportsViewModel: ExportsViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    FloatingBottomNavigationBar(
                        selectedTab = selectedTab,
                        onSelectTab = { tab ->
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            selectedTab = tab
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        windowInsets = WindowInsets.safeDrawing
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = if (selected) EmphasizedTypography.labelMedium else MaterialTheme.typography.labelMedium
                                    )
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(ExpressiveMotion.defaultEffectsSpec()) togetherWith
                                    fadeOut(ExpressiveMotion.defaultEffectsSpec())
                            } else {
                                val forward = targetState.ordinal > initialState.ordinal
                                val slideSpec = spring<IntOffset>(
                                    dampingRatio = 0.85f,
                                    stiffness = 380f
                                )
                                val fadeSpec = spring<Float>(
                                    dampingRatio = 1.0f,
                                    stiffness = 500f
                                )
                                (slideInHorizontally(
                                    animationSpec = slideSpec,
                                    initialOffsetX = { width -> if (forward) width / 4 else -width / 4 }
                                ) + fadeIn(fadeSpec)) togetherWith
                                    (slideOutHorizontally(
                                        animationSpec = slideSpec,
                                        targetOffsetX = { width -> if (forward) -width / 4 else width / 4 }
                                    ) + fadeOut(fadeSpec))
                            }
                        },
                        label = "mainTabContent"
                    ) { tab ->
                        when (tab) {
                            MainTab.DOCUMENTS -> HomeScreen(
                                viewModel = homeViewModel,
                                onDocumentSelected = onDocumentSelected,
                                onOpenSettings = { selectedTab = MainTab.SETTINGS }
                            )
                            MainTab.EXPORTS -> ExportsScreen(
                                viewModel = exportsViewModel,
                                onBrowseDocuments = { selectedTab = MainTab.DOCUMENTS }
                            )
                            MainTab.SETTINGS -> SettingsScreen(
                                viewModel = settingsViewModel,
                                onBack = null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomNavigationBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .height(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = if (reducedMotion) {
                        ExpressiveMotion.fastSpatialSpec(reducedMotion = true)
                    } else {
                        spring(dampingRatio = 0.72f, stiffness = 420f)
                    },
                    label = "floatingNavIndicatorOffset"
                )

                // Sliding M3 Expressive active pill indicator
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = selectedTab == tab
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = ExpressiveMotion.defaultEffectsSpec(),
                            label = "floatingNavContentColor"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.1f else 1f,
                            animationSpec = if (reducedMotion) {
                                ExpressiveMotion.fastSpatialSpec(reducedMotion = true)
                            } else {
                                spring(dampingRatio = 0.55f, stiffness = 500f)
                            },
                            label = "floatingNavIconScale"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelectTab(tab) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = if (selected) {
                                    EmphasizedTypography.labelSmall
                                } else {
                                    MaterialTheme.typography.labelSmall
                                },
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
