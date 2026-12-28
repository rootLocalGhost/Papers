package com.example.papers

import com.example.papers.engine.SafeZipHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeZipHelperTest {

    @Test
    fun testIsSafeEntryName() {
        assertTrue(SafeZipHelper.isSafeEntryName("word/document.xml"))
        assertTrue(SafeZipHelper.isSafeEntryName("xl/worksheets/sheet1.xml"))
        assertFalse(SafeZipHelper.isSafeEntryName(""))
        assertFalse(SafeZipHelper.isSafeEntryName("/etc/passwd"))
        assertFalse(SafeZipHelper.isSafeEntryName("../secret.xml"))
        assertFalse(SafeZipHelper.isSafeEntryName("word/../../evil.xml"))
    }

    @Test
    fun testSanitizeSubfolderPath() {
        assertEquals("", SafeZipHelper.sanitizeSubfolderPath(""))
        assertEquals("Reports/2026", SafeZipHelper.sanitizeSubfolderPath("/Reports/2026/"))
        assertEquals("DCIM/Exports", SafeZipHelper.sanitizeSubfolderPath("../../DCIM/../Exports"))
        assertEquals("a/b/c/d", SafeZipHelper.sanitizeSubfolderPath("a/b/c/d/e/f"))
    }
}
