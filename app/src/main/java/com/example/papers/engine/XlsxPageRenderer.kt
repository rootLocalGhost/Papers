package com.example.papers.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import com.example.papers.model.ExportQuality
import org.xmlpull.v1.XmlPullParser
import java.io.Closeable
import java.util.zip.ZipInputStream

/**
 * Offline XLSX spreadsheet renderer.
 * Reads shared strings, sheet names, and worksheet cells in a single safe ZIP pass,
 * then paginates each sheet into clean landscape table pages.
 */
class XlsxPageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private data class SheetData(
        val name: String,
        val rows: List<List<String>>
    )

    private data class SheetPageSlice(
        val sheetName: String,
        val rows: List<List<String>>,
        val startRowIndex: Int,
        val maxCols: Int
    )

    private val pageWidth = 842
    private val pageHeight = 595
    private val rowsPerPage = 18
    private val maxColsDisplay = 10
    private val maxRowsPerSheet = 400

    private val slices = mutableListOf<SheetPageSlice>()

    val pageCount: Int
        get() = slices.size

    init {
        parseAndPaginate()
    }

    private fun parseAndPaginate() {
        val sharedStrings = mutableListOf<String>()
        val sheetNames = mutableListOf<String>()
        val rawSheets = sortedMapOf<Int, ByteArray>()

        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entryCount = 0
                    var totalBytes = 0L
                    var entry = zip.nextEntry
                    while (entry != null) {
                        entryCount++
                        if (entryCount > SafeZipHelper.MAX_ZIP_ENTRIES) {
                            throw SecurityException("XLSX archive contains too many entries.")
                        }
                        val name = entry.name
                        if (SafeZipHelper.isSafeEntryName(name)) {
                            when {
                                name == "xl/sharedStrings.xml" -> {
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    parseSharedStrings(bytes, sharedStrings)
                                }
                                name == "xl/workbook.xml" -> {
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    parseSheetNames(bytes, sheetNames)
                                }
                                name.matches(Regex("xl/worksheets/sheet\\d+\\.xml")) -> {
                                    val index = Regex("\\d+").find(name)?.value?.toIntOrNull() ?: 1
                                    val bytes = SafeZipHelper.readBoundedBytes(zip)
                                    totalBytes += bytes.size
                                    checkTotal(totalBytes)
                                    rawSheets[index] = bytes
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

        val parsedSheets = rawSheets.entries.mapIndexed { idx, (_, bytes) ->
            val title = sheetNames.getOrNull(idx) ?: "Sheet ${idx + 1}"
            SheetData(title, parseWorksheet(bytes, sharedStrings))
        }

        if (parsedSheets.isEmpty()) {
            slices.add(
                SheetPageSlice(
                    sheetName = "Spreadsheet",
                    rows = listOf(listOf("No readable worksheet data found.")),
                    startRowIndex = 0,
                    maxCols = 1
                )
            )
            return
        }

        parsedSheets.forEach { sheet ->
            if (sheet.rows.isEmpty()) {
                slices.add(SheetPageSlice(sheet.name, listOf(listOf("(Empty sheet)")), 0, 1))
            } else {
                val colCount = sheet.rows.maxOfOrNull { it.size }?.coerceIn(1, maxColsDisplay) ?: 1
                var start = 0
                while (start < sheet.rows.size) {
                    val end = minOf(start + rowsPerPage, sheet.rows.size)
                    slices.add(
                        SheetPageSlice(
                            sheetName = sheet.name,
                            rows = sheet.rows.subList(start, end),
                            startRowIndex = start,
                            maxCols = colCount
                        )
                    )
                    start = end
                }
            }
        }
    }

    private fun checkTotal(totalBytes: Long) {
        if (totalBytes > SafeZipHelper.MAX_TOTAL_BYTES) {
            throw SecurityException("XLSX archive exceeds safe uncompressed size limit.")
        }
    }

    private fun parseSharedStrings(bytes: ByteArray, out: MutableList<String>) {
        try {
            val parser = SafeZipHelper.newSafeXmlParser(bytes.inputStream())
            var event = parser.eventType
            var inSi = false
            var inT = false
            val current = StringBuilder()
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name.substringAfter(':')) {
                        "si" -> { inSi = true; current.setLength(0) }
                        "t" -> if (inSi) inT = true
                    }
                    XmlPullParser.TEXT -> if (inSi && inT) current.append(parser.text ?: "")
                    XmlPullParser.END_TAG -> when (parser.name.substringAfter(':')) {
                        "t" -> inT = false
                        "si" -> { out.add(current.toString()); inSi = false }
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {}
    }

    private fun parseSheetNames(bytes: ByteArray, out: MutableList<String>) {
        try {
            val parser = SafeZipHelper.newSafeXmlParser(bytes.inputStream())
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name.substringAfter(':') == "sheet") {
                    parser.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                event = parser.next()
            }
        } catch (_: Exception) {}
    }

    private fun parseWorksheet(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        try {
            val parser = SafeZipHelper.newSafeXmlParser(bytes.inputStream())
            var event = parser.eventType
            var currentRow: MutableMap<Int, String>? = null
            var cellType: String? = null
            var cellColIndex = 0
            var inValue = false
            var inInlineText = false
            val valueBuilder = StringBuilder()

            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name.substringAfter(':')) {
                        "row" -> {
                            if (rows.size >= maxRowsPerSheet) break
                            currentRow = sortedMapOf()
                        }
                        "c" -> {
                            val ref = parser.getAttributeValue(null, "r") ?: ""
                            cellColIndex = columnIndexFromRef(ref, currentRow?.size ?: 0)
                            cellType = parser.getAttributeValue(null, "t")
                            valueBuilder.setLength(0)
                        }
                        "v" -> inValue = true
                        "t" -> inInlineText = true
                    }
                    XmlPullParser.TEXT -> {
                        if (inValue || inInlineText) valueBuilder.append(parser.text ?: "")
                    }
                    XmlPullParser.END_TAG -> when (parser.name.substringAfter(':')) {
                        "v" -> inValue = false
                        "t" -> inInlineText = false
                        "c" -> {
                            val raw = valueBuilder.toString()
                            val resolved = when (cellType) {
                                "s" -> raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                                "b" -> if (raw == "1") "TRUE" else "FALSE"
                                else -> raw
                            }
                            if (cellColIndex in 0 until maxColsDisplay) {
                                currentRow?.put(cellColIndex, resolved)
                            }
                        }
                        "row" -> {
                            currentRow?.let { map ->
                                val maxIdx = map.keys.maxOrNull() ?: -1
                                if (maxIdx >= 0) {
                                    val rowList = List(maxIdx + 1) { idx -> map[idx] ?: "" }
                                    rows.add(rowList)
                                }
                            }
                            currentRow = null
                        }
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {}
        return rows
    }

    private fun columnIndexFromRef(ref: String, fallback: Int): Int {
        val letters = ref.takeWhile { it.isLetter() }.uppercase()
        if (letters.isEmpty()) return fallback
        var col = 0
        for (ch in letters) {
            col = col * 26 + (ch - 'A' + 1)
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun columnLabel(index: Int): String {
        var n = index + 1
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.insert(0, ('A' + rem))
            n = (n - 1) / 26
        }
        return sb.toString()
    }

    fun getPageDimensions(@Suppress("UNUSED_PARAMETER") pageIndex: Int): Pair<Int, Int> {
        return pageWidth to pageHeight
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 540): Bitmap? {
        val scale = targetWidth.toFloat() / pageWidth.toFloat()
        return renderAtScale(pageIndex, scale)
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        return renderAtScale(pageIndex, quality.scaleFactor)
    }

    private fun renderAtScale(pageIndex: Int, scale: Float): Bitmap? {
        val slice = slices.getOrNull(pageIndex) ?: return null
        val width = (pageWidth * scale).toInt().coerceAtLeast(1)
        val height = (pageHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#F7F9F4"))

        val margin = 28f * scale
        val headerHeight = 40f * scale
        val colHeaderHeight = 24f * scale
        val rowNumWidth = 34f * scale

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141F0D")
            textSize = 15f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A5A3E")
            textSize = 10f * scale
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(slice.sheetName, margin, margin + 16f * scale, titlePaint)
        canvas.drawText(
            "Page ${pageIndex + 1} / ${slices.size}",
            width - margin,
            margin + 16f * scale,
            subtitlePaint
        )

        val tableTop = margin + headerHeight
        val tableLeft = margin
        val tableRight = width - margin
        val tableBottom = height - margin
        val tableWidth = tableRight - tableLeft - rowNumWidth
        val colWidth = tableWidth / slice.maxCols.coerceAtLeast(1)
        val rowHeight = ((tableBottom - tableTop - colHeaderHeight) / rowsPerPage)
            .coerceAtMost(28f * scale)

        val bgHeader = Paint().apply { color = Color.parseColor("#E9F9C6") }
        val bgAlt = Paint().apply { color = Color.parseColor("#EFF4E8") }
        val bgWhite = Paint().apply { color = Color.WHITE }
        val gridPaint = Paint().apply {
            color = Color.parseColor("#D8E2CA")
            strokeWidth = 1f * scale
            style = Paint.Style.STROKE
        }
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3B6300")
            textSize = 9.5f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val cellText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141F0D")
            textSize = 9.5f * scale
        }

        // Column headers
        canvas.drawRect(tableLeft, tableTop, tableRight, tableTop + colHeaderHeight, bgHeader)
        for (c in 0 until slice.maxCols) {
            val cx = tableLeft + rowNumWidth + c * colWidth + colWidth / 2f
            canvas.drawText(columnLabel(c), cx, tableTop + colHeaderHeight * 0.68f, headerText)
        }

        // Data rows
        slice.rows.forEachIndexed { rIdx, row ->
            val top = tableTop + colHeaderHeight + rIdx * rowHeight
            val bottom = top + rowHeight
            val fill = if (rIdx % 2 == 0) bgWhite else bgAlt
            canvas.drawRect(tableLeft, top, tableRight, bottom, fill)

            // Row number
            canvas.drawRect(tableLeft, top, tableLeft + rowNumWidth, bottom, bgAlt)
            canvas.drawText(
                "${slice.startRowIndex + rIdx + 1}",
                tableLeft + rowNumWidth / 2f,
                top + rowHeight * 0.68f,
                headerText
            )

            for (c in 0 until slice.maxCols) {
                val cellLeft = tableLeft + rowNumWidth + c * colWidth
                val text = row.getOrNull(c) ?: ""
                if (text.isNotEmpty()) {
                    val maxTextWidth = (colWidth - 8f * scale).coerceAtLeast(4f)
                    val trimmed = ellipsize(text, cellText, maxTextWidth)
                    canvas.drawText(trimmed, cellLeft + 4f * scale, top + rowHeight * 0.68f, cellText)
                }
                canvas.drawRect(RectF(cellLeft, top, cellLeft + colWidth, bottom), gridPaint)
            }
            canvas.drawRect(RectF(tableLeft, top, tableLeft + rowNumWidth, bottom), gridPaint)
        }

        return bitmap
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return if (end > 1) text.substring(0, end) + "…" else text.take(1)
    }

    override fun close() {
        slices.clear()
    }
}
