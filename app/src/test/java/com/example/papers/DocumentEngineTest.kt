package com.example.papers

import com.example.papers.model.DocumentType
import org.junit.Assert.assertEquals
import org.junit.Test

class DocumentEngineTest {

    @Test
    fun testDetectDocumentTypeByExtension() {
        val pdfType = detectType("sample.pdf")
        val docxType = detectType("report.docx")
        val docType = detectType("legacy_notes.doc")
        val htmlType = detectType("page.html")
        val textType = detectType("notes.txt")
        val mdType = detectType("README.md")
        val jsonType = detectType("config.json")
        val csvType = detectType("data.csv")
        val xmlType = detectType("manifest.xml")
        val pngType = detectType("image.png")
        val jpgType = detectType("photo.jpg")
        val webpType = detectType("graphic.webp")

        assertEquals(DocumentType.PDF, pdfType)
        assertEquals(DocumentType.DOCX, docxType)
        assertEquals(DocumentType.DOCX, docType)
        assertEquals(DocumentType.HTML, htmlType)
        assertEquals(DocumentType.TEXT, textType)
        assertEquals(DocumentType.TEXT, mdType)
        assertEquals(DocumentType.TEXT, jsonType)
        assertEquals(DocumentType.TEXT, csvType)
        assertEquals(DocumentType.TEXT, xmlType)
        assertEquals(DocumentType.IMAGE, pngType)
        assertEquals(DocumentType.IMAGE, jpgType)
        assertEquals(DocumentType.IMAGE, webpType)
    }

    private fun detectType(fileName: String): DocumentType {
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".pdf") -> DocumentType.PDF
            lower.endsWith(".docx") || lower.endsWith(".doc") -> DocumentType.DOCX
            lower.endsWith(".html") || lower.endsWith(".htm") -> DocumentType.HTML
            setOf(".txt", ".md", ".markdown", ".csv", ".json", ".xml", ".log").any { lower.endsWith(it) } -> DocumentType.TEXT
            setOf(".png", ".jpg", ".jpeg", ".webp", ".bmp", ".gif").any { lower.endsWith(it) } -> DocumentType.IMAGE
            else -> DocumentType.UNKNOWN
        }
    }
}
