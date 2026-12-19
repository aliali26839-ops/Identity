package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalAppVisualStyle
import kotlinx.coroutines.delay

/**
 * Tactile spring-bouncy clickable modifier inspired by Canva & PicsArt interactive controls.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.93f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Staggered entrance animation (smooth fade + gentle upward slide + subtle pop) for cards and sections.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    delayPerItemMs: Int = 45,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index * delayPerItemMs).coerceAtMost(320).toLong())
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "stagger_alpha_$index"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 28f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_ty_$index"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_scale_$index"
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
            this.scaleX = scale
            this.scaleY = scale
        }
    ) {
        content()
    }
}

/**
 * Iconic Canva-style floating "+" creative action button that smoothly rotates 45° to "×"
 * with spring physics and a subtle breathing aura when idle.
 */
@Composable
fun StudioFloatingPlusFab(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_plus_rotation"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "fab_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (expanded) 1f else 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fab_pulse_scale"
    )

    Box(
        modifier = modifier
            .size(52.dp)
            .scale(pulseScale)
            .shadow(if (expanded) 14.dp else 10.dp, CircleShape)
            .clip(CircleShape)
            .background(
                if (expanded) {
                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                } else {
                    Brush.linearGradient(listOf(style.valueLight, style.valueDark))
                }
            )
            .border(
                width = 1.6.dp,
                color = if (expanded) style.valueLight else Color.White.copy(alpha = 0.8f),
                shape = CircleShape
            )
            .bouncyClickable(pressedScale = 0.88f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = if (expanded) "إغلاق قائمة الإضافة" else "إضافة مستمسك",
            tint = if (expanded) Color.White else style.valueInk,
            modifier = Modifier
                .size(27.dp)
                .rotate(rotation)
        )
    }
}

/**
 * Canva / PicsArt-inspired animated bottom dock tool button with icon motion,
 * animated active indicator dot, optional badge pill, and >= 48dp touch target.
 */
@Composable
fun AnimatedStudioDockTool(
    label: String,
    icon: ImageVector,
    isActive: Boolean = false,
    isDanger: Boolean = false,
    badgeText: String? = null,
    iconRotationDeg: Float = 0f,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val animatedRotation by animateFloatAsState(
        targetValue = iconRotationDeg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_rot_$label"
    )
    val iconPopScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_pop_$label"
    )
    val indicatorWidth by animateDpAsState(
        targetValue = if (isActive) 18.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_indicator_w_$label"
    )
    val iconBoxBg by animateColorAsState(
        targetValue = when {
            isDanger -> DangerRed.copy(alpha = if (style.isDark) 0.22f else 0.12f)
            isActive -> style.primaryBright.copy(alpha = if (style.isDark) 0.28f else 0.16f)
            else -> if (style.isDark) Color.White.copy(alpha = 0.07f) else style.primaryDeep.copy(alpha = 0.06f)
        },
        animationSpec = tween(220),
        label = "dock_bg_$label"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            isDanger -> DangerRed
            isActive -> if (style.isDark) style.valueLight else style.primaryDeep
            else -> style.ink.copy(alpha = 0.85f)
        },
        animationSpec = tween(220),
        label = "dock_tint_$label"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.90f, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBoxBg)
                    .border(
                        width = if (isActive) 1.2.dp else 0.8.dp,
                        color = when {
                            isDanger -> DangerRed.copy(alpha = 0.45f)
                            isActive -> style.primaryBright.copy(alpha = 0.7f)
                            else -> style.cardBorder.copy(alpha = 0.6f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(iconPopScale)
                        .rotate(animatedRotation)
                )
            }

            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                        .padding(horizontal = 4.dp, vertical = 0.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.valueInk,
                        maxLines = 1
                    )
                }
            }
        }

        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = when {
                isDanger -> DangerRed
                isActive -> if (style.isDark) style.valueLight else style.primaryDeep
                else -> style.muted
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        // Smooth sliding active pill indicator
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(CircleShape)
                .background(
                    if (isDanger) DangerRed else style.primaryBright
                )
        )
    }
}

/**
 * Modern unified creative top header bar adapting smoothly to the active user theme palette.
 */
@Composable
fun ModernCreativeHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    backTestTag: String = "subscreen_back_btn",
    trailingContent: @Composable () -> Unit = {}
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(style.barGradientStart, style.barGradientEnd)
                )
            )
            .border(1.dp, style.valueLight.copy(alpha = 0.42f), RoundedCornerShape(22.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .bouncyClickable(onClick = onBack)
                .testTag(backTestTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "رجوع",
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.valueLight.copy(alpha = 0.94f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        trailingContent()
    }
}

/**
 * Animated bouncy filter chip that scales and illuminates smoothly when selected.
 */
@Composable
fun AnimatedFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppVisualStyle.current
    val chipScale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chip_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) style.valueLight.copy(alpha = 0.85f) else style.cardBorder,
        animationSpec = tween(220),
        label = "chip_border"
    )

    Box(
        modifier = modifier
            .scale(chipScale)
            .shadow(if (isSelected) 6.dp else 0.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                } else {
                    Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                }
            )
            .border(if (isSelected) 1.3.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .widthIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else style.ink,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
            fontSize = 12.5.sp,
            maxLines = 1
        )
    }
}
