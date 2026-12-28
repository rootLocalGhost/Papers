package com.example.papers

import com.example.papers.model.AccentPalette
import com.example.papers.model.AppSettings
import com.example.papers.model.ConversionSettings
import com.example.papers.model.DocumentType
import com.example.papers.model.ExportQuality
import com.example.papers.model.ImageFormat
import com.example.papers.model.PaperStyle
import com.example.papers.model.ViewerLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentExporterTest {

    @Test
    fun testConversionSettingsDefaults() {
        val settings = ConversionSettings()
        assertEquals(ImageFormat.PNG, settings.format)
        assertEquals(ExportQuality.HIGH, settings.quality)
        assertEquals(90, settings.jpegQuality)
        assertFalse(settings.grayscale)
        assertTrue(settings.zeroPadPageNumbers)
    }

    @Test
    fun testImageFormatProperties() {
        assertEquals("png", ImageFormat.PNG.extension)
        assertEquals("image/png", ImageFormat.PNG.mimeType)
        assertEquals("jpg", ImageFormat.JPEG.extension)
        assertEquals("image/jpeg", ImageFormat.JPEG.mimeType)
        assertEquals("webp", ImageFormat.WEBP.extension)
        assertEquals("image/webp", ImageFormat.WEBP.mimeType)
    }

    @Test
    fun testExportQualityScaleFactors() {
        assertEquals(150, ExportQuality.STANDARD.dpi)
        assertEquals(1.5f, ExportQuality.STANDARD.scaleFactor, 0.01f)

        assertEquals(200, ExportQuality.HIGH.dpi)
        assertEquals(2.0f, ExportQuality.HIGH.scaleFactor, 0.01f)

        assertEquals(300, ExportQuality.ULTRA.dpi)
        assertEquals(3.0f, ExportQuality.ULTRA.scaleFactor, 0.01f)
    }

    @Test
    fun testDocumentTypeLabels() {
        assertEquals("PDF", DocumentType.PDF.displayLabel)
        assertEquals("Word", DocumentType.DOCX.displayLabel)
        assertEquals("Spreadsheet", DocumentType.XLSX.displayLabel)
        assertEquals("Presentation", DocumentType.PPTX.displayLabel)
        assertEquals("Text / MD", DocumentType.TEXT.displayLabel)
        assertEquals("HTML", DocumentType.HTML.displayLabel)
        assertEquals("Image", DocumentType.IMAGE.displayLabel)
    }

    @Test
    fun testAppSettingsDefaults() {
        val appSettings = AppSettings()
        assertEquals(AccentPalette.LIME, appSettings.accentPalette)
        assertFalse(appSettings.useDynamicColors)
        assertEquals(ViewerLayout.GRID, appSettings.defaultViewerLayout)
        assertEquals(PaperStyle.CRISP_WHITE, appSettings.paperStyle)
        assertEquals(14, appSettings.textFontSizeSp)
        assertTrue(appSettings.autoSelectAllPages)
        assertFalse(appSettings.reducedMotion)
    }
}
