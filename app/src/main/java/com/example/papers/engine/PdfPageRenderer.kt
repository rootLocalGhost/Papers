package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.papers.model.ExportQuality
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream

class PdfPageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private val renderLock = Any()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var cachedTempFile: File? = null

    val pageCount: Int
        get() = synchronized(renderLock) { pdfRenderer?.pageCount ?: 0 }

    init {
        open()
    }

    private fun open() {
        try {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            if (pfd != null) {
                try {
                    fileDescriptor = pfd
                    pdfRenderer = PdfRenderer(pfd)
                    return
                } catch (_: Exception) {
                    try { pfd.close() } catch (_: Exception) {}
                    fileDescriptor = null
                    pdfRenderer = null
                }
            }
        } catch (_: Exception) {}

        // Fallback for non-seekable content:// streams (e.g., pipes from messaging/cloud apps)
        val tempFile = File.createTempFile("pdf_doc_", ".pdf", context.cacheDir)
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Unable to open PDF input stream")
        inputStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        cachedTempFile = tempFile
        val pfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
        fileDescriptor = pfd
        pdfRenderer = PdfRenderer(pfd)
    }

    fun getPageDimensions(pageIndex: Int): Pair<Int, Int> = synchronized(renderLock) {
        val renderer = pdfRenderer ?: return Pair(0, 0)
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return Pair(0, 0)

        var page: PdfRenderer.Page? = null
        return try {
            page = renderer.openPage(pageIndex)
            Pair(page.width.coerceAtLeast(1), page.height.coerceAtLeast(1))
        } catch (_: Exception) {
            Pair(0, 0)
        } finally {
            try { page?.close() } catch (_: Exception) {}
        }
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 720): Bitmap? = synchronized(renderLock) {
        val renderer = pdfRenderer ?: return null
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null

        var page: PdfRenderer.Page? = null
        return try {
            page = renderer.openPage(pageIndex)
            val safeWidth = page.width.coerceAtLeast(1)
            val safeHeight = page.height.coerceAtLeast(1)
            val aspectRatio = safeHeight.toFloat() / safeWidth.toFloat()

            var renderWidth = targetWidth.coerceAtLeast(1)
            var renderHeight = (renderWidth * aspectRatio).toInt().coerceAtLeast(1)
            val maxDim = (targetWidth * 2).coerceIn(1440, 2400)
            if (renderHeight > maxDim) {
                val clampScale = maxDim.toFloat() / renderHeight.toFloat()
                renderHeight = maxDim
                renderWidth = (renderWidth * clampScale).toInt().coerceAtLeast(1)
            }

            // ARGB_8888 keeps small PDF typography crisp and artifact-free
            val bitmap = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            try { page?.close() } catch (_: Exception) {}
        }
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? = synchronized(renderLock) {
        val renderer = pdfRenderer ?: return null
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null

        var page: PdfRenderer.Page? = null
        return try {
            page = renderer.openPage(pageIndex)
            val safeWidth = page.width.coerceAtLeast(1)
            val safeHeight = page.height.coerceAtLeast(1)
            val scale = quality.scaleFactor

            var renderWidth = (safeWidth * scale).toInt().coerceAtLeast(1)
            var renderHeight = (safeHeight * scale).toInt().coerceAtLeast(1)
            val maxExportDim = 4096
            val longest = maxOf(renderWidth, renderHeight)
            if (longest > maxExportDim) {
                val clampScale = maxExportDim.toFloat() / longest.toFloat()
                renderWidth = (renderWidth * clampScale).toInt().coerceAtLeast(1)
                renderHeight = (renderHeight * clampScale).toInt().coerceAtLeast(1)
            }

            val bitmap = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            try { page?.close() } catch (_: Exception) {}
        }
    }

    override fun close() = synchronized(renderLock) {
        try {
            pdfRenderer?.close()
        } catch (_: Exception) {}
        pdfRenderer = null

        try {
            fileDescriptor?.close()
        } catch (_: Exception) {}
        fileDescriptor = null

        try {
            cachedTempFile?.delete()
        } catch (_: Exception) {}
        cachedTempFile = null
    }
}
