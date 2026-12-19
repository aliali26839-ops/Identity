package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BarAndValueAccentPalette
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.VaultSecurityState
import com.google.firebase.auth.FirebaseUser
import java.io.File
import kotlinx.coroutines.launch

/**
 * Distinct visual icon types for the 5 main features on the Home Screen,
 * custom-drawn so each icon unmistakably looks like its Arabic feature name.
 */
enum class HomeFeatureIconType {
    CREATE_DOCUMENT_SHEET,     // إنشاء مستند (ورقة A4 بداخلها هويات + علامة إضافة)
    PERSONAL_PHOTO_REPEATER,   // طباعة وتكرار صور المعاملات الشخصية (شبكة 4 صور شخصية رسمية)
    PHOTO_RETOUCH_STUDIO,      // استوديو تصفية وتجميل الصور الشخصية (تنعيم البشرة وإضاءة استوديو وخلفيات رسمية)
    FAMILY_DIGITAL_VAULT,      // الحافظة الرقمية وأفراد العائلة (حافظة آمنة مع أفراد العائلة وهوية)
    READY_TEMPLATES,           // قوالب المعاملات الجاهزة (ورقة مقسمة جاهزة للموحدة والسكن والتموينية مع علامة صح)
    OFFICIAL_DIMENSIONS_RULER  // التصنيفات والمقاسات الرسمية (مسطرة مدرجة بالمليمتر مع بطاقة وأبعاد)
}

@Composable
fun MustamsakatBackground(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val bgStart = style.bgStart
    val bgEnd = style.bgEnd

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(bgStart, bgEnd),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (!isDark) {
                // Distinct Daytime (الوضع النهاري) sunlit warm aura at top + crisp theme wave at bottom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66FFEFA6),
                            style.valueLight.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.88f, h * 0.06f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.88f, h * 0.06f),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            style.primaryBright.copy(alpha = 0.26f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.12f, h * 0.92f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.12f, h * 0.92f),
                    radius = w * 0.78f
                )
            } else {
                // Deep Night (الوضع الليلي) ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            style.valueDark.copy(alpha = 0.26f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.9f, h * 0.05f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.9f, h * 0.05f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            style.primaryBright.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.1f, h * 0.95f),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.1f, h * 0.95f),
                    radius = w * 0.75f
                )
            }
        }
        content()
    }
}

/**
 * Reusable Account Profile Photo (صورة الحساب) that displays:
 * 1) User's custom picked photo from Gallery if present, OR
 * 2) Google Account photo if signed in, OR
 * 3) Stylized initial / profile avatar with optional camera badge.
 */
@Composable
fun AccountProfileAvatar(
    customAvatarPath: String?,
    googlePhotoUrl: String?,
    displayName: String?,
    size: Dp,
    showCameraBadge: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val style = LocalAppVisualStyle.current
    val hasCustomFile = remember(customAvatarPath) {
        !customAvatarPath.isNullOrBlank() && File(customAvatarPath).exists()
    }

    Box(
        modifier = modifier
            .size(size)
            .then(if (onClick != null) Modifier.bouncyClickable(pressedScale = 0.90f, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(style.barGradientStart, style.barGradientEnd)
                    )
                )
                .border(2.dp, style.valueLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when {
                hasCustomFile -> {
                    AsyncImage(
                        model = File(customAvatarPath!!),
                        contentDescription = "صورة الحساب",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                !googlePhotoUrl.isNullOrBlank() -> {
                    AsyncImage(
                        model = googlePhotoUrl,
                        contentDescription = "صورة حساب Google",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                !displayName.isNullOrBlank() -> {
                    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "م"
                    Text(
                        text = initial,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.42f).sp
                    )
                }

                else -> {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "صورة الحساب",
                        tint = style.valueLight,
                        modifier = Modifier.size(size * 0.56f)
                    )
                }
            }
        }

        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.34f)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "تغيير صورة الحساب",
                    tint = style.valueInk,
                    modifier = Modifier.size(size * 0.19f)
                )
            }
        }
    }
}

/**
 * Innovative animated 3D Smart Studio Prism Stage replacing the old static ID cards.
 * Displays a living glassmorphic A4 Smart Canvas with a gliding golden-mint laser scan beam,
 * breathing precision crop brackets, a spinning 6-blade HD aperture orb, and floating DPI badge.
 */
