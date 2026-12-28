package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import com.example.papers.model.DocumentInfo
import com.example.papers.model.DocumentType
import com.example.papers.model.ExportQuality
import com.example.papers.model.PaperStyle
import java.io.BufferedReader
import java.io.Closeable
import java.io.InputStreamReader

class DocumentEngine(private val context: Context) : Closeable {

    private var pdfRenderer: PdfPageRenderer? = null
    private var docxRenderer: DocxPageRenderer? = null
    private var xlsxRenderer: XlsxPageRenderer? = null
    private var pptxRenderer: PptxPageRenderer? = null
    private var textRenderer: TextPageRenderer? = null
    private var imageRenderer: ImagePageRenderer? = null

    var currentDocInfo: DocumentInfo? = null
        private set

    fun openDocument(
        uri: Uri,
        paperStyle: PaperStyle = PaperStyle.CRISP_WHITE,
        textFontSizeSp: Int = 14
    ): DocumentInfo? {
        close()

        val fileName = getFileName(context, uri)
        val fileSize = getFileSize(context, uri)
        val docType = detectDocumentType(fileName, context, uri)

        try {
            val pageCount = when (docType) {
                DocumentType.PDF -> {
                    PdfPageRenderer(context, uri).also { pdfRenderer = it }.pageCount
                }
                DocumentType.DOCX -> {
                    DocxPageRenderer(context, uri).also { docxRenderer = it }.pageCount
                }
                DocumentType.XLSX -> {
                    XlsxPageRenderer(context, uri).also { xlsxRenderer = it }.pageCount
                }
                DocumentType.PPTX -> {
                    PptxPageRenderer(context, uri).also { pptxRenderer = it }.pageCount
                }
                DocumentType.TEXT -> {
                    TextPageRenderer(
                        context = context,
                        uri = uri,
                        fileName = fileName,
                        isHtml = false,
                        paperStyle = paperStyle,
                        baseFontSizeSp = textFontSizeSp
                    ).also { textRenderer = it }.pageCount
                }
                DocumentType.HTML -> {
                    TextPageRenderer(
                        context = context,
                        uri = uri,
                        fileName = fileName,
                        isHtml = true,
                        paperStyle = paperStyle,
                        baseFontSizeSp = textFontSizeSp
                    ).also { textRenderer = it }.pageCount
                }
                DocumentType.IMAGE -> {
                    ImagePageRenderer(context, uri).also { imageRenderer = it }.pageCount
                }
                DocumentType.UNKNOWN -> return null
            }

            currentDocInfo = DocumentInfo(
                uri = uri,
                fileName = fileName,
                fileSize = fileSize,
                type = docType,
                pageCount = pageCount
            )
            return currentDocInfo
        } catch (e: Exception) {
            e.printStackTrace()
            close()
            return null
        }
    }

    fun getPageDimensions(pageIndex: Int): Pair<Int, Int> {
        return pdfRenderer?.getPageDimensions(pageIndex)
            ?: docxRenderer?.getPageDimensions(pageIndex)
            ?: xlsxRenderer?.getPageDimensions(pageIndex)
            ?: pptxRenderer?.getPageDimensions(pageIndex)
            ?: textRenderer?.getPageDimensions(pageIndex)
            ?: imageRenderer?.getPageDimensions(pageIndex)
            ?: Pair(0, 0)
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 360): Bitmap? {
        return pdfRenderer?.renderThumbnail(pageIndex, targetWidth)
            ?: docxRenderer?.renderThumbnail(pageIndex, targetWidth)
            ?: xlsxRenderer?.renderThumbnail(pageIndex, targetWidth)
            ?: pptxRenderer?.renderThumbnail(pageIndex, targetWidth)
            ?: textRenderer?.renderThumbnail(pageIndex, targetWidth)
            ?: imageRenderer?.renderThumbnail(pageIndex, targetWidth)
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        return pdfRenderer?.renderPage(pageIndex, quality)
            ?: docxRenderer?.renderPage(pageIndex, quality)
            ?: xlsxRenderer?.renderPage(pageIndex, quality)
            ?: pptxRenderer?.renderPage(pageIndex, quality)
            ?: textRenderer?.renderPage(pageIndex, quality)
            ?: imageRenderer?.renderPage(pageIndex, quality)
    }

