package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppVisualStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Kinetic Bento Card for the 4 main studio sections on the Home Screen.
 * Features:
 * - Press-reactive choreography: card compresses while the animated icon pops & tilts, border glows, and arrow glides.
 * - Ambient floating accent aura orb & staggered diagonal glass shimmer sweep.
 * - Pulsing live status badge dot and custom-animated feature icon matching each section's palette.
 */
@Composable
fun ModernBentoToolCard(
    title: String,
    subtitle: String,
    badgeText: String,
    iconType: HomeFeatureIconType,
    accentStart: Color,
    accentEnd: Color,
    isDark: Boolean,
    testTag: String,
    cardIndex: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val cardShape = RoundedCornerShape(24.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.945f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bento_card_scale_$cardIndex"
    )
    val iconPopScale by animateFloatAsState(
        targetValue = if (isPressed) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bento_icon_pop_$cardIndex"
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (isPressed) -6.5f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bento_icon_tilt_$cardIndex"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) {
            accentStart.copy(alpha = 0.85f)
        } else {
            if (isDark) accentStart.copy(alpha = 0.28f) else style.cardBorder
        },
        animationSpec = tween(220),
        label = "bento_border_color_$cardIndex"
    )
    val pressArrowNudge by animateDpAsState(
        targetValue = if (isPressed) (-4).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bento_arrow_nudge_$cardIndex"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "bento_ambient_$cardIndex")
    val auraFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800 + cardIndex * 380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bento_aura_float"
    )
    val shimmerSweep by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3600 + cardIndex * 420,
                delayMillis = 700 + cardIndex * 300,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "bento_shimmer_sweep"
    )
    val badgeDotPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200 + cardIndex * 180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bento_badge_dot"
    )
    val idleArrowSlide by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500 + cardIndex * 220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bento_idle_arrow"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .shadow(
                elevation = if (isPressed) 14.dp else if (isDark) 7.dp else 10.dp,
                shape = cardShape,
                ambientColor = accentStart.copy(alpha = 0.25f),
                spotColor = accentEnd.copy(alpha = 0.28f)
            )
            .clip(cardShape)
            .background(style.cardSurface)
            .border(
                width = if (isPressed) 1.7.dp else 1.1.dp,
                color = borderColor,
                shape = cardShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        // Ambient Floating Radial Glow Aura + Diagonal Glass Shimmer Reflection
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val auraCenter = Offset(
                x = w * (0.76f - auraFloat * 0.10f),
                y = h * (0.20f + auraFloat * 0.12f)
            )
            val auraRadius = w * (0.68f + if (isPressed) 0.16f else 0f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentStart.copy(alpha = if (isPressed) 0.24f else if (isDark) 0.18f else 0.13f),
                        accentEnd.copy(alpha = if (isDark) 0.06f else 0.04f),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = auraRadius
                ),
                center = auraCenter,
                radius = auraRadius
            )

            // Secondary soft corner accent tint at bottom-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentEnd.copy(alpha = if (isDark) 0.12f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.12f, h * 0.92f),
                    radius = w * 0.52f
                ),
                center = Offset(w * 0.12f, h * 0.92f),
                radius = w * 0.52f
            )

            // Subtle periodic diagonal specular glass sheen sweeping across the card
            if (shimmerSweep in -0.35f..1.45f) {
                val bandX = shimmerSweep * w
                val bandW = w * 0.34f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.07f else 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(bandX - bandW, 0f),
                        end = Offset(bandX + bandW, h)
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Animated Jewel Feature Icon + Pulsing Live Badge Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                HomeFeatureVisualIcon(
                    iconType = iconType,
                    isPrimary = false,
                    accentStart = accentStart,
                    accentEnd = accentEnd,
                    isPressed = isPressed,
                    phaseOffset = cardIndex,
                    iconSize = 56.dp,
                    modifier = Modifier
                        .scale(iconPopScale)
                        .rotate(iconTilt)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentStart.copy(alpha = if (isDark) 0.24f else 0.13f))
                        .border(
                            width = 0.8.dp,
                            color = accentStart.copy(alpha = if (isDark) 0.45f else 0.28f),
                            shape = RoundedCornerShape(11.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .scale(badgeDotPulse)
                            .clip(CircleShape)
                            .background(if (isDark) Color.White else accentEnd)
                    )
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else accentEnd,
                        maxLines = 1
                    )
                }
            }

            // Middle: Crisp Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = style.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom Interactive Action Bar with Animated Gliding Arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentStart.copy(alpha = if (isPressed) 0.20f else if (isDark) 0.12f else 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فتح الأداة",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White.copy(alpha = 0.92f) else accentEnd
                )
                Box(
                    modifier = Modifier
                        .offset(x = idleArrowSlide.dp + pressArrowNudge)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(accentStart, accentEnd))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

