package com.example.papers.ui.viewer

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.papers.engine.DocumentEngine
import com.example.papers.engine.ThumbnailCache
import com.example.papers.model.*
import com.example.papers.storage.ExportResult
import com.example.papers.storage.ImageExporter
import com.example.papers.storage.PageExportItem
import com.example.papers.storage.RecentDocumentsStore
import com.example.papers.storage.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ViewerUiState(
    val isLoading: Boolean = false,
    val loadingStatusMessage: String = "",
    val docInfo: DocumentInfo? = null,
    val pageItems: List<PageItem> = emptyList(),
    val isGridView: Boolean = true,
    val conversionSettings: ConversionSettings = ConversionSettings(),
    val showSettingsSheet: Boolean = false,
    val zoomPreviewPage: PageItem? = null,
    val exportResult: ExportResult? = null,
    val shareIntent: Intent? = null,
    val errorMessage: String? = null
)

class DocumentViewerViewModel(application: Application) : AndroidViewModel(application) {

    private val exporter = ImageExporter(application)
    private val recentStore = RecentDocumentsStore.getInstance(application)
    private val settingsStore = SettingsStore.getInstance(application)
    private var documentEngine: DocumentEngine? = null

    private val _uiState = MutableStateFlow(ViewerUiState())
    val uiState: StateFlow<ViewerUiState> = _uiState.asStateFlow()

    init {
        val appDefaults = settingsStore.settings.value
        _uiState.value = _uiState.value.copy(
            isGridView = appDefaults.defaultViewerLayout == ViewerLayout.GRID,
            conversionSettings = ConversionSettings(
                format = appDefaults.defaultFormat,
                quality = appDefaults.defaultQuality,
                jpegQuality = appDefaults.defaultJpegQuality,
                scalePercent = appDefaults.defaultScalePercent,
                customSubfolder = appDefaults.defaultSubfolder,
                grayscale = appDefaults.defaultGrayscale,
                zeroPadPageNumbers = appDefaults.zeroPadPageNumbers
            )
        )
    }

    fun loadDocument(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Opening document...",
                errorMessage = null
            )

            withContext(Dispatchers.IO) {
                try {
                    val appDefaults = settingsStore.settings.value
                    val engine = DocumentEngine(getApplication())
                    documentEngine = engine
                    val info = engine.openDocument(
                        uri = uri,
                        paperStyle = appDefaults.paperStyle,
                        textFontSizeSp = appDefaults.textFontSizeSp
                    )

                    if (info == null || info.pageCount <= 0) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to open document or document is empty."
                        )
                        return@withContext
                    }

                    recentStore.addRecentDocument(
                        RecentDoc(
                            uriString = uri.toString(),
                            fileName = info.fileName,
                            fileType = info.type,
                            pageCount = info.pageCount,
                            lastOpenedTimestamp = System.currentTimeMillis()
                        )
                    )

                    // 1. Instantly create page skeleton items with exact aspect ratio
                    val initialItems = ArrayList<PageItem>(info.pageCount)
                    for (i in 0 until info.pageCount) {
                        val (w, h) = engine.getPageDimensions(i)
                        initialItems.add(
                            PageItem(
                                pageIndex = i,
                                displayPageNumber = i + 1,
                                width = if (w > 0) w else 300,
                                height = if (h > 0) h else 424,
                                bitmap = null,
                                isSelected = appDefaults.autoSelectAllPages,
                                rotationAngle = 0
                            )
                        )
                    }

