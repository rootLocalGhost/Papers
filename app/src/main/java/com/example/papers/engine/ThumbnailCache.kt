package com.example.papers.engine

import android.graphics.Bitmap
import android.util.LruCache

/**
 * High-performance In-Memory LRU Cache for rendered document page thumbnails.
 * Relies on Android's native Bitmap GC on API 29+ rather than manual recycle()
 * during eviction so in-flight Compose frames never reference a recycled Bitmap.
 */
object ThumbnailCache {
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = (maxMemory / 4).coerceAtLeast(4096)

    private val lruCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return (bitmap.byteCount / 1024).coerceAtLeast(1)
        }
    }

    fun get(docUri: String, pageIndex: Int, variant: Int = 0): Bitmap? {
        val key = buildKey(docUri, pageIndex, variant)
        val bmp = lruCache.get(key)
        return if (bmp != null && !bmp.isRecycled) bmp else null
    }

    fun put(docUri: String, pageIndex: Int, variant: Int = 0, bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        val key = buildKey(docUri, pageIndex, variant)
        lruCache.put(key, bitmap)
    }

    fun clear() {
        lruCache.evictAll()
    }

    private fun buildKey(docUri: String, pageIndex: Int, variant: Int): String {
        return "${docUri}_${pageIndex}_$variant"
    }
}
