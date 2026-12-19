package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.DocumentSpec
import com.example.model.NormalizedCropRect
import com.example.ui.theme.CropNeonGreen
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldInk
import com.example.ui.theme.GoldLight
import com.example.util.ImageProcessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun CameraXScannerScreen(
    targetDocSpec: DocumentSpec?,
    sideIndex: Int,
    autoCropImmediately: Boolean,
    onToggleAutoCropImmediately: (Boolean) -> Unit,
    onPhotoCaptured: (Uri, NormalizedCropRect?) -> Unit,
    onPickFromGalleryInstead: () -> Unit,
    onClose: () -> Unit,
    onErrorToast: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var torchEnabled by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraInstance by remember { mutableStateOf<Camera?>(null) }

    // Real-time detected edge bounding box in normalized [0..1] coordinates
    var liveDetectedRect by remember {
        mutableStateOf(NormalizedCropRect(0.10f, 0.25f, 0.80f, 0.50f))
    }
    var isEdgeLocked by remember { mutableStateOf(false) }

    val animLeft by animateFloatAsState(
        targetValue = liveDetectedRect.x,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "edge_left"
    )
    val animTop by animateFloatAsState(
        targetValue = liveDetectedRect.y,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "edge_top"
    )
    val animWidth by animateFloatAsState(
        targetValue = liveDetectedRect.w,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "edge_width"
    )
    val animHeight by animateFloatAsState(
        targetValue = liveDetectedRect.h,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "edge_height"
    )

    val boxColor by animateColorAsState(
        targetValue = if (isEdgeLocked) CropNeonGreen else GoldLight,
        animationSpec = tween(260),
        label = "box_color"
    )

    val scannerInfinite = rememberInfiniteTransition(label = "camera_scanner_motion")
    val laserProgress by scannerInfinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "camera_laser_beam"
    )
    val shutterOrbit by scannerInfinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "camera_shutter_orbit"
    )
    val statusPulse by scannerInfinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "camera_status_pulse"
    )

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
        }
    }

    val sideTitle = if (sideIndex == 0) "الوجه" else "الظهر"
    val docName = targetDocSpec?.title ?: "المستمسك"
    val docDims = targetDocSpec?.dimensionsLabel ?: "85×55 مم"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camerax_scanner_screen")
    ) {
        // CameraX PreviewView + ImageAnalysis + ImageCapture binding
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    runCatching {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                var lastAnalyzedTime = 0L
                                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                    val now = System.currentTimeMillis()
                                    if (now - lastAnalyzedTime >= 220L && !isCapturing) {
                                        lastAnalyzedTime = now
                                        val result = analyzeLumaFrameForDocumentEdges(imageProxy)
                                        if (result != null) {
                                            liveDetectedRect = result.first
                                            isEdgeLocked = result.second
                                        }
                                    }
                                    imageProxy.close()
                                }
                            }

                        cameraProvider.unbindAll()
                        val cam = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture,
                            imageAnalysis
                        )
                        cameraInstance = cam
                    }.onFailure {
                        CoroutineScope(Dispatchers.Main).launch {
                            onErrorToast("تعذّر تهيئة الكاميرا المباشرة، يمكنك الاستيراد من المعرض")
                        }
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        // Live Document Edge Overlay Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val left = (animLeft * w).coerceIn(w * 0.04f, w * 0.85f)
            val top = (animTop * h).coerceIn(h * 0.12f, h * 0.78f)
            val right = ((animLeft + animWidth) * w).coerceIn(left + w * 0.15f, w * 0.96f)
            val bottom = ((animTop + animHeight) * h).coerceIn(top + h * 0.12f, h * 0.86f)
            val rectW = right - left
            val rectH = bottom - top

            // Dim area outside target frame
            val cutoutPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, right, bottom),
                        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                    )
                )
            }
            drawContext.canvas.save()
            drawContext.canvas.clipPath(cutoutPath, ClipOp.Difference)
            drawRect(color = Color(0x88000000))
            drawContext.canvas.restore()

            // Sweeping live optical scanner laser beam inside the document frame
            val beamY = top + rectH * laserProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        boxColor.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.92f),
                        boxColor.copy(alpha = 0.72f),
                        Color.Transparent
                    )
                ),
                start = Offset(left + 12.dp.toPx(), beamY),
                end = Offset(right - 12.dp.toPx(), beamY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Main detected bounding rectangle
            drawRoundRect(
                color = boxColor.copy(alpha = 0.85f),
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Corner L-brackets for scanner precision
            val cornerLen = min(rectW, rectH) * 0.16f
            val strokePx = 5.dp.toPx()

            // Top-Left
            drawLine(boxColor, Offset(left, top), Offset(left + cornerLen, top), strokePx, StrokeCap.Round)
            drawLine(boxColor, Offset(left, top), Offset(left, top + cornerLen), strokePx, StrokeCap.Round)
            // Top-Right
            drawLine(boxColor, Offset(right, top), Offset(right - cornerLen, top), strokePx, StrokeCap.Round)
            drawLine(boxColor, Offset(right, top), Offset(right, top + cornerLen), strokePx, StrokeCap.Round)
            // Bottom-Left
            drawLine(boxColor, Offset(left, bottom), Offset(left + cornerLen, bottom), strokePx, StrokeCap.Round)
            drawLine(boxColor, Offset(left, bottom), Offset(left, bottom - cornerLen), strokePx, StrokeCap.Round)
            // Bottom-Right
            drawLine(boxColor, Offset(right, bottom), Offset(right - cornerLen, bottom), strokePx, StrokeCap.Round)
            drawLine(boxColor, Offset(right, bottom), Offset(right, bottom - cornerLen), strokePx, StrokeCap.Round)
        }

        // Top HUD Controls Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xCC072216))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back / Close Button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                        .bouncyClickable(pressedScale = 0.88f, onClick = onClose)
                        .testTag("scanner_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "إغلاق الماسح",
                        tint = Color.White
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "مسح $docName ($sideTitle)",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "المقاس الرسمي: $docDims",
                        color = GoldLight,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                // Flash / Torch Toggle
                val flashBg by animateColorAsState(
                    targetValue = if (torchEnabled) GoldDark else Color.White.copy(alpha = 0.16f),
                    animationSpec = tween(220),
                    label = "flash_bg"
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(flashBg)
                        .border(
                            1.dp,
                            if (torchEnabled) GoldLight else Color.White.copy(alpha = 0.28f),
                            RoundedCornerShape(14.dp)
                        )
                        .bouncyClickable(pressedScale = 0.88f) {
                            torchEnabled = !torchEnabled
                            cameraInstance?.cameraControl?.enableTorch(torchEnabled)
                        }
                        .testTag("scanner_flash_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "الفلاش",
                        tint = if (torchEnabled) GoldInk else Color.White
                    )
                }
            }

            // Live Edge Detection Status Pill with AnimatedContent & Pulsing Dot
            val statusBg by animateColorAsState(
                targetValue = if (isEdgeLocked) EmeraldDeep.copy(alpha = 0.94f) else Color(0xCC1E2923),
                animationSpec = tween(250),
                label = "edge_pill_bg"
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(statusBg)
                    .border(
                        1.2.dp,
                        if (isEdgeLocked) CropNeonGreen else GoldLight.copy(alpha = 0.65f),
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(statusPulse)
                        .clip(CircleShape)
                        .background(if (isEdgeLocked) CropNeonGreen else GoldLight)
                )
                AnimatedContent(
                    targetState = isEdgeLocked,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220))) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150)))
                    },
                    label = "edge_status_text"
                ) { locked ->
                    Text(
                        text = if (locked) {
                            "تم رصد حواف المستمسك تلقائياً — جاهز للالتقاط"
                        } else {
                            "ضع المستمسك على خلفية واضحة لرصد الحواف تلقائياً"
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bottom Controls Bar (Auto-Crop Toggle + Shutter Button + Gallery Fallback)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD9072216), Color(0xF504120C))
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.18f),
                    RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Auto-crop & enhance toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "قص تلقائي وتوضيح فوري بعد الالتقاط",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (autoCropImmediately) {
                            "سيتم قص الحواف المكتشفة وتطبيق فلتر التوضيح تلقائياً"
                        } else {
                            "فتح نافذة تعديل الزوايا والقص اليدوي بعد التصوير"
                        },
                        color = Color(0xFFB7DEC9),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = autoCropImmediately,
                    onCheckedChange = onToggleAutoCropImmediately,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GoldInk,
                        checkedTrackColor = GoldDark
                    ),
                    modifier = Modifier.testTag("auto_crop_switch")
                )
            }

            // Shutter & Gallery Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Gallery button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .bouncyClickable(pressedScale = 0.90f, onClick = onPickFromGalleryInstead)
                        .padding(8.dp)
                        .testTag("scanner_gallery_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "المعرض",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("المعرض", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                // Main Capture Shutter Button with Rotating Luminous Aperture Halo
                Box(
                    modifier = Modifier.size(94.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.46f
                        rotate(degrees = shutterOrbit, pivot = c) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color.Transparent, boxColor, Color.White, Color.Transparent),
                                    center = c
                                ),
                                startAngle = 0f,
                                sweepAngle = 210f,
                                useCenter = false,
                                topLeft = Offset(c.x - r, c.y - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        rotate(degrees = -shutterOrbit * 0.65f, pivot = c) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.30f),
                                radius = r,
                                center = c,
                                style = Stroke(
                                    width = 1.2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(14.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(GoldLight, GoldDark)))
                            .border(3.5.dp, Color.White, CircleShape)
                            .bouncyClickable(enabled = !isCapturing, pressedScale = 0.86f) {
                                isCapturing = true
                                captureDocumentPhoto(
                                    context = context,
                                    imageCapture = imageCapture,
                                    currentDetectedRect = if (isEdgeLocked) liveDetectedRect else null,
                                    onSuccess = { uri, detectedRect ->
                                        isCapturing = false
                                        onPhotoCaptured(uri, detectedRect)
                                    },
                                    onError = { msg ->
                                        isCapturing = false
                                        onErrorToast(msg)
                                    }
                                )
                            }
                            .testTag("scanner_shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                color = GoldInk,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "التقاط صورة المستمسك",
                                tint = GoldInk,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                // Re-center / Reset frame button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .bouncyClickable(pressedScale = 0.90f) {
                            liveDetectedRect = NormalizedCropRect(0.08f, 0.24f, 0.84f, 0.52f)
                            isEdgeLocked = true
                        }
                        .padding(8.dp)
                        .testTag("scanner_reset_frame_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .border(1.2.dp, CropNeonGreen.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "ضبط الإطار",
                            tint = CropNeonGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("ضبط الإطار", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun captureDocumentPhoto(
    context: Context,
    imageCapture: ImageCapture,
    currentDetectedRect: NormalizedCropRect?,
    onSuccess: (Uri, NormalizedCropRect?) -> Unit,
    onError: (String) -> Unit
) {
    val photoFile = ImageProcessor.createTempCameraFile(context)
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = Uri.fromFile(photoFile)
                onSuccess(savedUri, currentDetectedRect)
            }

            override fun onError(exception: ImageCaptureException) {
                exception.printStackTrace()
                onError("تعذّر التقاط الصورة بالكاميرا، جرّب مرة أخرى أو اختر من المعرض")
            }
        }
    )
}