@Composable
fun FloatingHeroCards(modifier: Modifier = Modifier) {
    val style = LocalAppVisualStyle.current
    val infiniteTransition = rememberInfiniteTransition(label = "creative_studio_stage")

    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_beam_y"
    )
    val irisSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "iris_spin"
    )
    val floatLeft by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_left"
    )
    val floatRight by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_right"
    )
    val bracketBreath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracket_breath"
    )

    Box(
        modifier = modifier
            .width(276.dp)
            .height(152.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Centerpiece Living Glassmorphic Smart Blueprint Canvas with Gliding Laser Scanner
        Box(
            modifier = Modifier
                .size(width = 164.dp, height = 114.dp)
                .shadow(18.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.80f),
                            style.valueLight.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pad = 12.dp.toPx()

                // Subtle blueprint millimeter grid lines
                val gridColor = Color.White.copy(alpha = 0.14f)
                for (i in 1..4) {
                    val x = w * i / 5f
                    drawLine(gridColor, Offset(x, pad), Offset(x, h - pad), strokeWidth = 0.8.dp.toPx())
                }
                for (j in 1..2) {
                    val y = h * j / 3f
                    drawLine(gridColor, Offset(pad, y), Offset(w - pad, y), strokeWidth = 0.8.dp.toPx())
                }

                // Sleek stylized portrait & document wireframe slots inside the blueprint
                val portraitLeft = w * 0.14f
                val portraitTop = h * 0.22f
                val portraitW = w * 0.26f
                val portraitH = h * 0.56f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    topLeft = Offset(portraitLeft, portraitTop),
                    size = Size(portraitW, portraitH),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                )
                // Head + shoulders silhouette inside portrait frame
                drawCircle(
                    color = Color.White.copy(alpha = 0.82f),
                    radius = portraitW * 0.22f,
                    center = Offset(portraitLeft + portraitW / 2f, portraitTop + portraitH * 0.34f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(portraitLeft + portraitW * 0.18f, portraitTop + portraitH * 0.58f),
                    size = Size(portraitW * 0.64f, portraitH * 0.28f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // Stylized precision metric bars on the right half
                val barsX = w * 0.48f
                val barW = w * 0.38f
                drawRoundRect(
                    color = style.valueLight.copy(alpha = 0.90f),
                    topLeft = Offset(barsX, h * 0.27f),
                    size = Size(barW * 0.78f, 6.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(barsX, h * 0.46f),
                    size = Size(barW, 5.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.40f),
                    topLeft = Offset(barsX, h * 0.62f),
                    size = Size(barW * 0.62f, 5.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )

                // Breathing Precision Corner Crop Brackets
                val bInset = (7f + bracketBreath).dp.toPx()
                val bLen = 10.dp.toPx()
                val bStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                val bracketColor = style.valueLight
                val corners = listOf(
                    Triple(Offset(bInset, bInset), 1f, 1f),
                    Triple(Offset(w - bInset, bInset), -1f, 1f),
                    Triple(Offset(bInset, h - bInset), 1f, -1f),
                    Triple(Offset(w - bInset, h - bInset), -1f, -1f)
                )
                corners.forEach { (pt, dx, dy) ->
                    val bp = Path().apply {
                        moveTo(pt.x, pt.y + dy * bLen)
                        lineTo(pt.x, pt.y)
                        lineTo(pt.x + dx * bLen, pt.y)
                    }
                    drawPath(bp, color = bracketColor, style = bStroke)
                }

                // Living Luminous Golden-Mint Smart Laser Scan Beam sweeping smoothly
                val beamY = h * scanProgress
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            style.valueLight.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        startY = beamY - 16.dp.toPx(),
                        endY = beamY + 16.dp.toPx()
                    ),
                    topLeft = Offset(0f, (beamY - 16.dp.toPx()).coerceAtLeast(0f)),
                    size = Size(w, 32.dp.toPx())
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White, style.valueLight, Color.White, Color.Transparent)
                    ),
                    start = Offset(pad * 0.6f, beamY),
                    end = Offset(w - pad * 0.6f, beamY),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 2. Orbiting Left Glass Orb: Spinning 6-Blade HD Studio Aperture Iris
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp, y = floatLeft.dp)
                .size(54.dp)
                .shadow(14.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                .border(1.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(30.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.44f
                rotate(degrees = irisSpin, pivot = Offset(cx, cy)) {
                    for (i in 0 until 6) {
                        rotate(degrees = i * 60f, pivot = Offset(cx, cy)) {
                            drawRoundRect(
                                color = style.valueInk,
                                topLeft = Offset(cx + r * 0.22f, cy - r * 0.72f),
                                size = Size(r * 0.38f, r * 0.65f),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        // 3. Orbiting Right Floating Precision Print Badge ("A4 • HD")
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = (12f + floatRight).dp)
                .shadow(12.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.94f))
                .border(1.4.dp, style.valueLight, RoundedCornerShape(16.dp))
                .padding(horizontal = 11.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "A4 • HD",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = style.primaryDeep
            )
            Text(
                text = "300 DPI",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = style.muted
            )
        }

        // 4. Orbiting Bottom-Right Floating Precision Millimeter Pill
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-10).dp, y = (-8f - floatLeft * 0.6f).dp)
                .shadow(10.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F141A).copy(alpha = 0.88f))
                .border(1.dp, style.valueLight.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(style.highlightAccent)
            )
            Text(
                text = "دقة 1:1 مم",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun HomeScreen(
    isDark: Boolean,
    currentUser: FirebaseUser?,
    customAvatarPath: String?,
    savedDocCount: Int,
    familyCount: Int,
    onOpenSettingsScreen: () -> Unit,
    onOpenNewSheet: () -> Unit,
    onOpenPhotoRepeater: () -> Unit,
    onOpenPhotoStudio: () -> Unit = {},
    onOpenTemplates: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenCustomSizes: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Sleek Brand Header: New "هويتي" Emblem + Title on Start, ONLY Account Profile Avatar on End
        StaggeredEntrance(index = 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedHawiyatiIconBadge(
                        size = 46.dp,
                        cornerRadius = 14.dp,
                        borderWidth = 1.5.dp,
                        shadowElevation = 9.dp,
                        enableFloat3D = false
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        brush = Brush.linearGradient(
                                            colors = if (isDark) {
                                                listOf(style.highlightAccent, style.valueLight)
                                            } else {
                                                listOf(style.primaryDeep, style.primaryBright, style.valueDark)
                                            }
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    )
                                ) {
                                    append("هويتي")
                                }
                            }
                        )
                        Text(
                            text = "استوديو الهويات والمستمسكات",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.muted
                        )
                    }
                }

                // Account Profile Picture Icon only (أيقونة الملف الشخصي فقط)
                AccountProfileAvatar(
                    customAvatarPath = customAvatarPath,
                    googlePhotoUrl = currentUser?.photoUrl?.toString(),
                    displayName = currentUser?.displayName ?: currentUser?.email,
                    size = 46.dp,
                    showCameraBadge = false,
                    modifier = Modifier.testTag("home_account_avatar_button"),
                    onClick = onOpenSettingsScreen
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Canva-Style Creative Hero Card ("إنشاء مستند") with Floating Animated Mini Cards
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StaggeredEntrance(index = 1) {
                CanvaHeroCreateDocumentCard(
                    onClick = onOpenNewSheet
                )
            }

            // Section Label
            StaggeredEntrance(index = 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أدوات التصميم والمعاملات",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink
                    )
                    Text(
                        text = "مقاسات عراقية رسمية",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) style.highlightAccent else style.primaryBright
                    )
                }
            }

            // 3. Modern 2-Column Creative Bento Grid Row 1 (صور المعاملات + استوديو التصفية)
            StaggeredEntrance(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    ModernBentoToolCard(
                        title = "صور المعاملات",
                        subtitle = "تكرار صور الهوية والجواز (3.5×4.5 و 4×6)",
                        badgeText = "تكرار سريع",
                        iconType = HomeFeatureIconType.PERSONAL_PHOTO_REPEATER,
                        accentStart = Color(0xFF0EA5E9),
                        accentEnd = Color(0xFF2563EB),
                        isDark = isDark,
                        testTag = "go_photo_repeater_button",
                        cardIndex = 0,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPhotoRepeater
                    )

                    ModernBentoToolCard(
                        title = "استوديو التصفية",
                        subtitle = "تنعيم البشرة وإضاءة الاستوديو وخلفيات رسمية",
                        badgeText = "جودة HD",
                        iconType = HomeFeatureIconType.PHOTO_RETOUCH_STUDIO,
                        accentStart = Color(0xFFEC4899),
                        accentEnd = Color(0xFF8B5CF6),
                        isDark = isDark,
                        testTag = "go_photo_studio_button",
                        cardIndex = 1,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPhotoStudio
                    )
                }
            }

            // 4. Modern 2-Column Creative Bento Grid Row 2 (الحافظة الرقمية + قوالب المعاملات)
            StaggeredEntrance(index = 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    ModernBentoToolCard(
                        title = "الحافظة الرقمية",
                        subtitle = if (savedDocCount > 0) {
                            "$savedDocCount مستمسكات لـ $familyCount أفراد جاهزة"
                        } else {
                            "احفظ مستمسكاتك وعائلتك للاستدعاء الفوري"
                        },
                        badgeText = if (savedDocCount > 0) "$savedDocCount محفوظ" else "آمنة",
                        iconType = HomeFeatureIconType.FAMILY_DIGITAL_VAULT,
                        accentStart = Color(0xFFF59E0B),
                        accentEnd = Color(0xFFD97706),
                        isDark = isDark,
                        testTag = "go_vault_button",
                        cardIndex = 2,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenVault
                    )

                    ModernBentoToolCard(
                        title = "قوالب جاهزة",
                        subtitle = "الموحدة والسكن والتموينية بضغطة واحدة",
                        badgeText = "معاملات",
                        iconType = HomeFeatureIconType.READY_TEMPLATES,
                        accentStart = Color(0xFF10B981),
                        accentEnd = Color(0xFF047857),
                        isDark = isDark,
                        testTag = "go_templates_button",
                        cardIndex = 3,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTemplates
                    )
                }
            }

            // 5. Sleek Full-Width Creative Card (التصنيفات والمقاسات الرسمية)
            StaggeredEntrance(index = 5) {
                HomeActionCard(
                    title = "التصنيفات والمقاسات الرسمية",
                    subtitle = "القياسات العراقية المعتمدة للهويات والصور + إضافة قياس مخصص بالمليمتر",
                    iconType = HomeFeatureIconType.OFFICIAL_DIMENSIONS_RULER,
                    isPrimary = false,
                    isDark = isDark,
                    testTag = "go_custom_sizes_button",
                    onClick = onOpenCustomSizes
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CanvaHeroCreateDocumentCard(
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val cardShape = RoundedCornerShape(28.dp)

    val heroTransition = rememberInfiniteTransition(label = "hero_cta_motion")
    val ctaArrowSlide by heroTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_cta_arrow_slide"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, cardShape)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        style.barGradientStart,
                        style.barGradientEnd,
                        style.primaryBright
                    )
                )
            )
            .border(1.5.dp, style.valueLight.copy(alpha = 0.65f), cardShape)
            .bouncyClickable(pressedScale = 0.96f, onClick = onClick)
            .testTag("go_new_sheet_button")
    ) {
        // Subtle decorative ambient glow inside Hero Card
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.valueLight.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.18f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.18f),
                radius = size.width * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FloatingHeroCards(
                modifier = Modifier.scale(0.86f)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "إنشاء مستند جديد",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "صمّم ورتّب هوياتك ومستمسكاتك بالمقاسات الرسمية بالمليمتر على ورقة A4 جاهزة للطباعة",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )
            }

            // Luminous Animated CTA Pill with Gliding Arrow
            Row(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(50))
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ابدأ التصميم الآن",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.valueInk
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = style.valueInk,
                    modifier = Modifier
                        .offset(x = ctaArrowSlide.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

private enum class SettingsDockTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    ACCOUNT("الحساب", Icons.Default.Person, "settings_dock_account"),
    THEME("الثيم والمظهر", Icons.Default.Palette, "settings_dock_theme"),
    BARS("ألوان البارات", Icons.Default.ColorLens, "settings_dock_bars")
}

