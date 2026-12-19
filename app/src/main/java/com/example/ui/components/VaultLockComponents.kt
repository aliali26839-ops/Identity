package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.BiometricAvailability
import com.example.util.VaultSecurityManager
import com.example.util.VaultSecurityState
import com.example.util.findFragmentActivity
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// =================================================================================================
// 1. FULL-SCREEN ANIMATED VAULT LOCK GATE (Password + Fingerprint Biometrics + Forgot Password)
// =================================================================================================
@Composable
fun VaultLockGateScreen(
    isDark: Boolean,
    securityState: VaultSecurityState,
    currentUser: FirebaseUser?,
    savedDocCount: Int,
    onBack: () -> Unit,
    onVerifyPassword: (String) -> Boolean,
    onBiometricUnlocked: () -> Unit,
    onResetPasswordAfterEmailVerification: (newPassword: String, newHint: String) -> Unit,
    onAccountLinked: (FirebaseUser) -> Unit
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val biometricAvailability = remember(context) {
        VaultSecurityManager.checkBiometricAvailability(context)
    }
    val canUseBiometrics = securityState.isBiometricEnabled &&
        biometricAvailability == BiometricAvailability.AVAILABLE

    // Horizontal spring shake animation on wrong password
    val shakeOffset = remember { Animatable(0f) }

    fun triggerWrongPasswordShake(msg: String) {
        errorText = msg
        coroutineScope.launch {
            shakeOffset.snapTo(0f)
            val pattern = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            for (target in pattern) {
                shakeOffset.animateTo(target, tween(45, easing = LinearEasing))
            }
        }
    }

    fun triggerBiometricPrompt() {
        val activity = context.findFragmentActivity()
        if (activity == null) {
            errorText = "تعذّر تشغيل مستشعر البصمة، يرجى إدخال كلمة المرور"
            return
        }
        errorText = null
        VaultSecurityManager.launchVaultBiometricPrompt(
            activity = activity,
            onSuccess = onBiometricUnlocked,
            onError = { err ->
                if (!err.isNullOrBlank()) {
                    errorText = err
                }
            }
        )
    }

    // Automatically launch native fingerprint prompt once when entering locked vault
    LaunchedEffect(canUseBiometrics) {
        if (canUseBiometrics) {
            delay(280)
            triggerBiometricPrompt()
        }
    }

    val infinite = rememberInfiniteTransition(label = "vault_lock_gate_motion")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vault_lock_orbit"
    )
    val fpPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vault_fp_pulse"
    )

    fun submitPassword() {
        if (passwordInput.isEmpty()) {
            triggerWrongPasswordShake("يرجى إدخال كلمة مرور الحافظة أولاً")
            return
        }
        if (onVerifyPassword(passwordInput)) {
            errorText = null
        } else {
            passwordInput = ""
            triggerWrongPasswordShake("كلمة المرور غير صحيحة — حاول مرة أخرى أو استخدم «نسيت كلمة المرور»")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("vault_lock_gate_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Row with Back Pill & Protected Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .shadow(if (isDark) 4.dp else 8.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(style.cardSurface)
                        .border(1.dp, style.cardBorder, RoundedCornerShape(50))
                        .bouncyClickable(onClick = onBack)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("vault_lock_back_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = style.ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "رجوع",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(style.primaryBright.copy(alpha = if (isDark) 0.22f else 0.14f))
                        .border(1.dp, style.primaryBright.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = style.primaryBright,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$savedDocCount مستمسك محمي",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Animated Orbital Security Shield Emblem (shakes on wrong password!)
            Box(
                modifier = Modifier
                    .size(156.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.43f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                style.primaryBright.copy(alpha = 0.26f),
                                style.valueLight.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = c,
                            radius = r * 1.15f
                        ),
                        radius = r * 1.15f,
                        center = c
                    )

                    rotate(degrees = orbitAngle, pivot = c) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    style.primaryBright,
                                    style.valueLight,
                                    Color.Transparent
                                ),
                                center = c
                            ),
                            startAngle = 0f,
                            sweepAngle = 155f,
                            useCenter = false,
                            topLeft = Offset(c.x - r, c.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    rotate(degrees = -orbitAngle * 0.7f, pivot = c) {
                        drawArc(
                            color = style.valueLight.copy(alpha = 0.55f),
                            startAngle = 180f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 1.12f, c.y - r * 1.12f),
                            size = Size(r * 2.24f, r * 2.24f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .shadow(18.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(style.barGradientStart, style.barGradientEnd)
                            )
                        )
                        .border(2.dp, style.valueLight.copy(alpha = 0.85f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "الحافظة مقفلة",
                        tint = style.valueLight,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "الحافظة الرقمية محمية",
                fontSize = 23.sp,
                fontWeight = FontWeight.Black,
                color = style.ink,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = if (canUseBiometrics) {
                    "أدخل كلمة المرور أو استخدم بصمة الإصبع للوصول إلى هوياتك ومستمسكاتك الخاصة"
                } else {
                    "أدخل كلمة المرور السرية لفتح الحافظة والوصول إلى هوياتك ومستمسكاتك"
                },
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = style.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 350.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Main Password Input Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    .shadow(if (isDark) 10.dp else 16.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(style.cardSurface)
                    .border(1.2.dp, style.cardBorder, RoundedCornerShape(28.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        errorText = null
                    },
                    label = { Text("كلمة مرور الحافظة") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitPassword() }),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = style.primaryBright
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPassword) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                tint = style.muted
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.primaryBright,
                        unfocusedBorderColor = style.cardBorder,
                        focusedLabelColor = style.primaryBright,
                        cursorColor = style.primaryBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_lock_password_input")
                )

                AnimatedVisibility(
                    visible = errorText != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DangerRed.copy(alpha = 0.13f))
                            .border(1.dp, DangerRed.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = errorText ?: "",
                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Primary Unlock Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(10.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(style.barGradientStart, style.barGradientEnd)
                            )
                        )
                        .border(1.2.dp, style.valueLight.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                        .bouncyClickable(onClick = ::submitPassword)
                        .testTag("vault_unlock_submit_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فتح الحافظة الرقمية",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                // Native Biometric Unlock Button (Fingerprint / Face)
                if (canUseBiometrics) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        style.valueLight.copy(alpha = if (isDark) 0.22f else 0.26f),
                                        style.primaryBright.copy(alpha = if (isDark) 0.20f else 0.14f)
                                    )
                                )
                            )
                            .border(1.3.dp, style.valueLight.copy(alpha = 0.80f), RoundedCornerShape(16.dp))
                            .bouncyClickable(onClick = ::triggerBiometricPrompt)
                            .testTag("vault_biometric_unlock_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "فتح ببصمة الإصبع",
                            tint = if (isDark) style.valueLight else style.primaryDeep,
                            modifier = Modifier
                                .size(26.dp)
                                .scale(fpPulse)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = "الفتح ببصمة الإصبع / المقاييس الحيوية",
                            color = style.ink,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }

                // Forgot Password Button (Hint OR Account-Gated Email Reset)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .bouncyClickable { showForgotDialog = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("vault_forgot_password_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = null,
                        tint = style.primaryBright,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "نسيت كلمة المرور؟",
                        color = style.primaryBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showForgotDialog) {
        VaultForgotPasswordDialog(
            isDark = isDark,
            passwordHint = securityState.passwordHint,
            currentUser = currentUser,
            onAccountLinked = onAccountLinked,
            onPasswordReset = { newPass, newHint ->
                showForgotDialog = false
                onResetPasswordAfterEmailVerification(newPass, newHint)
            },
            onDismiss = { showForgotDialog = false }
        )
    }
}

// =================================================================================================
// 2. FORGOT PASSWORD RECOVERY DIALOG (1. Password Hint + 2. Account-Gated Email Recovery)
// =================================================================================================
private enum class ForgotRecoveryTab {
    HINT,
    EMAIL_RESET
}

@Composable
fun VaultForgotPasswordDialog(
    isDark: Boolean,
    passwordHint: String,
    currentUser: FirebaseUser?,
    onAccountLinked: (FirebaseUser) -> Unit,
    onPasswordReset: (newPassword: String, newHint: String) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val clientId = remember { context.getString(R.string.default_web_client_id) }

    var activeTab by remember { mutableStateOf(ForgotRecoveryTab.HINT) }
    var isProcessing by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isEmailVerifiedForReset by remember { mutableStateOf(false) }

    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var newHint by remember { mutableStateOf(passwordHint) }
    var showNewPass by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(28.dp),
            color = style.cardSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .border(1.3.dp, style.cardBorder, RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HelpOutline,
                                contentDescription = null,
                                tint = style.valueLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "استعادة كلمة المرور",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = style.ink
                            )
                            Text(
                                text = "عرض التلميح أو التغيير عبر البريد",
                                fontSize = 11.5.sp,
                                color = style.muted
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

                // Segmented 2-Option Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(style.primaryDeep.copy(alpha = if (isDark) 0.25f else 0.08f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RecoveryOptionChip(
                        title = "تلميح كلمة المرور",
                        icon = Icons.Default.Lightbulb,
                        selected = activeTab == ForgotRecoveryTab.HINT,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("forgot_tab_hint"),
                        onClick = {
                            activeTab = ForgotRecoveryTab.HINT
                            errorMessage = null
                        }
                    )
                    RecoveryOptionChip(
                        title = "عبر البريد الإلكتروني",
                        icon = Icons.Default.Email,
                        selected = activeTab == ForgotRecoveryTab.EMAIL_RESET,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("forgot_tab_email"),
                        onClick = {
                            activeTab = ForgotRecoveryTab.EMAIL_RESET
                            errorMessage = null
                        }
                    )
                }

                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f)) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 0.96f))
                    },
                    label = "forgot_tab_content"
                ) { tab ->
                    when (tab) {
                        ForgotRecoveryTab.HINT -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(style.valueLight.copy(alpha = if (isDark) 0.14f else 0.18f))
                                    .border(1.2.dp, style.valueLight.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = style.valueDark,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "تلميح كلمة المرور المحفوظ",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = style.ink
                                )
                                if (passwordHint.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(style.cardSurface)
                                            .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "« $passwordHint »",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = style.primaryBright,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "لم تقم بإضافة تلميح عند إنشاء كلمة المرور. يمكنك استخدام خيار التغيير عبر البريد الإلكتروني بعد ربط حسابك.",
                                        fontSize = 12.5.sp,
                                        color = style.muted,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }

                        ForgotRecoveryTab.EMAIL_RESET -> {
                            val linkedEmail = currentUser?.email
                            if (currentUser == null || linkedEmail.isNullOrBlank()) {
                                // STRICTLY ACCOUNT-GATED: Locked until user links a Google Account!
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(DangerRed.copy(alpha = if (isDark) 0.14f else 0.08f))
                                        .border(1.2.dp, DangerRed.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(DangerRed.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "ميزة مقفلة",
                                            tint = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = "هذه الميزة تتطلب ربط حساب أولاً",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = style.ink,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "لا يمكن فتح ميزة تغيير كلمة مرور الحافظة عبر رسالة البريد الإلكتروني إلا بعد ربط التطبيق بحساب Google الخاص بك.",
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = style.muted,
                                        textAlign = TextAlign.Center
                                    )

                                    if (errorMessage != null) {
                                        Text(
                                            text = errorMessage!!,
                                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            if (!isProcessing) {
                                                errorMessage = null
                                                isProcessing = true
                                                coroutineScope.launch {
                                                    onGoogleSignInClicked(
                                                        activityContext = context,
                                                        credentialManager = credentialManager,
                                                        clientId = clientId,
                                                        onSuccess = { user ->
                                                            isProcessing = false
                                                            onAccountLinked(user)
                                                        },
                                                        onError = { err ->
                                                            isProcessing = false
                                                            errorMessage = err
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                        enabled = !isProcessing,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = style.primaryBright,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("forgot_link_google_account_button")
                                    ) {
                                        if (isProcessing) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.VerifiedUser,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "ربط حساب Google لتفعيل الميزة",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                    }
                                }
                            } else if (!isEmailVerifiedForReset) {
                                // Account is Linked -> Step 1: Send verification email & confirm Google email ownership
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(style.primaryBright.copy(alpha = if (isDark) 0.14f else 0.09f))
                                        .border(1.2.dp, style.primaryBright.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MarkEmailRead,
                                        contentDescription = null,
                                        tint = style.primaryBright,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "التحقق عبر البريد الإلكتروني المربوط",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = style.ink,
                                        textAlign = TextAlign.Center
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(style.cardSurface)
                                            .border(1.dp, style.cardBorder, RoundedCornerShape(50))
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = linkedEmail,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = style.primaryBright
                                        )
                                    }
                                    Text(
                                        text = "سيتم إرسال إشعار تحقق إلى بريدك الإلكتروني وتأكيد ملكية حسابك عبر Google قبل السماح بتغيير كلمة مرور الحافظة.",
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = style.muted,
                                        textAlign = TextAlign.Center
                                    )

                                    if (errorMessage != null) {
                                        Text(
                                            text = errorMessage!!,
                                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            if (!isProcessing) {
                                                errorMessage = null
                                                statusMessage = null
                                                isProcessing = true
                                                coroutineScope.launch {
                                                    val res = VaultSecurityManager.verifyLinkedAccountAndSendRecoveryEmail(
                                                        activityContext = context,
                                                        credentialManager = credentialManager,
                                                        clientId = clientId,
                                                        expectedEmail = linkedEmail
                                                    )
                                                    isProcessing = false
                                                    res.onSuccess { msg ->
                                                        statusMessage = msg
                                                        isEmailVerifiedForReset = true
                                                    }.onFailure { err ->
                                                        errorMessage = err.message ?: "تعذّر تأكيد البريد الإلكتروني"
                                                    }
                                                }
                                            }
                                        },
                                        enabled = !isProcessing,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = style.primaryBright,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("forgot_send_email_verify_button")
                                    ) {
                                        if (isProcessing) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "إرسال رسالة التحقق وتأكيد البريد",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Step 2: Verified! Enter new Vault Password + Hint
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!statusMessage.isNullOrBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(style.primaryBright.copy(alpha = 0.14f))
                                                .border(1.dp, style.primaryBright.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = style.primaryBright,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = statusMessage!!,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = style.ink,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = newPassword,
                                        onValueChange = {
                                            newPassword = it
                                            errorMessage = null
                                        },
                                        label = { Text("كلمة المرور الجديدة (4 أحرف/أرقام على الأقل)") },
                                        singleLine = true,
                                        visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                                        trailingIcon = {
                                            IconButton(onClick = { showNewPass = !showNewPass }) {
                                                Icon(
                                                    imageVector = if (showNewPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = confirmNewPassword,
                                        onValueChange = {
                                            confirmNewPassword = it
                                            errorMessage = null
                                        },
                                        label = { Text("تأكيد كلمة المرور الجديدة") },
                                        singleLine = true,
                                        visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = newHint,
                                        onValueChange = { newHint = it },
                                        label = { Text("تلميح جديد لكلمة المرور (لتذكيرك)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (errorMessage != null) {
                                        Text(
                                            text = errorMessage!!,
                                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            when {
                                                newPassword.length < 4 -> {
                                                    errorMessage = "كلمة المرور يجب أن تكون 4 خانات على الأقل"
                                                }
                                                newPassword != confirmNewPassword -> {
                                                    errorMessage = "كلمتا المرور غير متطابقتين"
                                                }
                                                else -> {
                                                    onPasswordReset(newPassword, newHint)
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = style.primaryBright,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("forgot_save_new_password_button")
                                    ) {
                                        Text(
                                            text = "حفظ كلمة المرور الجديدة وفتح الحافظة",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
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

@Composable
private fun RecoveryOptionChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                } else {
                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) style.valueLight else style.muted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else style.ink,
            maxLines = 1
        )
    }
}

// =================================================================================================
// 3. VAULT SECURITY SETUP & MANAGEMENT DIALOG (Set / Change Password, Hint, Fingerprint, Account Link)
// =================================================================================================
@Composable
fun VaultSecuritySettingsDialog(
    isDark: Boolean,
    securityState: VaultSecurityState,
    currentUser: FirebaseUser?,
    onEnableOrChangePassword: (password: String, hint: String, biometricEnabled: Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onUpdateHintOnly: (String) -> Unit,
    onDisableLock: (currentPassword: String) -> Boolean,
    onVerifyCurrentPassword: (String) -> Boolean,
    onAccountLinked: (FirebaseUser) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val clientId = remember { context.getString(R.string.default_web_client_id) }

    val biometricAvailability = remember(context) {
        VaultSecurityManager.checkBiometricAvailability(context)
    }

    var currentPasswordInput by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordHint by remember { mutableStateOf(securityState.passwordHint) }
    var biometricChecked by remember(securityState.isBiometricEnabled) {
        mutableStateOf(
            if (securityState.isLockEnabled) {
                securityState.isBiometricEnabled
            } else {
                biometricAvailability == BiometricAvailability.AVAILABLE
            }
        )
    }
    var showPasswords by remember { mutableStateOf(false) }
    var showChangePasswordFields by remember { mutableStateOf(false) }
    var showDisableConfirm by remember { mutableStateOf(false) }
    var disablePasswordInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLinkingGoogle by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 470.dp),
            shape = RoundedCornerShape(28.dp),
            color = style.cardSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .border(1.3.dp, style.cardBorder, RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = style.valueLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "حماية وقفل الحافظة الرقمية",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Black,
                                color = style.ink
                            )
                            Text(
                                text = if (securityState.isLockEnabled) {
                                    "الحافظة محمية بكلمة مرور سرية"
                                } else {
                                    "احمِ هوياتك بكلمة مرور وبصمة الإصبع"
                                },
                                fontSize = 11.5.sp,
                                color = if (securityState.isLockEnabled) style.primaryBright else style.muted,
                                fontWeight = FontWeight.Bold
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

                // Linked Email Recovery Status Card (clearly communicates Account Gate!)
                val linkedEmail = currentUser?.email
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (!linkedEmail.isNullOrBlank()) {
                                style.primaryBright.copy(alpha = if (isDark) 0.16f else 0.10f)
                            } else {
                                style.valueLight.copy(alpha = if (isDark) 0.14f else 0.16f)
                            }
                        )
                        .border(
                            1.dp,
                            if (!linkedEmail.isNullOrBlank()) {
                                style.primaryBright.copy(alpha = 0.35f)
                            } else {
                                style.valueLight.copy(alpha = 0.50f)
                            },
                            RoundedCornerShape(18.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (!linkedEmail.isNullOrBlank()) Icons.Default.MarkEmailRead else Icons.Default.Email,
                            contentDescription = null,
                            tint = if (!linkedEmail.isNullOrBlank()) style.primaryBright else style.valueDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (!linkedEmail.isNullOrBlank()) {
                                "استعادة البريد الإلكتروني مفعّلة"
                            } else {
                                "الاستعادة عبر البريد تتطلب ربط حساب"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.ink
                        )
                    }
                    Text(
                        text = if (!linkedEmail.isNullOrBlank()) {
                            "الحساب المربوط: $linkedEmail — يمكنك تغيير كلمة مرور الحافظة عبر بريدك في حال نسيانها."
                        } else {
                            "اربط حساب Google لتفعيل خيار تغيير كلمة المرور عبر البريد الإلكتروني عند نسيانها."
                        },
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = style.muted
                    )
                    if (linkedEmail.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (!isLinkingGoogle) {
                                    isLinkingGoogle = true
                                    errorMessage = null
                                    coroutineScope.launch {
                                        onGoogleSignInClicked(
                                            activityContext = context,
                                            credentialManager = credentialManager,
                                            clientId = clientId,
                                            onSuccess = { user ->
                                                isLinkingGoogle = false
                                                onAccountLinked(user)
                                            },
                                            onError = { err ->
                                                isLinkingGoogle = false
                                                errorMessage = err
                                            }
                                        )
                                    }
                                }
                            },
                            enabled = !isLinkingGoogle,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_security_link_google_btn")
                        ) {
                            if (isLinkingGoogle) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ربط حساب Google الآن",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }

                // Biometric Fingerprint Toggle Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(style.primaryDeep.copy(alpha = if (isDark) 0.20f else 0.06f))
                        .border(1.dp, style.cardBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "المقاييس الحيوية",
                            tint = style.primaryBright,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "الفتح ببصمة الإصبع (المقاييس الحيوية)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.ink
                            )
                            Text(
                                text = when (biometricAvailability) {
                                    BiometricAvailability.AVAILABLE -> "جاهز — افتح الحافظة فوراً ببصمتك"
                                    BiometricAvailability.NOT_ENROLLED -> "فعّل بصمة الإصبع من إعدادات جهازك أولاً"
                                    BiometricAvailability.UNAVAILABLE -> "المستشعر الحيوي غير متوفر على هذا الجهاز"
                                },
                                fontSize = 11.sp,
                                color = style.muted
                            )
                        }
                    }
                    Switch(
                        checked = biometricChecked && biometricAvailability == BiometricAvailability.AVAILABLE,
                        enabled = biometricAvailability == BiometricAvailability.AVAILABLE,
                        onCheckedChange = { checked ->
                            if (securityState.isLockEnabled) {
                                if (checked) {
                                    // Verify fingerprint once before activating!
                                    val act = context.findFragmentActivity()
                                    if (act != null) {
                                        VaultSecurityManager.launchVaultBiometricPrompt(
                                            activity = act,
                                            title = "تفعيل فتح الحافظة بالبصمة",
                                            subtitle = "أكّد بصمتك لتفعيل الفتح السريع للحافظة",
                                            onSuccess = {
                                                biometricChecked = true
                                                onToggleBiometric(true)
                                            },
                                            onError = { err ->
                                                if (!err.isNullOrBlank()) errorMessage = err
                                            }
                                        )
                                    }
                                } else {
                                    biometricChecked = false
                                    onToggleBiometric(false)
                                }
                            } else {
                                biometricChecked = checked
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = style.primaryBright
                        ),
                        modifier = Modifier.testTag("vault_biometric_toggle")
                    )
                }

                if (!securityState.isLockEnabled) {
                    // FIRST-TIME SETUP: Create Password + Confirm + Hint
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorMessage = null
                        },
                        label = { Text("كلمة مرور الحافظة (4 خانات على الأقل)") },
                        singleLine = true,
                        visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPasswords = !showPasswords }) {
                                Icon(
                                    imageVector = if (showPasswords) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_setup_password_input")
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMessage = null
                        },
                        label = { Text("تأكيد كلمة المرور") },
                        singleLine = true,
                        visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_setup_confirm_input")
                    )

                    OutlinedTextField(
                        value = passwordHint,
                        onValueChange = { passwordHint = it },
                        label = { Text("تلميح كلمة المرور (يظهر عند النسيان)") },
                        placeholder = { Text("مثال: سنة ميلادي أو اسم مدينتي") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = style.valueDark
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_setup_hint_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                newPassword.length < 4 -> {
                                    errorMessage = "يرجى إدخال كلمة مرور لا تقل عن 4 خانات"
                                }
                                newPassword != confirmPassword -> {
                                    errorMessage = "كلمتا المرور غير متطابقتين"
                                }
                                else -> {
                                    onEnableOrChangePassword(
                                        newPassword,
                                        passwordHint,
                                        biometricChecked && biometricAvailability == BiometricAvailability.AVAILABLE
                                    )
                                    onDismiss()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = style.primaryBright,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("vault_enable_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تفعيل كلمة مرور الحافظة",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    // ALREADY ENABLED: Update Hint, Change Password, or Disable Lock
                    OutlinedTextField(
                        value = passwordHint,
                        onValueChange = { passwordHint = it },
                        label = { Text("تلميح كلمة المرور المحفوظ") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = style.valueDark
                            )
                        },
                        trailingIcon = {
                            if (passwordHint.trim() != securityState.passwordHint) {
                                IconButton(
                                    onClick = {
                                        onUpdateHintOnly(passwordHint)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "حفظ التلميح",
                                        tint = style.primaryBright
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Change Password Expandable Section
                    OutlinedButton(
                        onClick = {
                            showChangePasswordFields = !showChangePasswordFields
                            showDisableConfirm = false
                            errorMessage = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showChangePasswordFields) "إخفاء تغيير كلمة المرور" else "تغيير كلمة المرور",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }

                    AnimatedVisibility(visible = showChangePasswordFields) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = currentPasswordInput,
                                onValueChange = {
                                    currentPasswordInput = it
                                    errorMessage = null
                                },
                                label = { Text("كلمة المرور الحالية") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = {
                                    newPassword = it
                                    errorMessage = null
                                },
                                label = { Text("كلمة المرور الجديدة") },
                                singleLine = true,
                                visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPasswords = !showPasswords }) {
                                        Icon(
                                            imageVector = if (showPasswords) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = {
                                    confirmPassword = it
                                    errorMessage = null
                                },
                                label = { Text("تأكيد كلمة المرور الجديدة") },
                                singleLine = true,
                                visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    when {
                                        !onVerifyCurrentPassword(currentPasswordInput) -> {
                                            errorMessage = "كلمة المرور الحالية غير صحيحة"
                                        }
                                        newPassword.length < 4 -> {
                                            errorMessage = "كلمة المرور الجديدة يجب أن تكون 4 خانات على الأقل"
                                        }
                                        newPassword != confirmPassword -> {
                                            errorMessage = "كلمتا المرور الجديدتان غير متطابقتين"
                                        }
                                        else -> {
                                            onEnableOrChangePassword(newPassword, passwordHint, biometricChecked)
                                            onDismiss()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = style.primaryBright,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("حفظ كلمة المرور الجديدة", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    // Disable Lock Section
                    OutlinedButton(
                        onClick = {
                            showDisableConfirm = !showDisableConfirm
                            showChangePasswordFields = false
                            errorMessage = null
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isDark) Color(0xFFFF8E8E) else DangerRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إيقاف قفل الحافظة", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }

                    AnimatedVisibility(visible = showDisableConfirm) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = disablePasswordInput,
                                onValueChange = {
                                    disablePasswordInput = it
                                    errorMessage = null
                                },
                                label = { Text("أدخل كلمة المرور الحالية لإيقاف القفل") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (onDisableLock(disablePasswordInput)) {
                                        onDismiss()
                                    } else {
                                        errorMessage = "كلمة المرور غير صحيحة"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DangerRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("تأكيد إيقاف القفل", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = if (isDark) Color(0xFFFF8E8E) else DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
