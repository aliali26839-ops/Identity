package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FilterBAndW
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DocumentSpec
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.ImageProcessor
import com.example.util.OfficialPhotoBackground
import com.example.util.PhotoIsolationMode
import com.example.util.PhotoStudioAdjustmentState
import com.example.util.PortraitBeautyFilterPreset
import com.example.util.PortraitStudioEngine
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class StudioDockCategory(
    val shortTitle: String,
    val icon: ImageVector,
    val testTag: String
) {
    PRESETS("الفلاتر", Icons.Default.AutoAwesome, "studio_tab_presets"),
    RETOUCH("التصفية", Icons.Default.FaceRetouchingNatural, "studio_tab_retouch_hd"),
    ISOLATION("عزل الصورة", Icons.Default.BlurOn, "studio_tab_isolation"),
    TILT("الميلان", Icons.Default.Straighten, "studio_tab_tilt"),
    BACKGROUND("الخلفية", Icons.Default.FormatColorFill, "studio_tab_background"),
    COLOR("الألوان", Icons.Default.Palette, "studio_tab_light_color"),
    PRINT("الطباعة", Icons.Default.Print, "studio_tab_size_print")
}

private enum class RetouchMetric(val label: String) {
    SKIN_SMOOTH("تنعيم البشرة"),
    STUDIO_LIGHT("إضاءة استوديو"),
    HD_SHARP("وضوح HD"),
    FACE_BRIGHT("إشراق الوجه"),
    SHADOW_LIFT("إزالة الظلال")
}

private enum class ColorMetric(val label: String) {
    CONTRAST("التباين"),
    SATURATION("تشبع الألوان"),
    WARMTH("الدفء اللوني")
}

