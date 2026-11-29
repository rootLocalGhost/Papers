package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.papers.model.ExportQuality
import java.io.Closeable

/**
 * Renders raster images (PNG, JPEG, WEBP, BMP, GIF) as single-page documents
 * so users can convert formats, resize, rotate, apply grayscale, and export cleanly.
 */
class ImagePageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private var imageWidth: Int = 0
    private var imageHeight: Int = 0

    val pageCount: Int
        get() = if (imageWidth > 0 && imageHeight > 0) 1 else 0

    init {
        readBounds()
    }

    private fun readBounds() {
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, opts)
                imageWidth = opts.outWidth.coerceAtLeast(0)
                imageHeight = opts.outHeight.coerceAtLeast(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getPageDimensions(@Suppress("UNUSED_PARAMETER") pageIndex: Int): Pair<Int, Int> {
        return imageWidth to imageHeight
    }

    fun renderThumbnail(@Suppress("UNUSED_PARAMETER") pageIndex: Int, targetWidth: Int = 360): Bitmap? {
        if (imageWidth <= 0 || imageHeight <= 0) return null
        return decodeSampled(targetWidth)
    }

    fun renderPage(@Suppress("UNUSED_PARAMETER") pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        if (imageWidth <= 0 || imageHeight <= 0) return null
        val maxDim = when (quality) {
            ExportQuality.STANDARD -> 1600
            ExportQuality.HIGH -> 2560
            ExportQuality.ULTRA -> 4096
        }
        return decodeSampled(maxDim)
    }

    private fun decodeSampled(maxWidth: Int): Bitmap? {
        return try {
            var sampleSize = 1
            if (imageWidth > maxWidth) {
                var halfW = imageWidth / 2
                while (halfW / sampleSize >= maxWidth) {
                    sampleSize *= 2
                }
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun close() {
        // No persistent native handles held
    }
}
