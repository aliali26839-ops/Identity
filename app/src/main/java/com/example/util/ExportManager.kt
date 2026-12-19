package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.PageSizeSpec
import com.example.model.PlacedSlot
import com.example.model.ShadowStyle
import com.example.model.SheetEntry
import com.example.model.SheetPageConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ExportFormat(
    val key: String,
    val arabicLabel: String,
    val isPdf: Boolean,
    val dpi: Int,
    val isPrimaryGold: Boolean = false
) {
    PDF_1200("pdf1200", "PDF دقة عالية 1200 DPI", true, 1200, true),
    PDF_600("pdf600", "PDF 600 DPI", true, 600),
    PDF_300("pdf300", "PDF 300 DPI", true, 300),
    PNG_HIGH("pngH", "PNG جودة عالية", false, 300),
    PNG_NORMAL("pngN", "PNG حجم عادي", false, 150),
    JPG("jpg", "JPG", false, 300)
}

data class ExportResult(
    val success: Boolean,
    val message: String,
    val shareUri: Uri? = null,
    val mimeType: String = "application/pdf"
)

object ExportManager {

    /**
     * Renders a single page of placed document slots onto a high-resolution Bitmap
     * matching the exact millimeter dimensions, orientation, corner radii, center-crop scaling, and shadows.
     */
    private fun renderSheetPageBitmap(
        pageW: Float,
        pageH: Float,
        slots: List<PlacedSlot>,
        dpi: Int
    ): Pair<Bitmap, Float> {
        val desiredPxPerMm = dpi / 25.4f
        val maxSafePxPerMm = sqrt(16_000_000f / (pageW * pageH))
        val pxPerMm = min(desiredPxPerMm, maxSafePxPerMm)
        val scaleRatio = pxPerMm / desiredPxPerMm

        val canvasW = max(100, (pageW * pxPerMm).roundToInt())
        val canvasH = max(100, (pageH * pxPerMm).roundToInt())

        val pageBitmap = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(pageBitmap)
        canvas.drawColor(Color.WHITE)

        for (slot in slots) {
            val imagePath = slot.entry.imageForSide(slot.sideIndex) ?: continue
            val rawBitmap = ImageProcessor.loadBitmapFromPath(imagePath, maxDimension = 2600) ?: continue
            val sideTilt = slot.entry.tiltForSide(slot.sideIndex)
            val sideFlip = slot.entry.flipForSide(slot.sideIndex)
            val sideRot = slot.entry.rotationForSide(slot.sideIndex)
            val docBitmap = if (kotlin.math.abs(sideTilt) >= 0.05f || sideFlip || sideRot % 360 != 0) {
                ImageProcessor.applyGeometryTransform(
                    source = rawBitmap,
                    rotationDegrees = sideRot,
                    tiltDegrees = sideTilt,
                    flipHorizontal = sideFlip
                )
            } else {
                rawBitmap
            }

            val x = slot.xMm * pxPerMm
            val y = slot.yMm * pxPerMm
            val w = slot.widthMm * pxPerMm
            val h = slot.heightMm * pxPerMm
            val r = min(slot.entry.cornerRadiusMm * pxPerMm, min(w / 2f, h / 2f))

            val rectF = RectF(x, y, x + w, y + h)

            // Draw Shadow if enabled
            if (slot.entry.shadow != ShadowStyle.NONE) {
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    val shadowAlpha = if (slot.entry.shadow == ShadowStyle.BLACK) 158 else 76
                    val shadowColor = Color.argb(shadowAlpha, 0, 0, 0)
                    setShadowLayer(1.6f * pxPerMm, 0f, 0.5f * pxPerMm, shadowColor)
                }
                canvas.drawRoundRect(rectF, r, r, shadowPaint)
            }

            // Clip to rounded rectangle and draw center-cropped document image
            val saveCount = canvas.save()
            val clipPath = Path().apply {
                addRoundRect(rectF, r, r, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)

            val iw = docBitmap.width.toFloat()
            val ih = docBitmap.height.toFloat()
            val sc = max(w / iw, h / ih)
            val sw = w / sc
            val sh = h / sc
            val srcLeft = ((iw - sw) / 2f).roundToInt().coerceAtLeast(0)
            val srcTop = ((ih - sh) / 2f).roundToInt().coerceAtLeast(0)
            val srcRight = (srcLeft + sw.roundToInt()).coerceAtMost(docBitmap.width)
            val srcBottom = (srcTop + sh.roundToInt()).coerceAtMost(docBitmap.height)

            val srcRect = Rect(srcLeft, srcTop, srcRight, srcBottom)
            val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(docBitmap, srcRect, rectF, bitmapPaint)
            canvas.restoreToCount(saveCount)
            if (docBitmap !== rawBitmap) {
                docBitmap.recycle()
            }
            rawBitmap.recycle()
        }

        return pageBitmap to scaleRatio
    }