@Composable
fun PhotoStudioScreen(
    isDark: Boolean,
    sourceBitmap: Bitmap?,
    studioState: PhotoStudioAdjustmentState,
    hasActiveTargetEntry: Boolean,
    personalPhotoSpecs: List<DocumentSpec>,
    onBack: () -> Unit,
    onPickPhotoFromDevice: () -> Unit,
    onClearCurrentPhoto: () -> Unit = {},
    onUpdateStudioState: (PhotoStudioAdjustmentState) -> Unit,
    onSelectBeautyPreset: (PortraitBeautyFilterPreset) -> Unit = {},
    onApplyMagicRetouch: () -> Unit,
    onResetAllAdjustments: () -> Unit,
    onSendToPhotoRepeaterSheet: (Bitmap, DocumentSpec, Int) -> Unit,
    onApplyToActiveSheetEntry: (Bitmap) -> Unit,
    onSaveHdPortraitToGallery: (Bitmap) -> Unit
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current

    // Active expandable drawer category (null = collapsed for full-canvas portrait inspection)
    var activeDock by remember { mutableStateOf<StudioDockCategory?>(StudioDockCategory.PRESETS) }
    var activeRetouchMetric by remember { mutableStateOf(RetouchMetric.SKIN_SMOOTH) }
    var activeColorMetric by remember { mutableStateOf(ColorMetric.CONTRAST) }
    var showOriginalCompare by remember { mutableStateOf(false) }
    var showSaveActionDialog by remember { mutableStateOf(false) }
    var isRenderingPreview by remember { mutableStateOf(false) }
    var isDraggingTilt by remember { mutableStateOf(false) }

    var renderedPreviewBitmap by remember(sourceBitmap) { mutableStateOf(sourceBitmap) }
    var renderedTiltDegrees by remember(sourceBitmap) { mutableStateOf(0f) }
    var renderedRotationDegrees by remember(sourceBitmap) { mutableStateOf(0) }
    var renderedFlipHorizontal by remember(sourceBitmap) { mutableStateOf(false) }

    LaunchedEffect(
        sourceBitmap,
        studioState.activeBeautyPreset,
        studioState.skinSmoothness,
        studioState.studioLighting,
        studioState.hdSharpness,
        studioState.faceBrightness,
        studioState.shadowLift,
        studioState.contrast,
        studioState.saturation,
        studioState.warmth,
        studioState.backgroundPreset,
        studioState.backgroundTolerance,
        studioState.isolationMode,
        studioState.isolationStrength,
        studioState.isolationSensitivity,
        studioState.tiltDegrees,
        studioState.rotationDegrees,
        studioState.flipHorizontal,
        isDraggingTilt
    ) {
        if (sourceBitmap == null) {
            renderedPreviewBitmap = null
            renderedTiltDegrees = 0f
            renderedRotationDegrees = 0
            renderedFlipHorizontal = false
            isRenderingPreview = false
            return@LaunchedEffect
        }
        // While user drags the tilt wheel, skip heavy CPU re-render — GPU graphicsLayer rotates at 60/120fps live!
        if (isDraggingTilt) {
            return@LaunchedEffect
        }
        isRenderingPreview = true
        delay(35)
        val stateWithoutAttire = studioState.copy(selectedAttire = null)
        val rendered = PortraitStudioEngine.renderStudioPortrait(
            source = sourceBitmap,
            state = stateWithoutAttire,
            previewMaxDim = 920
        )
        renderedPreviewBitmap = rendered
        renderedTiltDegrees = studioState.tiltDegrees
        renderedRotationDegrees = studioState.rotationDegrees
        renderedFlipHorizontal = studioState.flipHorizontal
        isRenderingPreview = false
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Slim Modern Studio Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                    )
                    .border(1.dp, style.valueLight.copy(alpha = 0.36f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 9.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                        .bouncyClickable(onClick = onBack)
                        .testTag("studio_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استوديو تصفية الصور",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (sourceBitmap == null) {
                            "اختر صورة شخصية للبدء فوراً"
                        } else {
                            studioState.activeBeautyPreset.arabicTitle
                        },
                        fontSize = 10.5.sp,
                        color = style.valueLight.copy(alpha = 0.94f),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Change / Pick Photo Icon
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, style.valueLight.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                        .bouncyClickable(onClick = onPickPhotoFromDevice)
                        .testTag("studio_pick_photo_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "اختيار أو تغيير الصورة",
                        tint = style.valueLight,
                        modifier = Modifier.size(21.dp)
                    )
                }

                // Before / After Compare & Save Pill (only when a photo is loaded)
                AnimatedVisibility(
                    visible = sourceBitmap != null,
                    enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x38EF4444))
                                .border(1.dp, Color(0x88FCA5A5), RoundedCornerShape(14.dp))
                                .bouncyClickable {
                                    showOriginalCompare = false
                                    onClearCurrentPhoto()
                                }
                                .testTag("studio_clear_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "إزالة الصورة الحالية",
                                tint = Color(0xFFFEE2E2),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (showOriginalCompare) style.valueLight else Color.White.copy(alpha = 0.16f)
                                )
                                .border(
                                    1.dp,
                                    if (showOriginalCompare) Color.White else Color.White.copy(alpha = 0.25f),
                                    RoundedCornerShape(14.dp)
                                )
                                .bouncyClickable { showOriginalCompare = !showOriginalCompare }
                                .testTag("studio_compare_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "مقارنة قبل وبعد",
                                tint = if (showOriginalCompare) style.valueInk else Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                .bouncyClickable { showSaveActionDialog = true }
                                .padding(horizontal = 13.dp)
                                .testTag("studio_save_apply_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "حفظ وتصدير",
                                tint = style.valueInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "حفظ",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = style.valueInk
                            )
                        }
                    }
                }
            }

            // 2. Smooth Animated Switch between Clean Empty Hero & Active Photo Studio Workspace
            AnimatedContent(
                targetState = sourceBitmap != null,
                transitionSpec = {
                    (fadeIn(tween(340)) + scaleIn(initialScale = 0.95f, animationSpec = tween(340))) togetherWith
                        (fadeOut(tween(220)) + scaleOut(targetScale = 0.96f, animationSpec = tween(220)))
                },
                modifier = Modifier.weight(1f),
                label = "studio_empty_vs_editor"
            ) { hasPhoto ->
                if (!hasPhoto) {
                    // CLEAN, SERENE, UNCLUTTERED EMPTY STUDIO HERO (No bottom sliders or redundant bars!)
                    StudioEmptyHeroCanvas(
                        onPickPhoto = onPickPhotoFromDevice,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // ACTIVE PICSART / LIGHTROOM STUDIO WORKSPACE
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val selectedSpec = personalPhotoSpecs.firstOrNull {
                            it.id == studioState.targetSpecId
                        } ?: personalPhotoSpecs.firstOrNull()
                        val targetAspect = if (selectedSpec != null && selectedSpec.heightMm > 0f) {
                            (selectedSpec.widthMm / selectedSpec.heightMm).coerceIn(0.60f, 1.0f)
                        } else {
                            35f / 45f
                        }

                        // Maximized Portrait Preview Stage
                        StudioPortraitPreviewStage(
                            sourceBitmap = sourceBitmap,
                            renderedPreviewBitmap = renderedPreviewBitmap,
                            showOriginalCompare = showOriginalCompare,
                            showBiometricGuides = studioState.showBiometricGuides,
                            showTransparencyCheckerboard = studioState.isolationMode == PhotoIsolationMode.TRANSPARENT_CUTOUT,
                            isDraggingTilt = isDraggingTilt,
                            liveTiltDelta = if (showOriginalCompare) 0f else (studioState.tiltDegrees - renderedTiltDegrees),
                            liveRotationDelta = if (showOriginalCompare) 0 else (studioState.rotationDegrees - renderedRotationDegrees),
                            liveFlipDelta = !showOriginalCompare && (studioState.flipHorizontal != renderedFlipHorizontal),
                            currentTiltDegrees = studioState.tiltDegrees,
                            isRendering = isRenderingPreview,
                            targetAspect = targetAspect,
                            onToggleGuides = {
                                onUpdateStudioState(
                                    studioState.copy(showBiometricGuides = !studioState.showBiometricGuides)
                                )
                            },
                            onResetAll = onResetAllAdjustments,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )

                        // Expandable Floating Glass Tool Drawer (above Bottom Dock)
                        AnimatedVisibility(
                            visible = activeDock != null,
                            enter = expandVertically(
                                expandFrom = Alignment.Bottom,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(tween(220)),
                            exit = shrinkVertically(
                                shrinkTowards = Alignment.Bottom,
                                animationSpec = tween(200)
                            ) + fadeOut(tween(170))
                        ) {
                            val currentCategory = activeDock ?: StudioDockCategory.PRESETS
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(12.dp, RoundedCornerShape(24.dp))
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(style.cardSurface.copy(alpha = if (isDark) 0.94f else 0.97f))
                                    .border(1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Slim Drawer Title + Collapse Handle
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
                                            imageVector = currentCategory.icon,
                                            contentDescription = null,
                                            tint = style.primaryBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when (currentCategory) {
                                                StudioDockCategory.PRESETS -> "فلاتر التجميل الجاهزة"
                                                StudioDockCategory.RETOUCH -> "تصفية الوجه والوضوح"
                                                StudioDockCategory.ISOLATION -> "عزل الصورة وفصل الخلفية"
                                                StudioDockCategory.TILT -> "عجلة تعديل الميلان والتدوير"
                                                StudioDockCategory.BACKGROUND -> "الخلفية الرسمية للمعاملات"
                                                StudioDockCategory.COLOR -> "تعديل الإضاءة والألوان"
                                                StudioDockCategory.PRINT -> "مقاس الطباعة والنسخ"
                                            },
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = style.ink
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(style.bgStart)
                                            .border(0.8.dp, style.cardBorder, CircleShape)
                                            .bouncyClickable { activeDock = null },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "إخفاء الأدوات",
                                            tint = style.muted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                // Smooth Animated Drawer Content Switcher
                                AnimatedContent(
                                    targetState = currentCategory,
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 8 }) togetherWith
                                            (fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { -it / 8 })
                                    },
                                    label = "studio_drawer_content"
                                ) { category ->
                                    when (category) {
                                        StudioDockCategory.PRESETS -> {
                                            StudioPresetsDrawer(
                                                activePreset = studioState.activeBeautyPreset,
                                                onApplyMagic = onApplyMagicRetouch,
                                                onSelectPreset = onSelectBeautyPreset
                                            )
                                        }

                                        StudioDockCategory.RETOUCH -> {
                                            StudioSingleSliderRetouchDrawer(
                                                studioState = studioState,
                                                selectedMetric = activeRetouchMetric,
                                                onSelectMetric = { activeRetouchMetric = it },
                                                onUpdateState = onUpdateStudioState
                                            )
                                        }

                                        StudioDockCategory.ISOLATION -> {
                                            StudioIsolationDrawer(
                                                studioState = studioState,
                                                onUpdateState = onUpdateStudioState
                                            )
                                        }

                                        StudioDockCategory.TILT -> {
                                            ImageTiltWheelBar(
                                                tiltDegrees = studioState.tiltDegrees,
                                                flipHorizontal = studioState.flipHorizontal,
                                                rotationDegrees = studioState.rotationDegrees,
                                                onTiltChange = { deg ->
                                                    onUpdateStudioState(studioState.copy(tiltDegrees = deg))
                                                },
                                                onToggleFlipHorizontal = {
                                                    onUpdateStudioState(
                                                        studioState.copy(flipHorizontal = !studioState.flipHorizontal)
                                                    )
                                                },
                                                onRotate90 = {
                                                    onUpdateStudioState(
                                                        studioState.copy(
                                                            rotationDegrees = (studioState.rotationDegrees + 90) % 360
                                                        )
                                                    )
                                                },
                                                onResetTilt = {
                                                    onUpdateStudioState(studioState.copy(tiltDegrees = 0f))
                                                },
                                                onDragStateChange = { dragging -> isDraggingTilt = dragging },
                                                darkSurfaceStyle = isDark
                                            )
                                        }

                                        StudioDockCategory.BACKGROUND -> {
                                            StudioBackgroundDrawer(
                                                studioState = studioState,
                                                onUpdateState = onUpdateStudioState
                                            )
                                        }

                                        StudioDockCategory.COLOR -> {
                                            StudioSingleSliderColorDrawer(
                                                studioState = studioState,
                                                selectedMetric = activeColorMetric,
                                                onSelectMetric = { activeColorMetric = it },
                                                onUpdateState = onUpdateStudioState
                                            )
                                        }

                                        StudioDockCategory.PRINT -> {
                                            StudioPrintDrawer(
                                                studioState = studioState,
                                                personalPhotoSpecs = personalPhotoSpecs,
                                                onUpdateState = onUpdateStudioState
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Floating Horizontally-Scrollable PicsArt / Canva Bottom Icon Dock
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(14.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(style.cardSurface.copy(alpha = if (isDark) 0.95f else 0.98f))
                                .border(1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudioDockCategory.entries.forEach { category ->
                                val isActive = activeDock == category
                                val badge = when (category) {
                                    StudioDockCategory.ISOLATION -> {
                                        if (studioState.isolationMode != PhotoIsolationMode.NONE) "مفعّل" else null
                                    }
                                    StudioDockCategory.TILT -> {
                                        if (abs(studioState.tiltDegrees) >= 0.1f || studioState.flipHorizontal || studioState.rotationDegrees % 360 != 0) {
                                            "${studioState.tiltDegrees.roundToInt()}°"
                                        } else null
                                    }
                                    StudioDockCategory.BACKGROUND -> {
                                        if (studioState.backgroundPreset != OfficialPhotoBackground.ORIGINAL) "مفعّل" else null
                                    }
                                    StudioDockCategory.PRINT -> "${studioState.targetRepeatCopies}×"
                                    else -> null
                                }
                                AnimatedStudioDockTool(
                                    label = category.shortTitle,
                                    icon = category.icon,
                                    isActive = isActive,
                                    badgeText = badge,
                                    testTag = category.testTag,
                                    onClick = {
                                        activeDock = if (isActive) null else category
                                    },
                                    modifier = Modifier.widthIn(min = 66.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Export / Apply Action Modal
    if (showSaveActionDialog && sourceBitmap != null) {
        val selectedSpec = personalPhotoSpecs.firstOrNull {
            it.id == studioState.targetSpecId
        } ?: personalPhotoSpecs.firstOrNull()

        StudioSaveActionModal(
            isDark = isDark,
            hasActiveTargetEntry = hasActiveTargetEntry,
            selectedSpec = selectedSpec,
            repeatCopies = studioState.targetRepeatCopies,
            isTransparentCutout = studioState.isolationMode == PhotoIsolationMode.TRANSPARENT_CUTOUT,
            onDismiss = { showSaveActionDialog = false },
            onApplyToActiveSlot = {
                showSaveActionDialog = false
                val finalBmp = renderedPreviewBitmap ?: sourceBitmap
                onApplyToActiveSheetEntry(finalBmp)
            },
            onSendToRepeaterSheet = {
                showSaveActionDialog = false
                val finalBmp = renderedPreviewBitmap ?: sourceBitmap
                if (selectedSpec != null) {
                    onSendToPhotoRepeaterSheet(finalBmp, selectedSpec, studioState.targetRepeatCopies)
                }
            },
            onSaveHdToDevice = {
                showSaveActionDialog = false
                val finalBmp = renderedPreviewBitmap ?: sourceBitmap
                onSaveHdPortraitToGallery(finalBmp)
            }
        )
    }
}

/**
 * Clean, modern, uncluttered Empty Studio Hero with animated pulsing rings & staggered entrance.
 */
@Composable
private fun StudioEmptyHeroCanvas(
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val infiniteTransition = rememberInfiniteTransition(label = "studio_empty_pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_ring_scale"
    )
    val iconFloat by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_icon_float"
    )

    Box(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        style.cardSurface.copy(alpha = 0.96f),
                        style.bgStart.copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.2.dp, style.cardBorder, RoundedCornerShape(30.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Ambient Concentric Rings Behind Hero Emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.36f)
            val baseR = size.minDimension * 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.primaryBright.copy(alpha = 0.16f),
                        style.valueLight.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseR * 1.9f * ringScale
                ),
                radius = baseR * 1.9f * ringScale,
                center = center
            )
            drawCircle(
                color = style.primaryBright.copy(alpha = 0.16f),
                radius = baseR * 1.18f * ringScale,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = style.valueLight.copy(alpha = 0.22f),
                radius = baseR * 1.56f * (2.1f - ringScale),
                center = center,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            // Floating Studio Portrait Emblem
            StaggeredEntrance(index = 0) {
                Box(
                    modifier = Modifier
                        .padding(top = (6f + iconFloat).coerceAtLeast(0f).dp)
                        .size(92.dp)
                        .shadow(16.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                        )
                        .border(2.dp, style.valueLight.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                        .bouncyClickable(onClick = onPickPhoto),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FaceRetouchingNatural,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            StaggeredEntrance(index = 1) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "استوديو تصفية الصور الشخصية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "تنعيم بشرة ناعم، إضاءة استوديو متوازنة، وتغيير الخلفية الرسمية للمعاملات بلمسة واحدة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = style.muted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            // 3 Sleek Feature Pills
            StaggeredEntrance(index = 2) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioHighlightPill(icon = Icons.Default.AutoAwesome, label = "تنعيم البشرة")
                    StudioHighlightPill(icon = Icons.Default.FormatColorFill, label = "خلفيات رسمية")
                    StudioHighlightPill(icon = Icons.Default.HighQuality, label = "دقة HD")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary Luminous Bouncy CTA Button
            StaggeredEntrance(index = 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(12.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                        .border(1.2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                        .bouncyClickable(pressedScale = 0.95f, onClick = onPickPhoto)
                        .testTag("studio_empty_pick_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = style.valueInk,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "اختيار أو تصوير صورة شخصية الآن",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = style.valueInk
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioHighlightPill(
    icon: ImageVector,
    label: String
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(style.primaryBright.copy(alpha = if (style.isDark) 0.16f else 0.10f))
            .border(1.dp, style.primaryBright.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = style.primaryBright,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = style.ink,
            maxLines = 1
        )
    }
}

/**
 * Clean, spacious Portrait Preview Stage with subtle biometric guides & floating micro-controls.
 */
@Composable
private fun StudioPortraitPreviewStage(
    sourceBitmap: Bitmap?,
    renderedPreviewBitmap: Bitmap?,
    showOriginalCompare: Boolean,
    showBiometricGuides: Boolean,
    showTransparencyCheckerboard: Boolean = false,
    isDraggingTilt: Boolean = false,
    liveTiltDelta: Float = 0f,
    liveRotationDelta: Int = 0,
    liveFlipDelta: Boolean = false,
    currentTiltDegrees: Float = 0f,
    isRendering: Boolean,
    targetAspect: Float,
    onToggleGuides: () -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val displayBitmap = if (showOriginalCompare) sourceBitmap else (renderedPreviewBitmap ?: sourceBitmap)

    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(if (style.isDark) Color(0xFF0A1220) else Color(0xFFEDF3F7))
            .border(1.dp, style.cardBorder, RoundedCornerShape(26.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Framed Portrait Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(targetAspect)
                    .shadow(16.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(
                        width = 1.8.dp,
                        color = if (showOriginalCompare) style.valueLight else style.primaryBright.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .testTag("studio_interactive_canvas"),
                contentAlignment = Alignment.Center
            ) {
                // Transparency checkerboard shown behind transparent PNG cutout
                if (showTransparencyCheckerboard && !showOriginalCompare) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val tile = 11.dp.toPx()
                        val light = Color(0xFFF3F4F6)
                        val mid = Color(0xFFD1D5DB)
                        var y = 0f
                        var row = 0
                        while (y < size.height) {
                            var x = 0f
                            var col = 0
                            while (x < size.width) {
                                drawRect(
                                    color = if ((row + col) % 2 == 0) light else mid,
                                    topLeft = Offset(x, y),
                                    size = Size(tile, tile)
                                )
                                x += tile
                                col++
                            }
                            y += tile
                            row++
                        }
                    }
                }

                if (displayBitmap != null) {
                    Image(
                        bitmap = displayBitmap.asImageBitmap(),
                        contentDescription = "معاينة الصورة الشخصية",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = liveRotationDelta.toFloat() + liveTiltDelta
                                val zoom = ImageProcessor.computeTiltInscribedScale(
                                    size.width,
                                    size.height,
                                    liveTiltDelta
                                )
                                scaleX = zoom * (if (liveFlipDelta) -1f else 1f)
                                scaleY = zoom
                            }
                    )
                }

                // Subtle Official Biometric Guide Overlay
                AnimatedVisibility(
                    visible = showBiometricGuides && !showOriginalCompare && !isDraggingTilt,
                    enter = fadeIn(tween(240)),
                    exit = fadeOut(tween(180)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(size.width / 2f, size.height * 0.06f),
                            end = Offset(size.width / 2f, size.height * 0.94f),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash
                        )
                        drawLine(
                            color = style.valueLight.copy(alpha = 0.65f),
                            start = Offset(size.width * 0.14f, size.height * 0.42f),
                            end = Offset(size.width * 0.86f, size.height * 0.42f),
                            strokeWidth = 1.1.dp.toPx(),
                            pathEffect = dash
                        )
                        drawOval(
                            color = Color.White.copy(alpha = 0.45f),
                            topLeft = Offset(size.width * 0.24f, size.height * 0.12f),
                            size = Size(size.width * 0.52f, size.height * 0.56f),
                            style = Stroke(width = 1.4.dp.toPx(), pathEffect = dash)
                        )
                    }
                }

                // Crisp Straightening Alignment Grid while dragging the Tilt Wheel
                AnimatedVisibility(
                    visible = isDraggingTilt,
                    enter = fadeIn(tween(120)),
                    exit = fadeOut(tween(140)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val divisions = 6
                        val stepW = size.width / divisions
                        val stepH = size.height / divisions
                        for (i in 1 until divisions) {
                            val isCenter = i == divisions / 2
                            drawLine(
                                color = if (isCenter) style.valueLight.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.45f),
                                start = Offset(stepW * i, 0f),
                                end = Offset(stepW * i, size.height),
                                strokeWidth = if (isCenter) 1.6.dp.toPx() else 0.9.dp.toPx()
                            )
                            drawLine(
                                color = if (isCenter) style.valueLight.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.45f),
                                start = Offset(0f, stepH * i),
                                end = Offset(size.width, stepH * i),
                                strokeWidth = if (isCenter) 1.6.dp.toPx() else 0.9.dp.toPx()
                            )
                        }
                    }
                }

                // Floating Live Angle Pill while rotating the wheel
                AnimatedVisibility(
                    visible = isDraggingTilt,
                    enter = fadeIn(tween(100)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                ) {
                    val roundedTenth = (currentTiltDegrees * 10f).roundToInt() / 10f
                    val sign = if (roundedTenth > 0.05f) "+" else ""
                    val label = if (abs(roundedTenth - roundedTenth.roundToInt()) < 0.05f) {
                        "$sign${roundedTenth.roundToInt()}°"
                    } else {
                        "$sign${"%.1f".format(roundedTenth)}°"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(1.dp, style.valueLight.copy(alpha = 0.85f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = style.valueLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Top-Start Animated Status Badge (Original vs Enhanced HD)
        AnimatedContent(
            targetState = showOriginalCompare,
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(initialScale = 0.9f)) togetherWith
                    (fadeOut(tween(160)) + scaleOut(targetScale = 0.9f))
            },
            modifier = Modifier.align(Alignment.TopStart),
            label = "compare_mode_badge"
        ) { showingOriginal ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (showingOriginal) style.valueLight else Color.Black.copy(alpha = 0.62f)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (showingOriginal) style.valueInk else style.highlightAccent)
                )
                Text(
                    text = if (showingOriginal) "الصورة الأصلية" else "معاينة HD مُحسّنة",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (showingOriginal) style.valueInk else Color.White
                )
            }
        }

        // Top-End Compact Floating Micro-Actions (Biometric Grid & Reset)
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (showBiometricGuides) {
                            style.primaryBright.copy(alpha = 0.90f)
                        } else {
                            Color.Black.copy(alpha = 0.52f)
                        }
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.25f),
                        RoundedCornerShape(12.dp)
                    )
                    .bouncyClickable(onClick = onToggleGuides),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = "إظهار أو إخفاء خطوط التوسيط",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.52f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .bouncyClickable(onClick = onResetAll)
                    .testTag("studio_reset_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "إعادة ضبط التعديلات",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Subtle Bottom-Center Processing Pill
        AnimatedVisibility(
            visible = isRendering,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    strokeWidth = 2.dp,
                    color = style.valueLight
                )
                Text(
                    text = "جاري تحسين الصورة...",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Drawer 1: One-Tap Magic Enhance + Horizontal Animated Beauty Presets Carousel.
 */
@Composable
private fun StudioPresetsDrawer(
    activePreset: PortraitBeautyFilterPreset,
    onApplyMagic: () -> Unit,
    onSelectPreset: (PortraitBeautyFilterPreset) -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Horizontal carousel: Magic Enhance pill + Preset cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Luminous One-Tap Magic Button
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .shadow(6.dp, RoundedCornerShape(15.dp))
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                    .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(15.dp))
                    .bouncyClickable(onClick = onApplyMagic)
                    .padding(horizontal = 14.dp)
                    .testTag("studio_magic_enhance_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = style.valueInk,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "تجميل سحري",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.valueInk
                )
            }

            // Beauty Preset Cards
            PortraitBeautyFilterPreset.entries.forEach { preset ->
                val isSelected = activePreset == preset
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "preset_scale_${preset.id}"
                )
                val presetIcon = when (preset) {
                    PortraitBeautyFilterPreset.ORIGINAL -> Icons.Default.Tune
                    PortraitBeautyFilterPreset.SKIN_SMOOTHING -> Icons.Default.FaceRetouchingNatural
                    PortraitBeautyFilterPreset.STUDIO_LIGHTING -> Icons.Default.LightMode
                    PortraitBeautyFilterPreset.OFFICIAL_ID_COMBO -> Icons.Default.AutoAwesome
                    PortraitBeautyFilterPreset.WARM_STUDIO -> Icons.Default.LightMode
                    PortraitBeautyFilterPreset.CRISP_HD -> Icons.Default.HighQuality
                }
                val shortLabel = when (preset) {
                    PortraitBeautyFilterPreset.ORIGINAL -> "أصلي"
                    PortraitBeautyFilterPreset.SKIN_SMOOTHING -> "تنعيم البشرة"
                    PortraitBeautyFilterPreset.STUDIO_LIGHTING -> "إضاءة استوديو"
                    PortraitBeautyFilterPreset.OFFICIAL_ID_COMBO -> "تجميل شامل"
                    PortraitBeautyFilterPreset.WARM_STUDIO -> "إشراق دافئ"
                    PortraitBeautyFilterPreset.CRISP_HD -> "وضوح HD"
                }

                Row(
                    modifier = Modifier
                        .scale(scale)
                        .height(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                            } else {
                                Brush.linearGradient(listOf(style.bgStart, style.bgStart))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.4.dp else 1.dp,
                            color = if (isSelected) style.valueLight else style.cardBorder,
                            shape = RoundedCornerShape(15.dp)
                        )
                        .bouncyClickable { onSelectPreset(preset) }
                        .padding(horizontal = 13.dp)
                        .testTag("studio_beauty_preset_${preset.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = presetIcon,
                        contentDescription = null,
                        tint = if (isSelected) style.valueLight else style.primaryBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = shortLabel,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isSelected) Color.White else style.ink,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Drawer 2: Clean PicsArt / Lightroom Retouch Panel — horizontal selectable chips + ONE single animated slider!
 */
@Composable
private fun StudioSingleSliderRetouchDrawer(
    studioState: PhotoStudioAdjustmentState,
    selectedMetric: RetouchMetric,
    onSelectMetric: (RetouchMetric) -> Unit,
    onUpdateState: (PhotoStudioAdjustmentState) -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Horizontal Chip Selector for Retouch Parameters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            RetouchMetric.entries.forEach { metric ->
                val isSelected = selectedMetric == metric
                val badgeText = when (metric) {
                    RetouchMetric.SKIN_SMOOTH -> "${(studioState.skinSmoothness * 100).roundToInt()}%"
                    RetouchMetric.STUDIO_LIGHT -> "${(studioState.studioLighting * 100).roundToInt()}%"
                    RetouchMetric.HD_SHARP -> "${(studioState.hdSharpness * 100).roundToInt()}%"
                    RetouchMetric.FACE_BRIGHT -> {
                        val v = (studioState.faceBrightness * 100).roundToInt()
                        if (v >= 0) "+$v%" else "$v%"
                    }
                    RetouchMetric.SHADOW_LIFT -> "${(studioState.shadowLift * 100).roundToInt()}%"
                }

                StudioMetricChip(
                    label = metric.label,
                    valueBadge = badgeText,
                    isSelected = isSelected,
                    onClick = { onSelectMetric(metric) }
                )
            }
        }

        // Single Precision Slider for the Selected Retouch Parameter
        AnimatedContent(
            targetState = selectedMetric,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "retouch_single_slider"
        ) { metric ->
            when (metric) {
                RetouchMetric.SKIN_SMOOTH -> StudioPrecisionSlider(
                    title = "قوة تنعيم البشرة",
                    value = studioState.skinSmoothness,
                    range = 0f..1f,
                    valueLabel = "${(studioState.skinSmoothness * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(skinSmoothness = it)) }
                )
                RetouchMetric.STUDIO_LIGHT -> StudioPrecisionSlider(
                    title = "قوة إضاءة الاستوديو",
                    value = studioState.studioLighting,
                    range = 0f..1f,
                    valueLabel = "${(studioState.studioLighting * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(studioLighting = it)) }
                )
                RetouchMetric.HD_SHARP -> StudioPrecisionSlider(
                    title = "رفع الوضوح والتفاصيل HD",
                    value = studioState.hdSharpness,
                    range = 0f..1f,
                    valueLabel = "${(studioState.hdSharpness * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(hdSharpness = it)) }
                )
                RetouchMetric.FACE_BRIGHT -> StudioPrecisionSlider(
                    title = "تفتيح وإشراق الوجه",
                    value = studioState.faceBrightness,
                    range = -0.35f..0.65f,
                    valueLabel = "${(studioState.faceBrightness * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(faceBrightness = it)) }
                )
                RetouchMetric.SHADOW_LIFT -> StudioPrecisionSlider(
                    title = "إزالة الظلال الداكنة",
                    value = studioState.shadowLift,
                    range = 0f..1f,
                    valueLabel = "${(studioState.shadowLift * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(shadowLift = it)) }
                )
            }
        }
    }
}

/**
 * Drawer 2.5: Subject & Background Isolation («عزل الصورة») — Portrait Bokeh Blur, Color Pop, Dark Spotlight, Transparent PNG Cutout.
 */
@Composable
private fun StudioIsolationDrawer(
    studioState: PhotoStudioAdjustmentState,
    onUpdateState: (PhotoStudioAdjustmentState) -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PhotoIsolationMode.entries.forEach { mode ->
                val isSelected = studioState.isolationMode == mode
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "iso_scale_${mode.id}"
                )
                val modeIcon = when (mode) {
                    PhotoIsolationMode.NONE -> Icons.Default.Close
                    PhotoIsolationMode.PORTRAIT_BOKEH -> Icons.Default.BlurOn
                    PhotoIsolationMode.COLOR_POP_BW_BG -> Icons.Default.FilterBAndW
                    PhotoIsolationMode.STUDIO_DARK_VIGNETTE -> Icons.Default.Nightlight
                    PhotoIsolationMode.TRANSPARENT_CUTOUT -> Icons.Default.ContentCut
                }

                Row(
                    modifier = Modifier
                        .scale(scale)
                        .height(46.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                            } else {
                                Brush.linearGradient(listOf(style.bgStart, style.bgStart))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) style.valueLight else style.cardBorder,
                            shape = RoundedCornerShape(15.dp)
                        )
                        .bouncyClickable {
                            onUpdateState(
                                studioState.copy(
                                    isolationMode = mode,
                                    backgroundPreset = if (mode != PhotoIsolationMode.NONE) {
                                        OfficialPhotoBackground.ORIGINAL
                                    } else {
                                        studioState.backgroundPreset
                                    }
                                )
                            )
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("studio_isolation_${mode.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = modeIcon,
                        contentDescription = null,
                        tint = if (isSelected) style.valueLight else style.primaryBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = mode.shortTitle,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isSelected) Color.White else style.ink,
                        maxLines = 1
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = studioState.isolationMode != PhotoIsolationMode.NONE,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (studioState.isolationMode != PhotoIsolationMode.TRANSPARENT_CUTOUT) {
                    StudioPrecisionSlider(
                        title = "شدة العزل للخلفية",
                        value = studioState.isolationStrength,
                        range = 0.15f..1f,
                        valueLabel = "${(studioState.isolationStrength * 100).roundToInt()}%",
                        onChange = { onUpdateState(studioState.copy(isolationStrength = it)) }
                    )
                }
                StudioPrecisionSlider(
                    title = "دقة حدود العزل (التركيز على الشخص)",
                    value = studioState.isolationSensitivity,
                    range = 0.12f..0.85f,
                    valueLabel = "${(studioState.isolationSensitivity * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(isolationSensitivity = it)) }
                )
            }
        }
    }
}

/**
 * Drawer 3: Visual Circular Official Background Swatches + Conditional Single Tolerance Slider.
 */
@Composable
private fun StudioBackgroundDrawer(
    studioState: PhotoStudioAdjustmentState,
    onUpdateState: (PhotoStudioAdjustmentState) -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OfficialPhotoBackground.entries.forEach { bg ->
                val isSelected = studioState.backgroundPreset == bg
                val swatchScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "bg_scale_${bg.id}"
                )
                val shortName = when (bg) {
                    OfficialPhotoBackground.ORIGINAL -> "الأصلية"
                    OfficialPhotoBackground.OFFICIAL_WHITE -> "أبيض"
                    OfficialPhotoBackground.OFFICIAL_BLUE -> "أزرق"
                    OfficialPhotoBackground.OFFICIAL_RED -> "أحمر"
                    OfficialPhotoBackground.STUDIO_GRAY -> "رمادي"
                    OfficialPhotoBackground.KIDS_SKY -> "سماوي"
                }

                Column(
                    modifier = Modifier
                        .bouncyClickable {
                            onUpdateState(
                                studioState.copy(
                                    backgroundPreset = bg,
                                    isolationMode = if (bg != OfficialPhotoBackground.ORIGINAL) {
                                        PhotoIsolationMode.NONE
                                    } else {
                                        studioState.isolationMode
                                    }
                                )
                            )
                        }
                        .testTag("studio_bg_${bg.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .scale(swatchScale)
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.2.dp,
                                color = if (isSelected) style.primaryBright else style.cardBorder,
                                shape = CircleShape
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(
                                bg.colorInt?.let { Color(it) } ?: style.bgStart
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (bg == OfficialPhotoBackground.OFFICIAL_RED) Color.White else style.primaryDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (bg == OfficialPhotoBackground.ORIGINAL) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = style.muted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = shortName,
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) style.primaryBright else style.muted
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = studioState.backgroundPreset != OfficialPhotoBackground.ORIGINAL,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            StudioPrecisionSlider(
                title = "دقة عزل الخلفية",
                value = studioState.backgroundTolerance,
                range = 0.10f..0.80f,
                valueLabel = "${(studioState.backgroundTolerance * 100).roundToInt()}%",
                onChange = { onUpdateState(studioState.copy(backgroundTolerance = it)) }
            )
        }
    }
}

/**
 * Drawer 4: Compact Color Chips + ONE Single Precision Slider.
 */
@Composable
private fun StudioSingleSliderColorDrawer(
    studioState: PhotoStudioAdjustmentState,
    selectedMetric: ColorMetric,
    onSelectMetric: (ColorMetric) -> Unit,
    onUpdateState: (PhotoStudioAdjustmentState) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorMetric.entries.forEach { metric ->
                val raw = when (metric) {
                    ColorMetric.CONTRAST -> (studioState.contrast * 100).roundToInt()
                    ColorMetric.SATURATION -> (studioState.saturation * 100).roundToInt()
                    ColorMetric.WARMTH -> (studioState.warmth * 100).roundToInt()
                }
                val badge = if (raw >= 0) "+$raw%" else "$raw%"
                StudioMetricChip(
                    label = metric.label,
                    valueBadge = badge,
                    isSelected = selectedMetric == metric,
                    onClick = { onSelectMetric(metric) }
                )
            }
        }

        AnimatedContent(
            targetState = selectedMetric,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "color_single_slider"
        ) { metric ->
            when (metric) {
                ColorMetric.CONTRAST -> StudioPrecisionSlider(
                    title = "توازن التباين",
                    value = studioState.contrast,
                    range = -0.35f..0.55f,
                    valueLabel = "${(studioState.contrast * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(contrast = it)) }
                )
                ColorMetric.SATURATION -> StudioPrecisionSlider(
                    title = "تشبع وحيوية الألوان",
                    value = studioState.saturation,
                    range = -0.50f..0.50f,
                    valueLabel = "${(studioState.saturation * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(saturation = it)) }
                )
                ColorMetric.WARMTH -> StudioPrecisionSlider(
                    title = "الدفء اللوني للبشرة",
                    value = studioState.warmth,
                    range = -0.40f..0.40f,
                    valueLabel = "${(studioState.warmth * 100).roundToInt()}%",
                    onChange = { onUpdateState(studioState.copy(warmth = it)) }
                )
            }
        }
    }
}

/**
 * Drawer 5: Clean Print Size & Copies Selector.
 */
@Composable
private fun StudioPrintDrawer(
    studioState: PhotoStudioAdjustmentState,
    personalPhotoSpecs: List<DocumentSpec>,
    onUpdateState: (PhotoStudioAdjustmentState) -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Official ID Photo Dimensions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            personalPhotoSpecs.forEach { spec ->
                val isSelected = studioState.targetSpecId == spec.id
                AnimatedFilterChip(
                    label = "${spec.title} (${spec.widthMm.toInt()}×${spec.heightMm.toInt()})",
                    isSelected = isSelected,
                    onClick = { onUpdateState(studioState.copy(targetSpecId = spec.id)) }
                )
            }
        }

        // Copy Count Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "عدد النسخ:",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = style.muted
            )
            listOf(4, 6, 8, 9, 12).forEach { count ->
                val isSelected = studioState.targetRepeatCopies == count
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(style.valueLight, style.valueDark))
                            } else {
                                Brush.linearGradient(listOf(style.bgStart, style.bgStart))
                            }
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color.White.copy(alpha = 0.7f) else style.cardBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .bouncyClickable { onUpdateState(studioState.copy(targetRepeatCopies = count)) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$count",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) style.valueInk else style.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioMetricChip(
    label: String,
    valueBadge: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val chipScale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "metric_chip_scale_$label"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            style.primaryDeep
        } else {
            style.bgStart
        },
        animationSpec = tween(200),
        label = "metric_chip_bg_$label"
    )

    Row(
        modifier = Modifier
            .scale(chipScale)
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.3.dp else 1.dp,
                color = if (isSelected) style.valueLight else style.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (isSelected) Color.White else style.ink,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isSelected) style.valueLight.copy(alpha = 0.24f) else style.primaryBright.copy(alpha = 0.12f)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = valueBadge,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) style.valueLight else style.primaryBright
            )
        }
    }
}

@Composable
private fun StudioPrecisionSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onChange: (Float) -> Unit
) {
    val style = LocalAppVisualStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(style.bgStart.copy(alpha = 0.72f))
            .border(0.8.dp, style.cardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = style.ink
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(style.primaryBright.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = valueLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.primaryBright
                )
            }
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = style.valueLight,
                activeTrackColor = style.primaryBright,
                inactiveTrackColor = style.primaryBright.copy(alpha = 0.20f)
            ),
            modifier = Modifier.height(34.dp)
        )
    }
}

