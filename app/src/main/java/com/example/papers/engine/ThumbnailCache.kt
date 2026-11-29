package com.example.papers.engine

import android.graphics.Bitmap
import android.util.LruCache

/**
 * High-performance In-Memory LRU Cache for rendered document page thumbnails.
 * Safely recycles evicted Bitmaps and prevents memory leaks or OOM conditions.
 */
object ThumbnailCache {
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = (maxMemory / 6).coerceAtLeast(1024)

    private val lruCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }

        override fun entryRemoved(
            evicted: Boolean,
            key: String,
            oldValue: Bitmap,
            newValue: Bitmap?
        ) {
            if (evicted && oldValue != newValue && !oldValue.isRecycled) {
                oldValue.recycle()
            }
        }
    }

    fun get(docUri: String, pageIndex: Int, rotationAngle: Int): Bitmap? {
        val key = buildKey(docUri, pageIndex, rotationAngle)
        val bmp = lruCache.get(key)
        return if (bmp != null && !bmp.isRecycled) bmp else null
    }

    fun put(docUri: String, pageIndex: Int, rotationAngle: Int, bitmap: Bitmap) {
        if (bitmap.isRecycled) return
        val key = buildKey(docUri, pageIndex, rotationAngle)
        lruCache.put(key, bitmap)
    }

    fun clear() {
        lruCache.evictAll()
    }

    private fun buildKey(docUri: String, pageIndex: Int, rotationAngle: Int): String {
        return "${docUri}_${pageIndex}_$rotationAngle"
    }
}
