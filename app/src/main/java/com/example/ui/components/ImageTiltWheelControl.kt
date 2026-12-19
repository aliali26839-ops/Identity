package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.PendingPdfImport
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Precision Interactive Tilt / Straighten Wheel ("عجلة تعديل الميلان") modeled directly after
 * modern pro photo editors:
 * - Centered live degree indicator (`0°`, `+12.5°`, `-7°`), tappable to snap cleanly back to 0°
 * - Left button: Horizontal Flip / Mirror (`Icons.Default.Flip`)
 * - Center: Draggable vertical-tick dial ruler (-45° .. +45°) with edge opacity fade, taller
 *   every-5° marks, luminous center needle, and subtle haptic ticks on every whole degree
 * - Right button: 90° Clockwise Rotate (`Icons.Default.Rotate90DegreesCw`)
 */
@Composable
fun ImageTiltWheelBar(
    tiltDegrees: Float,
    flipHorizontal: Boolean,
    rotationDegrees: Int,
    onTiltChange: (Float) -> Unit,
    onToggleFlipHorizontal: () -> Unit,
    onRotate90: () -> Unit,
    onResetTilt: () -> Unit = { onTiltChange(0f) },
    onDragStateChange: (Boolean) -> Unit = {},
    darkSurfaceStyle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val haptics = LocalHapticFeedback.current
    val latestTilt by rememberUpdatedState(tiltDegrees)
    val latestOnTiltChange by rememberUpdatedState(onTiltChange)
    val latestOnDragState by rememberUpdatedState(onDragStateChange)

    var lastHapticDegree by remember { mutableIntStateOf(tiltDegrees.roundToInt()) }

    val primaryTextColor = if (darkSurfaceStyle) Color.White else style.ink
    val accentColor = if (darkSurfaceStyle) GoldLight else style.primaryBright
    val tickBaseColor = if (darkSurfaceStyle) Color.White else style.ink
    val isTilted = abs(tiltDegrees) >= 0.05f

    val formattedAngle = remember(tiltDegrees) {
        val roundedTenth = (tiltDegrees * 10f).roundToInt() / 10f
        val prefix = if (roundedTenth > 0.05f) "+" else ""
        if (abs(roundedTenth - roundedTenth.roundToInt()) < 0.05f) {
            "$prefix${roundedTenth.roundToInt()}°"
        } else {
            "$prefix${"%.1f".format(roundedTenth)}°"
        }
    }

    val flipBgColor by animateColorAsState(
        targetValue = if (flipHorizontal) {
            accentColor.copy(alpha = 0.26f)
        } else {
            tickBaseColor.copy(alpha = 0.08f)
        },
        label = "tilt_flip_bg"
    )
    val flipScale by animateFloatAsState(
        targetValue = if (flipHorizontal) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tilt_flip_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("image_tilt_wheel_bar"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Top Live Degree Readout (Tap to snap back to 0°)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    if (isTilted) accentColor.copy(alpha = 0.18f)
                    else Color.Transparent
                )
                .border(
                    width = if (isTilted) 1.dp else 0.dp,
                    color = if (isTilted) accentColor.copy(alpha = 0.55f) else Color.Transparent,
                    shape = RoundedCornerShape(50)
                )
                .clickable(enabled = isTilted) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResetTilt()
                }
                .padding(horizontal = 12.dp, vertical = 2.dp)
                .testTag("tilt_wheel_angle_readout")
        ) {
            Text(
                text = formattedAngle,
                color = if (isTilted) accentColor else primaryTextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            if (isTilted) {
                Text(
                    text = "• تصفير",
                    color = accentColor.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Force LTR for the dial bar so Flip sits on Left, Wheel in Center, Rotate 90° on Right
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Left Button: Flip Horizontal (Mirror)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(flipScale)
                        .clip(RoundedCornerShape(13.dp))
                        .background(flipBgColor)
                        .border(
                            1.dp,
                            if (flipHorizontal) accentColor.copy(alpha = 0.7f) else tickBaseColor.copy(alpha = 0.16f),
                            RoundedCornerShape(13.dp)
                        )
                        .bouncyClickable(pressedScale = 0.88f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFlipHorizontal()
                        }
                        .testTag("tilt_wheel_flip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Flip,
                        contentDescription = "انعكاس أفقي للصورة",
                        tint = if (flipHorizontal) accentColor else primaryTextColor.copy(alpha = 0.90f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Center: Precision Draggable Tick-Mark Straighten Wheel (-45° .. +45°)
                // Moves 1:1 with user finger: dragging right tilts image right (+°), dragging left tilts image left (-°)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { latestOnDragState(true) },
                                onDragEnd = { latestOnDragState(false) },
                                onDragCancel = { latestOnDragState(false) },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    // Responsive continuous calibration: ~6.2dp per 1 degree
                                    val pxPerDeg = 6.2.dp.toPx().coerceAtLeast(1f)
                                    val deltaDeg = dragAmount / pxPerDeg
                                    val rawNext = (latestTilt + deltaDeg).coerceIn(-45f, 45f)
                                    // Gentle magnetic snap only right at 0° when moving slowly
                                    val smoothVal = if (abs(rawNext) < 0.25f && abs(deltaDeg) < 0.45f) {
                                        0f
                                    } else {
                                        (rawNext * 10f).roundToInt() / 10f
                                    }
                                    val whole = smoothVal.roundToInt()
                                    if (whole != lastHapticDegree) {
                                        lastHapticDegree = whole
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    latestOnTiltChange(smoothVal)
                                }
                            )
                        }
                        .testTag("tilt_wheel_dial_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val centerX = w / 2f
                        val centerY = h / 2f
                        val pxPerDeg = 6.2.dp.toPx()

                        // Subtle luminous active span connecting 0° mark to center needle
                        val zeroX = (centerX + tiltDegrees * pxPerDeg).coerceIn(4f, w - 4f)
                        if (isTilted) {
                            drawLine(
                                color = accentColor.copy(alpha = 0.42f),
                                start = Offset(zeroX, centerY),
                                end = Offset(centerX, centerY),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Draw scrolling ticks for -45° .. +45° in 2.5° steps moving 1:1 with user finger
                        val stepDeg = 2.5f
                        var deg = -45f
                        while (deg <= 45.01f) {
                            val offsetX = (tiltDegrees - deg) * pxPerDeg
                            val x = centerX + offsetX
                            if (x in 2f..(w - 2f)) {
                                val distRatio = (abs(offsetX) / (w * 0.5f)).coerceIn(0f, 1f)
                                val edgeFade = (1f - distRatio * distRatio).coerceIn(0.08f, 1f)
                                val isMajor = abs(deg % 10f) < 0.05f
                                val isZero = abs(deg) < 0.05f
                                val isInsideSpan = isTilted && (
                                    (tiltDegrees > 0f && deg in 0f..tiltDegrees) ||
                                        (tiltDegrees < 0f && deg in tiltDegrees..0f)
                                    )

                                val tickHalfH = when {
                                    isZero -> h * 0.34f
                                    isMajor -> h * 0.25f
                                    else -> h * 0.19f
                                }
                                val strokeW = when {
                                    isZero -> 2.4.dp.toPx()
                                    isMajor -> 2.0.dp.toPx()
                                    else -> 1.5.dp.toPx()
                                }
                                val color = when {
                                    isZero -> accentColor.copy(alpha = edgeFade)
                                    isInsideSpan -> accentColor.copy(alpha = 0.85f * edgeFade)
                                    isMajor -> tickBaseColor.copy(alpha = 0.92f * edgeFade)
                                    else -> tickBaseColor.copy(alpha = 0.68f * edgeFade)
                                }

                                drawLine(
                                    color = color,
                                    start = Offset(x, centerY - tickHalfH),
                                    end = Offset(x, centerY + tickHalfH),
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                            }
                            deg += stepDeg
                        }

                        // Fixed Center Pointer Needle (taller glowing vertical indicator just like screenshot!)
                        drawLine(
                            color = if (isTilted) accentColor else primaryTextColor,
                            start = Offset(centerX, centerY - h * 0.42f),
                            end = Offset(centerX, centerY + h * 0.32f),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Right Button: Rotate 90° Clockwise (with subtle badge if rotated)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            if (rotationDegrees % 360 != 0) accentColor.copy(alpha = 0.22f)
                            else tickBaseColor.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            if (rotationDegrees % 360 != 0) accentColor.copy(alpha = 0.65f)
                            else tickBaseColor.copy(alpha = 0.16f),
                            RoundedCornerShape(13.dp)
                        )
                        .bouncyClickable(pressedScale = 0.88f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRotate90()
                        }
                        .testTag("tilt_wheel_rotate90_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Rotate90DegreesCw,
                        contentDescription = "تدوير 90 درجة",
                        tint = if (rotationDegrees % 360 != 0) accentColor else primaryTextColor.copy(alpha = 0.90f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Multi-page PDF Page Picker Dialog — renders crisp thumbnails of every PDF page so the user
 * can tap any page to edit/tilt/isolate/crop immediately!
 */
@Composable
fun PdfPagePickerDialog(
    isDark: Boolean,
    pendingPdf: PendingPdfImport,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(28.dp),
            color = style.cardSurface,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .border(1.3.dp, style.cardBorder, RoundedCornerShape(28.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFDC2626), Color(0xFF991B1B)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اختر صفحة من ملف PDF",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = style.ink
                            )
                            Text(
                                text = "${pendingPdf.fileName} • ${pendingPdf.pageCount} صفحات",
                                fontSize = 11.5.sp,
                                color = style.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق",
                            tint = style.muted
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pendingPdf.thumbnails, key = { it.pageIndex }) { thumb ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(style.bgStart)
                                .border(1.2.dp, style.cardBorder, RoundedCornerShape(18.dp))
                                .bouncyClickable(pressedScale = 0.95f) {
                                    onSelectPage(thumb.pageIndex)
                                }
                                .padding(8.dp)
                                .testTag("pdf_page_item_${thumb.pageIndex}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.74f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.dp, style.cardBorder, RoundedCornerShape(12.dp))
                            ) {
                                Image(
                                    bitmap = thumb.bitmap.asImageBitmap(),
                                    contentDescription = "صفحة ${thumb.pageIndex + 1}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Text(
                                text = "صفحة ${thumb.pageIndex + 1}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.ink
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Destination chooser shown when the user opens a PDF or image from OUTSIDE the app
 * (e.g., WhatsApp, Telegram, Files, Gallery -> Open With / Share to «هويتي»).
 */
@Composable
fun ExternalImportDestinationDialog(
    fileName: String,
    isPdf: Boolean,
    onEditOnDocumentSheet: () -> Unit,
    onEditInPhotoStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(28.dp),
            color = style.cardSurface,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .border(1.3.dp, style.cardBorder, RoundedCornerShape(28.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPdf) Icons.Default.PictureAsPdf else Icons.Default.Crop,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "تم استقبال الملف للتعديل",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = style.ink,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = fileName,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.primaryBright,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "اختر كيف تريد تعديل هذا الملف الآن:",
                    fontSize = 12.5.sp,
                    color = style.muted,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onEditOnDocumentSheet,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = style.primaryBright,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("external_import_to_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Crop,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "قص وتعديل الميلان والطباعة (ورقة A4)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }

                Button(
                    onClick = onEditInPhotoStudio,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = style.valueDark,
                        contentColor = style.valueInk
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("external_import_to_studio_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FaceRetouchingNatural,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تعديل وتصفية وعزل الصورة في الاستوديو",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }

                Text(
                    text = "إلغاء",
                    color = style.muted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
        }
    }
}