    override fun close() {
        try { pdfRenderer?.close() } catch (_: Exception) {}
        pdfRenderer = null

        try { docxRenderer?.close() } catch (_: Exception) {}
        docxRenderer = null

        try { xlsxRenderer?.close() } catch (_: Exception) {}
        xlsxRenderer = null

        try { pptxRenderer?.close() } catch (_: Exception) {}
        pptxRenderer = null

        try { textRenderer?.close() } catch (_: Exception) {}
        textRenderer = null

        try { imageRenderer?.close() } catch (_: Exception) {}
        imageRenderer = null

        currentDocInfo = null
    }

    companion object {
        private val TEXT_EXTENSIONS = setOf(".txt", ".md", ".markdown", ".csv", ".json", ".xml", ".log", ".kt", ".java", ".py", ".js", ".css", ".yaml", ".yml")
        private val HTML_EXTENSIONS = setOf(".html", ".htm")
        private val XLSX_EXTENSIONS = setOf(".xlsx", ".xls")
        private val PPTX_EXTENSIONS = setOf(".pptx", ".ppt")
        private val IMAGE_EXTENSIONS = setOf(".png", ".jpg", ".jpeg", ".webp", ".bmp", ".gif")

        fun detectDocumentType(fileName: String, context: Context, uri: Uri): DocumentType {
            val lower = fileName.lowercase()
            if (lower.endsWith(".pdf")) return DocumentType.PDF
            if (lower.endsWith(".docx") || lower.endsWith(".doc")) return DocumentType.DOCX
            if (XLSX_EXTENSIONS.any { lower.endsWith(it) }) return DocumentType.XLSX
            if (PPTX_EXTENSIONS.any { lower.endsWith(it) }) return DocumentType.PPTX
            if (HTML_EXTENSIONS.any { lower.endsWith(it) }) return DocumentType.HTML
            if (TEXT_EXTENSIONS.any { lower.endsWith(it) }) return DocumentType.TEXT
            if (IMAGE_EXTENSIONS.any { lower.endsWith(it) }) return DocumentType.IMAGE

            val mimeType = context.contentResolver.getType(uri)?.lowercase() ?: ""
            return when {
                mimeType.contains("pdf") -> DocumentType.PDF
                mimeType.contains("spreadsheet") || mimeType.contains("excel") -> DocumentType.XLSX
                mimeType.contains("presentation") || mimeType.contains("powerpoint") -> DocumentType.PPTX
                mimeType.contains("word") || mimeType.contains("officedocument") -> DocumentType.DOCX
                mimeType.contains("html") -> DocumentType.HTML
                mimeType.startsWith("text/") || mimeType.contains("json") || mimeType.contains("xml") -> DocumentType.TEXT
                mimeType.startsWith("image/") -> DocumentType.IMAGE
                else -> DocumentType.UNKNOWN
            }
        }

        /**
         * Reads UTF-8 text from [uri] with a 500 KB cap for safe editing and HTML viewing.
         */
        fun readRawText(context: Context, uri: Uri, maxChars: Int = 500_000): String {
            val sb = StringBuilder()
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        val buffer = CharArray(8192)
                        var read: Int
                        while (reader.read(buffer).also { read = it } != -1) {
                            val remaining = maxChars - sb.length
                            if (remaining <= 0) break
                            sb.append(buffer, 0, minOf(read, remaining))
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return sb.toString()
        }

        fun getFileName(context: Context, uri: Uri): String {
            var result: String? = null
            if (uri.scheme == "content") {
                try {
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIndex != -1) {
                                result = cursor.getString(nameIndex)
                            }
                        }
                    }
                } catch (_: Exception) {}
            }
            if (result == null) {
                result = uri.path
                val cut = result?.lastIndexOf('/') ?: -1
                if (cut != -1) {
                    result = result?.substring(cut + 1)
                }
            }
            return result ?: "document"
        }

        fun getFileSize(context: Context, uri: Uri): Long {
            var size = 0L
            if (uri.scheme == "content") {
                try {
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIndex != -1) {
                                size = cursor.getLong(sizeIndex)
                            }
                        }
                    }
                } catch (_: Exception) {}
            }
            return size
        }
    }
}
