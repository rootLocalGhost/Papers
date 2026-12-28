package com.example.papers.model

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

enum class DocumentType(val displayLabel: String) {
    PDF("PDF"),
    DOCX("Word"),
    XLSX("Spreadsheet"),
    PPTX("Presentation"),
    TEXT("Text / MD"),
    HTML("HTML"),
    IMAGE("Image"),
    UNKNOWN("File")
}

enum class ImageFormat(val extension: String, val mimeType: String) {
    PNG("png", "image/png"),
    JPEG("jpg", "image/jpeg"),
    WEBP("webp", "image/webp")
}

enum class ExportQuality(val dpi: Int, val label: String, val scaleFactor: Float) {
    STANDARD(150, "Standard (150 DPI)", 1.5f),
    HIGH(200, "High (200 DPI)", 2.0f),
    ULTRA(300, "Ultra HD (300 DPI)", 3.0f)
}

enum class PaperStyle(
    val label: String,
    val backgroundColor: Int,
    val textColor: Int
) {
    CRISP_WHITE("Crisp White", 0xFFFFFFFF.toInt(), 0xFF141F0D.toInt()),
    WARM_SEPIA("Warm Sepia", 0xFFFBF3E4.toInt(), 0xFF3E2E1E.toInt()),
    DARK_SLATE("Dark Paper", 0xFF151C10.toInt(), 0xFFF1F6EA.toInt())
}

enum class MarkupTool(val label: String) {
    PEN("Pen"),
    HIGHLIGHTER("Highlight"),
    NOTE("Note")
}

@Immutable
data class MarkupStroke(
    val points: List<Pair<Float, Float>>, // Normalized 0..1 coordinates
    val colorArgb: Long,
    val strokeWidthFraction: Float,
    val isHighlighter: Boolean = false
)

@Immutable
data class MarkupNote(
    val x: Float, // Normalized 0..1
    val y: Float, // Normalized 0..1
    val text: String
)

@Immutable
data class PageAnnotation(
    val strokes: List<MarkupStroke> = emptyList(),
    val notes: List<MarkupNote> = emptyList()
)

@Immutable
data class DocumentInfo(
    val uri: Uri,
    val fileName: String,
    val fileSize: Long,
    val type: DocumentType,
    val pageCount: Int
)

@Stable
data class PageItem(
    val pageIndex: Int, // 0-based
    val displayPageNumber: Int, // 1-based (pageIndex + 1)
    val width: Int,
    val height: Int,
    val bitmap: Bitmap? = null,
    val isSelected: Boolean = true,
    val rotationAngle: Int = 0, // 0, 90, 180, 270 degrees
    val annotation: PageAnnotation = PageAnnotation()
)

@Immutable
data class ConversionSettings(
    val format: ImageFormat = ImageFormat.PNG,
    val quality: ExportQuality = ExportQuality.HIGH,
    val jpegQuality: Int = 90,
    val scalePercent: Int = 100, // 100%, 75%, 50%
    val customSubfolder: String = "", // Sanitized subfolder inside Pictures/Papers/
    val grayscale: Boolean = false,
    val zeroPadPageNumbers: Boolean = true
)

@Immutable
data class RecentDoc(
    val uriString: String,
    val fileName: String,
    val fileType: DocumentType,
    val pageCount: Int,
    val lastOpenedTimestamp: Long,
    val isPinned: Boolean = false
)

@Immutable
data class ExportedImageItem(
    val uri: Uri,
    val displayName: String,
    val relativePath: String,
    val sizeBytes: Long,
    val dateAddedSeconds: Long,
    val width: Int,
    val height: Int
)
