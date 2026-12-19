package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.model.ArrangementMode
import com.example.model.DocumentCategory
import com.example.model.IraqiDocumentCatalog
import com.example.model.PlacedSlot
import com.example.model.PresetTemplate
import com.example.model.ShadowStyle
import com.example.model.SheetEntry
import com.example.ui.theme.AppVisualStyle
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.SheetLayoutEngine
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Computed physical blueprint for a [PresetTemplate], using the exact same
 * [SheetLayoutEngine] math that generates the real printable A4 sheet.
 */
data class TemplatePreviewBlueprint(
    val template: PresetTemplate,
    val pages: List<List<PlacedSlot>>,
    val totalSlots: Int,
    val summaryLabel: String,
    val contentPills: List<String>,
    val isPhotoOnly: Boolean
)

fun buildTemplatePreviewBlueprint(template: PresetTemplate): TemplatePreviewBlueprint {
    val builtIns = IraqiDocumentCatalog.builtInSpecs
    val syntheticEntries = template.docSpecIds.mapIndexed { index, (specId, twoSided) ->
        val spec = builtIns.find { it.id == specId } ?: builtIns.first()
        val copies = if (template.docSpecIds.size == 1 || index == template.docSpecIds.lastIndex) {
            template.defaultRepeatCount
        } else {
            1
        }
        SheetEntry(
            id = (index + 1).toLong(),
            spec = spec,
            pageIndex = 0,
            twoSided = twoSided,
            repeatCount = copies,
            rotated = false,
            mode = ArrangementMode.SIDE_BY_SIDE,
            cornerRadiusMm = if (spec.category == DocumentCategory.PERSONAL_PHOTOS) 1f else 3f,
            shadow = ShadowStyle.GRAY
        )
    }

    val pages = SheetLayoutEngine.computePages(
        pageSize = template.preferredPageSize,
        entries = syntheticEntries
    )
    val totalSlots = pages.sumOf { it.size }
    val isPhotoOnly = syntheticEntries.all { it.spec.category == DocumentCategory.PERSONAL_PHOTOS }

    val summaryLabel = when {
        isPhotoOnly -> "$totalSlots صور جاهزة للقص"
        syntheticEntries.size == 1 && syntheticEntries.first().repeatCount > 1 ->
            "${syntheticEntries.first().repeatCount} نسخ ($totalSlots أوجه)"
        else -> "$totalSlots خانات على A4"
    }

    val pills = syntheticEntries.map { entry ->
        val shortName = shortArabicDocName(entry.spec.id, entry.spec.title)
        when {
            entry.spec.category == DocumentCategory.PERSONAL_PHOTOS ->
                "${entry.repeatCount}× صور (${formatCmDimension(entry.spec.widthMm)}×${formatCmDimension(entry.spec.heightMm)} سم)"
            entry.repeatCount > 1 && entry.twoSided ->
                "${entry.repeatCount}× $shortName (وجهان)"
            entry.twoSided ->
                "$shortName (وجه وظهر)"
            else ->
                shortName
        }
    }

    return TemplatePreviewBlueprint(
        template = template,
        pages = pages,
        totalSlots = totalSlots,
        summaryLabel = summaryLabel,
        contentPills = pills,
        isPhotoOnly = isPhotoOnly
    )
}

private fun shortArabicDocName(specId: String, fallback: String): String = when (specId) {
    "national_id" -> "البطاقة الموحدة"
    "residence_card" -> "بطاقة السكن"
    "ration_card" -> "البطاقة التموينية"
    "voter_card" -> "بطاقة الناخب"
    "iraqi_passport" -> "جواز السفر"
    "civil_status_id" -> "الأحوال المدنية"
    "driving_license" -> "إجازة السوق"
    "qi_master_card" -> "البطاقة الذكية"
    "employee_pension_id" -> "هوية التقاعد"
    else -> fallback.substringBefore(" (")
}

private fun formatCmDimension(mm: Float): String {
    val cm = mm / 10f
    return if (cm % 1f == 0f) cm.toInt().toString() else String.format(java.util.Locale.US, "%.1f", cm)
}

private fun formatMmValue(mm: Float): String {
    return if (mm % 1f == 0f) mm.toInt().toString() else String.format(java.util.Locale.US, "%.1f", mm)
}