@Composable
private fun StudioSaveActionModal(
    isDark: Boolean,
    hasActiveTargetEntry: Boolean,
    selectedSpec: DocumentSpec?,
    repeatCopies: Int,
    isTransparentCutout: Boolean = false,
    onDismiss: () -> Unit,
    onApplyToActiveSlot: () -> Unit,
    onSendToRepeaterSheet: () -> Unit,
    onSaveHdToDevice: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = style.surfaceModal,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, style.cardBorder, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "تصدير وحفظ الصورة الشخصية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.ink
                )
                Text(
                    text = "اختر طريقة حفظ الصورة بعد التصفية والعزل بجودة عالية:",
                    style = MaterialTheme.typography.bodySmall,
                    color = style.muted
                )

                if (hasActiveTargetEntry) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                            .bouncyClickable(onClick = onApplyToActiveSlot)
                            .padding(14.dp)
                            .testTag("studio_apply_to_slot_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = style.valueLight
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تطبيق مباشرة في المستمسك الحالي",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "إرجاع الصورة المصفاة والمحسنة إلى ورقة العمل فوراً",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                if (selectedSpec != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                            .bouncyClickable(onClick = onSendToRepeaterSheet)
                            .padding(14.dp)
                            .testTag("studio_send_to_repeater_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = style.valueInk
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "فتح في ورقة تكرار الصور الرسمية ($repeatCopies نسخ)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = style.valueInk
                            )
                            Text(
                                text = "${selectedSpec.title} (${selectedSpec.widthMm.toInt()}×${selectedSpec.heightMm.toInt()} مم) جاهزة للطباعة",
                                fontSize = 11.sp,
                                color = style.valueInk.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(style.cardSurface)
                        .border(1.dp, style.cardBorder, RoundedCornerShape(16.dp))
                        .bouncyClickable(onClick = onSaveHdToDevice)
                        .padding(14.dp)
                        .testTag("studio_save_gallery_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SaveAlt,
                        contentDescription = null,
                        tint = style.primaryBright
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTransparentCutout) {
                                "حفظ الصورة المعزولة الشفافة PNG في المعرض"
                            } else {
                                "حفظ الصورة مفردة بدقة HD في المعرض"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = style.ink
                        )
                        Text(
                            text = if (isTransparentCutout) {
                                "حفظ بصيغة PNG بخلفية شفافة بالكامل للتصميم والاستخدام الحر"
                            } else {
                                "حفظ بصيغة JPG عالية الوضوح في جهازك"
                            },
                            fontSize = 11.sp,
                            color = style.muted
                        )
                    }
                }
            }
        }
    }
}
