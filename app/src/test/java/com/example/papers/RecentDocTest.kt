package com.example.papers

import com.example.papers.model.DocumentType
import com.example.papers.model.RecentDoc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentDocTest {

    @Test
    fun testRecentDocPropertiesAndSorting() {
        val doc1 = RecentDoc(
            uriString = "content://doc/1",
            fileName = "alpha.pdf",
            fileType = DocumentType.PDF,
            pageCount = 10,
            lastOpenedTimestamp = 1000L,
            isPinned = false
        )
        val doc2 = RecentDoc(
            uriString = "content://doc/2",
            fileName = "beta.docx",
            fileType = DocumentType.DOCX,
            pageCount = 5,
            lastOpenedTimestamp = 500L,
            isPinned = true
        )

        val docs = listOf(doc1, doc2).sortedWith(
            compareByDescending<RecentDoc> { it.isPinned }.thenByDescending { it.lastOpenedTimestamp }
        )

        assertEquals("beta.docx", docs.first().fileName)
        assertTrue(docs.first().isPinned)
        assertEquals("alpha.pdf", docs.last().fileName)
    }
}