// =================================================================================================
// 1. LIVE INTERACTIVE MINIATURE A4 BLUEPRINT THUMBNAIL (Used inside each Template Card)
// =================================================================================================
@Composable
fun InteractiveTemplateA4Thumbnail(
    blueprint: TemplatePreviewBlueprint,
    accentIndex: Int,
    onInspectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val firstPageSlots = blueprint.pages.firstOrNull().orEmpty()
    val pageW = blueprint.template.preferredPageSize.widthMm
    val pageH = blueprint.template.preferredPageSize.heightMm

    val infiniteTransition = rememberInfiniteTransition(label = "template_thumb_motion_$accentIndex")
    // Offset initial phase per card so cards animate organically rather than in robotic unison
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = -0.18f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400 + (accentIndex % 3) * 450, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "thumb_scan_beam"
    )
    val badgePulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thumb_badge_pulse"
    )

    Box(
        modifier = modifier
            .size(width = 102.dp, height = 144.dp)
            .shadow(if (style.isDark) 8.dp else 10.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFCFDFC))
            .border(
                width = 1.3.dp,
                brush = Brush.linearGradient(
                    listOf(
                        style.primaryBright.copy(alpha = 0.65f),
                        style.valueDark.copy(alpha = 0.55f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .bouncyClickable(pressedScale = 0.92f) { onInspectClick() }
            .testTag("template_preview_thumb_${blueprint.template.id}")
    ) {
        // Real-proportion A4 miniature blueprint Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp, start = 6.dp, end = 6.dp, bottom = 22.dp)
        ) {
            val w = size.width
            val h = size.height

            // Subtle micro-grid dots for engineering paper aesthetic
            val gridStepX = w / 7f
            val gridStepY = h / 10f
            for (gx in 1..6) {
                for (gy in 1..9) {
                    drawCircle(
                        color = style.primaryMid.copy(alpha = 0.09f),
                        radius = 0.8.dp.toPx(),
                        center = Offset(gx * gridStepX, gy * gridStepY)
                    )
                }
            }

            // Fine ruler ticks along top and left edge
            val tickColor = style.primaryDeep.copy(alpha = 0.28f)
            for (i in 0..10) {
                val tx = (i / 10f) * w
                val tLen = if (i % 5 == 0) 3.2.dp.toPx() else 1.8.dp.toPx()
                drawLine(tickColor, Offset(tx, 0f), Offset(tx, tLen), strokeWidth = 0.8.dp.toPx())
            }
            for (j in 0..14) {
                val ty = (j / 14f) * h
                val tLen = if (j % 5 == 0) 3.2.dp.toPx() else 1.8.dp.toPx()
                drawLine(tickColor, Offset(0f, ty), Offset(tLen, ty), strokeWidth = 0.8.dp.toPx())
            }

            // Printable safe-margin dashed border
            val marginX = (SheetLayoutEngine.MARGIN_MM / pageW) * w
            val marginY = (SheetLayoutEngine.MARGIN_MM / pageH) * h
            drawRoundRect(
                color = style.primaryBright.copy(alpha = 0.22f),
                topLeft = Offset(marginX, marginY),
                size = Size(w - marginX * 2f, h - marginY * 2f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                style = Stroke(
                    width = 0.7.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
                )
            )

            // Draw every real layout slot with document-specific vector miniature artwork!
            firstPageSlots.forEach { slot ->
                val sx = (slot.xMm / pageW) * w
                val sy = (slot.yMm / pageH) * h
                val sw = (slot.widthMm / pageW) * w
                val sh = (slot.heightMm / pageH) * h

                val slotCenterNormY = (sy + sh / 2f) / h
                val beamProximity = (1f - abs(slotCenterNormY - scanProgress) * 4.2f).coerceIn(0f, 1f)

                drawDocumentSlotArtwork(
                    slot = slot,
                    left = sx,
                    top = sy,
                    width = sw,
                    height = sh,
                    style = style,
                    highlightStrength = beamProximity,
                    isSelected = false,
                    showCutMarks = false,
                    detailed = false
                )
            }

            // Sweeping translucent light-scan beam
            val beamY = scanProgress * h
            if (beamY in -12f..(h + 12f)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            style.primaryBright.copy(alpha = 0.16f),
                            style.valueLight.copy(alpha = 0.26f),
                            Color.Transparent
                        ),
                        startY = beamY - 12.dp.toPx(),
                        endY = beamY + 12.dp.toPx()
                    ),
                    topLeft = Offset(0f, (beamY - 12.dp.toPx()).coerceAtLeast(0f)),
                    size = Size(w, 24.dp.toPx())
                )
            }
        }

        // Paper corner fold accent (top-left)
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(14.dp)
        ) {
            val fold = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(0f, size.height)
                close()
            }
            drawPath(fold, color = style.primaryBright.copy(alpha = 0.16f))
            drawLine(
                color = style.primaryMid.copy(alpha = 0.35f),
                start = Offset(size.width, 0f),
                end = Offset(0f, size.height),
                strokeWidth = 0.8.dp.toPx()
            )
        }

        // Top-right mini A4 badge
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(style.primaryDeep.copy(alpha = 0.85f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "A4",
                color = Color.White,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 9.sp
            )
        }

        // Bottom interactive "معاينة تفاعلية" strip
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(21.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(style.barGradientStart, style.barGradientEnd)
                    )
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = "معاينة القالب التفاعلية",
                tint = style.valueLight,
                modifier = Modifier
                    .size(11.dp)
                    .scale(badgePulse)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "معاينة",
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 11.sp
            )
        }
    }
}

