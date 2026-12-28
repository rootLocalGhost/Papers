package com.example.papers.ui.viewer

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Tune
import com.example.papers.theme.ExpressiveMotion
import com.example.papers.theme.EmphasizedTypography
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import com.example.papers.model.DocumentType
import com.example.papers.ui.components.HtmlWebViewer
import com.example.papers.ui.components.PageMarkupDialog
import com.example.papers.ui.components.QuickTextEditorDialog
import com.example.papers.ui.components.ExpressiveFloatingToolbar
import com.example.papers.ui.components.PageCard
import com.example.papers.ui.components.SettingsBottomSheet
import com.example.papers.ui.components.ZoomableImageDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentViewerScreen(
    viewModel: DocumentViewerViewModel,
    documentUri: Uri,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showRangeDialog by remember { mutableStateOf(false) }
    var customRangeText by remember { mutableStateOf("") }
    var pendingSaveText by remember { mutableStateOf("") }

    val saveCopyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { targetUri ->
        if (targetUri != null && pendingSaveText.isNotEmpty()) {
            viewModel.saveEditedTextToUri(pendingSaveText, targetUri)
        }
    }

    LaunchedEffect(documentUri) {
        viewModel.loadDocument(documentUri)
    }

    LaunchedEffect(state.shareIntent) {
        state.shareIntent?.let { intent ->
            val chooser = Intent.createChooser(intent, "Share Converted Images")
            context.startActivity(chooser)
            viewModel.clearShareIntent()
        }
    }

    val selectedCount = remember(state.pageItems) {
        state.pageItems.count { it.isSelected }
    }
    val allSelected = remember(state.pageItems) {
        state.pageItems.isNotEmpty() && state.pageItems.all { it.isSelected }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    FilledTonalIconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = state.docInfo?.fileName ?: "Document",
                            style = EmphasizedTypography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        state.docInfo?.let { info ->
                            val formattedSize = remember(info.fileSize) {
                                Formatter.formatShortFileSize(context, info.fileSize)
                            }
                            Text(
                                text = "${info.type.name} • ${info.pageCount} Pages • $formattedSize",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    val isEditableText = state.docInfo?.type == DocumentType.TEXT ||
                        state.docInfo?.type == DocumentType.HTML
                    if (isEditableText) {
                        FilledTonalIconButton(onClick = { viewModel.openTextEditor() }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Quick Edit Document"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    FilledTonalButton(
                        onClick = { viewModel.toggleReaderMode() },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isReaderMode) {
                                Icons.Rounded.PhotoLibrary
                            } else {
                                Icons.AutoMirrored.Rounded.MenuBook
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isReaderMode) "Extract Images" else "Read",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    FilledTonalIconButton(onClick = { viewModel.setShowSettingsSheet(true) }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Conversion Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.errorMessage != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.errorMessage ?: "Unable to open document",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.loadDocument(documentUri) },
                        shape = CircleShape
                    ) {
                        Text("Retry Opening Document")
                    }
                }
            } else if (state.pageItems.isEmpty() && !state.isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No pages found",
                        style = EmphasizedTypography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This document appears to have no renderable pages.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (state.isReaderMode && state.docInfo?.type == DocumentType.HTML && state.rawTextContent.isNotBlank()) {
                HtmlWebViewer(
                    htmlContent = state.rawTextContent,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (state.pageItems.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Selection Controls & View Switcher Header
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, end = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = allSelected,
                                        onCheckedChange = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.selectAllPages(!allSelected)
                                        }
                                    )
                                    Text(
                                        text = if (allSelected) "Deselect All" else "Select All",
                                        style = EmphasizedTypography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "$selectedCount / ${state.pageItems.size}",
                                            style = EmphasizedTypography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // View Switcher (Grid vs List) via SingleChoiceSegmentedButtonRow
                                SingleChoiceSegmentedButtonRow {
                                    SegmentedButton(
                                        selected = state.isGridView,
                                        onClick = {
                                            if (!state.isGridView) viewModel.toggleViewMode()
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Default.GridView,
                                                contentDescription = "Grid view",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        label = { Text("Grid") }
                                    )
                                    SegmentedButton(
                                        selected = !state.isGridView,
                                        onClick = {
                                            if (state.isGridView) viewModel.toggleViewMode()
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                        icon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ViewList,
                                                contentDescription = "List view",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        label = { Text("List") }
                                    )
                                }
                            }

                            // Quick Selection Filter Chips
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "chip_odd") {
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.selectOddPages() },
                                        label = { Text("Odd Pages") },
                                        shape = CircleShape
                                    )
                                }
                                item(key = "chip_even") {
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.selectEvenPages() },
                                        label = { Text("Even Pages") },
                                        shape = CircleShape
                                    )
                                }
                                item(key = "chip_invert") {
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.invertSelection() },
                                        label = { Text("Invert") },
                                        shape = CircleShape
                                    )
                                }
                                item(key = "chip_range") {
                                    FilterChip(
                                        selected = false,
                                        onClick = { showRangeDialog = true },
                                        label = { Text("Custom Range") },
                                        shape = CircleShape,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.FilterList,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                                item(key = "chip_rotate_selected") {
                                    FilterChip(
                                        selected = false,
                                        enabled = selectedCount > 0,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.rotateSelectedPages()
                                        },
                                        label = { Text("Rotate Selected") },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }
                    }

                    // Adaptive Grid vs Vertical List with on-demand rendering for every visible page
                    val docUriKey = state.docInfo?.uri?.toString() ?: documentUri.toString()
                    val targetThumbWidth = if (state.isGridView) {
                        DocumentViewerViewModel.THUMBNAIL_GRID_WIDTH
                    } else {
                        DocumentViewerViewModel.THUMBNAIL_LIST_WIDTH
                    }

                    if (state.isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 164.dp),
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 104.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = state.pageItems,
                                key = { it.pageIndex }
                            ) { page ->
                                var thumbBitmap by remember(docUriKey, page.pageIndex, targetThumbWidth) {
                                    mutableStateOf(viewModel.getCachedThumbnail(page.pageIndex, targetThumbWidth))
                                }
                                var thumbFailed by remember(docUriKey, page.pageIndex, targetThumbWidth) {
                                    mutableStateOf(false)
                                }

                                LaunchedEffect(docUriKey, page.pageIndex, targetThumbWidth) {
                                    val current = thumbBitmap
                                    if (current == null || current.isRecycled) {
                                        thumbFailed = false
                                        val rendered = viewModel.getOrRenderThumbnail(page.pageIndex, targetThumbWidth)
                                        if (rendered != null) {
                                            thumbBitmap = rendered
                                        } else {
                                            thumbFailed = true
                                        }
                                    }
                                }

                                PageCard(
                                    pageIndex = page.pageIndex,
                                    bitmap = thumbBitmap,
                                    pageWidth = page.width,
                                    pageHeight = page.height,
                                    isFailed = thumbFailed,
                                    isSelected = page.isSelected,
                                    rotationAngle = page.rotationAngle,
                                    onToggleSelect = { viewModel.togglePageSelection(page.pageIndex) },
                                    onRotatePage = { viewModel.rotatePage(page.pageIndex) },
                                    onOpenPreview = { viewModel.setZoomPreviewPage(page) },
                                    onShareSingle = { viewModel.shareSinglePage(page.pageIndex) },
                                    onSaveSingle = { viewModel.saveSinglePage(page.pageIndex) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = state.pageItems,
                                key = { it.pageIndex }
                            ) { page ->
                                var thumbBitmap by remember(docUriKey, page.pageIndex, targetThumbWidth) {
                                    mutableStateOf(viewModel.getCachedThumbnail(page.pageIndex, targetThumbWidth))
                                }
                                var thumbFailed by remember(docUriKey, page.pageIndex, targetThumbWidth) {
                                    mutableStateOf(false)
                                }

                                LaunchedEffect(docUriKey, page.pageIndex, targetThumbWidth) {
                                    val current = thumbBitmap
                                    if (current == null || current.isRecycled) {
                                        thumbFailed = false
                                        val rendered = viewModel.getOrRenderThumbnail(page.pageIndex, targetThumbWidth)
                                        if (rendered != null) {
                                            thumbBitmap = rendered
                                        } else {
                                            thumbFailed = true
                                        }
                                    }
                                }

                                PageCard(
                                    pageIndex = page.pageIndex,
                                    bitmap = thumbBitmap,
                                    pageWidth = page.width,
                                    pageHeight = page.height,
                                    isFailed = thumbFailed,
                                    isSelected = page.isSelected,
                                    rotationAngle = page.rotationAngle,
                                    onToggleSelect = { viewModel.togglePageSelection(page.pageIndex) },
                                    onRotatePage = { viewModel.rotatePage(page.pageIndex) },
                                    onOpenPreview = { viewModel.setZoomPreviewPage(page) },
                                    onShareSingle = { viewModel.shareSinglePage(page.pageIndex) },
                                    onSaveSingle = { viewModel.saveSinglePage(page.pageIndex) }
                                )
                            }
                        }
                    }
                }
            }

            // Material 3 Expressive Floating Action Toolbar
            AnimatedVisibility(
                visible = state.pageItems.isNotEmpty(),
                enter = slideInVertically(
                    animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                    initialOffsetY = { it }
                ) + fadeIn(ExpressiveMotion.defaultEffectsSpec()),
                exit = slideOutVertically(
                    animationSpec = ExpressiveMotion.defaultSpatialSpec(),
                    targetOffsetY = { it }
                ) + fadeOut(ExpressiveMotion.defaultEffectsSpec()),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                ExpressiveFloatingToolbar(
                    selectedCount = selectedCount,
                    onShare = { viewModel.shareSelectedPages() },
                    onSave = { viewModel.saveSelectedPages() },
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) }
                )
            }

            // Semantic Scrim Loading Overlay
            if (state.isLoading) {
                Surface(
                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.36f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = MaterialTheme.shapes.extraLarge,
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 4.dp
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    text = state.loadingStatusMessage.ifEmpty { "Loading..." },
                                    style = EmphasizedTypography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Zoom Image Preview Dialog (immediately opens with fast thumbnail fallback, then upgrades to high-res)
    state.zoomPreviewPage?.let { page ->
        val docUriKey = state.docInfo?.uri?.toString() ?: documentUri.toString()
        var previewBmp by remember(docUriKey, page.pageIndex) {
            mutableStateOf(
                viewModel.getCachedThumbnail(page.pageIndex, DocumentViewerViewModel.FULL_PREVIEW_WIDTH)
                    ?: viewModel.getCachedThumbnail(page.pageIndex, DocumentViewerViewModel.THUMBNAIL_LIST_WIDTH)
                    ?: viewModel.getCachedThumbnail(page.pageIndex, DocumentViewerViewModel.THUMBNAIL_GRID_WIDTH)
            )
        }
        var previewFailed by remember(docUriKey, page.pageIndex) { mutableStateOf(false) }

        LaunchedEffect(docUriKey, page.pageIndex) {
            previewFailed = false
            val fullRes = viewModel.getOrRenderFullPreview(page.pageIndex)
            if (fullRes != null) {
                previewBmp = fullRes
            } else if (previewBmp == null) {
                previewFailed = true
            }
        }

        ZoomableImageDialog(
            bitmap = previewBmp,
            isFailed = previewFailed,
            pageNumber = page.displayPageNumber,
            totalPages = state.pageItems.size,
            rotationAngle = page.rotationAngle,
            onRotatePage = { viewModel.rotatePage(page.pageIndex) },
            onDismiss = { viewModel.setZoomPreviewPage(null) },
            onSharePage = { viewModel.shareSinglePage(page.pageIndex) },
            onSavePage = { viewModel.saveSinglePage(page.pageIndex) }
        )
    }

    // Conversion Settings Bottom Sheet
    if (state.showSettingsSheet) {
        SettingsBottomSheet(
            settings = state.conversionSettings,
            onSettingsChanged = { viewModel.updateSettings(it) },
            onDismiss = { viewModel.setShowSettingsSheet(false) }
        )
    }

    // Custom Page Range Dialog
    if (showRangeDialog) {
        AlertDialog(
            onDismissRequest = { showRangeDialog = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = {
                Text(
                    text = "Select Page Range",
                    style = EmphasizedTypography.headlineSmall
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter page numbers or ranges (e.g. 1, 3, 5-8):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customRangeText,
                        onValueChange = { customRangeText = it },
                        placeholder = { Text("1, 3, 5-8") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.selectCustomRange(customRangeText)
                        showRangeDialog = false
                    },
                    shape = CircleShape
                ) {
                    Text("Apply Range")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRangeDialog = false },
                    shape = CircleShape
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Export Success Dialog
    state.exportResult?.let { result ->
        AlertDialog(
            onDismissRequest = { viewModel.clearExportResult() },
            shape = MaterialTheme.shapes.extraLarge,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "Images Saved Successfully",
                    style = EmphasizedTypography.headlineSmall
                )
            },
            text = {
                Column {
                    Text(
                        text = "Saved ${result.savedCount} images to device storage.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = result.outputFolderPath,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Unique non-overwriting file names generated.",
                        style = EmphasizedTypography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearExportResult() },
                    shape = CircleShape
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                FilledTonalButton(
                    onClick = {
                        viewModel.clearExportResult()
                        viewModel.shareSelectedPages()
                    },
                    shape = CircleShape
                ) {
                    Text("Share Now")
                }
            }
        )
    }

    if (state.showTextEditor) {
        val docName = state.docInfo?.fileName ?: "document.txt"
        val isMono = docName.lowercase().let {
            it.endsWith(".json") || it.endsWith(".xml") || it.endsWith(".csv") ||
                it.endsWith(".html") || it.endsWith(".htm") || it.endsWith(".log")
        }
        QuickTextEditorDialog(
            fileName = docName,
            initialText = state.rawTextContent,
            useMonospace = isMono,
            onDismiss = { viewModel.dismissTextEditor() },
            onSaveCopy = { updated ->
                pendingSaveText = updated
                saveCopyLauncher.launch(docName)
            }
        )
    }

    state.markupPage?.let { page ->
        PageMarkupDialog(
            pageNumber = page.displayPageNumber,
            bitmap = page.bitmap,
            initialAnnotation = page.annotation,
            onDismiss = { viewModel.dismissMarkup() },
            onSave = { annotation -> viewModel.applyAnnotation(page.pageIndex, annotation) }
        )
    }
}
