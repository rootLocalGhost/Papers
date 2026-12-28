package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.papers.model.ExportQuality
import org.xmlpull.v1.XmlPullParser
import java.io.Closeable
import java.util.zip.ZipInputStream

/**
 * Offline PPTX presentation slide renderer.
 * Reads slides and embedded media in a single safe ZIP pass and renders 16:9 slide bitmaps.
 */
class PptxPageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private data class SlideData(
        val index: Int,
        val paragraphs: List<String>,
        val images: List<Bitmap>
    )

    private val slideWidth = 960
    private val slideHeight = 540
    private val slides = mutableListOf<SlideData>()

    val pageCount: Int
        get() = slides.size

    init {
        parseSlides()
    }

    private fun parseSlides() {
        val rawSlides = sortedMapOf<Int, ByteArray>()
        val rawRels = mutableMapOf<Int, Map<String, String>>()
        val mediaMap = mutableMapOf<String, Bitmap>()

        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entryCount = 0
                    var totalBytes = 0L
                    var entry = zip.nextEntry
                    while (entry != null) {
                        entryCount++
                        if (entryCount > SafeZipHelper.MAX_ZIP_ENTRIES) {
                            throw SecurityException("PPTX archive contains too many entries.")
                        }
                        val name = entry.name
                        if (SafeZipHelper.isSafeEntryName(name)) {
                            when {
                                name.matches(Regex("ppt/slides/slide\\d+\\.xml")) -> {
                                    val idx = Regex("\\d+").find(name)?.value?.toIntOrNull() ?: 1
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    rawSlides[idx] = bytes
                                }
                                name.matches(Regex("ppt/slides/_rels/slide\\d+\\.xml\\.rels")) -> {
                                    val idx = Regex("\\d+").find(name)?.value?.toIntOrNull() ?: 1
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    rawRels[idx] = parseRels(bytes)
                                }
                                name.startsWith("ppt/media/") -> {
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.let { bmp ->
                                        mediaMap[name.substringAfterLast('/')] = bmp
                                    }
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        rawSlides.forEach { (index, bytes) ->
            val paragraphs = parseSlideParagraphs(bytes)
            val rels = rawRels[index].orEmpty()
            val images = rels.values
                .map { it.substringAfterLast('/') }
                .mapNotNull { mediaMap[it] }
            slides.add(SlideData(index, paragraphs, images))
        }

        if (slides.isEmpty()) {
            slides.add(SlideData(1, listOf("No readable presentation slides found."), emptyList()))
        }
    }

    private fun checkTotal(totalBytes: Long) {
        if (totalBytes > SafeZipHelper.MAX_TOTAL_BYTES) {
            throw SecurityException("PPTX archive exceeds safe uncompressed size limit.")
        }
    }

    private fun parseRels(bytes: ByteArray): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
            val parser = SafeZipHelper.newSafeXmlParser(bytes.inputStream())
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name.substringAfter(':') == "Relationship") {
                    val id = parser.getAttributeValue(null, "Id")
                    val target = parser.getAttributeValue(null, "Target")
                    if (id != null && target != null) {
                        map[id] = target
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {}
        return map
    }

    private fun parseSlideParagraphs(bytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        try {
            val parser = SafeZipHelper.newSafeXmlParser(bytes.inputStream())
            var event = parser.eventType
            var inText = false
            val paragraph = StringBuilder()
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name.substringAfter(':')) {
                        "p" -> paragraph.setLength(0)
                        "t" -> inText = true
                    }
                    XmlPullParser.TEXT -> if (inText) paragraph.append(parser.text ?: "")
                    XmlPullParser.END_TAG -> when (parser.name.substringAfter(':')) {
                        "t" -> inText = false
                        "p" -> {
                            val clean = paragraph.toString().trim()
                            if (clean.isNotEmpty()) result.add(clean)
                        }
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {}
        return result
    }

    fun getPageDimensions(@Suppress("UNUSED_PARAMETER") pageIndex: Int): Pair<Int, Int> {
        return slideWidth to slideHeight
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 540): Bitmap? {
        val scale = targetWidth.toFloat() / slideWidth.toFloat()
        return renderAtScale(pageIndex, scale)
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        return renderAtScale(pageIndex, quality.scaleFactor)
    }

    private fun renderAtScale(pageIndex: Int, scale: Float): Bitmap? {
        val slide = slides.getOrNull(pageIndex) ?: return null
        val width = (slideWidth * scale).toInt().coerceAtLeast(1)
        val height = (slideHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Clean presentation surface with subtle lime accent strip
        canvas.drawColor(Color.WHITE)
        val accentPaint = Paint().apply { color = Color.parseColor("#B8F229") }
        canvas.drawRect(0f, 0f, width.toFloat(), 10f * scale, accentPaint)

        val margin = 48f * scale
        var currentY = 44f * scale

        val title = slide.paragraphs.firstOrNull()
        val bodyParagraphs = if (slide.paragraphs.size > 1) slide.paragraphs.drop(1) else emptyList()
        val hasImages = slide.images.isNotEmpty()
        val textMaxWidth = if (hasImages) {
            ((width - margin * 2) * 0.56f).toInt().coerceAtLeast(100)
        } else {
            (width - margin * 2).toInt().coerceAtLeast(100)
        }

        if (title != null) {
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#141F0D")
                textSize = 28f * scale
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val layout = StaticLayout.Builder.obtain(title, 0, title.length, titlePaint, textMaxWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f * scale, 1.15f)
                .build()
            canvas.save()
            canvas.translate(margin, currentY)
            layout.draw(canvas)
            canvas.restore()
            currentY += layout.height + 24f * scale
        }

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A5A3E")
            textSize = 16f * scale
        }
        for (line in bodyParagraphs) {
            if (currentY > height - 64f * scale) break
            val display = "• $line"
            val layout = StaticLayout.Builder.obtain(display, 0, display.length, bodyPaint, textMaxWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f * scale, 1.25f)
                .build()
            canvas.save()
            canvas.translate(margin, currentY)
            layout.draw(canvas)
            canvas.restore()
            currentY += layout.height + 12f * scale
        }

        // Draw first embedded image on the right side if present
        slide.images.firstOrNull()?.let { img ->
            val left = margin + textMaxWidth + 24f * scale
            val availW = (width - margin - left).coerceAtLeast(60f)
            val availH = height - 110f * scale
            val ratio = img.height.toFloat() / img.width.coerceAtLeast(1).toFloat()
            var drawW = availW
            var drawH = drawW * ratio
            if (drawH > availH) {
                drawH = availH
                drawW = drawH / ratio.coerceAtLeast(0.01f)
            }
            val top = (height - drawH) / 2f
            canvas.drawBitmap(img, null, RectF(left, top, left + drawW, top + drawH), null)
        }

        // Footer slide number
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A5A3E")
            alpha = 150
            textSize = 11f * scale
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Slide ${pageIndex + 1} / ${slides.size}",
            width - margin,
            height - 20f * scale,
            footerPaint
        )

        return bitmap
    }

    override fun close() {
        slides.clear()
    }
}