    suspend fun exportSheet(
        context: Context,
        pageSize: PageSizeSpec,
        entries: List<SheetEntry>,
        format: ExportFormat,
        shareImmediately: Boolean = false,
        sheetPages: List<SheetPageConfig> = listOf(SheetPageConfig(0, pageSize = pageSize))
    ): ExportResult = withContext(Dispatchers.IO) {
        val hasAnyImage = entries.any { it.frontImagePath != null || it.backImagePath != null }
        if (!hasAnyImage) {
            return@withContext ExportResult(
                success = false,
                message = "أضف صورة مستند أولاً"
            )
        }

        try {
            val allRenderedPages = SheetLayoutEngine.computeMultiSheetPages(sheetPages, entries)
            // Keep all pages that have images, or at least the first page if needed
            val nonEmptyPages = allRenderedPages.filter { page ->
                page.slots.any { it.entry.imageForSide(it.sideIndex) != null }
            }.ifEmpty { allRenderedPages }

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val timestamp = System.currentTimeMillis()
            var minRatio = 1f

            if (format.isPdf) {
                val pdfDoc = PdfDocument()

                nonEmptyPages.forEachIndexed { index, renderedPage ->
                    val pageW = renderedPage.config.effectiveWidthMm
                    val pageH = renderedPage.config.effectiveHeightMm
                    val ptWidth = (pageW / 25.4f * 72f).roundToInt()
                    val ptHeight = (pageH / 25.4f * 72f).roundToInt()

                    val (pageBmp, ratio) = renderSheetPageBitmap(
                        pageW = pageW,
                        pageH = pageH,
                        slots = renderedPage.slots,
                        dpi = format.dpi
                    )
                    minRatio = min(minRatio, ratio)

                    val pageInfo = PdfDocument.PageInfo.Builder(ptWidth, ptHeight, index + 1).create()
                    val page = pdfDoc.startPage(pageInfo)
                    val destRect = RectF(0f, 0f, ptWidth.toFloat(), ptHeight.toFloat())
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    page.canvas.drawBitmap(pageBmp, null, destRect, paint)
                    pdfDoc.finishPage(page)
                    pageBmp.recycle()
                }

                val fileName = "mustamsakat_$timestamp.pdf"
                val cacheFile = File(exportDir, fileName)
                FileOutputStream(cacheFile).use { out ->
                    pdfDoc.writeTo(out)
                }
                pdfDoc.close()

                saveToDownloads(context, cacheFile, fileName, "application/pdf")
                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    cacheFile
                )

                val pagesCountLabel = if (nonEmptyPages.size > 1) " (${nonEmptyPages.size} أوراق معاً)" else ""
                val msg = if (minRatio < 0.95f) {
                    "تم حفظ PDF$pagesCountLabel في التنزيلات بدقة ${(format.dpi * minRatio).roundToInt()} DPI"
                } else {
                    "تم تجهيز وحفظ ملف PDF$pagesCountLabel (${format.dpi} DPI) في التنزيلات بنجاح"
                }

                if (shareImmediately) {
                    launchShareIntent(context, shareUri, "application/pdf")
                }

                ExportResult(true, msg, shareUri, "application/pdf")
            } else {
                val isJpg = format == ExportFormat.JPG
                val ext = if (isJpg) "jpg" else "png"
                val mime = if (isJpg) "image/jpeg" else "image/png"
                val shareUris = ArrayList<Uri>()

                nonEmptyPages.forEachIndexed { index, renderedPage ->
                    val (pageBmp, ratio) = renderSheetPageBitmap(
                        pageW = renderedPage.config.effectiveWidthMm,
                        pageH = renderedPage.config.effectiveHeightMm,
                        slots = renderedPage.slots,
                        dpi = format.dpi
                    )
                    minRatio = min(minRatio, ratio)

                    val fileName = "mustamsakat_${timestamp}_p${index + 1}.$ext"
                    val cacheFile = File(exportDir, fileName)
                    FileOutputStream(cacheFile).use { out ->
                        pageBmp.compress(
                            if (isJpg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG,
                            94,
                            out
                        )
                    }
                    pageBmp.recycle()
                    saveToDownloads(context, cacheFile, fileName, mime)
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        cacheFile
                    )
                    shareUris.add(uri)
                }

                if (shareImmediately && shareUris.isNotEmpty()) {
                    if (shareUris.size == 1) {
                        launchShareIntent(context, shareUris.first(), mime)
                    } else {
                        launchMultiShareIntent(context, shareUris, mime)
                    }
                }

                ExportResult(
                    success = true,
                    message = "تم حفظ ${nonEmptyPages.size} ورقة معاً بصيغة ${ext.uppercase()} في التنزيلات",
                    shareUri = shareUris.lastOrNull(),
                    mimeType = mime
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ExportResult(
                success = false,
                message = "تعذّر التصدير، جرّب دقة أقل"
            )
        }
    }

    private fun saveToDownloads(context: Context, sourceFile: File, fileName: String, mimeType: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Mustamsakat")
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outStream ->
                        sourceFile.inputStream().use { inStream ->
                            inStream.copyTo(outStream)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun launchShareIntent(context: Context, uri: Uri, mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "مشاركة أو طباعة المستمسكات").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveSinglePortraitBitmap(
        context: Context,
        bitmap: Bitmap,
        preserveTransparency: Boolean = false
    ): ExportResult = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val ext = if (preserveTransparency) "png" else "jpg"
            val mime = if (preserveTransparency) "image/png" else "image/jpeg"
            val fileName = "صورة_رسمية_HD_${System.currentTimeMillis()}.$ext"
            val outFile = File(exportDir, fileName)
            FileOutputStream(outFile).use { out ->
                if (preserveTransparency) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } else {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
                }
            }
            saveToDownloads(context, outFile, fileName, mime)
            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            ExportResult(
                success = true,
                message = if (preserveTransparency) {
                    "تم حفظ الصورة المعزولة بصيغة PNG شفافة في التنزيلات"
                } else {
                    "تم حفظ الصورة الرسمية بدقة HD في التنزيلات"
                },
                shareUri = shareUri,
                mimeType = mime
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExportResult(
                success = false,
                message = "تعذّر حفظ الصورة"
            )
        }
    }

    suspend fun exportBitmapAsPng(
        context: Context,
        bitmap: Bitmap,
        filePrefix: String = "magic_layers",
        shareImmediately: Boolean = false
    ): ExportResult = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "${filePrefix}_${System.currentTimeMillis()}.png"
            val outFile = File(exportDir, fileName)
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            saveToDownloads(context, outFile, fileName, "image/png")
            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            if (shareImmediately) {
                launchShareIntent(context, shareUri, "image/png")
            }
            ExportResult(
                success = true,
                message = "تم تصدير الصورة النظيفة بصيغة PNG في التنزيلات بنجاح",
                shareUri = shareUri,
                mimeType = "image/png"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExportResult(
                success = false,
                message = "تعذّر تصدير ملف PNG"
            )
        }
    }

