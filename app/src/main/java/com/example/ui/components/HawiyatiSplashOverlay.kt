package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Exact brand palette synced to the Smart ID Card app icon (#0C3026)
private val SplashJewelBg = Color(0xFF0C3026)
private val SplashJewelDeep = Color(0xFF051611)
private val SplashJewelMid = Color(0xFF103D30)
private val SplashEmeraldDark = Color(0xFF059669)
private val SplashEmeraldBright = Color(0xFF10B981)
private val SplashMintGlow = Color(0xFF6EE7B7)
private val SplashGoldDeep = Color(0xFFD97706)
private val SplashGoldBright = Color(0xFFF59E0B)
private val SplashChampagneGold = Color(0xFFFDE68A)
private val SplashPearlWhite = Color(0xFFF4FFF9)

/**
 * Reusable living animated emblem badge for «هويتي» (used in Home header & Auth Finale).
 * Features exact seamless `#0C3026` jewel backdrop, breathing emerald-gold rim, sweeping
 * diagonal liquid-gold glass sheen, and optional subtle 3D gyro hover tilt.
 */
@Composable
fun AnimatedHawiyatiIconBadge(
    size: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.6.dp,
    shadowElevation: Dp = 10.dp,
    enableFloat3D: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "hawiyati_badge_motion")
    val sheenProgress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "badge_sheen"
    )
    val rimPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_rim_pulse"
    )
    val gyroPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "badge_gyro"
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (enableFloat3D) {
                    rotationY = sin(gyroPhase) * 8f
                    rotationX = cos(gyroPhase) * 5f
                    translationY = sin(gyroPhase) * 4.dp.toPx()
                    cameraDistance = 12f * density
                }
            }
            .shadow(shadowElevation, shape)
            .clip(shape)
            .background(SplashJewelBg)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SplashMintGlow.copy(alpha = 0.85f * rimPulse),
                        SplashGoldBright.copy(alpha = 0.92f),
                        SplashChampagneGold.copy(alpha = 0.85f * rimPulse)
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_hawiyati_logo),
            contentDescription = "شعار هويتي",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Diagonal holographic glass sheen sweeping across the icon
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (sheenProgress in -0.25f..1.35f) {
                val sheenX = this.size.width * sheenProgress
                val bandW = this.size.width * 0.42f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.24f),
                            SplashChampagneGold.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(sheenX - bandW, 0f),
                        end = Offset(sheenX + bandW * 0.65f, this.size.height)
                    )
                )
            }
        }
    }
}

/**
 * Full-screen kinetic launch animation for «هويتي» tailored to the new Smart Digital ID Card icon:
 * 1. Precision A4 millimeter blueprint grid & jewel aurora atmosphere emerge.
 * 2. Frosted-emerald 3D Smart ID Card flies & flips into focus while 4 luminous liquid-gold
 *    viewfinder corner brackets snap inward to lock onto the card.
 * 3. Every internal part of the ID card animates in staggered sequence:
 *    - Right: Biometric portrait frame pops open + glowing human silhouette glides in with
 *      micro facial alignment ticks.
 *    - Left-Top: Brushed-gold EMV smart microchip drops in with a 3D flip.
 *    - Left-Bottom: 3 crisp white & mint official data bars sweep open one by one.
 * 4. A luminous emerald-gold holographic laser beam sweeps cleanly top-to-bottom across the card,
 *    triggering dual expanding shockwave rings as the crisp 3D `ic_hawiyati_logo` emblem blooms
 *    seamlessly with live 3D gyro float, diagonal glass sheen, and counter-rotating orbital rings.
 * 5. «هويتي» wordmark springs in with traveling metallic highlight, orbiting diamond stars,
 *    colliding divider beams, and 3 staggered flying feature pills.
 */