                    // 2. Set UI ready instantly without rendering delay
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        docInfo = info,
                        pageItems = initialItems
                    )

                    // 3. Eagerly render only the first visible pages off-thread in batched chunks;
                    // remaining pages render on-demand as the user scrolls
                    val eagerLimit = minOf(info.pageCount, 12)
                    val batchSize = 4
                    val batchItems = ArrayList(initialItems)
                    var dirty = false

                    for (i in 0 until eagerLimit) {
                        val cached = ThumbnailCache.get(info.uri.toString(), i, 0)
                        val thumbBmp = cached ?: engine.renderThumbnail(i, targetWidth = 360)?.also {
                            ThumbnailCache.put(info.uri.toString(), i, 0, it)
                        }

                        if (thumbBmp != null) {
                            batchItems[i] = batchItems[i].copy(
                                bitmap = thumbBmp,
                                width = thumbBmp.width,
                                height = thumbBmp.height
                            )
                            dirty = true
                        }

                        if (dirty && ((i + 1) % batchSize == 0 || i == eagerLimit - 1)) {
                            _uiState.value = _uiState.value.copy(pageItems = ArrayList(batchItems))
                            dirty = false
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Error loading document: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    suspend fun getOrRenderThumbnail(pageIndex: Int, rotation: Int): Bitmap? = withContext(Dispatchers.IO) {
        val uri = _uiState.value.docInfo?.uri?.toString() ?: return@withContext null
        val cached = ThumbnailCache.get(uri, pageIndex, rotation)
        if (cached != null && !cached.isRecycled) return@withContext cached

        val engine = documentEngine ?: return@withContext null
        val bmp = engine.renderThumbnail(pageIndex, targetWidth = 360) ?: return@withContext null
        ThumbnailCache.put(uri, pageIndex, rotation, bmp)
        bmp
    }

    fun togglePageSelection(pageIndex: Int) {
        val updated = _uiState.value.pageItems.map {
            if (it.pageIndex == pageIndex) it.copy(isSelected = !it.isSelected) else it
        }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun rotatePage(pageIndex: Int) {
        val currentItems = _uiState.value.pageItems
        val targetPage = currentItems.find { it.pageIndex == pageIndex } ?: return
        val newAngle = (targetPage.rotationAngle + 90) % 360

        val updatedItems = currentItems.map {
            if (it.pageIndex == pageIndex) it.copy(rotationAngle = newAngle) else it
        }
        val currentZoom = _uiState.value.zoomPreviewPage
        val updatedZoom = if (currentZoom?.pageIndex == pageIndex) {
            currentZoom.copy(rotationAngle = newAngle)
        } else {
            currentZoom
        }
        _uiState.value = _uiState.value.copy(pageItems = updatedItems, zoomPreviewPage = updatedZoom)
    }

    fun rotateSelectedPages() {
        val updatedItems = _uiState.value.pageItems.map { item ->
            if (item.isSelected) item.copy(rotationAngle = (item.rotationAngle + 90) % 360) else item
        }
        _uiState.value = _uiState.value.copy(pageItems = updatedItems)
    }

    fun selectAllPages(select: Boolean) {
        val updated = _uiState.value.pageItems.map { it.copy(isSelected = select) }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun selectOddPages() {
        val updated = _uiState.value.pageItems.map {
            it.copy(isSelected = (it.displayPageNumber % 2 != 0))
        }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun selectEvenPages() {
        val updated = _uiState.value.pageItems.map {
            it.copy(isSelected = (it.displayPageNumber % 2 == 0))
        }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun invertSelection() {
        val updated = _uiState.value.pageItems.map {
            it.copy(isSelected = !it.isSelected)
        }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun selectCustomRange(rangeStr: String) {
        val selectedIndices = parseRangeStringToIndices(rangeStr, _uiState.value.pageItems.size)
        val updated = _uiState.value.pageItems.map {
            it.copy(isSelected = selectedIndices.contains(it.pageIndex))
        }
        _uiState.value = _uiState.value.copy(pageItems = updated)
    }

    fun toggleViewMode() {
        _uiState.value = _uiState.value.copy(isGridView = !_uiState.value.isGridView)
    }

    fun setShowSettingsSheet(show: Boolean) {
        _uiState.value = _uiState.value.copy(showSettingsSheet = show)
    }

    fun updateSettings(settings: ConversionSettings) {
        _uiState.value = _uiState.value.copy(conversionSettings = settings)
    }

    fun setZoomPreviewPage(page: PageItem?) {
        _uiState.value = _uiState.value.copy(zoomPreviewPage = page)
    }

    fun saveSelectedPages() {
        val selectedPages = _uiState.value.pageItems.filter { it.isSelected }
        if (selectedPages.isEmpty()) return

        val docName = _uiState.value.docInfo?.fileName ?: "document"
        val settings = _uiState.value.conversionSettings

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Converting & saving images..."
            )

            withContext(Dispatchers.IO) {
                val engine = documentEngine
                val exportItems = mutableListOf<PageExportItem>()

                for ((idx, page) in selectedPages.withIndex()) {
                    _uiState.value = _uiState.value.copy(
                        loadingStatusMessage = "Exporting page ${idx + 1} of ${selectedPages.size}..."
                    )
                    val highResBmp = engine?.renderPage(page.pageIndex, settings.quality)
                        ?: page.bitmap
                    if (highResBmp != null) {
                        exportItems.add(
                            PageExportItem(
                                pageIndex = page.pageIndex,
                                bitmap = highResBmp,
                                rotationAngle = page.rotationAngle
                            )
                        )
                    }
                }

                val result = exporter.saveImagesToDevice(exportItems, docName, settings)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportResult = result
                )
            }
        }
    }

    fun shareSelectedPages() {
        val selectedPages = _uiState.value.pageItems.filter { it.isSelected }
        if (selectedPages.isEmpty()) return

        val docName = _uiState.value.docInfo?.fileName ?: "document"
        val settings = _uiState.value.conversionSettings

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Preparing images for sharing..."
            )

            withContext(Dispatchers.IO) {
                val engine = documentEngine
                val exportItems = mutableListOf<PageExportItem>()

                for ((idx, page) in selectedPages.withIndex()) {
                    _uiState.value = _uiState.value.copy(
                        loadingStatusMessage = "Processing page ${idx + 1} of ${selectedPages.size}..."
                    )
                    val highResBmp = engine?.renderPage(page.pageIndex, settings.quality)
                        ?: page.bitmap
                    if (highResBmp != null) {
                        exportItems.add(
                            PageExportItem(
                                pageIndex = page.pageIndex,
                                bitmap = highResBmp,
                                rotationAngle = page.rotationAngle
                            )
                        )
                    }
                }

                val shareIntent = exporter.shareImages(exportItems, docName, settings)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    shareIntent = shareIntent
                )
            }
        }
    }

    fun shareSinglePage(pageIndex: Int) {
        val page = _uiState.value.pageItems.find { it.pageIndex == pageIndex } ?: return
        val docName = _uiState.value.docInfo?.fileName ?: "document"
        val settings = _uiState.value.conversionSettings

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Preparing page for sharing..."
            )

            withContext(Dispatchers.IO) {
                val bmp = documentEngine?.renderPage(pageIndex, settings.quality) ?: page.bitmap
                if (bmp != null) {
                    val item = PageExportItem(pageIndex = pageIndex, bitmap = bmp, rotationAngle = page.rotationAngle)
                    val shareIntent = exporter.shareImages(listOf(item), docName, settings)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        shareIntent = shareIntent
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun saveSinglePage(pageIndex: Int) {
        val page = _uiState.value.pageItems.find { it.pageIndex == pageIndex } ?: return
        val docName = _uiState.value.docInfo?.fileName ?: "document"
        val settings = _uiState.value.conversionSettings

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Saving page image..."
            )

            withContext(Dispatchers.IO) {
                val bmp = documentEngine?.renderPage(pageIndex, settings.quality) ?: page.bitmap
                if (bmp != null) {
                    val item = PageExportItem(pageIndex = pageIndex, bitmap = bmp, rotationAngle = page.rotationAngle)
                    val result = exporter.saveImagesToDevice(listOf(item), docName, settings)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        exportResult = result
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun clearExportResult() {
        _uiState.value = _uiState.value.copy(exportResult = null)
    }

    fun clearShareIntent() {
        _uiState.value = _uiState.value.copy(shareIntent = null)
    }

    private fun parseRangeStringToIndices(rangeStr: String, maxPages: Int): Set<Int> {
        val result = mutableSetOf<Int>()
        if (rangeStr.isBlank()) return result

        val parts = rangeStr.split(",")
        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.contains("-")) {
                val rangeParts = trimmed.split("-")
                if (rangeParts.size == 2) {
                    val start = rangeParts[0].toIntOrNull()
                    val end = rangeParts[1].toIntOrNull()
                    if (start != null && end != null) {
                        val first = start.coerceIn(1, maxPages)
                        val last = end.coerceIn(1, maxPages)
                        val min = minOf(first, last)
                        val max = maxOf(first, last)
                        for (p in min..max) {
                            result.add(p - 1)
                        }
                    }
                }
            } else {
                val single = trimmed.toIntOrNull()
                if (single != null && single in 1..maxPages) {
                    result.add(single - 1)
                }
            }
        }
        return result
    }

    override fun onCleared() {
        super.onCleared()
        documentEngine?.close()
        documentEngine = null
        ThumbnailCache.clear()
    }
}