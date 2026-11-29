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

class PdfPageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private val renderLock = Any()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    val pageCount: Int
        get() = pdfRenderer?.pageCount ?: 0

    init {
        open()
    }

    private fun open() {
        fileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
        fileDescriptor?.let { fd ->
            pdfRenderer = PdfRenderer(fd)
        }
    }

    fun getPageDimensions(pageIndex: Int): Pair<Int, Int> = synchronized(renderLock) {
        val renderer = pdfRenderer ?: return Pair(0, 0)
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return Pair(0, 0)

        var page: PdfRenderer.Page? = null
        return try {
            page = renderer.openPage(pageIndex)
            Pair(page.width, page.height)
        } catch (_: Exception) {
            Pair(0, 0)
        } finally {
            try { page?.close() } catch (_: Exception) {}
        }
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 360): Bitmap? = synchronized(renderLock) {
        val renderer = pdfRenderer ?: return null
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null

        var page: PdfRenderer.Page? = null
        return try {
            page = renderer.openPage(pageIndex)
            val aspectRatio = page.height.toFloat() / page.width.toFloat()
            val renderWidth = targetWidth
            val renderHeight = (targetWidth * aspectRatio).toInt().coerceAtLeast(1)

            // RGB_565 uses half the memory of ARGB_8888 for opaque PDF thumbnails
            val bitmap = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.RGB_565)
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
            val scale = quality.scaleFactor
            val renderWidth = (page.width * scale).toInt().coerceAtLeast(1)
            val renderHeight = (page.height * scale).toInt().coerceAtLeast(1)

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
    }
}
