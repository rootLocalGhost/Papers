package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.text.Html
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import com.example.papers.model.ExportQuality
import com.example.papers.model.PaperStyle
import java.io.BufferedReader
import java.io.Closeable
import java.io.InputStreamReader

/**
 * Renders plain text, Markdown, code/data (JSON, XML, CSV, LOG), and HTML files
 * into paginated A4-proportioned bitmaps using Android StaticLayout.
 */
class TextPageRenderer(
    private val context: Context,
    private val uri: Uri,
    private val fileName: String,
    private val isHtml: Boolean = false,
    private val paperStyle: PaperStyle = PaperStyle.CRISP_WHITE,
    private val baseFontSizeSp: Int = 14
) : Closeable {

    private val basePageWidth = 595
    private val basePageHeight = 842
    private val marginPx = 44

    private val pageRanges = mutableListOf<Pair<Int, Int>>()
    private var fullSpanned: CharSequence = ""

    val pageCount: Int
        get() = pageRanges.size

    init {
        parseAndPaginate()
    }

    private fun parseAndPaginate() {
        val rawText = readTextFromUri()
        if (rawText.isBlank()) {
            fullSpanned = "(Empty document)"
            pageRanges.add(0 to fullSpanned.length)
            return
        }

        val lowerName = fileName.lowercase()
        val isMarkdown = lowerName.endsWith(".md") || lowerName.endsWith(".markdown")
        val isMonospace = lowerName.endsWith(".json") ||
            lowerName.endsWith(".xml") ||
            lowerName.endsWith(".csv") ||
            lowerName.endsWith(".log")

        fullSpanned = when {
            isHtml -> Html.fromHtml(rawText, Html.FROM_HTML_MODE_COMPACT)
            isMarkdown -> parseSimpleMarkdown(rawText)
            isMonospace -> SpannableStringBuilder(rawText).apply {
                setSpan(TypefaceSpan("monospace"), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            else -> rawText
        }

        val paint = createTextPaint(scale = 1f, isMonospace = isMonospace)
        val contentWidth = basePageWidth - (marginPx * 2)
        val contentHeight = basePageHeight - (marginPx * 2) - 24 // reserve footer space

        val fullLayout = StaticLayout.Builder.obtain(
            fullSpanned,
            0,
            fullSpanned.length,
            paint,
            contentWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.25f)
            .setIncludePad(false)
            .build()

        val totalLines = fullLayout.lineCount
        if (totalLines == 0) {
            pageRanges.add(0 to fullSpanned.length)
            return
        }

        var startLine = 0
        while (startLine < totalLines) {
            val pageTopY = fullLayout.getLineTop(startLine)
            var endLine = startLine
            while (endLine < totalLines) {
                val lineBottom = fullLayout.getLineBottom(endLine)
                if (lineBottom - pageTopY > contentHeight && endLine > startLine) {
                    break
                }
                endLine++
            }
            val startOffset = fullLayout.getLineStart(startLine)
            val endOffset = fullLayout.getLineEnd(endLine - 1)
            pageRanges.add(startOffset to endOffset)
            startLine = endLine
        }
    }

    private fun readTextFromUri(): String {
        val sb = StringBuilder()
        // Cap at ~500 KB to keep pagination snappy and OOM-safe on mobile
        val maxChars = 500_000
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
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

    private fun parseSimpleMarkdown(markdown: String): CharSequence {
        val builder = SpannableStringBuilder()
        val lines = markdown.lines()
        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trimStart()
            val start = builder.length
            when {
                trimmed.startsWith("### ") -> {
                    builder.append(trimmed.removePrefix("### "))
                    val end = builder.length
                    builder.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(1.15f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                trimmed.startsWith("## ") -> {
                    builder.append(trimmed.removePrefix("## "))
                    val end = builder.length
                    builder.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(1.3f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                trimmed.startsWith("# ") -> {
                    builder.append(trimmed.removePrefix("# "))
                    val end = builder.length
                    builder.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(1.5f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    builder.append("• ").append(trimmed.drop(2))
                }
                else -> {
                    val cleaned = rawLine.replace("**", "")
                    builder.append(cleaned)
                }
            }
            if (index < lines.lastIndex) builder.append("\n")
        }
        return builder
    }

    private fun createTextPaint(scale: Float, isMonospace: Boolean = false): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paperStyle.textColor
            textSize = baseFontSizeSp * scale
            typeface = if (isMonospace) Typeface.MONOSPACE else Typeface.SANS_SERIF
        }
    }

    fun getPageDimensions(@Suppress("UNUSED_PARAMETER") pageIndex: Int): Pair<Int, Int> {
        return basePageWidth to basePageHeight
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 360): Bitmap? {
        val scale = targetWidth.toFloat() / basePageWidth.toFloat()
        return renderAtScale(pageIndex, scale)
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        return renderAtScale(pageIndex, quality.scaleFactor)
    }

    private fun renderAtScale(pageIndex: Int, scale: Float): Bitmap? {
        val range = pageRanges.getOrNull(pageIndex) ?: return null
        val width = (basePageWidth * scale).toInt().coerceAtLeast(1)
        val height = (basePageHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(paperStyle.backgroundColor)

        val lowerName = fileName.lowercase()
        val isMonospace = lowerName.endsWith(".json") ||
            lowerName.endsWith(".xml") ||
            lowerName.endsWith(".csv") ||
            lowerName.endsWith(".log")

        val paint = createTextPaint(scale, isMonospace)
        val margin = marginPx * scale
        val contentWidth = (width - margin * 2).toInt().coerceAtLeast(1)

        val pageText = fullSpanned.subSequence(range.first, range.second)
        val layout = StaticLayout.Builder.obtain(pageText, 0, pageText.length, paint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f * scale, 1.25f)
            .setIncludePad(false)
            .build()

        canvas.save()
        canvas.translate(margin, margin)
        layout.draw(canvas)
        canvas.restore()

        // Subtle page number footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paperStyle.textColor
            alpha = 110
            textSize = 9f * scale
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "${pageIndex + 1} / ${pageRanges.size}",
            width - margin,
            height - (margin * 0.45f),
            footerPaint
        )

        return bitmap
    }

    override fun close() {
        pageRanges.clear()
        fullSpanned = ""
    }
}
