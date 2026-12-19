package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class PdfThumbnailPage(
    val pageIndex: Int,
    val bitmap: Bitmap
)

data class PendingPdfImport(
    val uri: Uri,
    val fileName: String,
    val pageCount: Int,
    val thumbnails: List<PdfThumbnailPage>,
    val isExternalIntent: Boolean = false
)

/**
 * Universal zero-permission importer supporting PDF documents (single & multi-page via PdfRenderer)
 * as well as all modern image formats (JPG, PNG, WEBP, HEIC/HEIF, BMP, GIF, AVIF via ImageDecoder).
 */
object DocumentFileImporter {

    fun getDisplayFileName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "ملف مستورد"
    }

    suspend fun isPdfUri(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        if (mime.equals("application/pdf", ignoreCase = true)) return@withContext true

        val name = getDisplayFileName(context, uri)
        if (name.endsWith(".pdf", ignoreCase = true)) return@withContext true

        // Magic header check (%PDF) for providers returning application/octet-stream
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                read == 4 &&
                    header[0] == '%'.code.toByte() &&
                    header[1] == 'P'.code.toByte() &&
                    header[2] == 'D'.code.toByte() &&
                    header[3] == 'F'.code.toByte()
            } ?: false
        }.getOrDefault(false)
    }

    /**
     * Copies URI content into a temporary seekable cache file if direct ParcelFileDescriptor fails
     * (some cloud/messaging ContentProviders do not support random-access seeking required by PdfRenderer).
     */
    private fun openSeekablePdfDescriptor(context: Context, uri: Uri): Pair<ParcelFileDescriptor?, File?> {
        runCatching {
            val direct = context.contentResolver.openFileDescriptor(uri, "r")
            if (direct != null) {
                return direct to null
            }
        }
        return runCatching {
            val tempDir = File(context.cacheDir, "pdf_import").apply { mkdirs() }
            val tempFile = File(tempDir, "import_${System.currentTimeMillis()}.pdf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY) to tempFile
        }.getOrDefault(null to null)
    }

    suspend fun getPdfPageCount(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val (pfd, tempFile) = openSeekablePdfDescriptor(context, uri)
        if (pfd == null) return@withContext 0
        try {
            PdfRenderer(pfd).use { renderer ->
                renderer.pageCount
            }
        } catch (_: Exception) {
            0
        } finally {
            runCatching { pfd.close() }
            tempFile?.delete()
        }
    }

    suspend fun renderPdfThumbnails(
        context: Context,
        uri: Uri,
        maxPages: Int = 24,
        thumbMaxSide: Int = 340
    ): List<PdfThumbnailPage> = withContext(Dispatchers.IO) {
        val (pfd, tempFile) = openSeekablePdfDescriptor(context, uri)
        if (pfd == null) return@withContext emptyList()
        val result = mutableListOf<PdfThumbnailPage>()
        try {
            PdfRenderer(pfd).use { renderer ->
                val count = minOf(renderer.pageCount, maxPages)
                for (i in 0 until count) {
                    renderer.openPage(i).use { page ->
                        val scale = thumbMaxSide.toFloat() / max(page.width, page.height).coerceAtLeast(1)
                        val w = max(60, (page.width * scale).roundToInt())
                        val h = max(60, (page.height * scale).roundToInt())
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        result.add(PdfThumbnailPage(pageIndex = i, bitmap = bmp))
                    }
                }
            }
        } catch (_: Exception) {
            // Return whatever pages succeeded
        } finally {
            runCatching { pfd.close() }
            tempFile?.delete()
        }
        result
    }

    suspend fun renderPdfPageToBitmap(
        context: Context,
        uri: Uri,
        pageIndex: Int = 0,
        maxDimension: Int = 2200
    ): Bitmap? = withContext(Dispatchers.IO) {
        val (pfd, tempFile) = openSeekablePdfDescriptor(context, uri)
        if (pfd == null) return@withContext null
        try {
            PdfRenderer(pfd).use { renderer ->
                if (pageIndex !in 0 until renderer.pageCount) return@withContext null
                renderer.openPage(pageIndex).use { page ->
                    val maxPageSide = max(page.width, page.height).coerceAtLeast(1)
                    val scale = (maxDimension.toFloat() / maxPageSide.toFloat()).coerceIn(1f, 4.5f)
                    val w = max(1, (page.width * scale).roundToInt())
                    val h = max(1, (page.height * scale).roundToInt())
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    Canvas(bmp).drawColor(Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                    bmp
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { pfd.close() }
            tempFile?.delete()
        }
    }

    /**
     * Universal image loader supporting PNG, JPG, JPEG, WEBP, HEIC/HEIF, AVIF, BMP, GIF, etc.
     * Uses Android ImageDecoder on API 28+ (automatic EXIF rotation + modern codecs) with
     * graceful fallback to BitmapFactory.
     */
    suspend fun loadAnyImageBitmap(
        context: Context,
        uri: Uri,
        maxDimension: Int = 2400
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = true
                    val srcW = info.size.width
                    val srcH = info.size.height
                    val maxSide = max(srcW, srcH)
                    if (maxSide > maxDimension && maxSide > 0) {
                        val ratio = maxDimension.toFloat() / maxSide.toFloat()
                        decoder.setTargetSize(
                            max(1, (srcW * ratio).roundToInt()),
                            max(1, (srcH * ratio).roundToInt())
                        )
                    }
                }
            }.getOrNull()
            if (decoded != null) return@withContext decoded
        }

        // Fallback via BitmapFactory
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return@withContext null

            var sampleSize = 1
            while (max(srcW / sampleSize, srcH / sampleSize) > maxDimension * 1.5) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@withContext null

            val maxSide = max(raw.width, raw.height)
            if (maxSide <= maxDimension) raw
            else {
                val ratio = maxDimension.toFloat() / maxSide.toFloat()
                Bitmap.createScaledBitmap(
                    raw,
                    max(1, (raw.width * ratio).roundToInt()),
                    max(1, (raw.height * ratio).roundToInt()),
                    true
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