// =================================================================================================
// 2. INTERACTIVE FULL A4 BLUEPRINT INSPECTOR DIALOG
// =================================================================================================
@Composable
fun InteractiveTemplateBlueprintDialog(
    blueprint: TemplatePreviewBlueprint,
    selectedMemberLabel: String,
    onDismiss: () -> Unit,
    onApplyTemplate: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val isDark = style.isDark
    val pageW = blueprint.template.preferredPageSize.widthMm
    val pageH = blueprint.template.preferredPageSize.heightMm
    val pageAspect = pageW / pageH

    var activePageIdx by remember(blueprint.template.id) { mutableIntStateOf(0) }
    val currentSlots = blueprint.pages.getOrElse(activePageIdx) { blueprint.pages.firstOrNull().orEmpty() }

    var selectedSlotIndex by remember(blueprint.template.id, activePageIdx) { mutableIntStateOf(0) }
    var showMeasurements by remember { mutableStateOf(true) }
    var replayKey by remember { mutableIntStateOf(0) }

    val selectedSlot = currentSlots.getOrNull(selectedSlotIndex)

    // Staggered slot-by-slot entrance progress for "محاكاة الترتيب"
    val assemblyProgress = remember { Animatable(0f) }
    LaunchedEffect(blueprint.template.id, activePageIdx, replayKey) {
        assemblyProgress.snapTo(0f)
        assemblyProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (480 + currentSlots.size * 65).coerceAtMost(1250),
                easing = FastOutSlowInEasing
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dialog_blueprint_scan")
    val liveScanY by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dialog_scan_y"
    )
    val selectionGlow by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "selection_glow"
    )

    // Pop-in animation for dialog card
    var dialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(16)
        dialogVisible = true
    }
    val dialogScale by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dialog_pop_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .scale(dialogScale)
                .testTag("interactive_template_blueprint_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = style.surfaceModal,
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = blueprint.template.badgeText,
                                    color = style.valueInk,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "مخطط A4 تفاعلي • ${blueprint.summaryLabel}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) style.highlightAccent else style.primaryMid,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = blueprint.template.title,
                            fontSize = 15.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(style.primaryBright.copy(alpha = 0.14f))
                            .bouncyClickable { onDismiss() }
                            .testTag("blueprint_close_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق المعاينة",
                            tint = style.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Multi-page selector if template ever exceeds 1 page
                if (blueprint.pages.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        blueprint.pages.indices.forEach { pIdx ->
                            AnimatedFilterChip(
                                label = "ورقة ${pIdx + 1} (${blueprint.pages[pIdx].size} خانات)",
                                isSelected = activePageIdx == pIdx,
                                onClick = { activePageIdx = pIdx }
                            )
                        }
                    }
                }

                // =========================================================================
                // INTERACTIVE A4 PAPER STAGE (Every Slot Is Individually Tappable!)
                // =========================================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    style.barGradientStart.copy(alpha = if (isDark) 0.55f else 0.14f),
                                    style.barGradientEnd.copy(alpha = if (isDark) 0.35f else 0.08f)
                                )
                            )
                        )
                        .border(1.dp, style.cardBorder, RoundedCornerShape(22.dp))
                        .padding(vertical = 12.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top A4 Width Dimension Label
                        if (showMeasurements) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Straighten,
                                    contentDescription = null,
                                    tint = if (isDark) style.highlightAccent else style.primaryDeep,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ورقة A4 قياسية (${pageW.toInt()} × ${pageH.toInt()} مم) — اضغط على أي خانة",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) style.highlightAccent else style.primaryDeep
                                )
                            }
                        }

                        // Physical LTR Paper Sheet Container (exact 210:297 ratio)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .widthIn(max = 254.dp)
                                    .fillMaxWidth(0.84f)
                                    .aspectRatio(pageAspect)
                                    .shadow(14.dp, RoundedCornerShape(10.dp))
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFEFFFE))
                                    .border(1.2.dp, style.primaryMid.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            ) {
                                val sheetWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                                val sheetHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                                // 1. Paper background, millimeter grid, rulers, margins & scan beam
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    if (showMeasurements) {
                                        // 10mm engineering grid lines
                                        val stepX = (10f / pageW) * w
                                        val stepY = (10f / pageH) * h
                                        var gx = stepX
                                        var colIdx = 1
                                        while (gx < w) {
                                            drawLine(
                                                color = style.primaryMid.copy(alpha = if (colIdx % 5 == 0) 0.14f else 0.06f),
                                                start = Offset(gx, 0f),
                                                end = Offset(gx, h),
                                                strokeWidth = if (colIdx % 5 == 0) 0.9.dp.toPx() else 0.5.dp.toPx()
                                            )
                                            gx += stepX
                                            colIdx++
                                        }
                                        var gy = stepY
                                        var rowIdx = 1
                                        while (gy < h) {
                                            drawLine(
                                                color = style.primaryMid.copy(alpha = if (rowIdx % 5 == 0) 0.14f else 0.06f),
                                                start = Offset(0f, gy),
                                                end = Offset(w, gy),
                                                strokeWidth = if (rowIdx % 5 == 0) 0.9.dp.toPx() else 0.5.dp.toPx()
                                            )
                                            gy += stepY
                                            rowIdx++
                                        }

                                        // Ruler ticks along top & left
                                        val rulerColor = style.primaryDeep.copy(alpha = 0.42f)
                                        for (mm in 0..pageW.toInt() step 5) {
                                            val rx = (mm / pageW) * w
                                            val len = when {
                                                mm % 50 == 0 -> 6.dp.toPx()
                                                mm % 10 == 0 -> 3.8.dp.toPx()
                                                else -> 2.dp.toPx()
                                            }
                                            drawLine(rulerColor, Offset(rx, 0f), Offset(rx, len), strokeWidth = 0.8.dp.toPx())
                                        }
                                        for (mm in 0..pageH.toInt() step 5) {
                                            val ry = (mm / pageH) * h
                                            val len = when {
                                                mm % 50 == 0 -> 6.dp.toPx()
                                                mm % 10 == 0 -> 3.8.dp.toPx()
                                                else -> 2.dp.toPx()
                                            }
                                            drawLine(rulerColor, Offset(0f, ry), Offset(len, ry), strokeWidth = 0.8.dp.toPx())
                                        }
                                    }

                                    // Safe margin dashed rectangle
                                    val mX = (SheetLayoutEngine.MARGIN_MM / pageW) * w
                                    val mY = (SheetLayoutEngine.MARGIN_MM / pageH) * h
                                    drawRoundRect(
                                        color = style.primaryBright.copy(alpha = 0.3f),
                                        topLeft = Offset(mX, mY),
                                        size = Size(w - 2 * mX, h - 2 * mY),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                        style = Stroke(
                                            width = 0.9.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                                        )
                                    )

                                    // Subtle ambient laser sweep behind slots
                                    val sy = liveScanY * h
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                style.primaryBright.copy(alpha = 0.08f),
                                                style.valueLight.copy(alpha = 0.14f),
                                                Color.Transparent
                                            ),
                                            startY = sy - 18.dp.toPx(),
                                            endY = sy + 18.dp.toPx()
                                        ),
                                        topLeft = Offset(0f, (sy - 18.dp.toPx()).coerceAtLeast(0f)),
                                        size = Size(w, 36.dp.toPx())
                                    )
                                }

                                // 2. Individually Interactive & Animated Slots positioned at exact physical mm!
                                currentSlots.forEachIndexed { idx, slot ->
                                    val isSelected = idx == selectedSlotIndex

                                    // Staggered slot drop-in progress
                                    val totalCount = currentSlots.size.coerceAtLeast(1)
                                    val slotStart = (idx.toFloat() / totalCount) * 0.58f
                                    val slotProgress = ((assemblyProgress.value - slotStart) / 0.42f).coerceIn(0f, 1f)

                                    val selectedScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.07f else 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        ),
                                        label = "slot_select_scale_$idx"
                                    )

                                    val leftPx = (slot.xMm / pageW) * sheetWidthPx
                                    val topPx = (slot.yMm / pageH) * sheetHeightPx
                                    val widthDp = maxWidth * (slot.widthMm / pageW)
                                    val heightDp = maxHeight * (slot.heightMm / pageH)

                                    val effectiveScale = (0.72f + 0.28f * slotProgress) * selectedScale
                                    val dropOffsetPx = ((1f - slotProgress) * -14f).roundToInt()

                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    x = leftPx.roundToInt(),
                                                    y = topPx.roundToInt() + dropOffsetPx
                                                )
                                            }
                                            .size(width = widthDp, height = heightDp)
                                            .zIndex(if (isSelected) 10f else 1f)
                                            .scale(effectiveScale)
                                            .alpha(slotProgress)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                selectedSlotIndex = idx
                                            }
                                            .testTag("blueprint_slot_$idx")
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawDocumentSlotArtwork(
                                                slot = slot,
                                                left = 0f,
                                                top = 0f,
                                                width = size.width,
                                                height = size.height,
                                                style = style,
                                                highlightStrength = if (isSelected) selectionGlow else 0f,
                                                isSelected = isSelected,
                                                showCutMarks = showMeasurements,
                                                detailed = true
                                            )
                                        }

                                        // Mini numeric index badge on top-right of slot
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) style.valueDark else style.primaryDeep.copy(alpha = 0.82f)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 0.5.dp)
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                color = if (isSelected) style.valueInk else Color.White,
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.Black,
                                                lineHeight = 9.sp
                                            )
                                        }

                                        // Live millimeter dimension label overlay when showMeasurements is ON
                                        if (showMeasurements && widthDp >= 34.dp) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 2.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (isSelected) {
                                                            style.primaryDeep.copy(alpha = 0.92f)
                                                        } else {
                                                            Color.Black.copy(alpha = 0.55f)
                                                        }
                                                    )
                                                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                            ) {
                                                Text(
                                                    text = "${slot.widthMm.roundToInt()}×${slot.heightMm.roundToInt()}",
                                                    color = if (isSelected) style.valueLight else Color.White,
                                                    fontSize = 6.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    lineHeight = 8.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // INTERACTIVE BLUEPRINT CONTROL PILLS (Cut Marks / Next Slot / Replay)
                // =========================================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BlueprintInteractiveControlPill(
                        icon = Icons.Default.ContentCut,
                        label = if (showMeasurements) "إخفاء المقاسات" else "إظهار المقاسات",
                        active = showMeasurements,
                        onClick = { showMeasurements = !showMeasurements },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("blueprint_toggle_measures")
                    )
                    BlueprintInteractiveControlPill(
                        icon = Icons.Default.SkipNext,
                        label = "الخانة التالية",
                        active = false,
                        onClick = {
                            if (currentSlots.isNotEmpty()) {
                                selectedSlotIndex = (selectedSlotIndex + 1) % currentSlots.size
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("blueprint_next_slot")
                    )
                    BlueprintInteractiveControlPill(
                        icon = Icons.Default.PlayArrow,
                        label = "محاكاة الترتيب",
                        active = false,
                        onClick = { replayKey++ },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("blueprint_replay_anim")
                    )
                }

                // =========================================================================
                // ANIMATED LIVE INSPECTOR CARD FOR THE TAPPED SLOT
                // =========================================================================
                AnimatedContent(
                    targetState = Pair(selectedSlotIndex, selectedSlot),
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 4 } + scaleIn(initialScale = 0.96f)) togetherWith
                            (fadeOut(tween(140)) + slideOutVertically(tween(160)) { -it / 4 } + scaleOut(targetScale = 0.96f))
                    },
                    label = "slot_inspector_card"
                ) { (idx, slot) ->
                    if (slot != null) {
                        val isPhoto = slot.entry.spec.category == DocumentCategory.PERSONAL_PHOTOS
                        val sideLabel = when {
                            isPhoto -> "صورة شخصية — نسخة #${slot.copyIndex + 1}"
                            slot.entry.twoSided && slot.sideIndex == 0 -> "الوجه الأمامي"
                            slot.entry.twoSided && slot.sideIndex == 1 -> "الوجه الخلفي (الظهر)"
                            slot.entry.repeatCount > 1 -> "نسخة #${slot.copyIndex + 1}"
                            else -> "وجه واحد"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(style.cardSurface)
                                .border(1.1.dp, style.primaryBright.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark))),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "#${idx + 1}",
                                        color = style.valueInk,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        lineHeight = 15.sp
                                    )
                                    Text(
                                        text = "من ${currentSlots.size}",
                                        color = style.valueInk.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp,
                                        lineHeight = 10.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = slot.entry.spec.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = style.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(style.primaryBright.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = sideLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isDark) style.highlightAccent else style.primaryDeep
                                        )
                                    }
                                    Text(
                                        text = "${formatMmValue(slot.widthMm)}×${formatMmValue(slot.heightMm)} مم",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = style.muted
                                    )
                                }
                                Text(
                                    text = "موقع الطباعة: X=${slot.xMm.roundToInt()} مم • Y=${slot.yMm.roundToInt()} مم",
                                    fontSize = 10.sp,
                                    color = style.muted
                                )
                            }
                        }
                    }
                }

                // Auto-fill target info strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(style.primaryBright.copy(alpha = 0.09f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = if (isDark) style.highlightAccent else style.primaryMid,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "التعبئة المحددة: $selectedMemberLabel",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = style.ink
                    )
                }

                // Bottom Primary Action Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .shadow(8.dp, RoundedCornerShape(15.dp))
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                        .bouncyClickable(pressedScale = 0.96f) { onApplyTemplate() }
                        .testTag("blueprint_apply_now_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesomeMotion,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تجهيز الورقة بهذا التخطيط الآن",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BlueprintInteractiveControlPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (active) {
                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                } else {
                    Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                }
            )
            .border(
                width = 1.dp,
                color = if (active) style.valueLight.copy(alpha = 0.65f) else style.cardBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .bouncyClickable(pressedScale = 0.93f) { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) style.valueLight else if (style.isDark) style.highlightAccent else style.primaryMid,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (active) Color.White else style.ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// =================================================================================================
// 3. REALISTIC VECTOR MINIATURE DOCUMENT ARTWORK RENDERER (Per Iraqi Document Spec & Side!)
// =================================================================================================
private fun DrawScope.drawDocumentSlotArtwork(
    slot: PlacedSlot,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    style: AppVisualStyle,
    highlightStrength: Float,
    isSelected: Boolean,
    showCutMarks: Boolean,
    detailed: Boolean
) {
    val specId = slot.entry.spec.id
    val isBack = slot.sideIndex == 1
    val corner = (if (slot.entry.spec.category == DocumentCategory.PERSONAL_PHOTOS) 2f else 3.5f).dp.toPx()
        .coerceAtMost(minOf(width, height) * 0.22f)

    // Subtle soft drop shadow under card/photo
    drawRoundRect(
        color = Color.Black.copy(alpha = if (isSelected) 0.20f else 0.09f),
        topLeft = Offset(left + 1.dp.toPx(), top + 1.4.dp.toPx()),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    when {
        slot.entry.spec.category == DocumentCategory.PERSONAL_PHOTOS -> {
            drawPersonalPhotoMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                style = style,
                copyIndex = slot.copyIndex,
                detailed = detailed
            )
        }
        specId == "national_id" -> {
            drawNationalIdMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                style = style,
                isBack = isBack,
                detailed = detailed
            )
        }
        specId == "residence_card" -> {
            drawResidenceCardMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                style = style,
                isBack = isBack
            )
        }
        specId == "ration_card" -> {
            drawRationCardMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner
            )
        }
        specId == "voter_card" -> {
            drawVoterCardMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                isBack = isBack
            )
        }
        specId == "iraqi_passport" -> {
            drawPassportMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                style = style
            )
        }
        else -> {
            drawGenericOfficialCardMiniature(
                left = left,
                top = top,
                width = width,
                height = height,
                corner = corner,
                style = style,
                isBack = isBack
            )
        }
    }

    // Subtle scan highlight sheen when beam passes over this slot
    if (highlightStrength > 0.02f && !isSelected) {
        drawRoundRect(
            color = style.valueLight.copy(alpha = 0.22f * highlightStrength),
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(corner, corner)
        )
    }

    // Selection glowing halo border
    if (isSelected) {
        drawRoundRect(
            color = style.valueDark.copy(alpha = 0.95f),
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 2.2.dp.toPx())
        )
        drawRoundRect(
            color = style.valueLight.copy(alpha = 0.20f * highlightStrength),
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(corner, corner)
        )
    }

    // Optional precision corner crop / cutting guide marks
    if (showCutMarks) {
        val markLen = minOf(width, height) * 0.16f
        val markColor = if (isSelected) style.valueDark else style.primaryMid.copy(alpha = 0.72f)
        val strokeW = if (isSelected) 1.5.dp.toPx() else 0.9.dp.toPx()
        val pad = 1.5.dp.toPx()
        // Top-left L
        drawLine(markColor, Offset(left - pad, top - pad), Offset(left - pad + markLen, top - pad), strokeW)
        drawLine(markColor, Offset(left - pad, top - pad), Offset(left - pad, top - pad + markLen), strokeW)
        // Top-right L
        drawLine(markColor, Offset(left + width + pad, top - pad), Offset(left + width + pad - markLen, top - pad), strokeW)
        drawLine(markColor, Offset(left + width + pad, top - pad), Offset(left + width + pad, top - pad + markLen), strokeW)
        // Bottom-left L
        drawLine(markColor, Offset(left - pad, top + height + pad), Offset(left - pad + markLen, top + height + pad), strokeW)
        drawLine(markColor, Offset(left - pad, top + height + pad), Offset(left - pad, top + height + pad - markLen), strokeW)
        // Bottom-right L
        drawLine(markColor, Offset(left + width + pad, top + height + pad), Offset(left + width + pad - markLen, top + height + pad), strokeW)
        drawLine(markColor, Offset(left + width + pad, top + height + pad), Offset(left + width + pad, top + height + pad - markLen), strokeW)
    }
}