/**
 * Modern Canva/PicsArt-style Dedicated Settings & Profile Studio with a Floating Bottom Dock
 * and smooth animated tab transitions between Account, Theme/Day-Night, and Bar Accents.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    isDark: Boolean,
    currentThemePalette: AppThemePalette,
    currentBarPalette: BarAndValueAccentPalette,
    currentUser: FirebaseUser?,
    customAvatarPath: String?,
    cloudSyncedCount: Int,
    localVaultCount: Int,
    isCloudSyncing: Boolean,
    vaultSecurityState: VaultSecurityState = VaultSecurityState(),
    onBack: () -> Unit,
    onPickAccountAvatar: () -> Unit,
    onResetAccountAvatar: () -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSelectThemePalette: (AppThemePalette) -> Unit,
    onSelectBarPalette: (BarAndValueAccentPalette) -> Unit,
    onSignedIn: (FirebaseUser) -> Unit,
    onSyncCloudNow: () -> Unit,
    onSignOut: () -> Unit,
    onEnableOrChangeVaultPassword: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onToggleVaultBiometric: (Boolean) -> Unit = {},
    onUpdateVaultHint: (String) -> Unit = {},
    onDisableVaultLock: (String) -> Boolean = { false },
    onVerifyCurrentVaultPassword: (String) -> Boolean = { false }
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current
    val textColor = style.ink
    val mutedColor = style.muted
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val clientId = remember { context.getString(R.string.default_web_client_id) }

    var activeTab by remember { mutableStateOf(SettingsDockTab.ACCOUNT) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showVaultSecurityDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Modern Creative Header Bar
            ModernCreativeHeader(
                title = "الملف الشخصي والمظهر",
                subtitle = when (activeTab) {
                    SettingsDockTab.ACCOUNT -> "صورة الحساب • المزامنة السحابية الآمنة"
                    SettingsDockTab.THEME -> "الوضع النهاري/الليلي • لوحات ألوان التطبيق"
                    SettingsDockTab.BARS -> "تنسيق ألوان الأشرطة والأزرار التفاعلية"
                },
                onBack = onBack,
                backTestTag = "settings_back_button"
            )

            // Smooth Animated Tab Content Area
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { if (forward) it / 5 else -it / 5 }) togetherWith
                        (fadeOut(tween(170)) + slideOutHorizontally(tween(200)) { if (forward) -it / 5 else it / 5 })
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                label = "settings_tab_transition"
            ) { tab ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (tab) {
                        SettingsDockTab.ACCOUNT -> {
                            // 1. Modern Profile Hero Card
                            StaggeredEntrance(index = 0) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 8.dp else 12.dp, RoundedCornerShape(28.dp))
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(style.cardSurface)
                                        .border(1.2.dp, style.cardBorder, RoundedCornerShape(28.dp))
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    AccountProfileAvatar(
                                        customAvatarPath = customAvatarPath,
                                        googlePhotoUrl = currentUser?.photoUrl?.toString(),
                                        displayName = currentUser?.displayName ?: currentUser?.email,
                                        size = 92.dp,
                                        showCameraBadge = true,
                                        modifier = Modifier.testTag("pick_account_avatar_button"),
                                        onClick = onPickAccountAvatar
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(style.barGradientStart, style.barGradientEnd)
                                                    )
                                                )
                                                .bouncyClickable(onClick = onPickAccountAvatar)
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = null,
                                                tint = style.valueLight,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "تغيير صورة الحساب",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp
                                            )
                                        }

                                        if (!customAvatarPath.isNullOrBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0x22D9383A))
                                                    .bouncyClickable(onClick = onResetAccountAvatar)
                                                    .testTag("reset_account_avatar_button"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "حذف صورة الحساب المخصصة",
                                                    tint = Color(0xFFD9383A),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Compact Animated Sync Stats Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(style.primaryBright.copy(alpha = if (isDark) 0.14f else 0.09f))
                                                .border(1.dp, style.primaryBright.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                                .padding(vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$localVaultCount",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = style.primaryBright
                                            )
                                            Text(
                                                text = "مستمسك محلي",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = mutedColor
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(style.valueLight.copy(alpha = if (isDark) 0.14f else 0.16f))
                                                .border(1.dp, style.valueDark.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                                                .padding(vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$cloudSyncedCount",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isDark) style.valueLight else style.valueDark
                                            )
                                            Text(
                                                text = "متزامن سحابياً",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = mutedColor
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Google Account & Cloud Sync Card
                            StaggeredEntrance(index = 1) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(style.cardSurface)
                                        .border(1.1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (currentUser != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = currentUser.displayName?.takeIf { it.isNotBlank() } ?: "حساب Google متصل",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.5.sp,
                                                color = textColor
                                            )
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = style.primaryBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = currentUser.email ?: "",
                                            fontSize = 12.sp,
                                            color = mutedColor
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = onSyncCloudNow,
                                                enabled = !isCloudSyncing,
                                                shape = RoundedCornerShape(15.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = style.barGradientStart,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier
                                                    .weight(1.35f)
                                                    .height(48.dp)
                                            ) {
                                                if (isCloudSyncing) {
                                                    CircularProgressIndicator(
                                                        color = Color.White,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("جارٍ المزامنة…", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.CloudSync,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("مزامنة السحابة", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = onSignOut,
                                                shape = RoundedCornerShape(15.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                                    contentDescription = null,
                                                    tint = Color(0xFFD9383A),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "خروج",
                                                    color = Color(0xFFD9383A),
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(if (isDark) Color.White.copy(alpha = 0.05f) else style.bgStart)
                                                .border(1.dp, style.cardBorder, RoundedCornerShape(18.dp))
                                                .bouncyClickable {
                                                    if (!isSigningIn) {
                                                        authError = null
                                                        isSigningIn = true
                                                        coroutineScope.launch {
                                                            onGoogleSignInClicked(
                                                                activityContext = context,
                                                                credentialManager = credentialManager,
                                                                clientId = clientId,
                                                                onSuccess = { user ->
                                                                    isSigningIn = false
                                                                    onSignedIn(user)
                                                                },
                                                                onError = { err ->
                                                                    isSigningIn = false
                                                                    authError = err
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                                .padding(14.dp)
                                                .testTag("settings_google_sign_in_button"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .shadow(4.dp, CircleShape)
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                                    .border(1.5.dp, style.valueDark, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSigningIn) {
                                                    CircularProgressIndicator(
                                                        color = style.primaryDeep,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    GoogleLogoBadge(modifier = Modifier.size(28.dp))
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "تسجيل الدخول بحساب Google",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = textColor
                                                )
                                                Text(
                                                    text = "انقر لربط حسابك ومزامنة الحافظة الرقمية سحابياً",
                                                    fontSize = 11.5.sp,
                                                    color = mutedColor
                                                )
                                            }
                                        }

                                        if (authError != null) {
                                            Text(
                                                text = authError ?: "",
                                                color = Color(0xFFD9383A),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Digital Vault Lock & Biometrics Security Card
                            StaggeredEntrance(index = 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(style.cardSurface)
                                        .border(
                                            1.2.dp,
                                            if (vaultSecurityState.isLockEnabled) {
                                                style.primaryBright.copy(alpha = 0.45f)
                                            } else {
                                                style.cardBorder
                                            },
                                            RoundedCornerShape(24.dp)
                                        )
                                        .bouncyClickable { showVaultSecurityDialog = true }
                                        .padding(16.dp)
                                        .testTag("settings_vault_security_card"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(style.barGradientStart, style.barGradientEnd)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (vaultSecurityState.isLockEnabled) Icons.Default.Security else Icons.Default.Lock,
                                            contentDescription = "حماية الحافظة الرقمية",
                                            tint = style.valueLight,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "قفل وحماية الحافظة الرقمية",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = textColor
                                        )
                                        Text(
                                            text = when {
                                                vaultSecurityState.isLockEnabled && vaultSecurityState.isBiometricEnabled ->
                                                    "مفعّل • كلمة مرور + بصمة الإصبع"
                                                vaultSecurityState.isLockEnabled ->
                                                    "مفعّل • محمية بكلمة مرور وتلميح"
                                                else ->
                                                    "أضف كلمة مرور وبصمة إصبع لحماية هوياتك"
                                            },
                                            fontSize = 11.5.sp,
                                            color = if (vaultSecurityState.isLockEnabled) style.primaryBright else mutedColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(
                                        imageVector = if (vaultSecurityState.isBiometricEnabled) Icons.Default.Fingerprint else Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = style.primaryBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        SettingsDockTab.THEME -> {
                            // Daytime vs Nighttime Visual Mode Selector
                            StaggeredEntrance(index = 0) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(style.cardSurface)
                                        .border(1.2.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsSectionHeader(
                                        icon = Icons.Outlined.LightMode,
                                        title = "مظهر الإضاءة (النهاري والليلي)"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        DayNightShowcaseIconCard(
                                            title = "الوضع النهاري",
                                            subtitle = "مشرق وزجاجي فاتح",
                                            icon = Icons.Outlined.LightMode,
                                            isSelected = !isDark,
                                            bgBrush = Brush.linearGradient(
                                                listOf(
                                                    currentThemePalette.bgLightStart,
                                                    currentThemePalette.bgLightEnd
                                                )
                                            ),
                                            headerBarBrush = Brush.linearGradient(
                                                listOf(
                                                    currentThemePalette.primaryMid,
                                                    currentThemePalette.primaryBright
                                                )
                                            ),
                                            badgeColor = style.valueDark,
                                            textColor = currentThemePalette.inkLight,
                                            iconTint = Color(0xFFD97706),
                                            testTag = "light_mode_icon",
                                            modifier = Modifier.weight(1f),
                                            onClick = { onSetDarkMode(false) }
                                        )

                                        DayNightShowcaseIconCard(
                                            title = "الوضع الليلي",
                                            subtitle = "داكن ومريح للعين",
                                            icon = Icons.Outlined.DarkMode,
                                            isSelected = isDark,
                                            bgBrush = Brush.linearGradient(
                                                listOf(
                                                    currentThemePalette.bgDarkStart,
                                                    currentThemePalette.bgDarkEnd
                                                )
                                            ),
                                            headerBarBrush = Brush.linearGradient(
                                                listOf(
                                                    currentThemePalette.primaryDeep,
                                                    currentThemePalette.surfaceDark
                                                )
                                            ),
                                            badgeColor = style.valueLight,
                                            textColor = currentThemePalette.inkDark,
                                            iconTint = Color(0xFFFDE68A),
                                            testTag = "dark_mode_icon",
                                            modifier = Modifier.weight(1f),
                                            onClick = { onSetDarkMode(true) }
                                        )
                                    }
                                }
                            }

                            // 6 Circular Animated Theme Palettes
                            StaggeredEntrance(index = 1) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(style.cardSurface)
                                        .border(1.2.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsSectionHeader(
                                        icon = Icons.Default.Palette,
                                        title = "ألوان ثيم التطبيق"
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                        maxItemsInEachRow = 3
                                    ) {
                                        AppThemePalette.entries.forEach { palette ->
                                            val isSelected = palette == currentThemePalette
                                            val swatchScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.09f else 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                label = "theme_swatch_scale_${palette.id}"
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .width(96.dp)
                                                    .bouncyClickable(pressedScale = 0.90f) { onSelectThemePalette(palette) }
                                                    .testTag("theme_palette_${palette.id}"),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(58.dp)
                                                        .scale(swatchScale)
                                                        .shadow(if (isSelected) 10.dp else 4.dp, CircleShape)
                                                        .clip(CircleShape)
                                                        .border(
                                                            width = if (isSelected) 3.dp else 1.5.dp,
                                                            color = if (isSelected) style.valueDark else style.cardBorder,
                                                            shape = CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        drawCircle(
                                                            brush = Brush.linearGradient(
                                                                colors = if (isDark) {
                                                                    listOf(palette.primaryDeep, palette.primaryBright)
                                                                } else {
                                                                    listOf(palette.primaryMid, palette.primaryBright)
                                                                }
                                                            )
                                                        )
                                                        drawArc(
                                                            color = if (isDark) palette.bgDarkEnd else palette.bgLightEnd,
                                                            startAngle = 135f,
                                                            sweepAngle = 180f,
                                                            useCenter = true,
                                                            size = Size(size.width, size.height)
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) style.valueLight else Color.White.copy(alpha = 0.9f)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Palette,
                                                            contentDescription = palette.arabicName,
                                                            tint = if (isSelected) style.valueInk else palette.primaryDeep,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = palette.arabicName,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 11.5.sp,
                                                    color = if (isSelected) {
                                                        if (isDark) style.highlightAccent else style.primaryDeep
                                                    } else {
                                                        textColor
                                                    },
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsDockTab.BARS -> {
                            // Live Preview Strip of Current Bar & Value Accent
                            StaggeredEntrance(index = 0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(10.dp, RoundedCornerShape(22.dp))
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                                        .border(1.2.dp, style.valueLight.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "معاينة شريط التطبيق المباشرة",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                        Text(
                                            text = currentBarPalette.arabicName,
                                            color = style.valueLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "زر تفاعلي",
                                            color = style.valueInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }

                            // 6 Animated Circular Bar & Value Coordinator Icons
                            StaggeredEntrance(index = 1) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(style.cardSurface)
                                        .border(1.2.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsSectionHeader(
                                        icon = Icons.Default.ColorLens,
                                        title = "ألوان البارات والقيم (انقر للتطبيق الفوري)"
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                        maxItemsInEachRow = 3
                                    ) {
                                        BarAndValueAccentPalette.entries.forEach { barPalette ->
                                            val isSelected = barPalette == currentBarPalette
                                            val previewBarStart = if (barPalette.useThemeForBars) {
                                                if (isDark) currentThemePalette.primaryDeep else currentThemePalette.primaryMid
                                            } else {
                                                barPalette.barStart
                                            }
                                            val previewBarEnd = if (barPalette.useThemeForBars) {
                                                if (isDark) currentThemePalette.primaryMid else currentThemePalette.primaryBright
                                            } else {
                                                barPalette.barEnd
                                            }

                                            val barScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.09f else 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                label = "bar_swatch_scale_${barPalette.id}"
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .width(96.dp)
                                                    .bouncyClickable(pressedScale = 0.90f) { onSelectBarPalette(barPalette) }
                                                    .testTag("bar_palette_${barPalette.id}"),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(58.dp)
                                                        .scale(barScale)
                                                        .shadow(if (isSelected) 10.dp else 4.dp, CircleShape)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(previewBarStart, previewBarEnd)
                                                            )
                                                        )
                                                        .border(
                                                            width = if (isSelected) 3.dp else 1.5.dp,
                                                            color = if (isSelected) barPalette.valueDark else style.cardBorder,
                                                            shape = CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                Brush.linearGradient(
                                                                    listOf(barPalette.valueLight, barPalette.valueDark)
                                                                )
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = "مفعل",
                                                                tint = barPalette.valueInk,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Text(
                                                    text = barPalette.arabicName,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    color = if (isSelected) {
                                                        if (isDark) style.highlightAccent else style.primaryDeep
                                                    } else {
                                                        textColor
                                                    },
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Floating Animated Settings Bottom Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .shadow(14.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(style.cardSurface.copy(alpha = if (isDark) 0.95f else 0.98f))
                    .border(1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsDockTab.entries.forEach { tab ->
                    AnimatedStudioDockTool(
                        label = tab.title,
                        icon = tab.icon,
                        isActive = activeTab == tab,
                        testTag = tab.testTag,
                        onClick = { activeTab = tab },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showVaultSecurityDialog) {
        VaultSecuritySettingsDialog(
            isDark = isDark,
            securityState = vaultSecurityState,
            currentUser = currentUser,
            onEnableOrChangePassword = onEnableOrChangeVaultPassword,
            onToggleBiometric = onToggleVaultBiometric,
            onUpdateHintOnly = onUpdateVaultHint,
            onDisableLock = onDisableVaultLock,
            onVerifyCurrentPassword = onVerifyCurrentVaultPassword,
            onAccountLinked = onSignedIn,
            onDismiss = { showVaultSecurityDialog = false }
        )
    }
}

/**
 * Miniature visual preview card for Daytime (الوضع النهاري) vs Nighttime (الوضع الليلي)
 * showing how the theme, top bar, and surface look in each mode.
 */
@Composable
private fun DayNightShowcaseIconCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    bgBrush: Brush,
    headerBarBrush: Brush,
    badgeColor: Color,
    textColor: Color,
    iconTint: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "day_night_scale_$testTag"
    )
    Column(
        modifier = modifier
            .scale(cardScale)
            .shadow(if (isSelected) 10.dp else 3.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) style.primaryBright else style.cardBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .bouncyClickable(pressedScale = 0.94f, onClick = onClick)
            .padding(12.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Miniature App Screen Preview Header Bar + Icon Circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(headerBarBrush)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(badgeColor)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = style.primaryBright,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = textColor
            )
        }

        Text(
            text = subtitle,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (style.isDark) style.highlightAccent else style.primaryDeep,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = title,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = if (style.isDark) style.highlightAccent else style.primaryDeep
        )
    }
}
