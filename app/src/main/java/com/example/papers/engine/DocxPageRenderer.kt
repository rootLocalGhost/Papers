package com.example.papers.engine

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.papers.model.ExportQuality
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.Closeable
import java.io.InputStream
import java.util.zip.ZipInputStream

class DocxPageRenderer(
    private val context: Context,
    private val uri: Uri
) : Closeable {

    private data class TextRun(
        val text: String,
        val isBold: Boolean = false,
        val isItalic: Boolean = false,
        val isUnderline: Boolean = false,
        val fontSizeSp: Float = 14f,
        val colorHex: String? = null
    )

    private data class DocxParagraph(
        val runs: List<TextRun>,
        val alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        val isHeading: Boolean = false,
        val headingLevel: Int = 0,
        val isBullet: Boolean = false
    )

    private data class DocxTableCell(
        val paragraphs: List<DocxParagraph>
    )

    private data class DocxTableRow(
        val cells: List<DocxTableCell>
    )

    private data class DocxTable(
        val rows: List<DocxTableRow>
    )

    private sealed class DocxElement {
        data class Paragraph(val paragraph: DocxParagraph) : DocxElement()
        data class Table(val table: DocxTable) : DocxElement()
        data class Image(val imageBitmap: Bitmap) : DocxElement()
    }

    private data class PageSlice(
        val elements: List<DocxElement>,
        val pageWidth: Int,
        val pageHeight: Int
    )

    private var parsedElements: MutableList<DocxElement> = mutableListOf()
    private var pageSlices: MutableList<PageSlice> = mutableListOf()
    private var isLandscape = false

    val pageCount: Int
        get() = pageSlices.size

    init {
        parseAndLayout()
    }

    private fun parseAndLayout() {
        val imageMap = mutableMapOf<String, Bitmap>()
        val relsMap = mutableMapOf<String, String>()
        var documentXmlBytes: ByteArray? = null

        try {
            // Single-pass ZIP read with entry count and size limits to prevent ZIP bombs.
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entryCount = 0
                    var totalBytesRead = 0L
                    var entry = zip.nextEntry
                    while (entry != null) {
                        entryCount++
                        if (entryCount > SafeZipHelper.MAX_ZIP_ENTRIES) {
                            throw SecurityException("DOCX archive contains too many entries.")
                        }
                        val name = entry.name
                        if (!SafeZipHelper.isSafeEntryName(name)) {
                            zip.closeEntry()
                            entry = zip.nextEntry
                            continue
                        }
                        when {
                            name == "word/_rels/document.xml.rels" -> {
                                val bytes = SafeZipHelper.readBoundedBytes(zip, SafeZipHelper.MAX_ENTRY_BYTES)
                                totalBytesRead += bytes.size
                                if (totalBytesRead > SafeZipHelper.MAX_TOTAL_BYTES) {
                                    throw SecurityException("DOCX archive exceeds safe total size.")
                                }
                                parseRelsXml(bytes.inputStream(), relsMap)
                            }
                            name == "word/document.xml" -> {
                                val bytes = SafeZipHelper.readBoundedBytes(zip, SafeZipHelper.MAX_ENTRY_BYTES)
                                totalBytesRead += bytes.size
                                if (totalBytesRead > SafeZipHelper.MAX_TOTAL_BYTES) {
                                    throw SecurityException("DOCX archive exceeds safe total size.")
                                }
                                documentXmlBytes = bytes
                            }
                            name.startsWith("word/media/") -> {
                                val bytes = SafeZipHelper.readBoundedBytes(zip, SafeZipHelper.MAX_ENTRY_BYTES)
                                totalBytesRead += bytes.size
                                if (totalBytesRead > SafeZipHelper.MAX_TOTAL_BYTES) {
                                    throw SecurityException("DOCX archive exceeds safe total size.")
                                }
                                val options = BitmapFactory.Options().apply {
                                    inSampleSize = 2
                                }
                                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                                if (bitmap != null) {
                                    val mediaName = name.removePrefix("word/")
                                    imageMap[mediaName] = bitmap
                                    imageMap[name] = bitmap
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }

            val rIdToImage = mutableMapOf<String, Bitmap>()
            relsMap.forEach { (rId, target) ->
                val fullTarget = if (!target.startsWith("word/")) "word/$target" else target
                val mediaTarget = target.removePrefix("word/")
                val bmp = imageMap[fullTarget] ?: imageMap[mediaTarget] ?: imageMap[target]
                if (bmp != null) {
                    rIdToImage[rId] = bmp
                }
            }

            documentXmlBytes?.let { bytes ->
                parsedElements = parseDocumentXml(bytes.inputStream(), rIdToImage).toMutableList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (parsedElements.isEmpty()) {
            parsedElements = mutableListOf(
                DocxElement.Paragraph(
                    DocxParagraph(
                        runs = listOf(TextRun("Empty or unreadable DOCX file", isBold = true, fontSizeSp = 16f))
                    )
                )
            )
        }

        buildPageSlices()
    }

    private fun parseRelsXml(inputStream: InputStream, relsMap: MutableMap<String, String>) {
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(inputStream, "UTF-8")

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "Relationship") {
                    val id = parser.getAttributeValue(null, "Id")
                    val target = parser.getAttributeValue(null, "Target")
                    if (id != null && target != null) {
                        relsMap[id] = target
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {}
    }

    private fun parseDocumentXml(
        inputStream: InputStream,
        rIdToImage: Map<String, Bitmap>
    ): List<DocxElement> {
        val elements = mutableListOf<DocxElement>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(inputStream, "UTF-8")

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "pgSz" -> {
                            val orient = parser.getAttributeValue(null, "orient")
                                ?: parser.getAttributeValue("http://schemas.openxmlformats.org/wordprocessingml/2006/main", "orient")
                            val wStr = parser.getAttributeValue(null, "w")
                                ?: parser.getAttributeValue("http://schemas.openxmlformats.org/wordprocessingml/2006/main", "w")
                            val hStr = parser.getAttributeValue(null, "h")
                                ?: parser.getAttributeValue("http://schemas.openxmlformats.org/wordprocessingml/2006/main", "h")

                            val w = wStr?.toIntOrNull() ?: 0
                            val h = hStr?.toIntOrNull() ?: 0

                            if (orient == "landscape" || (w > 0 && h > 0 && w > h)) {
                                isLandscape = true
                            }
                        }
                        "p" -> {
                            val paragraph = parseParagraph(parser, rIdToImage, elements)
                            if (paragraph != null && paragraph.runs.isNotEmpty()) {
                                elements.add(DocxElement.Paragraph(paragraph))
                            }
                        }
                        "tbl" -> {
                            val table = parseTable(parser, rIdToImage)
                            if (table != null) {
                                elements.add(DocxElement.Table(table))
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return elements
    }

    private fun parseParagraph(
        parser: XmlPullParser,
        rIdToImage: Map<String, Bitmap>,
        outElements: MutableList<DocxElement>
    ): DocxParagraph? {
        val runs = mutableListOf<TextRun>()
        var alignment = Layout.Alignment.ALIGN_NORMAL
        var isHeading = false
        var headingLevel = 0
        var isBullet = false

        val depth = parser.depth
        while (true) {
            val type = parser.next()
            if (type == XmlPullParser.END_TAG && parser.name == "p" && parser.depth == depth) {
                break
            }
            if (type == XmlPullParser.END_DOCUMENT) break

            if (type == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "jc" -> {
                        val valAttr = parser.getAttributeValue(null, "val") ?: parser.getAttributeValue(0)
                        when (valAttr) {
                            "center" -> alignment = Layout.Alignment.ALIGN_CENTER
                            "right" -> alignment = Layout.Alignment.ALIGN_OPPOSITE
                            "both", "justify" -> alignment = Layout.Alignment.ALIGN_NORMAL
                        }
                    }
                    "pStyle" -> {
                        val valAttr = parser.getAttributeValue(null, "val") ?: parser.getAttributeValue(0)
                        if (valAttr != null && valAttr.startsWith("Heading", ignoreCase = true)) {
                            isHeading = true
                            headingLevel = valAttr.substringAfter("Heading").toIntOrNull() ?: 1
                        }
                    }
                    "numPr" -> {
                        isBullet = true
                    }
                    "blip" -> {
                        val embedId = parser.getAttributeValue("http://schemas.openxmlformats.org/officeDocument/2006/relationships", "embed")
                            ?: parser.getAttributeValue(null, "embed")
                        if (embedId != null) {
                            rIdToImage[embedId]?.let { bmp ->
                                outElements.add(DocxElement.Image(bmp))
                            }
                        }
                    }
                    "r" -> {
                        val run = parseRun(parser)
                        if (run != null && run.text.isNotEmpty()) {
                            runs.add(run)
                        }
                    }
                }
            }
        }

        return DocxParagraph(
            runs = runs,
            alignment = alignment,
            isHeading = isHeading,
            headingLevel = headingLevel,
            isBullet = isBullet
        )
    }

    private fun parseRun(parser: XmlPullParser): TextRun? {
        var isBold = false
        var isItalic = false
        var isUnderline = false
        var fontSizeSp = 14f
        var colorHex: String? = null
        val textBuilder = StringBuilder()

        val depth = parser.depth
        while (true) {
            val type = parser.next()
            if (type == XmlPullParser.END_TAG && parser.name == "r" && parser.depth == depth) {
                break
            }
            if (type == XmlPullParser.END_DOCUMENT) break

            if (type == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "b" -> isBold = true
                    "i" -> isItalic = true
                    "u" -> isUnderline = true
                    "color" -> {
                        colorHex = parser.getAttributeValue(null, "val") ?: parser.getAttributeValue(0)
                    }
                    "sz" -> {
                        val szVal = (parser.getAttributeValue(null, "val") ?: parser.getAttributeValue(0))?.toFloatOrNull()
                        if (szVal != null) {
                            fontSizeSp = szVal / 2f
                        }
                    }
                    "t" -> {
                        val text = parser.nextText()
                        textBuilder.append(text)
                    }
                }
            }
        }

        return TextRun(
            text = textBuilder.toString(),
            isBold = isBold,
            isItalic = isItalic,
            isUnderline = isUnderline,
            fontSizeSp = fontSizeSp,
            colorHex = colorHex
        )
    }

    private fun parseTable(parser: XmlPullParser, rIdToImage: Map<String, Bitmap>): DocxTable? {
        val rows = mutableListOf<DocxTableRow>()
        val depth = parser.depth

        while (true) {
            val type = parser.next()
            if (type == XmlPullParser.END_TAG && parser.name == "tbl" && parser.depth == depth) {
                break
            }
            if (type == XmlPullParser.END_DOCUMENT) break

            if (type == XmlPullParser.START_TAG && parser.name == "tr") {
                val row = parseTableRow(parser, rIdToImage)
                if (row != null) {
                    rows.add(row)
                }
            }
        }

        return if (rows.isNotEmpty()) DocxTable(rows) else null
    }

    private fun parseTableRow(parser: XmlPullParser, rIdToImage: Map<String, Bitmap>): DocxTableRow? {
        val cells = mutableListOf<DocxTableCell>()
        val depth = parser.depth

        while (true) {
            val type = parser.next()
            if (type == XmlPullParser.END_TAG && parser.name == "tr" && parser.depth == depth) {
                break
            }
            if (type == XmlPullParser.END_DOCUMENT) break

            if (type == XmlPullParser.START_TAG && parser.name == "tc") {
                val dummyList = mutableListOf<DocxElement>()
                val paragraphs = mutableListOf<DocxParagraph>()
                val tcDepth = parser.depth

                while (true) {
                    val tcType = parser.next()
                    if (tcType == XmlPullParser.END_TAG && parser.name == "tc" && parser.depth == tcDepth) {
                        break
                    }
                    if (tcType == XmlPullParser.END_DOCUMENT) break

                    if (tcType == XmlPullParser.START_TAG && parser.name == "p") {
                        val p = parseParagraph(parser, rIdToImage, dummyList)
                        if (p != null) {
                            paragraphs.add(p)
                        }
                    }
                }
                cells.add(DocxTableCell(paragraphs))
            }
        }

        return if (cells.isNotEmpty()) DocxTableRow(cells) else null
    }

    private fun buildPageSlices() {
        val pageWidth = if (isLandscape) 1754 else 1240
        val pageHeight = if (isLandscape) 1240 else 1754
        val margin = 80
        val contentWidth = pageWidth - (margin * 2)

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        var currentY = margin.toFloat()
        var currentElements = mutableListOf<DocxElement>()

        for (element in parsedElements) {
            val elementHeight = measureElementHeight(element, contentWidth, paint)

            if (currentY + elementHeight > pageHeight - margin && currentElements.isNotEmpty()) {
                pageSlices.add(PageSlice(currentElements, pageWidth, pageHeight))
                currentElements = mutableListOf()
                currentY = margin.toFloat()
            }

            currentElements.add(element)
            currentY += elementHeight
        }

        if (currentElements.isNotEmpty()) {
            pageSlices.add(PageSlice(currentElements, pageWidth, pageHeight))
        }
    }

    private fun measureElementHeight(element: DocxElement, contentWidth: Int, paint: TextPaint): Float {
        return when (element) {
            is DocxElement.Paragraph -> {
                val p = element.paragraph
                val fullText = p.runs.joinToString("") { it.text }
                if (fullText.isBlank() && !p.isBullet) return 20f

                val firstRun = p.runs.firstOrNull()
                paint.textSize = when {
                    p.isHeading -> (28 - (p.headingLevel * 3)).coerceAtLeast(18).toFloat() * 2f
                    else -> (firstRun?.fontSizeSp ?: 14f) * 2f
                }
                val textToDraw = if (p.isBullet) "•  $fullText" else fullText
                val layout = StaticLayout.Builder.obtain(textToDraw, 0, textToDraw.length, paint, contentWidth)
                    .setAlignment(p.alignment)
                    .setLineSpacing(4f, 1.15f)
                    .setIncludePad(true)
                    .build()

                layout.height + 16f
            }
            is DocxElement.Table -> {
                var tableHeight = 0f
                val colCount = element.table.rows.maxOfOrNull { it.cells.size } ?: 1
                val colWidth = contentWidth / colCount.toFloat()

                for (row in element.table.rows) {
                    var maxCellHeight = 60f
                    for (cell in row.cells) {
                        val cellText = cell.paragraphs.flatMap { it.runs }.joinToString("") { it.text }
                        paint.textSize = 24f
                        val cellLayout = StaticLayout.Builder.obtain(
                            cellText, 0, cellText.length, paint, (colWidth - 20).toInt().coerceAtLeast(10)
                        ).build()
                        if (cellLayout.height + 20f > maxCellHeight) {
                            maxCellHeight = cellLayout.height + 20f
                        }
                    }
                    tableHeight += maxCellHeight
                }
                tableHeight + 20f
            }
            is DocxElement.Image -> {
                val bmp = element.imageBitmap
                val aspectRatio = bmp.width.toFloat() / bmp.height.toFloat()
                (contentWidth.toFloat() / aspectRatio) + 24f
            }
        }
    }

    fun getPageDimensions(pageIndex: Int): Pair<Int, Int> {
        if (pageIndex < 0 || pageIndex >= pageSlices.size) return Pair(0, 0)
        val slice = pageSlices[pageIndex]
        return Pair(slice.pageWidth, slice.pageHeight)
    }

    fun renderThumbnail(pageIndex: Int, targetWidth: Int = 360): Bitmap? {
        if (pageIndex < 0 || pageIndex >= pageSlices.size) return null
        val slice = pageSlices[pageIndex]
        val scale = targetWidth.toFloat() / slice.pageWidth.toFloat()
        val targetHeight = (slice.pageHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        canvas.scale(scale, scale)

        drawPageElements(canvas, slice.elements, slice.pageWidth, slice.pageHeight)
        return bitmap
    }

    fun renderPage(pageIndex: Int, quality: ExportQuality = ExportQuality.HIGH): Bitmap? {
        if (pageIndex < 0 || pageIndex >= pageSlices.size) return null
        val slice = pageSlices[pageIndex]
        val scale = quality.scaleFactor / 1.5f
        val renderW = (slice.pageWidth * scale).toInt().coerceAtLeast(1)
        val renderH = (slice.pageHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(renderW, renderH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        if (scale != 1.0f) {
            canvas.scale(scale, scale)
        }

        drawPageElements(canvas, slice.elements, slice.pageWidth, slice.pageHeight)
        return bitmap
    }

    private fun drawPageElements(canvas: Canvas, elements: List<DocxElement>, pageWidth: Int, pageHeight: Int) {
        val margin = 80
        val contentWidth = pageWidth - (margin * 2)
        var currentY = margin.toFloat()

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }

        for (element in elements) {
            when (element) {
                is DocxElement.Paragraph -> {
                    val p = element.paragraph
                    val fullText = p.runs.joinToString("") { it.text }
                    if (fullText.isBlank() && !p.isBullet) {
                        currentY += 20f
                        continue
                    }

                    val firstRun = p.runs.firstOrNull()
                    paint.textSize = when {
                        p.isHeading -> (28 - (p.headingLevel * 3)).coerceAtLeast(18).toFloat() * 2f
                        else -> (firstRun?.fontSizeSp ?: 14f) * 2f
                    }
                    paint.isFakeBoldText = p.isHeading || (firstRun?.isBold == true)
                    paint.color = parseColor(firstRun?.colorHex, if (p.isHeading) Color.DKGRAY else Color.BLACK)

                    val textToDraw = if (p.isBullet) "•  $fullText" else fullText
                    val layout = StaticLayout.Builder.obtain(textToDraw, 0, textToDraw.length, paint, contentWidth)
                        .setAlignment(p.alignment)
                        .setLineSpacing(4f, 1.15f)
                        .setIncludePad(true)
                        .build()

                    canvas.save()
                    canvas.translate(margin.toFloat(), currentY)
                    layout.draw(canvas)
                    canvas.restore()

                    currentY += layout.height + 16f
                }
                is DocxElement.Table -> {
                    val table = element.table
                    val colCount = table.rows.maxOfOrNull { it.cells.size } ?: 1
                    val colWidth = contentWidth / colCount.toFloat()

                    for (row in table.rows) {
                        var maxCellHeight = 60f
                        val cellLayouts = mutableListOf<StaticLayout>()

                        for (cell in row.cells) {
                            val cellText = cell.paragraphs.flatMap { it.runs }.joinToString("") { it.text }
                            paint.textSize = 24f
                            paint.isFakeBoldText = false
                            paint.color = Color.BLACK

                            val cellLayout = StaticLayout.Builder.obtain(
                                cellText, 0, cellText.length, paint, (colWidth - 20).toInt().coerceAtLeast(10)
                            ).build()

                            cellLayouts.add(cellLayout)
                            if (cellLayout.height + 20f > maxCellHeight) {
                                maxCellHeight = cellLayout.height + 20f
                            }
                        }

                        for ((colIdx, cellLayout) in cellLayouts.withIndex()) {
                            val cellLeft = margin + (colIdx * colWidth)
                            val cellRight = cellLeft + colWidth
                            val cellTop = currentY
                            val cellBottom = currentY + maxCellHeight

                            canvas.drawRect(cellLeft, cellTop, cellRight, cellBottom, linePaint)
                            canvas.save()
                            canvas.translate(cellLeft + 10f, cellTop + 10f)
                            cellLayout.draw(canvas)
                            canvas.restore()
                        }

                        currentY += maxCellHeight
                    }
                    currentY += 20f
                }
                is DocxElement.Image -> {
                    val bmp = element.imageBitmap
                    if (!bmp.isRecycled) {
                        val aspectRatio = bmp.width.toFloat() / bmp.height.toFloat()
                        val targetWidth = contentWidth.toFloat()
                        val targetHeight = targetWidth / aspectRatio

                        val destRect = RectF(
                            margin.toFloat(),
                            currentY,
                            margin + targetWidth,
                            currentY + targetHeight
                        )
                        canvas.drawBitmap(bmp, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))
                        currentY += targetHeight + 24f
                    }
                }
            }
        }
    }

    private fun parseColor(hex: String?, defaultColor: Int): Int {
        if (hex.isNullOrBlank()) return defaultColor
        return try {
            val formattedHex = if (hex.startsWith("#")) hex else "#$hex"
            Color.parseColor(formattedHex)
        } catch (_: Exception) {
            defaultColor
        }
    }

    override fun close() {
        parsedElements.clear()
        pageSlices.clear()
    }
}