private fun DrawScope.drawPersonalPhotoMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    style: AppVisualStyle,
    copyIndex: Int,
    detailed: Boolean
) {
    // White photo paper rim
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    val inset = (width * 0.08f).coerceIn(1f, 3.dp.toPx())
    val innerL = left + inset
    val innerT = top + inset
    val innerW = (width - inset * 2f).coerceAtLeast(2f)
    val innerH = (height - inset * 2f).coerceAtLeast(2f)

    // Studio sky-tint biometric background
    val bgTop = if (copyIndex % 2 == 0) Color(0xFFD8EFFB) else Color(0xFFDCEEE9)
    val bgBottom = if (copyIndex % 2 == 0) Color(0xFFB5DCF4) else Color(0xFFBCE1D6)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bgTop, bgBottom), startY = innerT, endY = innerT + innerH),
        topLeft = Offset(innerL, innerT),
        size = Size(innerW, innerH),
        cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f)
    )

    // Biometric head & shoulders silhouette
    val cx = innerL + innerW / 2f
    val headRadius = minOf(innerW * 0.23f, innerH * 0.19f)
    val headCenterY = innerT + innerH * 0.38f

    // Shoulders torso dome
    val shoulderW = innerW * 0.72f
    val shoulderH = innerH * 0.36f
    drawRoundRect(
        color = style.primaryDeep.copy(alpha = 0.85f),
        topLeft = Offset(cx - shoulderW / 2f, innerT + innerH - shoulderH),
        size = Size(shoulderW, shoulderH),
        cornerRadius = CornerRadius(shoulderW * 0.45f, shoulderW * 0.45f)
    )

    // White collar V-accent
    if (detailed && innerW > 18f) {
        val collar = Path().apply {
            moveTo(cx - innerW * 0.12f, innerT + innerH - shoulderH + 1f)
            lineTo(cx, innerT + innerH - shoulderH * 0.48f)
            lineTo(cx + innerW * 0.12f, innerT + innerH - shoulderH + 1f)
            close()
        }
        drawPath(collar, color = Color.White.copy(alpha = 0.9f))
    }

    // Neck + Head
    drawCircle(
        color = Color(0xFF2B4652),
        radius = headRadius,
        center = Offset(cx, headCenterY)
    )
    // Subtle light highlight on head for dimensional clarity
    drawCircle(
        color = Color.White.copy(alpha = 0.18f),
        radius = headRadius * 0.38f,
        center = Offset(cx - headRadius * 0.25f, headCenterY - headRadius * 0.25f)
    )

    // Crisp outer border
    drawRoundRect(
        color = style.primaryMid.copy(alpha = 0.55f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}

private fun DrawScope.drawNationalIdMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    style: AppVisualStyle,
    isBack: Boolean,
    detailed: Boolean
) {
    // Card base (authentic light mint-ivory Iraqi National ID card tone)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF3F9F5), Color(0xFFE0F1E7)),
            start = Offset(left, top),
            end = Offset(left + width, top + height)
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Official emerald header band
    val headerH = height * 0.21f
    drawRoundRect(
        color = Color(0xFF0E6A44),
        topLeft = Offset(left, top),
        size = Size(width, headerH),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Thin golden Iraqi coat-of-arms accent line
    drawRect(
        color = Color(0xFFD8A83A),
        topLeft = Offset(left, top + headerH - 1.2.dp.toPx()),
        size = Size(width, 1.4.dp.toPx())
    )

    if (!isBack) {
        // FRONT: Miniature portrait on right + golden smart chip on left + official text lines
        val photoW = width * 0.26f
        val photoH = height * 0.52f
        val photoX = left + width - photoW - width * 0.07f
        val photoY = top + headerH + height * 0.11f

        drawRoundRect(
            color = Color(0xFFCAE6EE),
            topLeft = Offset(photoX, photoY),
            size = Size(photoW, photoH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Tiny portrait silhouette inside card
        drawCircle(
            color = Color(0xFF1F3C46),
            radius = photoW * 0.23f,
            center = Offset(photoX + photoW / 2f, photoY + photoH * 0.38f)
        )
        drawRoundRect(
            color = Color(0xFF1F3C46),
            topLeft = Offset(photoX + photoW * 0.16f, photoY + photoH * 0.65f),
            size = Size(photoW * 0.68f, photoH * 0.35f),
            cornerRadius = CornerRadius(photoW * 0.3f, photoW * 0.3f)
        )

        // Golden EMV smart chip on left
        val chipW = width * 0.16f
        val chipH = height * 0.19f
        drawRoundRect(
            color = Color(0xFFDDA833),
            topLeft = Offset(left + width * 0.08f, top + headerH + height * 0.16f),
            size = Size(chipW, chipH),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
        )

        // Micro Arabic info lines in middle
        val lineX = left + width * 0.29f
        val lineW = width * 0.32f
        for (row in 0..2) {
            val ly = top + headerH + height * (0.19f + row * 0.15f)
            val wFactor = if (row == 0) 1f else if (row == 1) 0.78f else 0.6f
            drawRoundRect(
                color = Color(0xFF1B5B40).copy(alpha = if (row == 0) 0.72f else 0.42f),
                topLeft = Offset(lineX + lineW * (1f - wFactor), ly),
                size = Size(lineW * wFactor, (height * 0.065f).coerceAtLeast(1.3.dp.toPx())),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    } else {
        // BACK: QR matrix block + info lines + dark MRZ / barcode zone along bottom
        val qrSize = minOf(width * 0.22f, height * 0.34f)
        val qrX = left + width * 0.08f
        val qrY = top + headerH + height * 0.10f
        drawRoundRect(
            color = Color(0xFF1D352B).copy(alpha = 0.85f),
            topLeft = Offset(qrX, qrY),
            size = Size(qrSize, qrSize),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
        )
        if (detailed) {
            drawRect(
                color = Color.White,
                topLeft = Offset(qrX + qrSize * 0.25f, qrY + qrSize * 0.25f),
                size = Size(qrSize * 0.5f, qrSize * 0.5f)
            )
            drawRect(
                color = Color(0xFF1D352B),
                topLeft = Offset(qrX + qrSize * 0.37f, qrY + qrSize * 0.37f),
                size = Size(qrSize * 0.26f, qrSize * 0.26f)
            )
        }

        // Back text lines on right
        val textX = left + width * 0.38f
        val textW = width * 0.52f
        for (row in 0..1) {
            drawRoundRect(
                color = Color(0xFF285542).copy(alpha = 0.45f),
                topLeft = Offset(textX, top + headerH + height * (0.14f + row * 0.14f)),
                size = Size(textW * (if (row == 0) 1f else 0.72f), (height * 0.06f).coerceAtLeast(1.2.dp.toPx())),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }

        // Iconic 3-line MRZ machine readable strip at bottom
        val mrzTop = top + height * 0.66f
        drawRoundRect(
            color = Color(0xFF123326).copy(alpha = 0.12f),
            topLeft = Offset(left + width * 0.06f, mrzTop),
            size = Size(width * 0.88f, height * 0.25f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        for (bar in 0..2) {
            drawRect(
                color = Color(0xFF1A3A2D).copy(alpha = 0.65f),
                topLeft = Offset(left + width * 0.10f, mrzTop + height * (0.045f + bar * 0.07f)),
                size = Size(width * 0.80f, (height * 0.03f).coerceAtLeast(1f))
            )
        }
    }

    drawRoundRect(
        color = Color(0xFF0E6A44).copy(alpha = 0.72f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}

private fun DrawScope.drawResidenceCardMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    style: AppVisualStyle,
    isBack: Boolean
) {
    // Warm golden-amber Residence Card styling
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFFBF0), Color(0xFFFBEAC2)),
            start = Offset(left, top),
            end = Offset(left + width, top + height)
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    val headerH = height * 0.21f
    drawRoundRect(
        color = Color(0xFFC48B1B),
        topLeft = Offset(left, top),
        size = Size(width, headerH),
        cornerRadius = CornerRadius(corner, corner)
    )

    if (!isBack) {
        // Stamp emblem circle on left
        val stampR = minOf(width, height) * 0.16f
        drawCircle(
            color = Color(0xFFB37412).copy(alpha = 0.24f),
            radius = stampR,
            center = Offset(left + width * 0.22f, top + headerH + height * 0.38f)
        )
        drawCircle(
            color = Color(0xFFB37412).copy(alpha = 0.7f),
            radius = stampR,
            center = Offset(left + width * 0.22f, top + headerH + height * 0.38f),
            style = Stroke(width = 0.9.dp.toPx())
        )

        // Structured address field lines on right
        for (i in 0..3) {
            val wFactor = if (i == 0) 0.50f else if (i == 3) 0.34f else 0.44f
            drawRoundRect(
                color = Color(0xFF7B540E).copy(alpha = if (i == 0) 0.72f else 0.42f),
                topLeft = Offset(left + width * (0.92f - wFactor), top + headerH + height * (0.14f + i * 0.14f)),
                size = Size(width * wFactor, (height * 0.06f).coerceAtLeast(1.2.dp.toPx())),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    } else {
        // Back: official seal + notes table box
        drawRoundRect(
            color = Color(0xFF9C6D14).copy(alpha = 0.16f),
            topLeft = Offset(left + width * 0.08f, top + headerH + height * 0.12f),
            size = Size(width * 0.84f, height * 0.42f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = 0.8.dp.toPx())
        )
        for (i in 0..1) {
            drawRect(
                color = Color(0xFF7B540E).copy(alpha = 0.45f),
                topLeft = Offset(left + width * 0.14f, top + headerH + height * (0.24f + i * 0.16f)),
                size = Size(width * 0.72f, (height * 0.045f).coerceAtLeast(1f))
            )
        }
        // Bottom barcode bars
        val barCount = 10
        val barStartX = left + width * 0.15f
        val barSpan = width * 0.70f
        for (b in 0 until barCount) {
            drawRect(
                color = Color(0xFF5D4009).copy(alpha = 0.65f),
                topLeft = Offset(barStartX + (b.toFloat() / barCount) * barSpan, top + height * 0.79f),
                size = Size((barSpan / barCount) * if (b % 2 == 0) 0.55f else 0.35f, height * 0.12f)
            )
        }
    }

    drawRoundRect(
        color = Color(0xFFC48B1B).copy(alpha = 0.78f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}

private fun DrawScope.drawRationCardMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float
) {
    // Distinct Iraqi Ration Card teal-sage family table style
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF0FAF9), Color(0xFFD5F0ED)),
            start = Offset(left, top),
            end = Offset(left + width, top + height)
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    val headerH = height * 0.22f
    drawRoundRect(
        color = Color(0xFF0E7C7B),
        topLeft = Offset(left, top),
        size = Size(width, headerH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // 3x3 family table grid inside ration card
    val tableL = left + width * 0.08f
    val tableT = top + headerH + height * 0.10f
    val tableW = width * 0.84f
    val tableH = height * 0.58f
    drawRoundRect(
        color = Color(0xFF0E7C7B).copy(alpha = 0.55f),
        topLeft = Offset(tableL, tableT),
        size = Size(tableW, tableH),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
        style = Stroke(width = 0.8.dp.toPx())
    )
    for (r in 1..2) {
        val ry = tableT + (r / 3f) * tableH
        drawLine(
            color = Color(0xFF0E7C7B).copy(alpha = 0.4f),
            start = Offset(tableL, ry),
            end = Offset(tableL + tableW, ry),
            strokeWidth = 0.7.dp.toPx()
        )
    }
    for (c in 1..2) {
        val cx = tableL + (c / 3f) * tableW
        drawLine(
            color = Color(0xFF0E7C7B).copy(alpha = 0.4f),
            start = Offset(cx, tableT),
            end = Offset(cx, tableT + tableH),
            strokeWidth = 0.7.dp.toPx()
        )
    }

    drawRoundRect(
        color = Color(0xFF0E7C7B).copy(alpha = 0.8f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}

private fun DrawScope.drawVoterCardMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    isBack: Boolean
) {
    // Biometric Voter Card sapphire-indigo aesthetic
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF3F6FE), Color(0xFFDDE7FC)),
            start = Offset(left, top),
            end = Offset(left + width, top + height)
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    val headerH = height * 0.21f
    drawRoundRect(
        color = Color(0xFF284B9B),
        topLeft = Offset(left, top),
        size = Size(width, headerH),
        cornerRadius = CornerRadius(corner, corner)
    )

    if (!isBack) {
        // Portrait frame on right
        val photoW = width * 0.24f
        val photoH = height * 0.50f
        drawRoundRect(
            color = Color(0xFFBCCEF8),
            topLeft = Offset(left + width - photoW - width * 0.08f, top + headerH + height * 0.12f),
            size = Size(photoW, photoH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Concentric biometric fingerprint emblem on left
        val fpCenter = Offset(left + width * 0.20f, top + headerH + height * 0.36f)
        for (ring in 1..3) {
            drawCircle(
                color = Color(0xFF284B9B).copy(alpha = 0.55f),
                radius = minOf(width, height) * (0.045f * ring),
                center = fpCenter,
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
        // Data bars in center
        for (r in 0..2) {
            drawRoundRect(
                color = Color(0xFF284B9B).copy(alpha = 0.48f),
                topLeft = Offset(left + width * 0.36f, top + headerH + height * (0.18f + r * 0.15f)),
                size = Size(width * 0.26f, (height * 0.06f).coerceAtLeast(1.2.dp.toPx())),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    } else {
        // Back polling center barcode
        for (r in 0..1) {
            drawRect(
                color = Color(0xFF284B9B).copy(alpha = 0.42f),
                topLeft = Offset(left + width * 0.12f, top + headerH + height * (0.16f + r * 0.14f)),
                size = Size(width * 0.76f, (height * 0.055f).coerceAtLeast(1.1.dp.toPx()))
            )
        }
        drawRoundRect(
            color = Color(0xFF1F356E).copy(alpha = 0.65f),
            topLeft = Offset(left + width * 0.14f, top + height * 0.68f),
            size = Size(width * 0.72f, height * 0.18f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
        )
    }

    drawRoundRect(
        color = Color(0xFF284B9B).copy(alpha = 0.78f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}

private fun DrawScope.drawPassportMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    style: AppVisualStyle
) {
    // Deep royal-navy Iraqi passport bio-page with golden emblem + MRZ
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF15365F), Color(0xFF1F4E78), Color(0xFFEBF2F9)),
            startY = top,
            endY = top + height
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Upper passport cover/header with golden emblem
    drawCircle(
        color = Color(0xFFE5B94B),
        radius = width * 0.12f,
        center = Offset(left + width * 0.5f, top + height * 0.14f)
    )
    drawRect(
        color = Color(0xFFE5B94B).copy(alpha = 0.85f),
        topLeft = Offset(left + width * 0.24f, top + height * 0.25f),
        size = Size(width * 0.52f, (height * 0.03f).coerceAtLeast(1.2.dp.toPx()))
    )

    // Lower bio-data card section
    val bioTop = top + height * 0.36f
    val bioH = height * 0.58f
    drawRoundRect(
        color = Color(0xFFF6F9FC),
        topLeft = Offset(left + width * 0.06f, bioTop),
        size = Size(width * 0.88f, bioH),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )

    // Portrait photo inside passport bio page
    val pW = width * 0.28f
    val pH = bioH * 0.52f
    drawRoundRect(
        color = Color(0xFFC5DEF0),
        topLeft = Offset(left + width * 0.11f, bioTop + bioH * 0.09f),
        size = Size(pW, pH),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
    )
    drawCircle(
        color = Color(0xFF1D3549),
        radius = pW * 0.24f,
        center = Offset(left + width * 0.11f + pW / 2f, bioTop + bioH * 0.25f)
    )

    // Passport data rows on right
    for (r in 0..3) {
        drawRect(
            color = Color(0xFF1F4E78).copy(alpha = 0.5f),
            topLeft = Offset(left + width * 0.45f, bioTop + bioH * (0.12f + r * 0.12f)),
            size = Size(width * 0.42f, (height * 0.025f).coerceAtLeast(1f))
        )
    }

    // Iconic 2-line MRZ strip at bottom of passport page
    for (m in 0..1) {
        drawRect(
            color = Color(0xFF15365F).copy(alpha = 0.72f),
            topLeft = Offset(left + width * 0.11f, bioTop + bioH * (0.72f + m * 0.11f)),
            size = Size(width * 0.78f, (height * 0.028f).coerceAtLeast(1.1.dp.toPx()))
        )
    }

    drawRoundRect(
        color = Color(0xFF15365F),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawGenericOfficialCardMiniature(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    style: AppVisualStyle,
    isBack: Boolean
) {
    drawRoundRect(
        color = Color(0xFFF6F9F7),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )
    drawRoundRect(
        color = if (isBack) style.valueDark else style.primaryMid,
        topLeft = Offset(left, top),
        size = Size(width, height * 0.22f),
        cornerRadius = CornerRadius(corner, corner)
    )
    for (i in 0..2) {
        drawRoundRect(
            color = style.primaryDeep.copy(alpha = 0.35f),
            topLeft = Offset(left + width * 0.12f, top + height * (0.36f + i * 0.16f)),
            size = Size(width * 0.76f, (height * 0.07f).coerceAtLeast(1.2.dp.toPx())),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
    drawRoundRect(
        color = style.primaryMid.copy(alpha = 0.65f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 0.9.dp.toPx())
    )
}