/**
 * Real-time Y-plane (Luma) edge and contrast analyzer for CameraX `ImageAnalysis`.
 * Detects the bounding rectangle of an Iraqi ID card / passport against the background surface.
 */
private fun analyzeLumaFrameForDocumentEdges(
    imageProxy: ImageProxy
): Pair<NormalizedCropRect, Boolean>? {
    return try {
        val plane = imageProxy.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        val srcW = imageProxy.width
        val srcH = imageProxy.height
        if (srcW <= 16 || srcH <= 16) return null

        val step = max(2, min(srcW, srcH) / 64)
        val gridW = srcW / step
        val gridH = srcH / step

        // Sample border luminance average
        var borderSum = 0L
        var borderCount = 0L

        fun lumaAt(gx: Int, gy: Int): Int {
            val px = (gx * step).coerceIn(0, srcW - 1)
            val py = (gy * step).coerceIn(0, srcH - 1)
            val index = py * rowStride + px * pixelStride
            return if (index in 0 until buffer.limit()) {
                buffer.get(index).toInt() and 0xFF
            } else 128
        }

        for (gx in 0 until gridW) {
            borderSum += lumaAt(gx, 1)
            borderSum += lumaAt(gx, gridH - 2)
            borderCount += 2
        }
        for (gy in 0 until gridH) {
            borderSum += lumaAt(1, gy)
            borderSum += lumaAt(gridW - 2, gy)
            borderCount += 2
        }

        val bgLuma = (borderSum / max(1L, borderCount)).toInt()
        val rowHits = IntArray(gridH)
        val colHits = IntArray(gridW)

        for (gy in 2 until gridH - 2) {
            for (gx in 2 until gridW - 2) {
                val luma = lumaAt(gx, gy)
                val rightLuma = lumaAt(gx + 1, gy)
                val downLuma = lumaAt(gx, gy + 1)
                val grad = abs(luma - rightLuma) + abs(luma - downLuma)
                val bgDiff = abs(luma - bgLuma)
                if (bgDiff > 32 || grad > 28) {
                    rowHits[gy]++
                    colHits[gx]++
                }
            }
        }

        fun findSpan(counts: IntArray, spanLength: Int): Pair<Int, Int> {
            var s = 2
            var e = counts.size - 3
            val threshold = (spanLength * 0.08f).toInt().coerceAtLeast(2)
            while (s < e && counts[s] < threshold) s++
            while (e > s && counts[e] < threshold) e--
            return s to (e + 1)
        }

        val (y0, y1) = findSpan(rowHits, gridW)
        val (x0, x1) = findSpan(colHits, gridH)

        val normX = (x0.toFloat() / gridW.toFloat()).coerceIn(0.05f, 0.40f)
        val normY = (y0.toFloat() / gridH.toFloat()).coerceIn(0.14f, 0.45f)
        val normW = ((x1 - x0).toFloat() / gridW.toFloat()).coerceIn(0.35f, 0.90f)
        val normH = ((y1 - y0).toFloat() / gridH.toFloat()).coerceIn(0.22f, 0.72f)

        val confident = (x1 - x0) > gridW * 0.28f &&
            (x1 - x0) < gridW * 0.92f &&
            (y1 - y0) > gridH * 0.18f &&
            (y1 - y0) < gridH * 0.85f

        val rect = if (confident) {
            // Account for portrait display rotation if sensor is landscape
            val rot = imageProxy.imageInfo.rotationDegrees
            if (rot == 90 || rot == 270) {
                NormalizedCropRect(
                    x = normY.coerceIn(0.06f, 0.35f),
                    y = normX.coerceIn(0.16f, 0.45f),
                    w = normH.coerceIn(0.45f, 0.88f),
                    h = normW.coerceIn(0.25f, 0.68f)
                )
            } else {
                NormalizedCropRect(normX, normY, normW, normH)
            }
        } else {
            NormalizedCropRect(0.09f, 0.26f, 0.82f, 0.48f)
        }

        rect to confident
    } catch (e: Exception) {
        null
    }
}