/**
 * Full-Width Interactive Action Card (used for «التصنيفات والمقاسات الرسمية»)
 * with animated millimeter ruler edge strip, press-reactive icon tilt/pop, and gliding arrow.
 */
@Composable
fun HomeActionCard(
    title: String,
    subtitle: String,
    iconType: HomeFeatureIconType,
    isPrimary: Boolean,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val cardShape = RoundedCornerShape(24.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "action_card_scale"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isPressed) 1.11f else 1f,
        animationSpec = spring(
            dampingRatio = 0.45f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "action_icon_scale"
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (isPressed) -5.5f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "action_icon_tilt"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) {
            style.valueDark.copy(alpha = 0.85f)
        } else if (isPrimary) {
            style.valueLight.copy(alpha = 0.65f)
        } else {
            style.cardBorder
        },
        animationSpec = tween(200),
        label = "action_card_border"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "action_card_motion")
    val rulerSlide by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "action_ruler_slide"
    )
    val arrowNudge by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "action_arrow_nudge"
    )

    val bgModifier = if (isPrimary) {
        Modifier
            .shadow(12.dp, cardShape)
            .clip(cardShape)
            .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
            .border(1.5.dp, borderColor, cardShape)
    } else {
        Modifier
            .shadow(if (isPressed) 14.dp else if (isDark) 7.dp else 10.dp, cardShape)
            .clip(cardShape)
            .background(style.cardSurface)
            .border(if (isPressed) 1.7.dp else 1.2.dp, borderColor, cardShape)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .then(bgModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        // Ambient aura + live miniature millimeter ruler strip etched along the bottom edge
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.primaryBright.copy(alpha = if (isPressed) 0.22f else 0.11f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * 0.45f),
                    radius = w * 0.45f
                ),
                center = Offset(w * 0.85f, h * 0.45f),
                radius = w * 0.45f
            )

            // Subtle live millimeter ruler ticks at bottom edge
            val tickBaseY = h
            val tickCount = 32
            for (i in 1 until tickCount) {
                val tx = (i.toFloat() / tickCount) * w
                val isMajor = i % 4 == 0
                val tickH = if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                val distToMarker = abs((tx / w) - rulerSlide)
                val glowAlpha = (1f - distToMarker * 6f).coerceIn(0f, 1f)
                val tickColor = if (glowAlpha > 0.15f) {
                    style.valueDark.copy(alpha = 0.28f + glowAlpha * 0.65f)
                } else {
                    style.primaryMid.copy(alpha = if (isDark) 0.20f else 0.13f)
                }
                drawLine(
                    color = tickColor,
                    start = Offset(tx, tickBaseY),
                    end = Offset(tx, tickBaseY - tickH),
                    strokeWidth = if (isMajor) 1.2.dp.toPx() else 0.8.dp.toPx()
                )
            }

            // Glowing sliding caliper dot along bottom ruler
            val markerX = rulerSlide * w
            drawCircle(
                color = style.valueDark.copy(alpha = 0.85f),
                radius = 2.6.dp.toPx(),
                center = Offset(markerX, h - 8.dp.toPx())
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HomeFeatureVisualIcon(
                iconType = iconType,
                isPrimary = isPrimary,
                accentStart = style.barGradientStart,
                accentEnd = style.barGradientEnd,
                isPressed = isPressed,
                phaseOffset = 4,
                iconSize = 58.dp,
                modifier = Modifier
                    .scale(iconScale)
                    .rotate(iconTilt)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPrimary) Color.White else style.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 16.sp,
                    color = if (isPrimary) Color.White.copy(alpha = 0.90f) else style.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = arrowNudge.dp)
                    .size(38.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(style.barGradientStart, style.barGradientEnd)
                        )
                    )
                    .border(1.dp, style.valueLight.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Custom-drawn, genuinely animated vector feature icons for every Home Screen section.
 * Each icon renders its own vivid accent jewel tile + signature kinetic micro-animation:
 * - PERSONAL_PHOTO_REPEATER: 4 biometric photos popping in wave sequence + diagonal flash sheen
 * - PHOTO_RETOUCH_STUDIO: Live gliding before/after magic retouch beam + twinkling studio stars
 * - FAMILY_DIGITAL_VAULT: Breathing folder card peek + bobbing family silhouettes + pulsing lock orb
 * - READY_TEMPLATES: Snapping mini A4 document slots + pulsing checkmark ripple halo
 * - OFFICIAL_DIMENSIONS_RULER: Breathing ID card + sliding golden ruler with scanning caliper needle
 */
@Composable
fun HomeFeatureVisualIcon(
    iconType: HomeFeatureIconType,
    isPrimary: Boolean,
    accentStart: Color? = null,
    accentEnd: Color? = null,
    isPressed: Boolean = false,
    phaseOffset: Int = 0,
    iconSize: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current

    val startCol = accentStart ?: if (isPrimary) style.valueLight else style.barGradientStart
    val endCol = accentEnd ?: if (isPrimary) style.valueDark else style.barGradientEnd

    val borderColor = if (isPressed) {
        Color.White
    } else if (isPrimary) {
        Color.White.copy(alpha = 0.75f)
    } else {
        Color.White.copy(alpha = 0.68f)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "icon_kinetic_${iconType.name}")

    // Continuous 0..1 cycle for wave/scan animations
    val cycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600 + phaseOffset * 260, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "icon_cycle"
    )
    // Smooth back-and-forth oscillation 0..1..0 for breathing, beams, and sliders
    val swing by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900 + phaseOffset * 210, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_swing"
    )
    // Fast sparkle/pulse wave
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250 + phaseOffset * 140, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )

    val tileShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .size(iconSize)
            .shadow(
                elevation = if (isPressed) 12.dp else 8.dp,
                shape = tileShape,
                ambientColor = startCol.copy(alpha = 0.45f),
                spotColor = endCol.copy(alpha = 0.55f)
            )
            .clip(tileShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(startCol, endCol),
                    start = Offset(0f, 0f),
                    end = Offset(160f, 160f)
                )
            )
            .border(1.5.dp, borderColor, tileShape),
        contentAlignment = Alignment.Center
    ) {
        // Top-left glossy glass dome reflection on the icon tile
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.16f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.22f, size.height * 0.16f),
                radius = size.width * 0.65f
            )
        }

        Canvas(modifier = Modifier.size(iconSize * 0.72f)) {
            val w = size.width
            val h = size.height
            val fgMain = if (isPrimary) style.valueInk else Color.White
            val fgAccent = if (isPrimary) style.primaryDeep else style.valueLight

            when (iconType) {
                HomeFeatureIconType.CREATE_DOCUMENT_SHEET -> {
                    val sheetW = w * 0.68f
                    val sheetH = h * 0.86f
                    val sheetLeft = w * 0.08f
                    val sheetTop = h * 0.07f - swing * 1.5.dp.toPx()

                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(sheetLeft, sheetTop),
                        size = Size(sheetW, sheetH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    val cardW = sheetW * 0.76f
                    val cardH = sheetH * 0.28f
                    val cardLeft = sheetLeft + (sheetW - cardW) / 2f
                    drawRoundRect(
                        color = style.primaryMid.copy(alpha = 0.85f),
                        topLeft = Offset(cardLeft, sheetTop + sheetH * 0.14f),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                    )
                    drawRoundRect(
                        color = style.valueDark.copy(alpha = 0.9f),
                        topLeft = Offset(cardLeft, sheetTop + sheetH * 0.50f),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                    )

                    val badgeCenter = Offset(w * 0.77f, h * 0.74f)
                    val badgeRadius = w * (0.20f + pulse * 0.03f)
                    drawCircle(color = style.valueDark, radius = badgeRadius, center = badgeCenter)
                    drawCircle(
                        color = Color.White,
                        radius = badgeRadius,
                        center = badgeCenter,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    val arm = badgeRadius * 0.50f
                    drawLine(
                        color = style.valueInk,
                        start = Offset(badgeCenter.x - arm, badgeCenter.y),
                        end = Offset(badgeCenter.x + arm, badgeCenter.y),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = style.valueInk,
                        start = Offset(badgeCenter.x, badgeCenter.y - arm),
                        end = Offset(badgeCenter.x, badgeCenter.y + arm),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // -------------------------------------------------------------------------
                // 1. صور المعاملات: 4 Biometric Photos Popping Sequentially + Studio Flash
                // -------------------------------------------------------------------------
                HomeFeatureIconType.PERSONAL_PHOTO_REPEATER -> {
                    val gap = w * 0.09f
                    val cellW = (w * 0.84f - gap) / 2f
                    val cellH = (h * 0.88f - gap) / 2f
                    val startX = (w - (cellW * 2f + gap)) / 2f
                    val startY = (h - (cellH * 2f + gap)) / 2f

                    val activeFloat = cycle * 4f
                    var cellIdx = 0
                    for (r in 0..1) {
                        for (c in 0..1) {
                            val dist = minOf(
                                abs(activeFloat - cellIdx),
                                abs(activeFloat - (cellIdx + 4f)),
                                abs(activeFloat - (cellIdx - 4f))
                            )
                            val popBoost = (1f - dist * 1.15f).coerceIn(0f, 1f)
                            val cellScale = 0.94f + popBoost * 0.13f

                            val cx = startX + c * (cellW + gap)
                            val cy = startY + r * (cellH + gap)
                            val center = Offset(cx + cellW / 2f, cy + cellH / 2f)

                            withTransform({
                                scale(cellScale, cellScale, pivot = center)
                            }) {
                                drawRoundRect(
                                    color = Color.White,
                                    topLeft = Offset(cx, cy),
                                    size = Size(cellW, cellH),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                                val pad = 1.4.dp.toPx()
                                val bgCol = if (popBoost > 0.35f) Color(0xFFFFF4CC) else Color(0xFFD9EEFF)
                                drawRoundRect(
                                    color = bgCol,
                                    topLeft = Offset(cx + pad, cy + pad),
                                    size = Size(cellW - pad * 2f, cellH - pad * 2f),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                                // Crisp biometric silhouette
                                val silColor = endCol
                                drawCircle(
                                    color = silColor,
                                    radius = cellW * 0.21f,
                                    center = Offset(cx + cellW / 2f, cy + cellH * 0.38f)
                                )
                                val shW = cellW * 0.64f
                                val shH = cellH * 0.30f
                                drawRoundRect(
                                    color = silColor,
                                    topLeft = Offset(cx + (cellW - shW) / 2f, cy + cellH * 0.63f),
                                    size = Size(shW, shH),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                                // Golden active flash border on popping copy
                                if (popBoost > 0.25f) {
                                    drawRoundRect(
                                        color = style.valueLight.copy(alpha = popBoost * 0.95f),
                                        topLeft = Offset(cx, cy),
                                        size = Size(cellW, cellH),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                        style = Stroke(width = 1.2.dp.toPx())
                                    )
                                }
                            }
                            cellIdx++
                        }
                    }
                }

                // -------------------------------------------------------------------------
                // 2. استوديو التصفية: Magic Vertical Retouch Beam + Twinkling HD Stars
                // -------------------------------------------------------------------------
                HomeFeatureIconType.PHOTO_RETOUCH_STUDIO -> {
                    val frameW = w * 0.74f
                    val frameH = h * 0.86f
                    val frameX = (w - frameW) / 2f - w * 0.03f
                    val frameY = (h - frameH) / 2f + h * 0.02f

                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(frameX, frameY),
                        size = Size(frameW, frameH),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )

                    val pad = 2.dp.toPx()
                    val innerL = frameX + pad
                    val innerT = frameY + pad
                    val innerW = frameW - pad * 2f
                    val innerH = frameH - pad * 2f

                    // Base soft lilac-tint background
                    drawRoundRect(
                        color = Color(0xFFF3E8FF),
                        topLeft = Offset(innerL, innerT),
                        size = Size(innerW, innerH),
                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())
                    )

                    // Gliding before/after brightened studio zone
                    val beamX = innerL + innerW * (0.14f + swing * 0.72f)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFFFFF).copy(alpha = 0.82f), Color(0xFFDCF2FF)),
                            startX = innerL,
                            endX = beamX
                        ),
                        topLeft = Offset(innerL, innerT),
                        size = Size((beamX - innerL).coerceAtLeast(1f), innerH),
                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())
                    )

                    // Portrait Head & Shoulders
                    val pCx = innerL + innerW * 0.5f
                    drawCircle(
                        color = endCol,
                        radius = w * 0.135f,
                        center = Offset(pCx, innerT + innerH * 0.34f)
                    )
                    val shW = innerW * 0.74f
                    val shH = innerH * 0.36f
                    drawRoundRect(
                        color = endCol,
                        topLeft = Offset(pCx - shW / 2f, innerT + innerH - shH),
                        size = Size(shW, shH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Glowing Magic Retouch Scan Line sweeping horizontally across the face
                    drawLine(
                        color = style.valueLight,
                        start = Offset(beamX, innerT + 1.dp.toPx()),
                        end = Offset(beamX, innerT + innerH - 1.dp.toPx()),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Twinkling 4-point Golden Sparkle Star at Top-Right
                    val star1C = Offset(w * 0.84f, h * 0.20f)
                    val star1R = w * (0.13f + pulse * 0.055f)
                    drawCircle(
                        color = style.valueLight.copy(alpha = 0.28f + pulse * 0.25f),
                        radius = star1R * 1.25f,
                        center = star1C
                    )
                    drawFourPointStar(
                        center = star1C,
                        outerRadius = star1R,
                        innerRadius = star1R * 0.32f,
                        color = Color.White
                    )

                    // Second micro twinkling star oscillating opposite phase
                    val star2C = Offset(w * 0.14f, h * 0.22f)
                    val star2R = w * (0.06f + (1f - pulse) * 0.045f)
                    drawFourPointStar(
                        center = star2C,
                        outerRadius = star2R,
                        innerRadius = star2R * 0.32f,
                        color = style.valueLight
                    )
                }

                // -------------------------------------------------------------------------
                // 3. الحافظة الرقمية: Breathing Folder Card Peek + Bobbing Family + Shield Pulse
                // -------------------------------------------------------------------------
                HomeFeatureIconType.FAMILY_DIGITAL_VAULT -> {
                    val peekOffset = swing * 3.2.dp.toPx()

                    // Back folder tab
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.75f),
                        topLeft = Offset(w * 0.08f, h * 0.14f),
                        size = Size(w * 0.40f, h * 0.20f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Inner encrypted ID card gently peeking up out of folder!
                    drawRoundRect(
                        color = style.valueLight,
                        topLeft = Offset(w * 0.18f, h * 0.19f - peekOffset),
                        size = Size(w * 0.66f, h * 0.28f),
                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())
                    )
                    drawRect(
                        color = endCol.copy(alpha = 0.55f),
                        topLeft = Offset(w * 0.26f, h * 0.25f - peekOffset),
                        size = Size(w * 0.32f, 2.dp.toPx())
                    )

                    // Front glossy folder pocket
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.97f),
                        topLeft = Offset(w * 0.06f, h * 0.27f),
                        size = Size(w * 0.88f, h * 0.64f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Staggered gently bobbing 3-person family silhouettes
                    val b1 = sin(cycle * 2f * PI.toFloat()) * 1.2.dp.toPx()
                    val b2 = sin((cycle + 0.33f) * 2f * PI.toFloat()) * 1.2.dp.toPx()
                    val b3 = sin((cycle + 0.66f) * 2f * PI.toFloat()) * 1.2.dp.toPx()

                    val p1X = w * 0.27f
                    drawCircle(color = endCol, radius = w * 0.082f, center = Offset(p1X, h * 0.47f + b1))
                    drawRoundRect(
                        color = endCol,
                        topLeft = Offset(p1X - w * 0.12f, h * 0.58f + b1 * 0.5f),
                        size = Size(w * 0.24f, h * 0.22f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    val p2X = w * 0.73f
                    drawCircle(color = startCol, radius = w * 0.082f, center = Offset(p2X, h * 0.47f + b2))
                    drawRoundRect(
                        color = startCol,
                        topLeft = Offset(p2X - w * 0.12f, h * 0.58f + b2 * 0.5f),
                        size = Size(w * 0.24f, h * 0.22f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    val childX = w * 0.50f
                    drawCircle(color = style.primaryDeep, radius = w * 0.075f, center = Offset(childX, h * 0.54f + b3))
                    drawRoundRect(
                        color = style.primaryDeep,
                        topLeft = Offset(childX - w * 0.115f, h * 0.64f + b3 * 0.5f),
                        size = Size(w * 0.23f, h * 0.20f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Pulsing Security Verified Orb on top-right of folder
                    val secC = Offset(w * 0.85f, h * 0.26f)
                    drawCircle(
                        color = Color(0xFF10B981).copy(alpha = 0.28f * (1f - pulse)),
                        radius = w * (0.12f + pulse * 0.08f),
                        center = secC
                    )
                    drawCircle(color = Color(0xFF10B981), radius = w * 0.095f, center = secC)
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.095f,
                        center = secC,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // -------------------------------------------------------------------------
                // 4. قوالب جاهزة: Snapping Mini A4 Slots + Pulsing Checkmark Halo Ring
                // -------------------------------------------------------------------------
                HomeFeatureIconType.READY_TEMPLATES -> {
                    val sheetLeft = w * 0.09f
                    val sheetTop = h * 0.06f
                    val sheetW = w * 0.74f
                    val sheetH = h * 0.88f

                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(sheetLeft, sheetTop),
                        size = Size(sheetW, sheetH),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )

                    val innerPad = sheetW * 0.11f
                    val slotW = (sheetW - innerPad * 2.6f) / 2f
                    val slotH = sheetH * 0.21f

                    // Gentle horizontal snap choreography on slots
                    val slideAmt = (1f - swing) * 1.6.dp.toPx()

                    drawRoundRect(
                        color = endCol,
                        topLeft = Offset(sheetLeft + innerPad - slideAmt * 0.5f, sheetTop + sheetH * 0.11f),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = startCol,
                        topLeft = Offset(sheetLeft + innerPad * 1.6f + slotW + slideAmt * 0.5f, sheetTop + sheetH * 0.11f),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    drawRoundRect(
                        color = style.valueDark,
                        topLeft = Offset(sheetLeft + innerPad + slideAmt * 0.5f, sheetTop + sheetH * 0.40f),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = style.valueLight,
                        topLeft = Offset(sheetLeft + innerPad * 1.6f + slotW - slideAmt * 0.5f, sheetTop + sheetH * 0.40f),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    drawRoundRect(
                        color = startCol.copy(alpha = 0.78f),
                        topLeft = Offset(sheetLeft + innerPad, sheetTop + sheetH * 0.68f),
                        size = Size(sheetW - innerPad * 2f, slotH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Pulsing Checkmark Badge with expanding ripple ring
                    val badgeCenter = Offset(w * 0.79f, h * 0.76f)
                    val badgeR = w * (0.185f + pulse * 0.025f)
                    drawCircle(
                        color = style.valueLight.copy(alpha = (1f - pulse) * 0.55f),
                        radius = badgeR + pulse * 5.dp.toPx(),
                        center = badgeCenter,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    drawCircle(color = style.valueDark, radius = badgeR, center = badgeCenter)
                    drawCircle(
                        color = Color.White,
                        radius = badgeR,
                        center = badgeCenter,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    val checkPath = Path().apply {
                        moveTo(badgeCenter.x - badgeR * 0.44f, badgeCenter.y + badgeR * 0.02f)
                        lineTo(badgeCenter.x - badgeR * 0.10f, badgeCenter.y + badgeR * 0.36f)
                        lineTo(badgeCenter.x + badgeR * 0.46f, badgeCenter.y - badgeR * 0.30f)
                    }
                    drawPath(
                        path = checkPath,
                        color = style.valueInk,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // -------------------------------------------------------------------------
                // 5. التصنيفات والمقاسات الرسمية: Breathing ID Card + Sliding Millimeter Caliper
                // -------------------------------------------------------------------------
                HomeFeatureIconType.OFFICIAL_DIMENSIONS_RULER -> {
                    val cardFloatY = -swing * 2.2.dp.toPx()
                    val cardLeft = w * 0.14f
                    val cardTop = h * 0.10f + cardFloatY
                    val cardW = w * 0.74f
                    val cardH = h * 0.48f

                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(cardLeft, cardTop),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = style.primaryDeep,
                        topLeft = Offset(cardLeft + cardW * 0.10f, cardTop + cardH * 0.20f),
                        size = Size(cardW * 0.26f, cardH * 0.60f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawLine(
                        color = style.primaryMid,
                        start = Offset(cardLeft + cardW * 0.44f, cardTop + cardH * 0.35f),
                        end = Offset(cardLeft + cardW * 0.88f, cardTop + cardH * 0.35f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = style.primaryBright,
                        start = Offset(cardLeft + cardW * 0.44f, cardTop + cardH * 0.64f),
                        end = Offset(cardLeft + cardW * 0.76f, cardTop + cardH * 0.64f),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Golden Millimeter Ruler with Animated Scanning Precision Needle!
                    val rulerTop = h * 0.69f
                    val rulerH = h * 0.24f
                    val rulerL = w * 0.05f
                    val rulerW = w * 0.90f
                    drawRoundRect(
                        color = style.valueLight,
                        topLeft = Offset(rulerL, rulerTop),
                        size = Size(rulerW, rulerH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        color = style.valueInk.copy(alpha = 0.55f),
                        topLeft = Offset(rulerL, rulerTop),
                        size = Size(rulerW, rulerH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    val tickCount = 9
                    val startTickX = w * 0.12f
                    val endTickX = w * 0.88f
                    val step = (endTickX - startTickX) / (tickCount - 1)
                    for (i in 0 until tickCount) {
                        val tx = startTickX + i * step
                        val tickLen = if (i % 2 == 0) rulerH * 0.64f else rulerH * 0.36f
                        drawLine(
                            color = style.valueInk,
                            start = Offset(tx, rulerTop),
                            end = Offset(tx, rulerTop + tickLen),
                            strokeWidth = 1.3.dp.toPx()
                        )
                    }

                    // Animated glowing precision caliper marker gliding smoothly along the ruler!
                    val needleX = startTickX + swing * (endTickX - startTickX)
                    drawLine(
                        color = Color(0xFFDC2626),
                        start = Offset(needleX, rulerTop - 2.5.dp.toPx()),
                        end = Offset(needleX, rulerTop + rulerH + 1.5.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.2.dp.toPx(),
                        center = Offset(needleX, rulerTop - 2.5.dp.toPx())
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * 45.0 - 90.0) * (PI / 180.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
