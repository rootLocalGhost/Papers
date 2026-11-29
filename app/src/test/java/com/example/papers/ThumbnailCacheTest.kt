package com.example.papers

import com.example.papers.engine.ThumbnailCache
import org.junit.Assert.assertNull
import org.junit.Test

class ThumbnailCacheTest {

    @Test
    fun testCacheClearAndMiss() {
        ThumbnailCache.clear()
        val cached = ThumbnailCache.get("content://nonexistent", 0, 0)
        assertNull(cached)
    }
}
