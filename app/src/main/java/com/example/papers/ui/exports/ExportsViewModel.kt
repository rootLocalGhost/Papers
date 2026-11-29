package com.example.papers.ui.exports

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.papers.model.ExportedImageItem
import com.example.papers.storage.ImageExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ExportsUiState(
    val isLoading: Boolean = true,
    val items: List<ExportedImageItem> = emptyList(),
    val previewItem: ExportedImageItem? = null
)

class ExportsViewModel(application: Application) : AndroidViewModel(application) {

    private val exporter = ImageExporter(application)

    private val _uiState = MutableStateFlow(ExportsUiState())
    val uiState: StateFlow<ExportsUiState> = _uiState.asStateFlow()

    fun loadExports() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val list = withContext(Dispatchers.IO) {
                exporter.queryExportedImages()
            }
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                items = list
            )
        }
    }

    fun openPreview(item: ExportedImageItem?) {
        _uiState.value = _uiState.value.copy(previewItem = item)
    }

    fun deleteItem(uri: Uri) {
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                exporter.deleteExportedImage(uri)
            }
            if (deleted) {
                _uiState.value = _uiState.value.copy(
                    items = _uiState.value.items.filterNot { it.uri == uri },
                    previewItem = if (_uiState.value.previewItem?.uri == uri) null else _uiState.value.previewItem
                )
            }
        }
    }

    fun createShareIntent(item: ExportedImageItem): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, item.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
