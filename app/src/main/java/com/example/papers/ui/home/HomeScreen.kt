package com.example.papers.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.papers.model.DocumentType
import com.example.papers.model.RecentDoc
import com.example.papers.theme.ExpressiveCookieShape
import com.example.papers.theme.LocalHapticsEnabled
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val recentDateFormat = ThreadLocal.withInitial {
    SimpleDateFormat("MMM d", Locale.getDefault())
}

private data class FormatTileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val mimeTypes: Array<String>,
    val isPrimary: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    onDocumentSelected: (Uri) -> Unit,
    onOpenSettings: () -> Unit
) {
    val recentDocs by viewModel.recentDocs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val filteredDocs by viewModel.filteredDocs.collectAsStateWithLifecycle()

    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(Unit) {
        viewModel.loadRecentDocs()
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { onDocumentSelected(it) }
    }

    val allowedMimeTypes = remember {
        arrayOf(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.ms-powerpoint",
            "text/plain",
            "text/markdown",
            "text/html",
            "text/csv",
            "application/json",
            "application/xml",
            "image/*",
            "*/*"
        )
    }

    val formatTiles = remember {
        listOf(
            FormatTileSpec(
                title = "PDF",
                subtitle = "Docs & pages",
                icon = Icons.Rounded.PictureAsPdf,
                mimeTypes = arrayOf("application/pdf"),
                isPrimary = true
            ),
            FormatTileSpec(
                title = "Word",
                subtitle = "DOCX & DOC",
                icon = Icons.Rounded.Description,
                mimeTypes = arrayOf(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/msword"
                )
            ),
            FormatTileSpec(
                title = "Sheets",
                subtitle = "XLSX & XLS",
                icon = Icons.Rounded.GridOn,
                mimeTypes = arrayOf(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.ms-excel"
                )
            ),
            FormatTileSpec(
                title = "Slides",
                subtitle = "PPTX & PPT",
                icon = Icons.Rounded.Slideshow,
                mimeTypes = arrayOf(
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/vnd.ms-powerpoint"
                )
            ),
            FormatTileSpec(
                title = "HTML",
                subtitle = "Web pages",
                icon = Icons.Rounded.Code,
                mimeTypes = arrayOf("text/html", "*/*")
            ),
            FormatTileSpec(
                title = "Text & MD",
                subtitle = "TXT, JSON, CSV",
                icon = Icons.AutoMirrored.Rounded.Article,
                mimeTypes = arrayOf("text/plain", "text/markdown", "text/csv", "application/json", "*/*")
            ),
            FormatTileSpec(
                title = "Images",
                subtitle = "PNG, JPG, WEBP",
                icon = Icons.Rounded.Image,
                mimeTypes = arrayOf("image/*")
            ),
            FormatTileSpec(
                title = "All files",
                subtitle = "Browse device",
                icon = Icons.Rounded.FolderOpen,
                mimeTypes = allowedMimeTypes
            )
        )
    }

    fun launchPicker(mimes: Array<String>) {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        documentPickerLauncher.launch(mimes)
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Papers",
                        style = MaterialTheme.typography.headlineLarge
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { launchPicker(allowedMimeTypes) },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Open") },
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            // Pill search bar
            if (recentDocs.isNotEmpty() || searchQuery.isNotBlank()) {
                item(key = "search_bar") {
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Search documents") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }

            // Spacious 2-column Expressive Format Grid (4 rows × 2 columns)
            item(key = "formats_header") {
                Text(
                    text = "Open by format",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)
                )
            }

            val rows = formatTiles.chunked(2)
            itemsIndexed(rows, key = { idx, _ -> "format_row_$idx" }) { _, rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { tile ->
                        FormatGridCard(
                            spec = tile,
                            modifier = Modifier.weight(1f),
                            onClick = { launchPicker(tile.mimeTypes) }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Recent documents
            if (recentDocs.isNotEmpty()) {
                item(key = "recent_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 24.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedTypeFilter != null || searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    viewModel.onTypeFilterChanged(null)
                                    viewModel.onSearchQueryChanged("")
                                }
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }

                item(key = "recent_filters") {
                    val types = remember(recentDocs) {
                        recentDocs.map { it.fileType }.distinct()
                    }
                    if (types.size > 1) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTypeFilter == null,
                                    onClick = { viewModel.onTypeFilterChanged(null) },
                                    label = { Text("All") },
                                    shape = CircleShape
                                )
                            }
                            types.forEach { type ->
                                item(key = "filter_${type.name}") {
                                    FilterChip(
                                        selected = selectedTypeFilter == type,
                                        onClick = { viewModel.onTypeFilterChanged(type) },
                                        label = { Text(type.displayLabel) },
                                        shape = CircleShape
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredDocs.isEmpty()) {
                    item(key = "no_matches") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching documents.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredDocs,
                        key = { _, doc -> doc.uriString }
                    ) { index, doc ->
                        RecentDocumentRow(
                            doc = doc,
                            onClick = { onDocumentSelected(Uri.parse(doc.uriString)) },
                            onTogglePin = { viewModel.togglePin(doc.uriString) },
                            onRemove = { viewModel.removeRecentDoc(doc.uriString) }
                        )
                        if (index < filteredDocs.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 76.dp, end = 20.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatGridCard(
    spec: FormatTileSpec,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = if (spec.isPrimary) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val badgeColor = if (spec.isPrimary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val badgeIconColor = if (spec.isPrimary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val titleColor = if (spec.isPrimary) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(ExpressiveCookieShape())
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = spec.title,
                    tint = badgeIconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 1
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RecentDocumentRow(
    doc: RecentDoc,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRemove: () -> Unit
) {
    val formattedDate = remember(doc.lastOpenedTimestamp) {
        recentDateFormat.get()?.format(Date(doc.lastOpenedTimestamp)) ?: ""
    }
    val icon = when (doc.fileType) {
        DocumentType.PDF -> Icons.Rounded.PictureAsPdf
        DocumentType.DOCX -> Icons.Rounded.Description
        DocumentType.XLSX -> Icons.Rounded.GridOn
        DocumentType.PPTX -> Icons.Rounded.Slideshow
        DocumentType.HTML -> Icons.Rounded.Code
        DocumentType.TEXT -> Icons.AutoMirrored.Rounded.Article
        DocumentType.IMAGE -> Icons.Rounded.Image
        DocumentType.UNKNOWN -> Icons.Rounded.Description
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(ExpressiveCookieShape())
                    .background(
                        if (doc.isPinned) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (doc.isPinned) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        headlineContent = {
            Text(
                text = doc.fileName,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        supportingContent = {
            Text(
                text = "${doc.fileType.displayLabel} • ${doc.pageCount} pages • $formattedDate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (doc.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (doc.isPinned) "Unpin" else "Pin",
                        tint = if (doc.isPinned) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove from recent",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    )
}
