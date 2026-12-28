package com.example.papers.storage

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.papers.engine.SafeZipHelper
import com.example.papers.model.ConversionSettings
import com.example.papers.model.ExportedImageItem
import com.example.papers.model.ImageFormat
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class ExportResult(
    val savedCount: Int,
    val savedUris: List<Uri>,
    val outputFolderPath: String
)

data class PageExportItem(
    val pageIndex: Int,
    val bitmap: Bitmap,
    val rotationAngle: Int = 0
)

class ImageExporter(private val context: Context) {

    /**
     * Saves rendered page bitmaps to public device storage (Pictures/Papers)
     * with rotation, downscaling, optional grayscale, and non-overwriting unique filenames.
     */
    fun saveImagesToDevice(
        pageExportItems: List<PageExportItem>,
        docFileName: String,
        settings: ConversionSettings
    ): ExportResult {
        val cleanDocName = cleanFileName(docFileName)
        val savedUris = mutableListOf<Uri>()

        val cleanSubfolder = SafeZipHelper.sanitizeSubfolderPath(settings.customSubfolder)
        val subfolder = if (cleanSubfolder.isNotBlank()) {
            "Papers/$cleanSubfolder"
        } else {
            "Papers"
        }

        val relativePath = "Pictures/$subfolder"
        var folderPath = relativePath

        val ext = settings.format.extension
        val mime = settings.format.mimeType
        val compressFormat = resolveCompressFormat(settings.format)
        val quality = if (settings.format == ImageFormat.PNG) 100 else settings.jpegQuality

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            for (item in pageExportItems) {
                val pageNumber = item.pageIndex + 1
                val processedBitmap = processBitmap(
                    sourceBitmap = item.bitmap,
                    rotationAngle = item.rotationAngle,
                    scalePercent = settings.scalePercent,
                    grayscale = settings.grayscale
                )
                val baseName = buildBaseFileName(cleanDocName, pageNumber, settings.zeroPadPageNumbers)
                val uniqueFileName = generateUniqueMediaStoreFileName(baseName, ext, relativePath)

                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, uniqueFileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (imageUri != null) {
                    try {
                        resolver.openOutputStream(imageUri)?.use { out ->
                            processedBitmap.compress(compressFormat, quality, out)
                        }
                        contentValues.clear()
                        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                        resolver.update(imageUri, contentValues, null, null)
                        savedUris.add(imageUri)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        try { resolver.delete(imageUri, null, null) } catch (_: Exception) {}
                    } finally {
                        if (processedBitmap != item.bitmap && !processedBitmap.isRecycled) {
                            processedBitmap.recycle()
                        }
                    }
                }
            }
        } else {
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val targetDir = File(picturesDir, subfolder)
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            folderPath = targetDir.absolutePath

            val savedFilePaths = mutableListOf<String>()

            for (item in pageExportItems) {
                val pageNumber = item.pageIndex + 1
                val processedBitmap = processBitmap(
                    sourceBitmap = item.bitmap,
                    rotationAngle = item.rotationAngle,
                    scalePercent = settings.scalePercent,
                    grayscale = settings.grayscale
                )
                val baseName = buildBaseFileName(cleanDocName, pageNumber, settings.zeroPadPageNumbers)
                val file = generateUniqueFile(targetDir, baseName, ext)
                try {
                    FileOutputStream(file).use { out ->
                        processedBitmap.compress(compressFormat, quality, out)
                    }
                    val fileUri = Uri.fromFile(file)
                    savedUris.add(fileUri)
                    savedFilePaths.add(file.absolutePath)
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    if (processedBitmap != item.bitmap && !processedBitmap.isRecycled) {
                        processedBitmap.recycle()
                    }
                }
            }

            if (savedFilePaths.isNotEmpty()) {
                MediaScannerConnection.scanFile(
                    context,
                    savedFilePaths.toTypedArray(),
                    arrayOf(mime),
                    null
                )
            }
        }

