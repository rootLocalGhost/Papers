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
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Immutable
data class ViewerUiState(
    val isLoading: Boolean = false,
    val loadingStatusMessage: String = "",
    val docInfo: DocumentInfo? = null,
    val pageItems: List<PageItem> = emptyList(),
    val isGridView: Boolean = true,
    val isReaderMode: Boolean = true,
    val rawTextContent: String = "",
    val showTextEditor: Boolean = false,
    val markupPage: PageItem? = null,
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
    private var loadJob: Job? = null
    private val renderMutex = Mutex()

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
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Opening document...",
                errorMessage = null,
                docInfo = null,
                pageItems = emptyList()
            )

            withContext(Dispatchers.IO) {
                try {
                    val appDefaults = settingsStore.settings.value
                    val newEngine = DocumentEngine(getApplication())

                    val info = renderMutex.withLock {
                        documentEngine?.close()
                        documentEngine = newEngine
                        newEngine.openDocument(
                            uri = uri,
                            paperStyle = appDefaults.paperStyle,
                            textFontSizeSp = appDefaults.textFontSizeSp
                        )
                    }

                    currentCoroutineContext().ensureActive()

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

                    // Load raw text for HTML WebView and quick text editing.
                    val rawText = if (info.type == DocumentType.TEXT || info.type == DocumentType.HTML) {
                        DocumentEngine.readRawText(getApplication(), uri)
                    } else {
                        ""
                    }
                    _uiState.value = _uiState.value.copy(rawTextContent = rawText)

                    // 1. Probe dimensions only for the initial batch so even 1,000+ page PDFs open instantly
                    val probeLimit = minOf(info.pageCount, 24)
                    val firstDim = renderMutex.withLock { newEngine.getPageDimensions(0) }
                    val fallbackW = if (firstDim.first > 0) firstDim.first else 595
                    val fallbackH = if (firstDim.second > 0) firstDim.second else 842

                    val initialItems = ArrayList<PageItem>(info.pageCount)
                    for (i in 0 until info.pageCount) {
                        val (w, h) = if (i == 0) {
                            firstDim
                        } else if (i < probeLimit) {
                            renderMutex.withLock {
                                currentCoroutineContext().ensureActive()
                                newEngine.getPageDimensions(i)
                            }
                        } else {
                            fallbackW to fallbackH
                        }
                        initialItems.add(
                            PageItem(
                                pageIndex = i,
                                displayPageNumber = i + 1,
                                width = if (w > 0) w else fallbackW,
                                height = if (h > 0) h else fallbackH,
                                bitmap = null,
                                isSelected = appDefaults.autoSelectAllPages,
                                rotationAngle = 0
                            )
                        )
                    }

                    // 2. Show page grid immediately; visible PageCards render crisp previews on demand
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        docInfo = info,
                        pageItems = initialItems
                    )
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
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

    fun getCachedThumbnail(pageIndex: Int, targetWidth: Int): Bitmap? {
        val uri = _uiState.value.docInfo?.uri?.toString() ?: return null
        return ThumbnailCache.get(uri, pageIndex, targetWidth)
    }

    suspend fun getOrRenderThumbnail(pageIndex: Int, targetWidth: Int = THUMBNAIL_GRID_WIDTH): Bitmap? =
        withContext(Dispatchers.IO) {
            val uri = _uiState.value.docInfo?.uri?.toString() ?: return@withContext null
            ThumbnailCache.get(uri, pageIndex, targetWidth)?.let { return@withContext it }

            renderMutex.withLock {
                currentCoroutineContext().ensureActive()
                ThumbnailCache.get(uri, pageIndex, targetWidth)?.let { return@withContext it }

                val engine = documentEngine ?: return@withContext null
                val bmp = engine.renderThumbnail(pageIndex, targetWidth = targetWidth)
                    ?: return@withContext null
                ThumbnailCache.put(uri, pageIndex, targetWidth, bmp)
                bmp
            }
        }

    suspend fun getOrRenderFullPreview(pageIndex: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            val uri = _uiState.value.docInfo?.uri?.toString() ?: return@withContext null
            ThumbnailCache.get(uri, pageIndex, FULL_PREVIEW_WIDTH)?.let { return@withContext it }

            renderMutex.withLock {
                currentCoroutineContext().ensureActive()
                ThumbnailCache.get(uri, pageIndex, FULL_PREVIEW_WIDTH)?.let { return@withContext it }

                val engine = documentEngine ?: return@withContext null
                val bmp = engine.renderThumbnail(pageIndex, targetWidth = FULL_PREVIEW_WIDTH)
                    ?: engine.renderPage(pageIndex, ExportQuality.HIGH)
                    ?: return@withContext null
                ThumbnailCache.put(uri, pageIndex, FULL_PREVIEW_WIDTH, bmp)
                bmp
            }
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
        val rotations = selectedPages.associate { it.pageIndex to it.rotationAngle }
        val pageIndices = selectedPages.map { it.pageIndex }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingStatusMessage = "Converting & saving images..."
            )

            withContext(Dispatchers.IO) {
                val result = renderMutex.withLock {
                    val engine = documentEngine
                    exporter.savePagesStreaming(
                        pageIndices = pageIndices,
                        rotations = rotations,
                        docFileName = docName,
                        settings = settings,
                        renderPageBitmap = { pageIdx ->
                            engine?.renderPage(pageIdx, settings.quality)
                        },
                        onProgress = { completed, total ->
                            _uiState.value = _uiState.value.copy(
                                loadingStatusMessage = "Exporting page $completed of $total..."
                            )
                        }
                    )
                }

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
                val exportItems = mutableListOf<PageExportItem>()

                renderMutex.withLock {
                    val engine = documentEngine
                    for ((idx, page) in selectedPages.withIndex()) {
                        _uiState.value = _uiState.value.copy(
                            loadingStatusMessage = "Processing page ${idx + 1} of ${selectedPages.size}..."
                        )
                        val highResBmp = engine?.renderPage(page.pageIndex, settings.quality)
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
                }

                val shareIntent = exporter.shareImages(exportItems, docName, settings)
                exportItems.forEach { item ->
                    if (!item.bitmap.isRecycled) item.bitmap.recycle()
                }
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
                val bmp = renderMutex.withLock {
                    documentEngine?.renderPage(pageIndex, settings.quality)
                }
                if (bmp != null) {
                    val item = PageExportItem(pageIndex = pageIndex, bitmap = bmp, rotationAngle = page.rotationAngle)
                    val shareIntent = exporter.shareImages(listOf(item), docName, settings)
                    if (!bmp.isRecycled) bmp.recycle()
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
                val result = renderMutex.withLock {
                    val engine = documentEngine
                    exporter.savePagesStreaming(
                        pageIndices = listOf(pageIndex),
                        rotations = mapOf(pageIndex to page.rotationAngle),
                        docFileName = docName,
                        settings = settings,
                        renderPageBitmap = { idx ->
                            engine?.renderPage(idx, settings.quality)
                        }
                    )
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportResult = result
                )
            }
        }
    }

    fun toggleReaderMode() {
        _uiState.value = _uiState.value.copy(isReaderMode = !_uiState.value.isReaderMode)
    }

    fun setReaderMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isReaderMode = enabled)
    }

    fun openTextEditor() {
        _uiState.value = _uiState.value.copy(showTextEditor = true)
    }

    fun dismissTextEditor() {
        _uiState.value = _uiState.value.copy(showTextEditor = false)
    }

    fun saveEditedTextToUri(newText: String, targetUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                getApplication<Application>().contentResolver.openOutputStream(targetUri)?.use { out ->
                    out.write(newText.toByteArray(Charsets.UTF_8))
                }
                _uiState.value = _uiState.value.copy(
                    rawTextContent = newText,
                    showTextEditor = false
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Could not save edited document."
                )
            }
        }
    }

    fun openMarkup(page: PageItem) {
        _uiState.value = _uiState.value.copy(markupPage = page)
    }

    fun dismissMarkup() {
        _uiState.value = _uiState.value.copy(markupPage = null)
    }

    fun applyAnnotation(pageIndex: Int, annotation: PageAnnotation) {
        val updated = _uiState.value.pageItems.map { item ->
            if (item.pageIndex == pageIndex) item.copy(annotation = annotation) else item
        }
        _uiState.value = _uiState.value.copy(
            pageItems = updated,
            markupPage = null
        )
    }

    fun movePage(pageIndex: Int, delta: Int) {
        val list = _uiState.value.pageItems.toMutableList()
        val currentIdx = list.indexOfFirst { it.pageIndex == pageIndex }
        if (currentIdx == -1) return
        val newIdx = (currentIdx + delta).coerceIn(0, list.lastIndex)
        if (newIdx == currentIdx) return
        val item = list.removeAt(currentIdx)
        list.add(newIdx, item)
        _uiState.value = _uiState.value.copy(pageItems = list)
    }

    fun removePageFromQueue(pageIndex: Int) {
        val updated = _uiState.value.pageItems.filterNot { it.pageIndex == pageIndex }
        _uiState.value = _uiState.value.copy(pageItems = updated)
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
        loadJob?.cancel()
        documentEngine?.close()
        documentEngine = null
        ThumbnailCache.clear()
    }

    companion object {
        const val THUMBNAIL_GRID_WIDTH = 720
        const val THUMBNAIL_LIST_WIDTH = 1080
        const val FULL_PREVIEW_WIDTH = 1600
    }
}
