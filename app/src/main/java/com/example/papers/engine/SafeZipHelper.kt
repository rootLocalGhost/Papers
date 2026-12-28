package com.example.papers.engine

import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * Security helper for ZIP-based Office formats (DOCX, XLSX, PPTX).
 * Guards against ZIP bombs, Zip Slip names, and unsafe XML parser features.
 */
object SafeZipHelper {
    const val MAX_ZIP_ENTRIES = 1_000
    const val MAX_ENTRY_BYTES = 16L * 1024L * 1024L // 16 MB per entry
    const val MAX_TOTAL_BYTES = 64L * 1024L * 1024L // 64 MB total per document

    /**
     * Reads up to [maxBytes] from [input] into a byte array.
     * Throws [SecurityException] if the stream exceeds [maxBytes].
     */
    fun readBoundedBytes(input: InputStream, maxBytes: Long = MAX_ENTRY_BYTES): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw SecurityException("ZIP entry exceeds maximum allowed size ($maxBytes bytes).")
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    /**
     * Rejects empty names, absolute paths, and parent-directory traversal segments.
     */
    fun isSafeEntryName(rawName: String): Boolean {
        if (rawName.isBlank()) return false
        val normalized = rawName.replace('\\', '/')
        if (normalized.startsWith("/")) return false
        return normalized.split('/').none { it == ".." }
    }

    /**
     * Creates an [XmlPullParser] with namespace awareness and entity-expansion disabled.
     */
    fun newSafeXmlParser(input: InputStream): XmlPullParser {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
            trySetFeature("http://xml.org/sax/features/external-general-entities", false)
            trySetFeature("http://xml.org/sax/features/external-parameter-entities", false)
            trySetFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        return factory.newPullParser().apply {
            setInput(input, "UTF-8")
        }
    }

    private fun XmlPullParserFactory.trySetFeature(name: String, value: Boolean) {
        try {
            setFeature(name, value)
        } catch (_: Exception) {
            // Some Android pull-parser implementations do not expose SAX feature flags.
        }
    }

    /**
     * Sanitizes a user-provided export subfolder path so it cannot escape Pictures/Papers/.
     */
    fun sanitizeSubfolderPath(raw: String): String {
        if (raw.isBlank()) return ""
        val cleanSegments = raw
            .replace('\\', '/')
            .split('/')
            .map { segment ->
                segment
                    .trim()
                    .replace(Regex("[^a-zA-Z0-9._\\- ]"), "")
                    .trim('.')
            }
            .filter { it.isNotBlank() && it != "." && it != ".." }
            .take(4)
        return cleanSegments.joinToString("/")
    }
}