        return ExportResult(
            savedCount = savedUris.size,
            savedUris = savedUris,
            outputFolderPath = folderPath
        )
    }

    /**
     * Streams page export one page at a time so large multi-page PDFs never hold
     * dozens of high-DPI bitmaps in memory simultaneously.
     */
    fun savePagesStreaming(
        pageIndices: List<Int>,
        rotations: Map<Int, Int>,
        docFileName: String,
        settings: ConversionSettings,
        renderPageBitmap: (pageIndex: Int) -> Bitmap?,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }
    ): ExportResult {
        val cleanDocName = cleanFileName(docFileName)
        val savedUris = mutableListOf<Uri>()
        val cleanSubfolder = SafeZipHelper.sanitizeSubfolderPath(settings.customSubfolder)
        val subfolder = if (cleanSubfolder.isNotBlank()) {
            "Papers/$cleanSubfolder"
        } else {
            "Papers"
        }
        val relativePath = "Pictures/$subfolder"
        val ext = settings.format.extension
        val mime = settings.format.mimeType
        val compressFormat = resolveCompressFormat(settings.format)
        val quality = if (settings.format == ImageFormat.PNG) 100 else settings.jpegQuality
        val resolver = context.contentResolver
        val total = pageIndices.size

        for ((idx, pageIndex) in pageIndices.withIndex()) {
            onProgress(idx + 1, total)
            val rawBitmap = renderPageBitmap(pageIndex) ?: continue
            val rotationAngle = rotations[pageIndex] ?: 0
            val processedBitmap = processBitmap(
                sourceBitmap = rawBitmap,
                rotationAngle = rotationAngle,
                scalePercent = settings.scalePercent,
                grayscale = settings.grayscale
            )
            val pageNumber = pageIndex + 1
            val baseName = buildBaseFileName(cleanDocName, pageNumber, settings.zeroPadPageNumbers)
            val uniqueFileName = generateUniqueMediaStoreFileName(baseName, ext, relativePath)

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, uniqueFileName)
                put(MediaStore.Images.Media.MIME_TYPE, mime)
                put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (imageUri != null) {
                try {
                    resolver.openOutputStream(imageUri)?.use { out ->
                        processedBitmap.compress(compressFormat, quality, out)
                    }
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(imageUri, contentValues, null, null)
                    savedUris.add(imageUri)
                } catch (e: Exception) {
                    e.printStackTrace()
                    try { resolver.delete(imageUri, null, null) } catch (_: Exception) {}
                } finally {
                    if (processedBitmap != rawBitmap && !processedBitmap.isRecycled) {
                        processedBitmap.recycle()
                    }
                    if (!rawBitmap.isRecycled) {
                        rawBitmap.recycle()
                    }
                }
            } else {
                if (processedBitmap != rawBitmap && !processedBitmap.isRecycled) {
                    processedBitmap.recycle()
                }
                if (!rawBitmap.isRecycled) {
                    rawBitmap.recycle()
                }
            }
        }

        return ExportResult(
            savedCount = savedUris.size,
            savedUris = savedUris,
            outputFolderPath = relativePath
        )
    }

    /**
     * Saves converted bitmaps to temporary cache and generates an ACTION_SEND
     * or ACTION_SEND_MULTIPLE intent for direct sharing.
     */
    fun shareImages(
        pageExportItems: List<PageExportItem>,
        docFileName: String,
        settings: ConversionSettings
    ): Intent? {
        if (pageExportItems.isEmpty()) return null

        val cleanDocName = cleanFileName(docFileName)
        val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val ext = settings.format.extension
        val mime = settings.format.mimeType
        val compressFormat = resolveCompressFormat(settings.format)
        val quality = if (settings.format == ImageFormat.PNG) 100 else settings.jpegQuality

        val contentUris = ArrayList<Uri>()
        val authority = "${context.packageName}.fileprovider"

        for (item in pageExportItems) {
            val pageNumber = item.pageIndex + 1
            val processedBitmap = processBitmap(
                sourceBitmap = item.bitmap,
                rotationAngle = item.rotationAngle,
                scalePercent = settings.scalePercent,
                grayscale = settings.grayscale
            )
            val baseName = buildBaseFileName(cleanDocName, pageNumber, settings.zeroPadPageNumbers)
            val file = File(cacheDir, "${baseName}_${System.currentTimeMillis()}.$ext")
            try {
                FileOutputStream(file).use { out ->
                    processedBitmap.compress(compressFormat, quality, out)
                }
                val uri = FileProvider.getUriForFile(context, authority, file)
                contentUris.add(uri)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                if (processedBitmap != item.bitmap && !processedBitmap.isRecycled) {
                    processedBitmap.recycle()
                }
            }
        }

        if (contentUris.isEmpty()) return null

        return if (contentUris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, contentUris[0])
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = mime
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, contentUris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    /**
     * Queries MediaStore for images exported into Pictures/Papers (including subfolders).
     */
    fun queryExportedImages(): List<ExportedImageItem> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()

        val items = mutableListOf<ExportedImageItem>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.RELATIVE_PATH,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT
        )
        val selection = "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
        val selectionArgs = arrayOf("Pictures/Papers%")
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val pathCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val wCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val hCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    items.add(
                        ExportedImageItem(
                            uri = contentUri,
                            displayName = cursor.getString(nameCol) ?: "image",
                            relativePath = cursor.getString(pathCol) ?: "Pictures/Papers/",
                            sizeBytes = cursor.getLong(sizeCol),
                            dateAddedSeconds = cursor.getLong(dateCol),
                            width = cursor.getInt(wCol),
                            height = cursor.getInt(hCol)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return items
    }

    fun deleteExportedImage(uri: Uri): Boolean {
        return try {
            context.contentResolver.delete(uri, null, null) > 0
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveCompressFormat(format: ImageFormat): Bitmap.CompressFormat {
        return when (format) {
            ImageFormat.PNG -> Bitmap.CompressFormat.PNG
            ImageFormat.JPEG -> Bitmap.CompressFormat.JPEG
            ImageFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }
        }
    }

    private fun buildBaseFileName(cleanDocName: String, pageNumber: Int, zeroPad: Boolean): String {
        val pageSuffix = if (zeroPad) {
            String.format(Locale.US, "p%03d", pageNumber)
        } else {
            "page_$pageNumber"
        }
        return "${cleanDocName}_$pageSuffix"
    }

    private fun processBitmap(
        sourceBitmap: Bitmap,
        rotationAngle: Int,
        scalePercent: Int,
        grayscale: Boolean
    ): Bitmap {
        var processed = sourceBitmap
        if (rotationAngle != 0) {
            val matrix = Matrix().apply { postRotate(rotationAngle.toFloat()) }
            processed = Bitmap.createBitmap(
                sourceBitmap,
                0,
                0,
                sourceBitmap.width,
                sourceBitmap.height,
                matrix,
                true
            )
        }
        if (scalePercent in 1..99) {
            val scale = scalePercent / 100f
            val newW = (processed.width * scale).toInt().coerceAtLeast(1)
            val newH = (processed.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(processed, newW, newH, true)
            if (processed != sourceBitmap && processed != scaled && !processed.isRecycled) {
                processed.recycle()
            }
            processed = scaled
        }
        if (grayscale) {
            val grayBmp = Bitmap.createBitmap(
                processed.width,
                processed.height,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(grayBmp)
            val paint = Paint().apply {
                val cm = ColorMatrix().apply { setSaturation(0f) }
                colorFilter = ColorMatrixColorFilter(cm)
            }
            canvas.drawBitmap(processed, 0f, 0f, paint)
            if (processed != sourceBitmap && processed != grayBmp && !processed.isRecycled) {
                processed.recycle()
            }
            processed = grayBmp
        }
        return processed
    }

    private fun generateUniqueMediaStoreFileName(
        baseName: String,
        extension: String,
        relativePath: String
    ): String {
        var candidate = "$baseName.$extension"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
            val selection = "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"

            var counter = 1
            while (isNameInMediaStore(projection, selection, arrayOf(candidate, "$relativePath%"))) {
                candidate = "$baseName($counter).$extension"
                counter++
                if (counter > 100) {
                    candidate = "${baseName}_${System.currentTimeMillis()}.$extension"
                    break
                }
            }
        }
        return candidate
    }

    private fun isNameInMediaStore(
        projection: Array<String>,
        selection: String,
        selectionArgs: Array<String>
    ): Boolean {
        return try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                cursor.count > 0
            } ?: false
        } catch (_: Exception) {
            false
        }
    }

    private fun generateUniqueFile(dir: File, baseName: String, extension: String): File {
        var candidateFile = File(dir, "$baseName.$extension")
        var counter = 1

        while (candidateFile.exists()) {
            candidateFile = File(dir, "$baseName($counter).$extension")
            counter++
            if (counter > 100) {
                candidateFile = File(dir, "${baseName}_${System.currentTimeMillis()}.$extension")
                break
            }
        }
        return candidateFile
    }

    private fun cleanFileName(fileName: String): String {
        val nameWithoutExt = fileName.substringBeforeLast(".")
        return nameWithoutExt.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(40)
    }
}