    suspend fun exportBitmapAsPdf(
        context: Context,
        bitmap: Bitmap,
        filePrefix: String = "magic_layers",
        shareImmediately: Boolean = false
    ): ExportResult = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val fileName = "${filePrefix}_${System.currentTimeMillis()}.pdf"
            val outFile = File(exportDir, fileName)

            val pdfDoc = PdfDocument()
            // Render onto a clean proportional PDF page (max 595pt A4 width)
            val aspect = bitmap.height.toFloat() / max(1, bitmap.width).toFloat()
            val pageW = 595
            val pageH = max(200, (pageW * aspect).roundToInt()).coerceAtMost(1200)
            val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val destRect = RectF(0f, 0f, pageW.toFloat(), pageH.toFloat())
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            page.canvas.drawBitmap(bitmap, null, destRect, paint)
            pdfDoc.finishPage(page)

            FileOutputStream(outFile).use { out ->
                pdfDoc.writeTo(out)
            }
            pdfDoc.close()

            saveToDownloads(context, outFile, fileName, "application/pdf")
            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            if (shareImmediately) {
                launchShareIntent(context, shareUri, "application/pdf")
            }
            ExportResult(
                success = true,
                message = "تم تصدير المستند النظيف بصيغة PDF في التنزيلات بنجاح",
                shareUri = shareUri,
                mimeType = "application/pdf"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExportResult(
                success = false,
                message = "تعذّر تصدير ملف PDF"
            )
        }
    }

    private fun launchMultiShareIntent(context: Context, uris: ArrayList<Uri>, mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = mimeType
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "مشاركة جميع الأوراق معاً").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