@Composable
fun HawiyatiSplashOverlay(
    onFinished: () -> Unit
) {
    // --- Stage 1: 3D Smart ID Card Frame & 4 Golden Viewfinder Brackets ---
    val gridAlpha = remember { Animatable(0f) }
    val cardFlyProgress = remember { Animatable(0f) }
    val bracketLock = remember { Animatable(0f) }

    // --- Stage 2: Internal ID Card Elements ---
    val portraitFramePop = remember { Animatable(0f) }
    val silhouetteRise = remember { Animatable(0f) }
    val chipFlipPop = remember { Animatable(0f) }
    val dataBar1 = remember { Animatable(0f) }
    val dataBar2 = remember { Animatable(0f) }
    val dataBar3 = remember { Animatable(0f) }

    // --- Stage 3: Holographic Laser Sweep & Seamless Reveal of 3D Icon ---
    val laserProgress = remember { Animatable(-0.18f) }
    val shockwave1 = remember { Animatable(0f) }
    val shockwave2 = remember { Animatable(0f) }
    val emblemReveal = remember { Animatable(0f) }
    val emblemSheen = remember { Animatable(-0.55f) }

    // --- Stage 4: Brand Wordmark & Feature Pills ---
    val titleScale = remember { Animatable(0.42f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(38f) }
    val titleRotX = remember { Animatable(40f) }
    val dividerProgress = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(22f) }

    val pill1Progress = remember { Animatable(0f) }
    val pill2Progress = remember { Animatable(0f) }
    val pill3Progress = remember { Animatable(0f) }

    // --- Exit Dissolve ---
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    // --- Continuous Living Motion ---
    val infinite = rememberInfiniteTransition(label = "hawiyati_splash_living")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val gyroPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gyro_phase"
    )
    val textShimmer by infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "text_shimmer"
    )
    val auroraDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_drift"
    )

    // Master Choreographed Timeline
    LaunchedEffect(Unit) {
        // 0ms: Blueprint grid & Smart ID card 3D fly-in + corner brackets snap
        launch {
            gridAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            cardFlyProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(100)
            bracketLock.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        // 240ms: Biometric portrait frame & silhouette glide in
        launch {
            delay(240)
            portraitFramePop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            delay(360)
            silhouetteRise.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        // 340ms: Gold EMV microchip drops & flips in
        launch {
            delay(340)
            chipFlipPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        // 480ms – 720ms: 3 official data lines sweep in sequentially
        launch {
            delay(480)
            dataBar1.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        }
        launch {
            delay(575)
            dataBar2.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        }
        launch {
            delay(670)
            dataBar3.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
        }

        // 860ms: Holographic laser scanner sweeps down the card & triggers shockwaves + 3D icon reveal
        launch {
            delay(860)
            laserProgress.animateTo(1.22f, tween(640, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1060)
            shockwave1.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1210)
            shockwave2.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1100)
            emblemReveal.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1480)
            emblemSheen.animateTo(1.65f, tween(840, easing = FastOutSlowInEasing))
        }

        // 1160ms: Brand name «هويتي» kinetic 3D spring entrance
        launch {
            delay(1160)
            launch { titleAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
            launch {
                titleScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.52f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                titleOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                titleRotX.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.58f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        // 1400ms: Colliding emerald-gold divider beams & subtitle
        launch {
            delay(1400)
            dividerProgress.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1480)
            launch { subtitleAlpha.animateTo(1f, tween(360)) }
            launch {
                subtitleOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        // 1640ms – 1840ms: Staggered kinetic feature pills
        launch {
            delay(1640)
            pill1Progress.animateTo(
                1f,
                spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(1750)
            pill2Progress.animateTo(
                1f,
                spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(1860)
            pill3Progress.animateTo(
                1f,
                spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
            )
        }

        // Hold for appreciation then exit smoothly
        delay(2950)
        if (!dismissed) {
            dismissed = true
            launch { overlayScale.animateTo(1.07f, tween(380, easing = FastOutSlowInEasing)) }
            overlayAlpha.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    // Immediate exit on user tap
    LaunchedEffect(dismissed) {
        if (dismissed && overlayAlpha.value > 0.05f) {
            launch { overlayScale.animateTo(1.06f, tween(240, easing = FastOutSlowInEasing)) }
            overlayAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    val particles = remember {
        listOf(
            SplashParticle(0.11f, 0.16f, 2.7f, 0.48f, true),
            SplashParticle(0.87f, 0.13f, 3.2f, 0.55f, false),
            SplashParticle(0.18f, 0.34f, 2.1f, 0.36f, false),
            SplashParticle(0.83f, 0.31f, 2.6f, 0.46f, true),
            SplashParticle(0.08f, 0.56f, 3.1f, 0.42f, true),
            SplashParticle(0.92f, 0.54f, 2.4f, 0.40f, false),
            SplashParticle(0.22f, 0.77f, 2.8f, 0.45f, false),
            SplashParticle(0.79f, 0.75f, 3.0f, 0.52f, true),
            SplashParticle(0.49f, 0.09f, 2.3f, 0.40f, false),
            SplashParticle(0.35f, 0.87f, 2.5f, 0.38f, true),
            SplashParticle(0.67f, 0.86f, 2.2f, 0.38f, false),
            SplashParticle(0.14f, 0.67f, 2.0f, 0.32f, true),
            SplashParticle(0.88f, 0.67f, 2.2f, 0.36f, false),
            SplashParticle(0.31f, 0.21f, 2.4f, 0.42f, true),
            SplashParticle(0.71f, 0.22f, 2.1f, 0.38f, false)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .graphicsLayer {
                scaleX = overlayScale.value
                scaleY = overlayScale.value
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        SplashJewelMid,
                        SplashJewelBg,
                        SplashJewelDeep
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                dismissed = true
            }
            .testTag("hawiyati_splash_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // 1. Living Jewel Studio Backdrop: A4 Millimeter Blueprint Grid + Aurora Orbs + Bokeh Sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.43f)

            // Precision A4 millimeter blueprint grid (subtle architectural touch)
            val gAlpha = gridAlpha.value
            if (gAlpha > 0.01f) {
                val cell = 34.dp.toPx()
                val driftY = auroraDrift * 8.dp.toPx()
                var x = (w % cell) / 2f
                while (x < w) {
                    drawLine(
                        color = SplashMintGlow.copy(alpha = 0.045f * gAlpha),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 0.8.dp.toPx()
                    )
                    x += cell
                }
                var y = (h % cell) / 2f + driftY
                while (y < h) {
                    drawLine(
                        color = SplashMintGlow.copy(alpha = 0.045f * gAlpha),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 0.8.dp.toPx()
                    )
                    y += cell
                }
            }

            // Drifting Emerald Aurora Orb (Top-Left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashEmeraldBright.copy(alpha = 0.24f),
                        SplashEmeraldDark.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.20f + 0.08f * auroraDrift), h * (0.24f + 0.05f * auroraDrift)),
                    radius = w * 0.64f
                ),
                radius = w * 0.64f,
                center = Offset(w * (0.20f + 0.08f * auroraDrift), h * (0.24f + 0.05f * auroraDrift))
            )

            // Drifting Liquid Gold Aurora Orb (Bottom-Right)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashGoldBright.copy(alpha = 0.20f),
                        SplashGoldDeep.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.80f - 0.08f * auroraDrift), h * (0.64f - 0.05f * auroraDrift)),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(w * (0.80f - 0.08f * auroraDrift), h * (0.64f - 0.05f * auroraDrift))
            )

            // Floating Golden-Mint Stardust Particles
            particles.forEachIndexed { idx, p ->
                val phase = (orbitAngle * PI / 180.0) + idx * 0.68
                val driftX = (cos(phase) * 15f).toFloat()
                val driftY = (sin(phase * 1.25) * 20f).toFloat()
                val twinkle = (0.38f + 0.62f * ((sin(phase * 2.1) + 1.0) / 2.0)).toFloat()
                val px = w * p.xFraction + driftX
                val py = h * p.yFraction + driftY
                val pColor = if (p.isEmerald) SplashMintGlow else SplashChampagneGold
                val rPx = p.radiusDp.dp.toPx()

                drawCircle(
                    color = pColor.copy(alpha = p.baseAlpha * twinkle * gAlpha),
                    radius = rPx,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = pColor.copy(alpha = p.baseAlpha * 0.26f * twinkle * gAlpha),
                    radius = rPx * 3.1f,
                    center = Offset(px, py)
                )
            }

            // Dual Shockwave Halo Rings bursting on laser-scan completion
            val sw1 = shockwave1.value
            if (sw1 in 0.01f..0.99f) {
                val r1 = w * (0.14f + 0.44f * sw1)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            SplashMintGlow.copy(alpha = (1f - sw1) * 0.85f),
                            SplashChampagneGold.copy(alpha = (1f - sw1) * 0.90f),
                            SplashEmeraldBright.copy(alpha = (1f - sw1) * 0.80f),
                            SplashMintGlow.copy(alpha = (1f - sw1) * 0.85f)
                        ),
                        center = center
                    ),
                    radius = r1,
                    center = center,
                    style = Stroke(width = (3.4f * (1f - sw1) + 0.8f).dp.toPx())
                )
            }
            val sw2 = shockwave2.value
            if (sw2 in 0.01f..0.99f) {
                val r2 = w * (0.12f + 0.50f * sw2)
                drawCircle(
                    color = SplashGoldBright.copy(alpha = (1f - sw2) * 0.62f),
                    radius = r2,
                    center = center,
                    style = Stroke(width = (2.2f * (1f - sw2) + 0.5f).dp.toPx())
                )
            }
        }

        // 2. Center Kinetic Stage: Assembling 3D Smart ID Card -> New App Icon + Brand Identity
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            val reveal = emblemReveal.value
            val floatY = if (reveal > 0.1f) sin(gyroPhase) * 6f * reveal else 0f
            val gyroRotY = if (reveal > 0.1f) sin(gyroPhase) * 7.5f * reveal else 0f
            val gyroRotX = if (reveal > 0.1f) cos(gyroPhase) * 4.5f * reveal else 0f

            Box(
                modifier = Modifier
                    .size(256.dp)
                    .offset(y = floatY.dp),
                contentAlignment = Alignment.Center
            ) {
                // Layer A: Dual Counter-Rotating Orbital Precision Rings & Glowing Jewel Nodes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension * 0.455f
                    val innerR = size.minDimension * 0.395f
                    val ringAlpha = (cardFlyProgress.value * 0.95f).coerceIn(0f, 1f)

                    if (ringAlpha > 0.02f) {
                        // Soft emerald-gold core bloom behind the icon
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashEmeraldBright.copy(alpha = 0.28f * ringAlpha),
                                    SplashGoldBright.copy(alpha = 0.12f * ringAlpha),
                                    Color.Transparent
                                ),
                                center = c,
                                radius = outerR * 1.15f
                            ),
                            radius = outerR * 1.15f,
                            center = c
                        )

                        // Outer counter-clockwise dashed technical arc + glowing gold satellite
                        rotate(degrees = -orbitAngle * 0.65f, pivot = c) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        SplashMintGlow.copy(alpha = 0.72f * ringAlpha),
                                        SplashChampagneGold.copy(alpha = 0.90f * ringAlpha),
                                        Color.Transparent
                                    ),
                                    center = c
                                ),
                                startAngle = 10f,
                                sweepAngle = 155f,
                                useCenter = false,
                                topLeft = Offset(c.x - outerR, c.y - outerR),
                                size = Size(outerR * 2f, outerR * 2f),
                                style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = SplashEmeraldBright.copy(alpha = 0.42f * ringAlpha),
                                startAngle = 205f,
                                sweepAngle = 95f,
                                useCenter = false,
                                topLeft = Offset(c.x - outerR, c.y - outerR),
                                size = Size(outerR * 2f, outerR * 2f),
                                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Gold satellite dot
                            val sat = Offset(c.x + outerR * cos(165.0 * PI / 180.0).toFloat(), c.y + outerR * sin(165.0 * PI / 180.0).toFloat())
                            drawCircle(
                                color = SplashChampagneGold.copy(alpha = 0.35f * ringAlpha),
                                radius = 7.dp.toPx(),
                                center = sat
                            )
                            drawCircle(
                                color = SplashChampagneGold.copy(alpha = ringAlpha),
                                radius = 3.2.dp.toPx(),
                                center = sat
                            )
                        }

                        // Inner clockwise precision ring + emerald satellite
                        rotate(degrees = orbitAngle * 1.08f, pivot = c) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        SplashGoldBright.copy(alpha = 0.85f * ringAlpha),
                                        SplashMintGlow.copy(alpha = 0.90f * ringAlpha),
                                        Color.Transparent
                                    ),
                                    center = c
                                ),
                                startAngle = 190f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(c.x - innerR, c.y - innerR),
                                size = Size(innerR * 2f, innerR * 2f),
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val sat2 = Offset(c.x + innerR * cos(330.0 * PI / 180.0).toFloat(), c.y + innerR * sin(330.0 * PI / 180.0).toFloat())
                            drawCircle(
                                color = SplashMintGlow.copy(alpha = 0.35f * ringAlpha),
                                radius = 6.5.dp.toPx(),
                                center = sat2
                            )
                            drawCircle(
                                color = SplashMintGlow.copy(alpha = ringAlpha),
                                radius = 3.0.dp.toPx(),
                                center = sat2
                            )
                        }
                    }
                }

                // Layer B: Multi-Part 3D Vector Smart ID Card Assembly (mirrors every part of our new icon!)
                val vectorAlpha = (1f - reveal * 0.92f).coerceIn(0f, 1f)
                if (vectorAlpha > 0.01f) {
                    val fly = cardFlyProgress.value
                    Canvas(
                        modifier = Modifier
                            .size(164.dp)
                            .graphicsLayer {
                                alpha = vectorAlpha
                                scaleX = 0.32f + 0.68f * fly
                                scaleY = 0.32f + 0.68f * fly
                                rotationY = (1f - fly) * -58f
                                rotationX = (1f - fly) * 24f
                                translationY = (1f - fly) * 42.dp.toPx()
                                cameraDistance = 12f * density
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val cardW = w * 0.74f
                        val cardH = h * 0.50f
                        val cardLeft = (w - cardW) / 2f
                        val cardTop = (h - cardH) / 2f
                        val cardCorner = 12.dp.toPx()

                        // 1. Four Luminous Liquid-Gold Viewfinder Corner Brackets (fly inward from wide corners)
                        val bLock = bracketLock.value
                        if (bLock > 0.02f) {
                            val spread = (1f - bLock) * 28.dp.toPx()
                            val pad = 9.dp.toPx() + spread
                            val bLen = 18.dp.toPx()
                            val bStroke = Stroke(
                                width = 3.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                            val bBrush = Brush.linearGradient(
                                colors = listOf(SplashChampagneGold, SplashGoldBright, SplashGoldDeep)
                            )
                            val l = cardLeft - pad
                            val t = cardTop - pad
                            val r = cardLeft + cardW + pad
                            val b = cardTop + cardH + pad

                            // Top-Left
                            drawPath(
                                path = Path().apply {
                                    moveTo(l, t + bLen)
                                    lineTo(l, t + 4.dp.toPx())
                                    quadraticTo(l, t, l + 4.dp.toPx(), t)
                                    lineTo(l + bLen, t)
                                },
                                brush = bBrush,
                                alpha = bLock.coerceIn(0f, 1f),
                                style = bStroke
                            )
                            // Top-Right
                            drawPath(
                                path = Path().apply {
                                    moveTo(r - bLen, t)
                                    lineTo(r - 4.dp.toPx(), t)
                                    quadraticTo(r, t, r, t + 4.dp.toPx())
                                    lineTo(r, t + bLen)
                                },
                                brush = bBrush,
                                alpha = bLock.coerceIn(0f, 1f),
                                style = bStroke
                            )
                            // Bottom-Left
                            drawPath(
                                path = Path().apply {
                                    moveTo(l, b - bLen)
                                    lineTo(l, b - 4.dp.toPx())
                                    quadraticTo(l, b, l + 4.dp.toPx(), b)
                                    lineTo(l + bLen, b)
                                },
                                brush = bBrush,
                                alpha = bLock.coerceIn(0f, 1f),
                                style = bStroke
                            )
                            // Bottom-Right
                            drawPath(
                                path = Path().apply {
                                    moveTo(r - bLen, b)
                                    lineTo(r - 4.dp.toPx(), b)
                                    quadraticTo(r, b, r, b - 4.dp.toPx())
                                    lineTo(r, b - bLen)
                                },
                                brush = bBrush,
                                alpha = bLock.coerceIn(0f, 1f),
                                style = bStroke
                            )
                        }

                        // 2. Frosted Emerald Glass Smart ID Card Body
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF4CA88B).copy(alpha = 0.85f),
                                    Color(0xFF1A5B47).copy(alpha = 0.92f),
                                    Color(0xFF0E3D2F).copy(alpha = 0.96f)
                                ),
                                start = Offset(cardLeft, cardTop),
                                end = Offset(cardLeft + cardW, cardTop + cardH)
                            ),
                            topLeft = Offset(cardLeft, cardTop),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(cardCorner, cardCorner)
                        )
                        // Pearlescent white-mint glass rim
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SplashPearlWhite.copy(alpha = 0.95f),
                                    SplashMintGlow.copy(alpha = 0.55f),
                                    SplashPearlWhite.copy(alpha = 0.80f)
                                ),
                                start = Offset(cardLeft, cardTop),
                                end = Offset(cardLeft + cardW, cardTop + cardH)
                            ),
                            topLeft = Offset(cardLeft, cardTop),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(cardCorner, cardCorner),
                            style = Stroke(width = 1.8.dp.toPx())
                        )

                        // 3. Right Side: Biometric Portrait Photo Tile + Rising Human Silhouette
                        val pPop = portraitFramePop.value.coerceIn(0f, 1.15f)
                        if (pPop > 0.02f) {
                            val pW = cardW * 0.34f * pPop.coerceAtMost(1f)
                            val pH = cardH * 0.68f * pPop.coerceAtMost(1f)
                            val pCx = cardLeft + cardW * 0.74f
                            val pCy = cardTop + cardH * 0.50f
                            val pLeft = pCx - pW / 2f
                            val pTop = pCy - pH / 2f
                            val pRadius = 8.dp.toPx()

                            drawRoundRect(
                                color = Color(0xFF0D3A2D).copy(alpha = 0.58f),
                                topLeft = Offset(pLeft, pTop),
                                size = Size(pW, pH),
                                cornerRadius = CornerRadius(pRadius, pRadius)
                            )
                            drawRoundRect(
                                color = SplashPearlWhite.copy(alpha = 0.78f),
                                topLeft = Offset(pLeft, pTop),
                                size = Size(pW, pH),
                                cornerRadius = CornerRadius(pRadius, pRadius),
                                style = Stroke(width = 1.3.dp.toPx())
                            )

                            // Rising Biometric Head & Shoulders Silhouette clipped neatly inside tile
                            val sRise = silhouetteRise.value.coerceIn(0f, 1f)
                            if (sRise > 0.02f) {
                                val tileClip = Path().apply {
                                    addRoundRect(
                                        androidx.compose.ui.geometry.RoundRect(
                                            left = pLeft + 1.dp.toPx(),
                                            top = pTop + 1.dp.toPx(),
                                            right = pLeft + pW - 1.dp.toPx(),
                                            bottom = pTop + pH - 1.dp.toPx(),
                                            cornerRadius = CornerRadius(pRadius - 1.dp.toPx(), pRadius - 1.dp.toPx())
                                        )
                                    )
                                }
                                clipPath(tileClip) {
                                    val shiftY = (1f - sRise) * pH * 0.48f
                                    val headR = pW * 0.24f
                                    val headCenter = Offset(pCx, pTop + pH * 0.38f + shiftY)
                                    // Head
                                    drawCircle(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color.White, Color(0xFFD9F7EC))
                                        ),
                                        radius = headR,
                                        center = headCenter,
                                        alpha = sRise
                                    )
                                    // Shoulders
                                    drawOval(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color.White, Color(0xFFCFF2E5))
                                        ),
                                        topLeft = Offset(pCx - pW * 0.44f, pTop + pH * 0.65f + shiftY),
                                        size = Size(pW * 0.88f, pH * 0.58f),
                                        alpha = sRise
                                    )
                                }
                            }
                        }

                        // 4. Left Top: Brushed Metallic Gold EMV Smart Microchip
                        val cPop = chipFlipPop.value.coerceIn(0f, 1.15f)
                        if (cPop > 0.02f) {
                            val chipW = cardW * 0.21f * cPop.coerceAtMost(1f)
                            val chipH = cardH * 0.24f * cPop.coerceAtMost(1f)
                            val chipCx = cardLeft + cardW * 0.21f
                            val chipCy = cardTop + cardH * 0.36f
                            val chipL = chipCx - chipW / 2f
                            val chipT = chipCy - chipH / 2f
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(SplashChampagneGold, SplashGoldBright, SplashGoldDeep)
                                ),
                                topLeft = Offset(chipL, chipT),
                                size = Size(chipW, chipH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            // Microchip contact grid lines
                            drawLine(
                                color = Color(0xFF5C3A06).copy(alpha = 0.65f),
                                start = Offset(chipL + chipW * 0.34f, chipT + 1.dp.toPx()),
                                end = Offset(chipL + chipW * 0.34f, chipT + chipH - 1.dp.toPx()),
                                strokeWidth = 0.9.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFF5C3A06).copy(alpha = 0.65f),
                                start = Offset(chipL + chipW * 0.66f, chipT + 1.dp.toPx()),
                                end = Offset(chipL + chipW * 0.66f, chipT + chipH - 1.dp.toPx()),
                                strokeWidth = 0.9.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFF5C3A06).copy(alpha = 0.65f),
                                start = Offset(chipL + 1.dp.toPx(), chipCy),
                                end = Offset(chipL + chipW - 1.dp.toPx(), chipCy),
                                strokeWidth = 0.9.dp.toPx()
                            )
                        }

                        // 5. Left Bottom: 3 Staggered Crisp Official Data Bars
                        val barStartX = cardLeft + cardW * 0.11f
                        val barH = 3.4.dp.toPx()
                        val b1 = dataBar1.value
                        if (b1 > 0.01f) {
                            drawRoundRect(
                                color = SplashPearlWhite.copy(alpha = 0.94f),
                                topLeft = Offset(barStartX, cardTop + cardH * 0.61f),
                                size = Size(cardW * 0.39f * b1, barH),
                                cornerRadius = CornerRadius(barH, barH)
                            )
                        }
                        val b2 = dataBar2.value
                        if (b2 > 0.01f) {
                            drawRoundRect(
                                color = SplashMintGlow.copy(alpha = 0.88f),
                                topLeft = Offset(barStartX, cardTop + cardH * 0.72f),
                                size = Size(cardW * 0.39f * b2, barH),
                                cornerRadius = CornerRadius(barH, barH)
                            )
                        }
                        val b3 = dataBar3.value
                        if (b3 > 0.01f) {
                            drawRoundRect(
                                color = SplashMintGlow.copy(alpha = 0.62f),
                                topLeft = Offset(barStartX, cardTop + cardH * 0.83f),
                                size = Size(cardW * 0.27f * b3, barH),
                                cornerRadius = CornerRadius(barH, barH)
                            )
                        }

                        // 6. Luminous Holographic Laser Scanner Beam sweeping cleanly top -> bottom
                        val laser = laserProgress.value
                        if (laser in -0.05f..1.15f) {
                            val beamY = cardTop + cardH * laser
                            val trailH = cardH * 0.36f
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        SplashMintGlow.copy(alpha = 0.24f),
                                        SplashChampagneGold.copy(alpha = 0.55f)
                                    ),
                                    startY = beamY - trailH,
                                    endY = beamY
                                ),
                                topLeft = Offset(cardLeft - 10.dp.toPx(), beamY - trailH),
                                size = Size(cardW + 20.dp.toPx(), trailH)
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        SplashChampagneGold,
                                        Color.White,
                                        SplashMintGlow,
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(cardLeft - 14.dp.toPx(), beamY),
                                end = Offset(cardLeft + cardW + 14.dp.toPx(), beamY),
                                strokeWidth = 2.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Layer C: Ultra-Sharp New 3D Smart ID App Icon blooming seamlessly with 3D gyro float & glass sheen!
                if (reveal > 0.01f) {
                    val iconShape = RoundedCornerShape(36.dp)
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .graphicsLayer {
                                alpha = reveal
                                val s = 0.86f + 0.14f * reveal
                                scaleX = s
                                scaleY = s
                                rotationY = gyroRotY
                                rotationX = gyroRotX
                                cameraDistance = 12f * density
                            }
                            .shadow(28.dp, iconShape)
                            .clip(iconShape)
                            .background(SplashJewelBg)
                            .border(
                                width = 2.2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        SplashMintGlow.copy(alpha = 0.90f),
                                        SplashGoldBright.copy(alpha = 0.95f),
                                        SplashChampagneGold.copy(alpha = 0.88f)
                                    )
                                ),
                                shape = iconShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_hawiyati_logo),
                            contentDescription = "أيقونة تطبيق هويتي",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Sweeping diagonal liquid-gold metallic sheen across the revealed icon
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sp = emblemSheen.value
                            if (sp in -0.45f..1.55f) {
                                val sx = size.width * sp
                                val bw = size.width * 0.44f
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.30f),
                                            SplashChampagneGold.copy(alpha = 0.28f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sx - bw, 0f),
                                        end = Offset(sx + bw * 0.65f, size.height)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Kinetic Brand Name «هويتي» with 3D Spring Un-Tilt, Traveling Metallic Shimmer & Orbiting Diamond Stars
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = titleAlpha.value
                        scaleX = titleScale.value
                        scaleY = titleScale.value
                        translationY = titleOffsetY.value
                        rotationX = titleRotX.value
                        cameraDistance = 12f * density
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .width(230.dp)
                        .height(74.dp)
                ) {
                    val tAlpha = titleAlpha.value
                    if (tAlpha > 0.1f) {
                        val tRad = orbitAngle * PI / 180.0
                        val s1 = Offset(
                            size.width * 0.12f + (cos(tRad * 1.4) * 9f).toFloat(),
                            size.height * 0.26f + (sin(tRad * 1.8) * 7f).toFloat()
                        )
                        val s2 = Offset(
                            size.width * 0.89f + (sin(tRad * 1.2) * 9f).toFloat(),
                            size.height * 0.34f + (cos(tRad * 1.6) * 7f).toFloat()
                        )
                        val s3 = Offset(
                            size.width * 0.77f + (cos(tRad * 1.9) * 6f).toFloat(),
                            size.height * 0.78f + (sin(tRad * 1.5) * 5f).toFloat()
                        )
                        drawSplashDiamondStar(s1, 6.2.dp.toPx(), SplashChampagneGold.copy(alpha = 0.92f * tAlpha))
                        drawSplashDiamondStar(s2, 5.2.dp.toPx(), SplashMintGlow.copy(alpha = 0.92f * tAlpha))
                        drawSplashDiamondStar(s3, 4.2.dp.toPx(), SplashGoldBright.copy(alpha = 0.85f * tAlpha))
                    }
                }

                Text(
                    text = buildAnnotatedString {
                        val s = textShimmer
                        val gradColors = listOf(
                            SplashMintGlow,
                            SplashPearlWhite,
                            SplashChampagneGold,
                            SplashGoldBright,
                            SplashMintGlow
                        )
                        withStyle(
                            SpanStyle(
                                brush = Brush.linearGradient(
                                    colors = gradColors,
                                    start = Offset(x = -260f + 560f * s, y = 0f),
                                    end = Offset(x = 180f + 560f * s, y = 130f)
                                ),
                                fontWeight = FontWeight.Black,
                                fontSize = 48.sp,
                                letterSpacing = 1.sp
                            )
                        ) {
                            append("هويتي")
                        }
                    },
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4. Dual Colliding Emerald & Liquid-Gold Divider Beams with Center Diamond Spark
            Canvas(
                modifier = Modifier
                    .width(196.dp)
                    .height(14.dp)
            ) {
                val p = dividerProgress.value
                if (p > 0.01f) {
                    val midX = size.width / 2f
                    val midY = size.height / 2f
                    val halfSpan = (size.width * 0.44f) * p

                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, SplashMintGlow, SplashEmeraldBright),
                            startX = midX - halfSpan,
                            endX = midX - 6.dp.toPx()
                        ),
                        start = Offset(midX - halfSpan, midY),
                        end = Offset(midX - 6.dp.toPx(), midY),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(SplashGoldBright, SplashChampagneGold, Color.Transparent),
                            startX = midX + 6.dp.toPx(),
                            endX = midX + halfSpan
                        ),
                        start = Offset(midX + 6.dp.toPx(), midY),
                        end = Offset(midX + halfSpan, midY),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawSplashDiamondStar(
                        center = Offset(midX, midY),
                        radius = (5.4f * p).dp.toPx(),
                        color = SplashChampagneGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Crisp Arabic Subtitle
            Text(
                text = "استوديو الهويات والمستمسكات الذكي",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD6F3E7),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = subtitleAlpha.value
                        translationY = subtitleOffsetY.value
                    }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 6. Three Staggered Kinetic Feature Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SplashFeaturePill(
                    label = "هويات رسمية",
                    dotColor = SplashMintGlow,
                    progress = pill1Progress.value
                )
                SplashFeaturePill(
                    label = "صور معاملات HD",
                    dotColor = SplashGoldBright,
                    progress = pill2Progress.value
                )
                SplashFeaturePill(
                    label = "طباعة A4 فورية",
                    dotColor = SplashChampagneGold,
                    progress = pill3Progress.value
                )
            }
        }
    }
}

@Composable
private fun SplashFeaturePill(
    label: String,
    dotColor: Color,
    progress: Float
) {
    val safeAlpha = progress.coerceIn(0f, 1f)
    val scale = 0.72f + 0.28f * progress
    val translateY = (1f - progress) * 28f

    Row(
        modifier = Modifier
            .graphicsLayer {
                alpha = safeAlpha
                scaleX = scale
                scaleY = scale
                translationY = translateY
            }
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.08f))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        dotColor.copy(alpha = 0.52f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFEBFBF4)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSplashDiamondStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner, center.y - inner, center.x + radius, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + radius)
        quadraticTo(center.x - inner, center.y + inner, center.x - radius, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

private data class SplashParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val isEmerald: Boolean
)
