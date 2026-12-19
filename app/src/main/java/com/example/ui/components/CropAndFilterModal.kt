package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.SavedDocumentEntity
import com.example.model.DocumentFilter
import com.example.model.NormalizedCropRect
import com.example.ui.theme.BgLightStart
import com.example.ui.theme.BorderDark
import com.example.ui.theme.BorderLight
import com.example.ui.theme.CropNeonGreen
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GlassDark
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldInk
import com.example.ui.theme.GoldLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkLight
import com.example.ui.theme.LocalAppVisualStyle
import com.example.ui.theme.MintHighlight
import com.example.ui.theme.MutedDark
import com.example.ui.theme.MutedLight
import com.example.ui.theme.SurfaceDarkModal
import com.example.util.ImageProcessor
import com.example.viewmodel.CropModalState
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class DragHandle {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    MOVE_INSIDE
}

@Composable
fun CropAndFilterModal(
    state: CropModalState,
    safeContentPadding: PaddingValues = PaddingValues(0.dp),
    onUpdateCropRect: (NormalizedCropRect) -> Unit,
    onAutoDetectEdges: () -> Unit,
    onRotateImage: () -> Unit,
    onUpdateTilt: (Float) -> Unit = {},
    onToggleFlipHorizontal: () -> Unit = {},
    onSelectFilter: (DocumentFilter) -> Unit,
    onUpdateSkinSmoothStrength: (Float) -> Unit = {},
    onUpdateStudioLightStrength: (Float) -> Unit = {},
    onOpenFullPhotoStudio: (() -> Unit)? = null,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)

    var previewBeautyBitmap by remember(state.sourceBitmap) { mutableStateOf(state.sourceBitmap) }
    var showOriginalCompare by remember { mutableStateOf(false) }
    var isDraggingTilt by remember { mutableStateOf(false) }

    LaunchedEffect(
        state.sourceBitmap,
        state.filter,
        state.skinSmoothStrength,
        state.studioLightStrength
    ) {
        if (!state.filter.isPortraitBeautyFilter) {
            previewBeautyBitmap = state.sourceBitmap
            return@LaunchedEffect
        }
        delay(25)
        previewBeautyBitmap = ImageProcessor.renderPortraitBeautyPreview(
            source = state.sourceBitmap,
            filter = state.filter,
            skinSmoothStrength = state.skinSmoothStrength,
            studioLightStrength = state.studioLightStrength,
            previewMaxDim = 760
        )
    }

    // Full-screen in-window overlay (avoids OEM/Android 15 Dialog window inset bugs that clip bottom buttons)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF204140B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(safeContentPadding)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Header & Quick Tools
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.isPersonalPhoto) {
                            "تجميل صورة الهوية"
                        } else {
                            "قص المستمسك (${if (state.sideIndex == 0) "الوجه" else "الظهر"})"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "تنعيم البشرة • إضاءة استوديو • قص وتوضيح",
                        color = MintHighlight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        // Compare Before/After Button
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (showOriginalCompare) GoldLight
                                    else Color.White.copy(alpha = 0.16f)
                                )
                                .clickable { showOriginalCompare = !showOriginalCompare }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("crop_compare_before_after_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "مقارنة قبل وبعد",
                                tint = if (showOriginalCompare) GoldInk else Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (showOriginalCompare) "الأصلية" else "مقارنة",
                                color = if (showOriginalCompare) GoldInk else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onAutoDetectEdges)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("crop_auto_detect_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = CropNeonGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text("الحواف", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable(onClick = onRotateImage)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("crop_rotate_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RotateRight,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Text("90°", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Flexible Crop Workspace Container
                val imgAspect = remember(state.sourceBitmap, state.rotationDegrees) {
                    val w = state.sourceBitmap.width.toFloat()
                    val h = state.sourceBitmap.height.toFloat()
                    if (state.rotationDegrees % 180 != 0) (h / w).coerceIn(0.45f, 1.9f)
                    else (w / h).coerceIn(0.45f, 1.9f)
                }

                val composeColorFilter = remember(state.filter, showOriginalCompare) {
                    if (showOriginalCompare) {
                        null
                    } else {
                        when (state.filter) {
                            DocumentFilter.ORIGINAL,
                            DocumentFilter.SKIN_SMOOTHING,
                            DocumentFilter.STUDIO_LIGHTING,
                            DocumentFilter.PORTRAIT_BEAUTY_COMBO -> null
                            DocumentFilter.ENHANCE_CLEAN -> {
                                val c = 1.32f
                                val b = 18f
                                ColorFilter.colorMatrix(
                                    ColorMatrix(
                                        floatArrayOf(
                                            c, 0f, 0f, 0f, b,
                                            0f, c, 0f, 0f, b,
                                            0f, 0f, c, 0f, b,
                                            0f, 0f, 0f, 1f, 0f
                                        )
                                    )
                                )
                            }
                            DocumentFilter.GRAYSCALE -> {
                                val m = ColorMatrix().apply { setToSaturation(0f) }
                                ColorFilter.colorMatrix(m)
                            }
                            DocumentFilter.BLACK_AND_WHITE -> {
                                val m = ColorMatrix(
                                    floatArrayOf(
                                        0.7f, 0.7f, 0.7f, 0f, -110f,
                                        0.7f, 0.7f, 0.7f, 0f, -110f,
                                        0.7f, 0.7f, 0.7f, 0f, -110f,
                                        0f, 0f, 0f, 1f, 0f
                                    )
                                )
                                ColorFilter.colorMatrix(m)
                            }
                        }
                    }
                }

                val activeDisplayBitmap = if (showOriginalCompare) {
                    state.sourceBitmap
                } else if (state.filter.isPortraitBeautyFilter) {
                    previewBeautyBitmap
                } else {
                    state.sourceBitmap
                }

                val currentCrop by rememberUpdatedState(state.cropRect)
                var activeHandle by remember { mutableStateOf<DragHandle?>(null) }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val availW = maxWidth
                        val availH = maxHeight
                        val fitW = if (availW / availH > imgAspect) availH * imgAspect else availW
                        val fitH = fitW / imgAspect

                        Box(
                            modifier = Modifier
                                .size(width = fitW, height = fitH)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                bitmap = activeDisplayBitmap.asImageBitmap(),
                                contentDescription = "صورة المستمسك للقص والتجميل",
                                contentScale = ContentScale.FillBounds,
                                colorFilter = composeColorFilter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationZ = state.rotationDegrees.toFloat() + state.tiltDegrees
                                        val inscribedZoom = ImageProcessor.computeTiltInscribedScale(
                                            size.width,
                                            size.height,
                                            state.tiltDegrees
                                        )
                                        scaleX = inscribedZoom * (if (state.flipHorizontal) -1f else 1f)
                                        scaleY = inscribedZoom
                                    }
                            )

                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { touch ->
                                                val w = size.width.toFloat()
                                                val h = size.height.toFloat()
                                                val r = currentCrop
                                                val leftPx = r.x * w
                                                val topPx = r.y * h
                                                val rightPx = (r.x + r.w) * w
                                                val bottomPx = (r.y + r.h) * h
                                                val hitRadius = 46.dp.toPx()

                                                activeHandle = when {
                                                    hypot(touch.x - leftPx, touch.y - topPx) <= hitRadius -> DragHandle.TOP_LEFT
                                                    hypot(touch.x - rightPx, touch.y - topPx) <= hitRadius -> DragHandle.TOP_RIGHT
                                                    hypot(touch.x - leftPx, touch.y - bottomPx) <= hitRadius -> DragHandle.BOTTOM_LEFT
                                                    hypot(touch.x - rightPx, touch.y - bottomPx) <= hitRadius -> DragHandle.BOTTOM_RIGHT
                                                    else -> DragHandle.MOVE_INSIDE
                                                }
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val w = size.width.toFloat().coerceAtLeast(1f)
                                                val h = size.height.toFloat().coerceAtLeast(1f)
                                                // Positive dragAmount.x moves right, negative moves left — 1:1 with user finger
                                                val dx = dragAmount.x / w
                                                val dy = dragAmount.y / h
                                                val r = currentCrop
                                                var x0 = r.x
                                                var y0 = r.y
                                                var x1 = r.x + r.w
                                                var y1 = r.y + r.h

                                                when (activeHandle) {
                                                    DragHandle.MOVE_INSIDE -> {
                                                        val newX = (x0 + dx).coerceIn(0f, 1f - r.w)
                                                        val newY = (y0 + dy).coerceIn(0f, 1f - r.h)
                                                        onUpdateCropRect(NormalizedCropRect(newX, newY, r.w, r.h))
                                                    }
                                                    DragHandle.TOP_LEFT -> {
                                                        x0 = (x0 + dx).coerceIn(0f, x1 - 0.08f)
                                                        y0 = (y0 + dy).coerceIn(0f, y1 - 0.08f)
                                                        onUpdateCropRect(NormalizedCropRect(x0, y0, x1 - x0, y1 - y0))
                                                    }
                                                    DragHandle.TOP_RIGHT -> {
                                                        x1 = (x1 + dx).coerceIn(x0 + 0.08f, 1f)
                                                        y0 = (y0 + dy).coerceIn(0f, y1 - 0.08f)
                                                        onUpdateCropRect(NormalizedCropRect(x0, y0, x1 - x0, y1 - y0))
                                                    }
                                                    DragHandle.BOTTOM_LEFT -> {
                                                        x0 = (x0 + dx).coerceIn(0f, x1 - 0.08f)
                                                        y1 = (y1 + dy).coerceIn(y0 + 0.08f, 1f)
                                                        onUpdateCropRect(NormalizedCropRect(x0, y0, x1 - x0, y1 - y0))
                                                    }
                                                    DragHandle.BOTTOM_RIGHT -> {
                                                        x1 = (x1 + dx).coerceIn(x0 + 0.08f, 1f)
                                                        y1 = (y1 + dy).coerceIn(y0 + 0.08f, 1f)
                                                        onUpdateCropRect(NormalizedCropRect(x0, y0, x1 - x0, y1 - y0))
                                                    }
                                                    null -> {}
                                                }
                                            },
                                            onDragEnd = { activeHandle = null },
                                            onDragCancel = { activeHandle = null }
                                        )
                                    }
                            ) {
                                val w = size.width
                                val h = size.height
                                val r = state.cropRect
                                val left = r.x * w
                                val top = r.y * h
                                val right = (r.x + r.w) * w
                                val bottom = (r.y + r.h) * h

                                val cropPath = Path().apply {
                                    addRect(Rect(left, top, right, bottom))
                                }

                                // Dim outside crop rectangle
                                clipPath(cropPath, clipOp = ClipOp.Difference) {
                                    drawRect(color = Color(0x99000000))
                                }

                                // Neon green border (#cr)
                                drawRect(
                                    color = CropNeonGreen,
                                    topLeft = Offset(left, top),
                                    size = Size(right - left, bottom - top),
                                    style = Stroke(width = 2.5.dp.toPx())
                                )

                                // Rule of thirds alignment grid inside crop (or denser 6x6 leveling grid while dragging Tilt Wheel!)
                                val gridCount = if (isDraggingTilt) 6 else 3
                                val stepW = (right - left) / gridCount.toFloat()
                                val stepH = (bottom - top) / gridCount.toFloat()
                                val gridColor = if (isDraggingTilt) GoldLight.copy(alpha = 0.62f) else CropNeonGreen.copy(alpha = 0.35f)
                                for (i in 1 until gridCount) {
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(left + stepW * i, top),
                                        end = Offset(left + stepW * i, bottom),
                                        strokeWidth = if (isDraggingTilt && i == gridCount / 2) 1.5.dp.toPx() else 1.dp.toPx()
                                    )
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(left, top + stepH * i),
                                        end = Offset(right, top + stepH * i),
                                        strokeWidth = if (isDraggingTilt && i == gridCount / 2) 1.5.dp.toPx() else 1.dp.toPx()
                                    )
                                }

                                // 4 circular handles (#cr i[data-k=tl/tr/bl/br])
                                val handleRadius = 12.dp.toPx()
                                val corners = listOf(
                                    Offset(left, top),
                                    Offset(right, top),
                                    Offset(left, bottom),
                                    Offset(right, bottom)
                                )
                                corners.forEach { pt ->
                                    drawCircle(
                                        color = Color.White,
                                        radius = handleRadius + 3.dp.toPx(),
                                        center = pt
                                    )
                                    drawCircle(
                                        color = CropNeonGreen,
                                        radius = handleRadius,
                                        center = pt
                                    )
                                }
                            }

                            // Floating Live Tilt Degree Pill while dragging the wheel
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isDraggingTilt,
                                enter = fadeIn(tween(100)) + scaleIn(initialScale = 0.86f),
                                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.86f),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                            ) {
                                val roundedTenth = (state.tiltDegrees * 10f).roundToInt() / 10f
                                val sign = if (roundedTenth > 0.05f) "+" else ""
                                val label = if (abs(roundedTenth - roundedTenth.roundToInt()) < 0.05f) {
                                    "$sign${roundedTenth.roundToInt()}°"
                                } else {
                                    "$sign${"%.1f".format(roundedTenth)}°"
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.Black.copy(alpha = 0.76f))
                                        .border(1.2.dp, GoldLight.copy(alpha = 0.85f), RoundedCornerShape(50))
                                        .padding(horizontal = 14.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = GoldLight,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Dedicated Photo Editor Toolbar (عجلة تعديل الميلان + شريط أدوات محرر الصور وتجميل الهوية)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceDarkModal.copy(alpha = 0.96f))
                        .border(1.dp, GoldLight.copy(alpha = 0.32f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("photo_editor_filter_toolbar"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Precision Straighten / Tilt Wheel + Flip Horizontal + 90° Rotate Bar
                    ImageTiltWheelBar(
                        tiltDegrees = state.tiltDegrees,
                        flipHorizontal = state.flipHorizontal,
                        rotationDegrees = state.rotationDegrees,
                        onTiltChange = onUpdateTilt,
                        onToggleFlipHorizontal = onToggleFlipHorizontal,
                        onRotate90 = onRotateImage,
                        onResetTilt = { onUpdateTilt(0f) },
                        onDragStateChange = { dragging -> isDraggingTilt = dragging },
                        darkSurfaceStyle = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FaceRetouchingNatural,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "شريط أدوات محرر الصور وتجميل الهوية:",
                                color = MintHighlight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (onOpenFullPhotoStudio != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, GoldLight.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .bouncyClickable(pressedScale = 0.92f, onClick = onOpenFullPhotoStudio)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("open_studio_from_crop_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FaceRetouchingNatural,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "استوديو الخلفية والتصفية",
                                    color = GoldLight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Filter Chips Row (تنعيم البشرة | إضاءة استوديو | تجميل رسمي شامل | توضيح المستمسك | أصلي ...)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        DocumentFilter.entries.forEach { filterOption ->
                            val selected = state.filter == filterOption
                            val chipScale by animateFloatAsState(
                                targetValue = if (selected) 1.05f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "crop_filter_scale_${filterOption.name}"
                            )
                            val chipIcon = when (filterOption) {
                                DocumentFilter.SKIN_SMOOTHING -> Icons.Default.FaceRetouchingNatural
                                DocumentFilter.STUDIO_LIGHTING -> Icons.Default.LightMode
                                DocumentFilter.PORTRAIT_BEAUTY_COMBO -> Icons.Default.AutoAwesome
                                DocumentFilter.ENHANCE_CLEAN -> Icons.Default.AutoFixHigh
                                else -> null
                            }

                            Row(
                                modifier = Modifier
                                    .scale(chipScale)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) {
                                            Brush.linearGradient(listOf(GoldLight, GoldDark))
                                        } else if (filterOption.isPortraitBeautyFilter) {
                                            Brush.linearGradient(
                                                listOf(
                                                    EmeraldMid.copy(alpha = 0.45f),
                                                    EmeraldDeep.copy(alpha = 0.55f)
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.14f),
                                                    Color.White.copy(alpha = 0.10f)
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) Color.White else if (filterOption.isPortraitBeautyFilter) GoldLight.copy(alpha = 0.45f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .bouncyClickable(pressedScale = 0.91f) { onSelectFilter(filterOption) }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                                    .testTag("filter_chip_${filterOption.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (chipIcon != null) {
                                    Icon(
                                        imageVector = chipIcon,
                                        contentDescription = null,
                                        tint = if (selected) GoldInk else GoldLight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = filterOption.arabicLabel,
                                    color = if (selected) GoldInk else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    // Fine-tuning intensity sliders when Skin Smoothing or Studio Lighting is active
                    if (state.filter.isPortraitBeautyFilter) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (state.filter == DocumentFilter.SKIN_SMOOTHING || state.filter == DocumentFilter.PORTRAIT_BEAUTY_COMBO) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FaceRetouchingNatural,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "درجة تنعيم البشرة",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(100.dp)
                                    )
                                    Slider(
                                        value = state.skinSmoothStrength,
                                        onValueChange = onUpdateSkinSmoothStrength,
                                        valueRange = 0.15f..1f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp)
                                            .testTag("crop_skin_smooth_slider"),
                                        colors = SliderDefaults.colors(
                                            thumbColor = GoldLight,
                                            activeTrackColor = EmeraldBright,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                        )
                                    )
                                    Text(
                                        text = "${(state.skinSmoothStrength * 100).roundToInt()}%",
                                        color = GoldLight,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.width(36.dp)
                                    )
                                }
                            }

                            if (state.filter == DocumentFilter.STUDIO_LIGHTING || state.filter == DocumentFilter.PORTRAIT_BEAUTY_COMBO) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "شدة إضاءة استوديو",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(100.dp)
                                    )
                                    Slider(
                                        value = state.studioLightStrength,
                                        onValueChange = onUpdateStudioLightStrength,
                                        valueRange = 0.15f..1f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp)
                                            .testTag("crop_studio_light_slider"),
                                        colors = SliderDefaults.colors(
                                            thumbColor = GoldLight,
                                            activeTrackColor = GoldDark,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                        )
                                    )
                                    Text(
                                        text = "${(state.studioLightStrength * 100).roundToInt()}%",
                                        color = GoldLight,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.width(36.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4. Approve / Cancel Buttons (#cOk & #cNo) — Always visible & comfortably above nav bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApply,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldBright,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(50.dp)
                            .testTag("apply_crop_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isPersonalPhoto || state.filter.isPortraitBeautyFilter) {
                                "اعتماد الصورة للمعاملة"
                            } else {
                                "اعتماد وتطبيق القص"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onCancel,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = InkLight
                        ),
                        modifier = Modifier
                            .weight(0.7f)
                            .height(50.dp)
                            .testTag("cancel_crop_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إلغاء", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
                    }
                }
        }
    }
}

@Composable
fun ImageSourcePickerModal(
    isDark: Boolean,
    sideIndex: Int,
    savedVaultDocs: List<SavedDocumentEntity>,
    showVaultOption: Boolean,
    onPickCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onPickAnyFile: () -> Unit = {},
    onPickVaultImage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val sideName = if (sideIndex == 0) "الوجه" else "الظهر"

    // Spring pop-in entrance
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val modalScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "source_modal_scale"
    )
    val modalAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "source_modal_alpha"
    )

    // Continuous living motion for the Camera & Gallery showcase cards
    val infiniteTransition = rememberInfiniteTransition(label = "source_picker_motion")
    val shutterSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "source_shutter_spin"
    )
    val scanYFrac by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "source_scan_beam"
    )
    val galleryFloat by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "source_gallery_float"
    )
    val sheenShift by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "source_sheen"
    )
    val livePulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "source_live_pulse"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = style.surfaceModal,
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .graphicsLayer {
                    scaleX = modalScale
                    scaleY = modalScale
                    alpha = modalAlpha
                }
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            style.valueLight.copy(alpha = 0.75f),
                            style.cardBorder,
                            style.primaryBright.copy(alpha = 0.6f)
                        )
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Modern Animated Studio Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(6.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                                )
                                .border(1.dp, style.valueLight.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = style.valueLight,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(0.92f + (livePulse - 0.72f) * 0.25f)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "إضافة صورة ($sideName)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) style.highlightAccent else style.primaryDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "التقاط ذكي بالكاميرا أو استيراد فوري HD",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = style.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color.White.copy(alpha = 0.10f) else style.primaryDeep.copy(alpha = 0.08f))
                            .border(1.dp, style.cardBorder, CircleShape)
                            .bouncyClickable(pressedScale = 0.86f, onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق",
                            tint = style.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 2. Living Animated Card 1: Direct Camera Scanner with Live Viewfinder Laser & Spinning Shutter Ring
                StaggeredEntrance(index = 0, delayPerItemMs = 45) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(style.barGradientStart, style.barGradientEnd, style.primaryDeep)
                                )
                            )
                            .border(1.3.dp, style.valueLight.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                            .bouncyClickable(pressedScale = 0.95f, onClick = onPickCamera)
                            .testTag("source_camera_button")
                    ) {
                        // Custom Living Viewfinder Animation inside Camera Card
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height

                            // Sweeping golden scanner beam
                            val beamY = h * scanYFrac
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        style.valueLight.copy(alpha = 0.38f),
                                        Color.White.copy(alpha = 0.55f),
                                        style.valueLight.copy(alpha = 0.38f),
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(w * 0.06f, beamY),
                                end = Offset(w * 0.94f, beamY),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Crisp viewfinder corner brackets
                            val pad = 10.dp.toPx()
                            val bLen = 14.dp.toPx()
                            val bColor = style.valueLight.copy(alpha = 0.55f)
                            val bStroke = 1.8.dp.toPx()
                            drawLine(bColor, Offset(pad, pad), Offset(pad + bLen, pad), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(pad, pad), Offset(pad, pad + bLen), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(w - pad, pad), Offset(w - pad - bLen, pad), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(w - pad, pad), Offset(w - pad, pad + bLen), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(pad, h - pad), Offset(pad + bLen, h - pad), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(pad, h - pad), Offset(pad, h - pad - bLen), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(w - pad, h - pad), Offset(w - pad - bLen, h - pad), bStroke, StrokeCap.Round)
                            drawLine(bColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - bLen), bStroke, StrokeCap.Round)

                            // Soft moving light sheen
                            val sx = w * sheenShift
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                                    startX = sx - w * 0.28f,
                                    endX = sx + w * 0.28f
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Spinning Aperture Halo + Camera Medallion
                            Box(
                                modifier = Modifier.size(62.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.46f
                                    rotate(degrees = shutterSpin, pivot = c) {
                                        drawCircle(
                                            color = style.valueLight.copy(alpha = 0.78f),
                                            radius = r,
                                            center = c,
                                            style = Stroke(
                                                width = 2.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                            )
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.20f))
                                        .border(1.4.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "تصوير مباشر بالكاميرا",
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "تصوير مباشر بالكاميرا",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }
                                Text(
                                    text = "مسح ضوئي ذكي مع رصد تلقائي لحواف المستمسك",
                                    color = Color(0xFFDDF7E8),
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                                Row(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.Black.copy(alpha = 0.26f))
                                        .border(0.8.dp, style.valueLight.copy(alpha = 0.55f), RoundedCornerShape(50))
                                        .padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .scale(livePulse)
                                            .clip(CircleShape)
                                            .background(style.valueLight)
                                    )
                                    Text(
                                        text = "رصد الحواف المباشر HD",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = style.valueLight
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Living Animated Card 2: Gallery / Photo Picker with Floating Layered Photo Stack & Metallic Sheen
                StaggeredEntrance(index = 1, delayPerItemMs = 55) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(style.valueLight, style.valueDark)
                                )
                            )
                            .border(1.3.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(24.dp))
                            .bouncyClickable(pressedScale = 0.95f, onClick = onPickGallery)
                            .testTag("source_gallery_button")
                    ) {
                        // Floating Decorative Gallery Frames & Sweeping Sheen on Canvas
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            val drift = galleryFloat.dp.toPx()

                            // Decorative translucent fanned photo cards on the far side
                            rotate(degrees = -12f + galleryFloat * 0.7f, pivot = Offset(w * 0.14f, h * 0.52f)) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.24f),
                                    topLeft = Offset(w * 0.04f, h * 0.20f + drift),
                                    size = Size(34.dp.toPx(), 42.dp.toPx()),
                                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                                )
                            }
                            rotate(degrees = 10f - galleryFloat * 0.6f, pivot = Offset(w * 0.18f, h * 0.50f)) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.34f),
                                    topLeft = Offset(w * 0.09f, h * 0.26f - drift * 0.7f),
                                    size = Size(32.dp.toPx(), 40.dp.toPx()),
                                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }

                            // Soft light sheen
                            val sx = w * (1f - sheenShift)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.26f), Color.Transparent),
                                    startX = sx - w * 0.25f,
                                    endX = sx + w * 0.25f
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (galleryFloat * 0.7f).dp)
                                    .size(56.dp)
                                    .shadow(8.dp, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.85f))
                                    .border(1.4.dp, Color.White, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "اختيار من الاستوديو / المعرض",
                                    tint = style.valueInk,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "اختيار من الاستوديو / المعرض",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = style.valueInk,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "استيراد سريع لصورة محفوظة مع دعم القص والفلاتر",
                                    color = style.valueInk.copy(alpha = 0.82f),
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // 3.5. Living Animated Card 3: Universal PDF & All File Formats Importer (Zero Storage Permission SAF)
                StaggeredEntrance(index = 2, delayPerItemMs = 60) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFF991B1B))
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color(0xFFFDE68A).copy(alpha = 0.78f),
                                        Color.White.copy(alpha = 0.55f),
                                        Color(0xFFFCA5A5).copy(alpha = 0.65f)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .bouncyClickable(pressedScale = 0.94f, onClick = onPickAnyFile)
                            .testTag("source_any_file_button")
                    ) {
                        // Living Animated Document Sheets, Pulsing Upload Ripple & Luminous Sheen
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            val drift = galleryFloat.dp.toPx()

                            // Decorative floating layered PDF / file sheets on far side
                            rotate(degrees = -14f + galleryFloat * 1.1f, pivot = Offset(w * 0.13f, h * 0.52f)) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.16f),
                                    topLeft = Offset(w * 0.04f, h * 0.18f - drift * 0.8f),
                                    size = Size(30.dp.toPx(), 38.dp.toPx()),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                                // Subtle document lines on floating sheet
                                drawLine(
                                    color = Color.White.copy(alpha = 0.34f),
                                    start = Offset(w * 0.04f + 6.dp.toPx(), h * 0.18f - drift * 0.8f + 12.dp.toPx()),
                                    end = Offset(w * 0.04f + 24.dp.toPx(), h * 0.18f - drift * 0.8f + 12.dp.toPx()),
                                    strokeWidth = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.26f),
                                    start = Offset(w * 0.04f + 6.dp.toPx(), h * 0.18f - drift * 0.8f + 19.dp.toPx()),
                                    end = Offset(w * 0.04f + 20.dp.toPx(), h * 0.18f - drift * 0.8f + 19.dp.toPx()),
                                    strokeWidth = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            rotate(degrees = 11f - galleryFloat * 0.9f, pivot = Offset(w * 0.18f, h * 0.50f)) {
                                drawRoundRect(
                                    color = Color(0xFFFDE68A).copy(alpha = 0.36f),
                                    topLeft = Offset(w * 0.085f, h * 0.24f + drift * 0.7f),
                                    size = Size(28.dp.toPx(), 36.dp.toPx()),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }

                            // Soft upward luminous wave beam
                            val beamY = h * (1f - scanYFrac)
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFFFDE68A).copy(alpha = 0.32f),
                                        Color.White.copy(alpha = 0.48f),
                                        Color(0xFFFDE68A).copy(alpha = 0.32f),
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(w * 0.08f, beamY),
                                end = Offset(w * 0.92f, beamY),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Sweeping metallic light sheen
                            val sx = w * sheenShift
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.18f), Color.Transparent),
                                    startX = sx - w * 0.26f,
                                    endX = sx + w * 0.26f
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Living Orbital PDF & Files Icon Medallion
                            Box(
                                modifier = Modifier.size(62.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.46f
                                    // Breathing warm aura halo
                                    drawCircle(
                                        color = Color(0xFFFDE68A).copy(alpha = 0.16f),
                                        radius = r * (0.94f + (livePulse - 0.72f) * 0.25f),
                                        center = c
                                    )
                                    // Counter-rotating dashed precision orbit ring
                                    rotate(degrees = -shutterSpin, pivot = c) {
                                        drawCircle(
                                            color = Color(0xFFFDE68A).copy(alpha = 0.82f),
                                            radius = r,
                                            center = c,
                                            style = Stroke(
                                                width = 2.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                                            )
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-galleryFloat * 0.55f).dp)
                                        .size(48.dp)
                                        .shadow(8.dp, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .border(1.4.dp, Color.White.copy(alpha = 0.80f), RoundedCornerShape(16.dp))
                                        .graphicsLayer {
                                            rotationZ = galleryFloat * 1.4f
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "استيراد ملف PDF أو أي صيغة",
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "استيراد ملف PDF أو أي صيغة",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "فتح مباشر لملفات PDF متعددة الصفحات وكافة الصيغ للتعديل والقص",
                                    color = Color(0xFFFEE2E2),
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                                // Animated Format Badges Strip (PDF • PNG • JPG • WEBP • HEIC)
                                Row(
                                    modifier = Modifier.padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .scale(livePulse)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFDE68A))
                                    )
                                    listOf("PDF", "PNG", "JPG", "WEBP", "HEIC").forEach { ext ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.Black.copy(alpha = 0.28f))
                                                .border(
                                                    0.7.dp,
                                                    Color(0xFFFDE68A).copy(alpha = 0.55f),
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = ext,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFFFEF3C7)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Option 4: Quick Pick from Digital Vault (Animated Staggered Cards)
                if (showVaultOption && savedVaultDocs.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "أو استيراد فوري من الحافظة الرقمية:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.muted,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        savedVaultDocs.take(5).forEachIndexed { idx, doc ->
                            val pathForSide = if (sideIndex == 0) doc.frontImagePath else (doc.backImagePath ?: doc.frontImagePath)
                            if (pathForSide != null) {
                                StaggeredEntrance(index = idx + 2, delayPerItemMs = 40) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(style.cardSurface)
                                            .border(1.dp, style.cardBorder, RoundedCornerShape(16.dp))
                                            .bouncyClickable(pressedScale = 0.96f) { onPickVaultImage(pathForSide) }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AsyncImage(
                                            model = File(pathForSide),
                                            contentDescription = doc.docTitle,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 56.dp, height = 38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, style.primaryBright.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = doc.docTitle,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = style.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = doc.memberName,
                                                fontSize = 11.sp,
                                                color = style.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(style.primaryBright.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FolderSpecial,
                                                contentDescription = null,
                                                tint = style.primaryBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
