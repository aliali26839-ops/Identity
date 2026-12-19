package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import com.example.model.DocumentFilter
import com.example.model.NormalizedCropRect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

object ImageProcessor {

    /**
     * Loads a Bitmap from a Uri or local file path, automatically scaling down
     * if larger than [maxDimension] (default 2400px for crisp printing while staying memory-safe).
     */
    suspend fun loadBitmapFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 2400
    ): Bitmap? = DocumentFileImporter.loadAnyImageBitmap(context, uri, maxDimension)

    fun loadBitmapFromPath(path: String, maxDimension: Int = 2400): Bitmap? {
        return try {
            val file = File(path)
            if (!file.exists()) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sampleSize = 1
            while (max(srcW / sampleSize, srcH / sampleSize) > maxDimension * 1.5) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            scaleDownIfNeeded(bmp, maxDimension)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = max(bitmap.width, bitmap.height)
        if (maxSide <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / maxSide.toFloat()
        val targetW = max(1, (bitmap.width * scale).roundToInt())
        val targetH = max(1, (bitmap.height * scale).roundToInt())
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    /**
     * Saves a Bitmap to internal app storage under `files/vault/` and returns its absolute file path.
     */
    suspend fun saveBitmapToInternalVault(
        context: Context,
        bitmap: Bitmap,
        quality: Int = 94
    ): String = withContext(Dispatchers.IO) {
        val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
        val outFile = File(vaultDir, "doc_${UUID.randomUUID()}.jpg")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        outFile.absolutePath
    }

    /**
     * Creates a temporary File + Uri in cache/camera/ for Camera capture.
     */
    fun createTempCameraFile(context: Context): File {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    /**
     * Exact port of `detect(img)` from the reference HTML file:
     * Samples the border pixels to estimate the background color, then scans rows and columns
     * for pixels whose Manhattan RGB distance from background exceeds 90.
     */
    suspend fun detectDocumentEdges(bitmap: Bitmap): NormalizedCropRect = withContext(Dispatchers.Default) {
        val maxAnalysis = 320f
        val scale = min(1f, maxAnalysis / max(bitmap.width, bitmap.height).toFloat())
        val w = max(8, (bitmap.width * scale).roundToInt())
        val h = max(8, (bitmap.height * scale).roundToInt())

        val scaled = Bitmap.createScaledBitmap(bitmap, w, h, true)
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)

        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var count = 0L

        fun sampleBorder(x: Int, y: Int) {
            val c = pixels[y * w + x]
            sumR += Color.red(c)
            sumG += Color.green(c)
            sumB += Color.blue(c)
            count++
        }

        for (x in 0 until w) {
            sampleBorder(x, 0)
            sampleBorder(x, h - 1)
        }
        for (y in 0 until h) {
            sampleBorder(0, y)
            sampleBorder(w - 1, y)
        }

        val avgR = (sumR / max(1L, count)).toInt()
        val avgG = (sumG / max(1L, count)).toInt()
        val avgB = (sumB / max(1L, count)).toInt()

        val rows = IntArray(h)
        val cols = IntArray(w)

        for (y in 0 until h) {
            for (x in 0 until w) {
                val c = pixels[y * w + x]
                val diff = abs(Color.red(c) - avgR) +
                    abs(Color.green(c) - avgG) +
                    abs(Color.blue(c) - avgB)
                if (diff > 90) {
                    rows[y]++
                    cols[x]++
                }
            }
        }

        fun findBounds(arr: IntArray, spanLen: Int): Pair<Int, Int> {
            var s = 0
            var e = arr.size - 1
            val threshold = spanLen * 0.04f
            while (s < e && arr[s] < threshold) s++
            while (e > s && arr[e] < threshold) e--
            return s to (e + 1)
        }

        val (y0, y1) = findBounds(rows, w)
        val (x0, x1) = findBounds(cols, h)

        if (x1 - x0 < w * 0.2f || y1 - y0 < h * 0.2f) {
            return@withContext NormalizedCropRect(0.06f, 0.06f, 0.88f, 0.88f)
        }

        val pad = 0.012f
        val left = max(0f, x0.toFloat() / w.toFloat() - pad)
        val top = max(0f, y0.toFloat() / h.toFloat() - pad)
        val right = min(1f, x1.toFloat() / w.toFloat() + pad)
        val bottom = min(1f, y1.toFloat() / h.toFloat() + pad)

        NormalizedCropRect(
            x = left,
            y = top,
            w = (right - left).coerceIn(0.1f, 1f),
            h = (bottom - top).coerceIn(0.1f, 1f)
        )
    }

    /**
     * Renders a fast, real-time preview Bitmap for the Photo Editor (CropAndFilterModal)
     * when portrait beautification filters (تنعيم البشرة / إضاءة استوديو) are active.
     */
    suspend fun renderPortraitBeautyPreview(
        source: Bitmap,
        filter: DocumentFilter,
        skinSmoothStrength: Float = 0.65f,
        studioLightStrength: Float = 0.65f,
        previewMaxDim: Int = 720
    ): Bitmap = withContext(Dispatchers.Default) {
        if (!filter.isPortraitBeautyFilter && skinSmoothStrength <= 0.01f && studioLightStrength <= 0.01f) {
            return@withContext source
        }
        val maxSide = max(source.width, source.height)
        val working = if (maxSide > previewMaxDim) {
            val scale = previewMaxDim.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(
                source,
                max(1, (source.width * scale).roundToInt()),
                max(1, (source.height * scale).roundToInt()),
                true
            )
        } else {
            source
        }

        val w = working.width
        val h = working.height
        var pixels = IntArray(w * h)
        working.getPixels(pixels, 0, w, 0, 0, w, h)

        val effectiveSkin = when (filter) {
            DocumentFilter.SKIN_SMOOTHING -> skinSmoothStrength.coerceIn(0.15f, 1f)
            DocumentFilter.PORTRAIT_BEAUTY_COMBO -> skinSmoothStrength.coerceIn(0.15f, 1f)
            DocumentFilter.STUDIO_LIGHTING -> (skinSmoothStrength * 0.25f).coerceIn(0f, 1f)
            else -> 0f
        }
        val effectiveStudioLight = when (filter) {
            DocumentFilter.STUDIO_LIGHTING -> studioLightStrength.coerceIn(0.15f, 1f)
            DocumentFilter.PORTRAIT_BEAUTY_COMBO -> studioLightStrength.coerceIn(0.15f, 1f)
            DocumentFilter.SKIN_SMOOTHING -> (studioLightStrength * 0.20f).coerceIn(0f, 1f)
            else -> 0f
        }

        if (effectiveSkin > 0.02f) {
            pixels = PortraitStudioEngine.applySelectiveSkinSmoothing(pixels, w, h, effectiveSkin)
        }
        if (effectiveStudioLight > 0.02f) {
            pixels = PortraitStudioEngine.applyStudioPortraitLighting(pixels, w, h, effectiveStudioLight)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        out
    }

    /**
     * Computes the exact zoom factor required so a rectangle rotated by [tiltDegrees]
     * stays 100% filled with image content (zero black triangles in corners).
     */
    fun computeTiltInscribedScale(width: Float, height: Float, tiltDegrees: Float): Float {
        val absDeg = abs(tiltDegrees)
        if (absDeg < 0.05f || width <= 1f || height <= 1f) return 1f
        val rad = absDeg * PI / 180.0
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        val scaleW = (width * c + height * s) / width
        val scaleH = (height * c + width * s) / height
        return max(scaleW, scaleH).coerceIn(1f, 2.25f)
    }

    /**
     * Applies 90° rotation, horizontal mirror flip, and fine wheel tilt (-45°..+45°) with
     * automatic corner-safe framing so output dimensions remain crisp and edge-filled.
     */
    fun applyGeometryTransform(
        source: Bitmap,
        rotationDegrees: Int = 0,
        tiltDegrees: Float = 0f,
        flipHorizontal: Boolean = false
    ): Bitmap {
        val normRot = ((rotationDegrees % 360) + 360) % 360
        val hasTilt = abs(tiltDegrees) >= 0.05f
        if (normRot == 0 && !flipHorizontal && !hasTilt) return source

        // Step 1: 90° rotation + optional horizontal flip
        val base = if (normRot != 0 || flipHorizontal) {
            val m = Matrix()
            if (normRot != 0) m.postRotate(normRot.toFloat())
            if (flipHorizontal) m.postScale(-1f, 1f)
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, m, true)
        } else {
            source
        }

        if (!hasTilt) return base

        // Step 2: Fine wheel tilt around center with inscribed zoom so corners never show empty gaps
        val w = base.width
        val h = base.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val zoom = computeTiltInscribedScale(w.toFloat(), h.toFloat(), tiltDegrees)
        val m = Matrix().apply {
            postTranslate(-w / 2f, -h / 2f)
            postRotate(tiltDegrees)
            postScale(zoom, zoom)
            postTranslate(w / 2f, h / 2f)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(base, m, paint)
        return out
    }

    /**
     * Crops, rotates, tilts, flips, and applies the selected photo/document filter.
     */
    suspend fun cropAndFilterBitmap(
        source: Bitmap,
        cropRect: NormalizedCropRect,
        rotationDegrees: Int = 0,
        tiltDegrees: Float = 0f,
        flipHorizontal: Boolean = false,
        filter: DocumentFilter = DocumentFilter.ORIGINAL,
        skinSmoothStrength: Float = 0.65f,
        studioLightStrength: Float = 0.65f
    ): Bitmap = withContext(Dispatchers.Default) {
        val transformedSource = applyGeometryTransform(
            source = source,
            rotationDegrees = rotationDegrees,
            tiltDegrees = tiltDegrees,
            flipHorizontal = flipHorizontal
        )

        val iw = transformedSource.width
        val ih = transformedSource.height
        val startX = (cropRect.x * iw).roundToInt().coerceIn(0, max(0, iw - 2))
        val startY = (cropRect.y * ih).roundToInt().coerceIn(0, max(0, ih - 2))
        val cropW = (cropRect.w * iw).roundToInt().coerceIn(1, iw - startX)
        val cropH = (cropRect.h * ih).roundToInt().coerceIn(1, ih - startY)

        val cropped = Bitmap.createBitmap(transformedSource, startX, startY, cropW, cropH)
        if (filter == DocumentFilter.ORIGINAL) {
            return@withContext cropped
        }

        if (filter.isPortraitBeautyFilter) {
            val w = cropped.width
            val h = cropped.height
            var pixels = IntArray(w * h)
            cropped.getPixels(pixels, 0, w, 0, 0, w, h)

            val effectiveSkin = when (filter) {
                DocumentFilter.SKIN_SMOOTHING -> skinSmoothStrength.coerceIn(0.15f, 1f)
                DocumentFilter.PORTRAIT_BEAUTY_COMBO -> skinSmoothStrength.coerceIn(0.15f, 1f)
                DocumentFilter.STUDIO_LIGHTING -> (skinSmoothStrength * 0.25f).coerceIn(0f, 1f)
                else -> 0f
            }
            val effectiveStudioLight = when (filter) {
                DocumentFilter.STUDIO_LIGHTING -> studioLightStrength.coerceIn(0.15f, 1f)
                DocumentFilter.PORTRAIT_BEAUTY_COMBO -> studioLightStrength.coerceIn(0.15f, 1f)
                DocumentFilter.SKIN_SMOOTHING -> (studioLightStrength * 0.20f).coerceIn(0f, 1f)
                else -> 0f
            }

            if (effectiveSkin > 0.02f) {
                pixels = PortraitStudioEngine.applySelectiveSkinSmoothing(pixels, w, h, effectiveSkin)
            }
            if (effectiveStudioLight > 0.02f) {
                pixels = PortraitStudioEngine.applyStudioPortraitLighting(pixels, w, h, effectiveStudioLight)
            }

            val beautified = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            beautified.setPixels(pixels, 0, w, 0, 0, w, h)
            return@withContext beautified
        }

        val filtered = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(filtered)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (filter) {
            DocumentFilter.ORIGINAL,
            DocumentFilter.SKIN_SMOOTHING,
            DocumentFilter.STUDIO_LIGHTING,
            DocumentFilter.PORTRAIT_BEAUTY_COMBO -> {
                canvas.drawBitmap(cropped, 0f, 0f, null)
            }
            DocumentFilter.ENHANCE_CLEAN -> {
                // High-contrast, brightened background for crisp document stamps & text
                val contrast = 1.32f
                val brightness = 18f
                val cm = ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, brightness,
                        0f, contrast, 0f, 0f, brightness,
                        0f, 0f, contrast, 0f, brightness,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                paint.colorFilter = ColorMatrixColorFilter(cm)
                canvas.drawBitmap(cropped, 0f, 0f, paint)
            }
            DocumentFilter.GRAYSCALE -> {
                val cm = ColorMatrix().apply { setSaturation(0f) }
                val contrast = 1.2f
                val contrastMatrix = ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, 10f,
                        0f, contrast, 0f, 0f, 10f,
                        0f, 0f, contrast, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(contrastMatrix)
                paint.colorFilter = ColorMatrixColorFilter(cm)
                canvas.drawBitmap(cropped, 0f, 0f, paint)
            }
            DocumentFilter.BLACK_AND_WHITE -> {
                // High-contrast laser-printer B&W look
                val cm = ColorMatrix().apply { setSaturation(0f) }
                val highContrast = 2.15f
                val offset = -115f
                val bwMatrix = ColorMatrix(
                    floatArrayOf(
                        highContrast, 0f, 0f, 0f, offset,
                        0f, highContrast, 0f, 0f, offset,
                        0f, 0f, highContrast, 0f, offset,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(bwMatrix)
                paint.colorFilter = ColorMatrixColorFilter(cm)
                canvas.drawBitmap(cropped, 0f, 0f, paint)
            }
        }

        filtered
    }
}
