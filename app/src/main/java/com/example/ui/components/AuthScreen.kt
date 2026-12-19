package com.example.ui.components

import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BorderDark
import com.example.ui.theme.BorderLight
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GlassDark
import com.example.ui.theme.GlassLight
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.sin
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

suspend fun attemptAutoSignIn(
    activityContext: Context,
    credentialManager: CredentialManager,
    clientId: String,
    onSuccess: (FirebaseUser) -> Unit,
    onError: (String?) -> Unit
) {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    try {
        val result = credentialManager.getCredential(activityContext, request)
        handleSignIn(result.credential, onSuccess, onError)
    } catch (_: NoCredentialException) {
        // Silent failure: user hasn't authorized before; wait for interactive button click
        onError(null)
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Auto sign-in cancelled by user", e)
        onError(null)
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in failed: ${e.message}")
        onError(null)
    }
}

suspend fun onGoogleSignInClicked(
    activityContext: Context,
    credentialManager: CredentialManager,
    clientId: String,
    onSuccess: (FirebaseUser) -> Unit,
    onError: (String?) -> Unit
) {
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    try {
        val result = credentialManager.getCredential(activityContext, request)
        handleSignIn(result.credential, onSuccess, onError)
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Sign-in cancelled by user", e)
        onError("تم إلغاء تسجيل الدخول من قِبل المستخدم")
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Sign-in failed", e)
        onError("تعذّر تسجيل الدخول بحساب Google. تأكد من وجود حساب Google فعّال على الجهاز.")
    }
}

private suspend fun handleSignIn(
    credential: Credential,
    onSuccess: (FirebaseUser) -> Unit,
    onError: (String?) -> Unit
) {
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        try {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user
            if (user != null) {
                onSuccess(user)
            } else {
                onError("لم يتم العثور على بيانات المستخدم بعد المصادقة")
            }
        } catch (e: Exception) {
            Log.e("Auth", "Firebase signInWithCredential failed", e)
            onError("فشل ربط حساب Google مع قاعدة البيانات السحابية: ${e.localizedMessage ?: ""}")
        }
    } else {
        onError("نوع بيانات الاعتماد غير مدعوم")
    }
}

suspend fun signOutGoogleUser(
    credentialManager: CredentialManager,
    onSignedOut: () -> Unit
) {
    try {
        Firebase.auth.signOut()
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    } catch (e: Exception) {
        Log.w("Auth", "Error clearing credential state on sign-out", e)
    }
    onSignedOut()
}

private enum class AuthShowcaseScene(
    val stepLabel: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val highlightA: String,
    val highlightB: String,
    val orbitBadgeA: String,
    val orbitBadgeB: String,
    val icon: ImageVector
) {
    CLOUD_SYNC(
        stepLabel = "01 • المزامنة السحابية",
        shortTitle = "مزامنة سحابية",
        title = "حافظتك معك على كل أجهزتك",
        subtitle = "احفظ مستمسكاتك ووثائق عائلتك في السحابة بسلاسة لتستعيدها في أي وقت وبأي مكان دون فقدان.",
        highlightA = "نسخ احتياطي تلقائي",
        highlightB = "استعادة فورية وآمنة",
        orbitBadgeA = "تزامن حي",
        orbitBadgeB = "كل أجهزتك",
        icon = Icons.Default.CloudSync
    ),
    ENCRYPTED_VAULT(
        stepLabel = "02 • الحماية والتشفير",
        shortTitle = "حماية مشفرة",
        title = "خصوصية وأمان بأعلى معيار",
        subtitle = "صلاحيات وصول حصرية مرتبطة بحسابك الشخصي فقط لحماية هوياتك ووثائقك الرسمية بالكامل.",
        highlightA = "وصول حصري لحسابك",
        highlightB = "تشفير ومصادقة Google",
        orbitBadgeA = "قفل مشفّر",
        orbitBadgeB = "خصوصية 100%",
        icon = Icons.Default.Lock
    ),
    INSTANT_PRINT(
        stepLabel = "03 • الطباعة الاحترافية",
        shortTitle = "طباعة فورية",
        title = "مقاسات عراقية بدقة 1:1 مم",
        subtitle = "نظّم الهويات وصور المعاملات تلقائياً على ورقة A4 جاهزة للطباعة الفورية بأعلى نقاء 300 DPI.",
        highlightA = "دقة طباعة 300 DPI",
        highlightB = "مقاسات رسمية 1:1 مم",
        orbitBadgeA = "300 DPI",
        orbitBadgeB = "A4 • 1:1 مم",
        icon = Icons.Default.Print
    )
}

private const val AUTH_ONBOARDING_PAGE_COUNT = 4
private const val AUTH_SLIDE_AUTO_ADVANCE_MS = 3800

@Composable
fun GoogleAuthGateScreen(
    isDark: Boolean,
    isTimerActive: Boolean = true,
    onSignedIn: (FirebaseUser) -> Unit,
    onSkipSignIn: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val clientId = remember { context.getString(R.string.default_web_client_id) }
    val style = LocalAppVisualStyle.current

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { AUTH_ONBOARDING_PAGE_COUNT }
    )
    val activeSegmentProgress = remember { Animatable(0f) }

    // Attempt silent auto-sign-in for returning users
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            activityContext = context,
            credentialManager = credentialManager,
            clientId = clientId,
            onSuccess = { user ->
                isLoading = false
                onSignedIn(user)
            },
            onError = { _ ->
                isLoading = false
            }
        )
    }

    // Reliable Story-style Progress Loader:
    // Fills the active top segment smoothly from 0% -> 100%, and immediately flips to the next slide on completion.
    // Keyed on settledPage (NOT isScrollInProgress) so animateScrollToPage is never cancelled mid-transition!
    LaunchedEffect(pagerState.settledPage, isTimerActive) {
        val currentPage = pagerState.settledPage
        if (currentPage >= 3) {
            activeSegmentProgress.snapTo(1f)
            return@LaunchedEffect
        }
        activeSegmentProgress.snapTo(0f)
        if (!isTimerActive) return@LaunchedEffect

        val result = activeSegmentProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = AUTH_SLIDE_AUTO_ADVANCE_MS,
                easing = LinearEasing
            )
        )
        if (result.endReason == AnimationEndReason.Finished && pagerState.settledPage == currentPage) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(
                    page = (currentPage + 1).coerceAtMost(3),
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "auth_fullscreen_motion")
    val pulseDot by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auth_live_dot"
    )

    val isFinalePage = pagerState.currentPage == 3
    val activeScene = AuthShowcaseScene.entries.getOrNull(pagerState.currentPage)

    // Full-bleed edge-to-edge container — animated scenes cover 100% of the entire screen!
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-Screen Edge-to-Edge 4-Page HorizontalPager (3 Full-Viewport Kinetic Showcases -> Finale Sign-In)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
            val pageAlpha = (1f - absOffset * 0.45f).coerceIn(0.45f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = pageAlpha
                    }
            ) {
                if (page < AuthShowcaseScene.entries.size) {
                    val scene = AuthShowcaseScene.entries[page]
                    AuthFullScreenScenePage(
                        scene = scene,
                        pageOffset = pageOffset
                    )
                } else {
                    AuthFinaleSignInPage(
                        isDark = isDark,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onGoogleSignIn = {
                            if (!isLoading) {
                                errorMessage = null
                                isLoading = true
                                coroutineScope.launch {
                                    onGoogleSignInClicked(
                                        activityContext = context,
                                        credentialManager = credentialManager,
                                        clientId = clientId,
                                        onSuccess = { user ->
                                            isLoading = false
                                            onSignedIn(user)
                                        },
                                        onError = { err ->
                                            isLoading = false
                                            errorMessage = err
                                        }
                                    )
                                }
                            }
                        },
                        onSkipSignIn = onSkipSignIn
                    )
                }
            }
        }

        // 2. Floating Top Overlay: 4 Glowing Story Progress Bars + Clean Action Pill (NO Theme Toggle!)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bold, high-visibility Story Progress Bars — auto-advancing cleanly when filled!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until AUTH_ONBOARDING_PAGE_COUNT) {
                    val fillFraction = when {
                        index < pagerState.currentPage -> 1f
                        index == pagerState.currentPage -> activeSegmentProgress.value.coerceIn(0f, 1f)
                        else -> 0f
                    }
                    val trackColor = if (isFinalePage) {
                        if (isDark) Color.White.copy(alpha = 0.20f) else style.primaryDeep.copy(alpha = 0.18f)
                    } else {
                        Color.White.copy(alpha = 0.28f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.5.dp)
                            .clip(CircleShape)
                            .background(trackColor)
                            .clickable {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = index,
                                        animationSpec = tween(520, easing = FastOutSlowInEasing)
                                    )
                                }
                            }
                            .testTag("auth_story_bar_$index")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillFraction)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (isFinalePage) {
                                            listOf(style.primaryBright, style.valueDark)
                                        } else {
                                            listOf(style.valueLight, Color.White)
                                        }
                                    )
                                )
                        )
                    }
                }
            }

            // Clean Top Action Row (Theme Toggle & Replay Button Completely Removed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isFinalePage) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = isFinalePage,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.92f, animationSpec = tween(240))) togetherWith
                            (fadeOut(tween(180)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180)))
                    },
                    label = "auth_top_pill"
                ) { onFinale ->
                    if (!onFinale) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(50))
                                .bouncyClickable(pressedScale = 0.93f) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = 3,
                                            animationSpec = tween(560, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                                .padding(horizontal = 15.dp, vertical = 9.dp)
                                .testTag("auth_skip_intro_button")
                        ) {
                            Text(
                                text = "تخطي للدخول",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "تخطي إلى تسجيل الدخول",
                                tint = style.valueLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier
                                .shadow(if (isDark) 4.dp else 6.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(style.cardSurface)
                                .border(1.dp, style.cardBorder, RoundedCornerShape(50))
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .scale(pulseDot)
                                    .clip(CircleShape)
                                    .background(style.primaryBright)
                            )
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "بوابة الدخول الآمن",
                                tint = style.primaryBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "بوابة الدخول الآمن",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.ink
                            )
                        }
                    }
                }

                // Step Pill shown only on slides 0..2 (Replay button removed from Finale page)
                if (!isFinalePage && activeScene != null) {
                    AnimatedContent(
                        targetState = activeScene,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.92f)) togetherWith
                                (fadeOut(tween(160)) + scaleOut(targetScale = 0.92f))
                        },
                        label = "auth_step_pill"
                    ) { scene ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .border(1.dp, style.valueLight.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = scene.icon,
                                contentDescription = null,
                                tint = style.valueLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = scene.stepLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 3. Floating Bottom Navigation Deck over the Full-Screen Scene (Pages 0..2)
        AnimatedVisibility(
            visible = !isFinalePage,
            enter = fadeIn(tween(260)) + expandVertically(tween(260)),
            exit = fadeOut(tween(220)) + shrinkVertically(tween(240)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Luminous Animated Expanding Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (index in 0 until AUTH_ONBOARDING_PAGE_COUNT) {
                        val isSelected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 32.dp else 9.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "pager_dot_w_$index"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) style.valueLight else Color.White.copy(alpha = 0.36f),
                            animationSpec = tween(220),
                            label = "pager_dot_c_$index"
                        )
                        Box(
                            modifier = Modifier
                                .height(9.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = index,
                                            animationSpec = tween(520, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                        )
                    }
                }

                // Luminous Golden-Emerald Next / Get Started Pill Button
                val isLastShowcase = pagerState.currentPage == 2
                Row(
                    modifier = Modifier
                        .height(54.dp)
                        .shadow(16.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(style.valueLight, style.valueDark)
                            )
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                        .bouncyClickable(pressedScale = 0.94f) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = (pagerState.currentPage + 1).coerceAtMost(3),
                                    animationSpec = tween(580, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                        .padding(horizontal = 24.dp)
                        .testTag("auth_next_slide_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isLastShowcase) "ابدأ الآن" else "التالي",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.valueInk
                    )
                    Icon(
                        imageVector = if (isLastShowcase) Icons.Default.AutoAwesome else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (isLastShowcase) "الانتقال إلى تسجيل الدخول" else "الشريحة التالية",
                        tint = style.valueInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * True Full-Screen Edge-to-Edge Interactive Animated Showcase Slide (Pages 0, 1, 2).
 * Zero square/box container — the living interactive artwork spans 100% of the entire screen
 * from behind the status bar down to the navigation bar, responding to touches with luminous ripples!
 */
@Composable
private fun AuthFullScreenScenePage(
    scene: AuthShowcaseScene,
    pageOffset: Float
) {
    val style = LocalAppVisualStyle.current
    val coroutineScope = rememberCoroutineScope()
    val infiniteTransition = rememberInfiniteTransition(label = "fullscreen_scene_${scene.name}")

    // Interactive touch ripple state anywhere on the full-screen canvas!
    var tapRippleCenter by remember { mutableStateOf<Offset?>(null) }
    val tapRippleProgress = remember { Animatable(1f) }
    val medallionTapBump = remember { Animatable(1f) }

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scene_phase"
    )
    val radarSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scene_spin"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -11f,
        targetValue = 11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scene_float_y"
    )
    val scanOsc by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scene_scan_osc"
    )
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scene_breathe"
    )

    // Scene-tailored full-bleed atmospheric backdrop gradient
    val backdropColors = when (scene) {
        AuthShowcaseScene.CLOUD_SYNC -> listOf(
            style.primaryDeep,
            style.barGradientStart,
            style.primaryDeep.copy(alpha = 0.96f),
            Color(0xFF071B13)
        )
        AuthShowcaseScene.ENCRYPTED_VAULT -> listOf(
            Color(0xFF08221A),
            style.primaryDeep,
            style.barGradientEnd.copy(alpha = 0.88f),
            Color(0xFF061611)
        )
        AuthShowcaseScene.INSTANT_PRINT -> listOf(
            style.barGradientStart,
            style.primaryDeep,
            Color(0xFF0B291E),
            Color(0xFF06150F)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = backdropColors))
            .pointerInput(scene) {
                detectTapGestures { offset ->
                    tapRippleCenter = offset
                    coroutineScope.launch {
                        tapRippleProgress.snapTo(0f)
                        tapRippleProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
                        )
                    }
                    coroutineScope.launch {
                        medallionTapBump.snapTo(1.18f)
                        medallionTapBump.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = 0.38f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
            .testTag("auth_fullscreen_stage_${scene.name.lowercase()}")
    ) {
        // 1. FULL-SCREEN EDGE-TO-EDGE INTERACTIVE KINETIC CANVAS
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = pageOffset * -64f
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            // Position focal visual core in the upper-center golden ratio of the full screen
            val cy = h * 0.42f
            val minDim = size.minDimension

            // Expansive radiant core spotlight filling the full viewport
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.primaryBright.copy(alpha = 0.46f),
                        style.valueLight.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = h * 0.56f
                ),
                radius = h * 0.56f,
                center = Offset(cx, cy)
            )

            // Secondary glowing ambient orb near bottom-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.highlightAccent.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.14f, h * 0.82f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.14f, h * 0.82f)
            )

            // Full-screen constellation starfield scattered smoothly across entire display
            for (i in 0..15) {
                val ang = (i * 22.5 + radarSpin * (if (i % 2 == 0) 0.24 else -0.18)) * PI / 180.0
                val dist = minDim * (0.28f + (i % 5) * 0.14f)
                val sx = cx + (cos(ang) * dist).toFloat()
                val sy = cy + (sin(ang) * dist * 1.18f).toFloat()
                val starAlpha = (0.22f + 0.60f * sin((phase + i * 0.13f) * 2f * PI).toFloat().absoluteValue)
                drawCircle(
                    color = if (i % 2 == 0) style.valueLight.copy(alpha = starAlpha) else Color.White.copy(alpha = starAlpha),
                    radius = if (i % 3 == 0) 3.4.dp.toPx() else 2.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            when (scene) {
                AuthShowcaseScene.CLOUD_SYNC -> {
                    val rHuge = minDim * 0.64f
                    val rOuter = minDim * 0.48f
                    val rInner = minDim * 0.34f

                    // Huge outer full-bleed faint orbital ring reaching the screen edges
                    rotate(degrees = -radarSpin * 0.45f, pivot = Offset(cx, cy)) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.15f),
                            radius = rHuge,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 18f))
                            )
                        )
                        drawCircle(
                            color = style.highlightAccent.copy(alpha = 0.85f),
                            radius = 5.dp.toPx(),
                            center = Offset(cx - rHuge, cy)
                        )
                    }

                    // Counter-rotating main dashed orbital ring
                    rotate(degrees = radarSpin, pivot = Offset(cx, cy)) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.34f),
                            radius = rOuter,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f))
                            )
                        )
                        drawCircle(
                            color = style.valueLight,
                            radius = 6.5.dp.toPx(),
                            center = Offset(cx + rOuter, cy)
                        )
                    }

                    // Glowing golden inner sweep arc
                    rotate(degrees = -radarSpin * 1.3f, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, style.valueLight, Color.White, Color.Transparent),
                                center = Offset(cx, cy)
                            ),
                            startAngle = 15f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(cx - rInner, cy - rInner),
                            size = Size(rInner * 2f, rInner * 2f),
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // 3 Expanding full-screen cloud sync pulse waves
                    for (waveIdx in 0..2) {
                        val wt = (phase + waveIdx * 0.33f) % 1f
                        val waveR = rInner * (0.45f + wt * 1.65f)
                        drawCircle(
                            color = style.valueLight.copy(alpha = (1f - wt) * 0.45f),
                            radius = waveR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                    }

                    // 7 Luminous miniature ID-card packets gliding from bottom of screen into the cloud core
                    for (i in 0..6) {
                        val t = (phase + i * 0.143f) % 1f
                        val lane = (i - 3) * (w * 0.13f)
                        val px = cx + lane * (1f - t * 0.84f)
                        val py = h * 0.86f - t * (h * 0.44f)
                        val alphaCard = sin(t * PI).toFloat().coerceIn(0f, 1f)
                        val cardScale = 0.78f + 0.42f * sin(t * PI).toFloat()
                        val cw = 32.dp.toPx() * cardScale
                        val ch = 21.dp.toPx() * cardScale
                        drawRoundRect(
                            color = style.valueLight.copy(alpha = alphaCard * 0.90f),
                            topLeft = Offset(px - cw / 2f, py - ch / 2f),
                            size = Size(cw, ch),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = alphaCard * 0.88f),
                            topLeft = Offset(px - cw / 2f + 4.dp.toPx(), py - ch / 2f + 4.dp.toPx()),
                            size = Size(cw * 0.35f, ch * 0.50f),
                            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                        )
                    }
                }

                AuthShowcaseScene.ENCRYPTED_VAULT -> {
                    val r1 = minDim * 0.32f
                    val r2 = minDim * 0.46f
                    val r3 = minDim * 0.60f

                    // Full-screen subtle cryptographic grid lines
                    val gridStep = 44.dp.toPx()
                    var gx = gridStep
                    while (gx < w) {
                        drawLine(Color.White.copy(alpha = 0.05f), Offset(gx, 0f), Offset(gx, h), 1.dp.toPx())
                        gx += gridStep
                    }
                    var gy = gridStep
                    while (gy < h) {
                        drawLine(Color.White.copy(alpha = 0.05f), Offset(0f, gy), Offset(w, gy), 1.dp.toPx())
                        gy += gridStep
                    }

                    // Massive sweeping cryptographic radar spotlight cone
                    rotate(degrees = radarSpin * 1.15f, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    style.valueLight.copy(alpha = 0.26f),
                                    Color.White.copy(alpha = 0.40f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy)
                            ),
                            startAngle = 0f,
                            sweepAngle = 95f,
                            useCenter = true,
                            topLeft = Offset(cx - r3, cy - r3),
                            size = Size(r3 * 2f, r3 * 2f)
                        )
                    }

                    // Dual counter-rotating hexagonal shields
                    for ((hexR, speed, alphaVal) in listOf(
                        Triple(r2, 0.22f, 0.72f),
                        Triple(r3, -0.14f, 0.30f)
                    )) {
                        rotate(degrees = radarSpin * speed, pivot = Offset(cx, cy)) {
                            val hexPath = Path()
                            for (v in 0..5) {
                                val angleRad = (v * 60.0 - 90.0) * PI / 180.0
                                val vx = cx + (cos(angleRad) * hexR).toFloat()
                                val vy = cy + (sin(angleRad) * hexR).toFloat()
                                if (v == 0) hexPath.moveTo(vx, vy) else hexPath.lineTo(vx, vy)
                            }
                            hexPath.close()
                            drawPath(
                                path = hexPath,
                                color = style.valueLight.copy(alpha = alphaVal),
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                        }
                    }

                    // Inner crisp rotating sweep arc
                    rotate(degrees = -radarSpin * 1.1f, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, style.valueLight, Color.White, Color.Transparent),
                                center = Offset(cx, cy)
                            ),
                            startAngle = 0f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(cx - r1, cy - r1),
                            size = Size(r1 * 2f, r1 * 2f),
                            style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Full-width biometric verification laser beam gliding smoothly top to bottom
                    val beamY = h * (0.16f + 0.54f * scanOsc)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, style.valueLight.copy(alpha = 0.18f), Color.Transparent),
                            startY = beamY - 22.dp.toPx(),
                            endY = beamY + 22.dp.toPx()
                        ),
                        topLeft = Offset(0f, beamY - 22.dp.toPx()),
                        size = Size(w, 44.dp.toPx())
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, style.valueLight, Color.White, style.valueLight, Color.Transparent)
                        ),
                        start = Offset(w * 0.05f, beamY),
                        end = Offset(w * 0.95f, beamY),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                AuthShowcaseScene.INSTANT_PRINT -> {
                    // Full-screen architectural millimeter blueprint grid covering the entire background!
                    val gridStep = 28.dp.toPx()
                    var gx = gridStep
                    var colN = 1
                    while (gx < w) {
                        drawLine(
                            color = Color.White.copy(alpha = if (colN % 4 == 0) 0.11f else 0.045f),
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = if (colN % 4 == 0) 1.dp.toPx() else 0.6.dp.toPx()
                        )
                        gx += gridStep
                        colN++
                    }
                    var gy = gridStep
                    var rowN = 1
                    while (gy < h) {
                        drawLine(
                            color = Color.White.copy(alpha = if (rowN % 4 == 0) 0.11f else 0.045f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = if (rowN % 4 == 0) 1.dp.toPx() else 0.6.dp.toPx()
                        )
                        gy += gridStep
                        rowN++
                    }

                    // Large Floating Glassmorphic A4 Blueprint Sheet right in the center of the full screen
                    val sheetW = (w * 0.74f).coerceAtMost(310.dp.toPx())
                    val sheetH = (sheetW * 1.24f).coerceAtMost(h * 0.44f)
                    val left = cx - sheetW / 2f
                    val top = cy - sheetH / 2f

                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.26f),
                        topLeft = Offset(left + 8.dp.toPx(), top + 12.dp.toPx()),
                        size = Size(sheetW, sheetH),
                        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.15f),
                        topLeft = Offset(left, top),
                        size = Size(sheetW, sheetH),
                        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.65f),
                        topLeft = Offset(left, top),
                        size = Size(sheetW, sheetH),
                        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                        style = Stroke(width = 1.8.dp.toPx())
                    )

                    // Top millimeter ruler ticks
                    val tickCount = 14
                    for (t in 1 until tickCount) {
                        val tx = left + (sheetW / tickCount) * t
                        val tickLen = if (t % 3 == 0) 11.dp.toPx() else 6.dp.toPx()
                        drawLine(
                            color = style.valueLight.copy(alpha = 0.78f),
                            start = Offset(tx, top + 7.dp.toPx()),
                            end = Offset(tx, top + 7.dp.toPx() + tickLen),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Precision Front & Back ID Card Slots inside A4 blueprint
                    val slotW = sheetW * 0.80f
                    val slotH = sheetH * 0.31f
                    val slotX = cx - slotW / 2f
                    val slot1Y = top + sheetH * 0.18f
                    val slot2Y = top + sheetH * 0.56f

                    drawRoundRect(
                        color = style.valueLight.copy(alpha = 0.30f),
                        topLeft = Offset(slotX, slot1Y),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                    drawRoundRect(
                        color = style.valueLight.copy(alpha = 0.88f),
                        topLeft = Offset(slotX, slot1Y),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.76f),
                        topLeft = Offset(slotX + slotW - 48.dp.toPx(), slot1Y + 14.dp.toPx()),
                        size = Size(34.dp.toPx(), slotH - 28.dp.toPx()),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                    )
                    for (lineIdx in 0..2) {
                        val ly = slot1Y + 18.dp.toPx() + lineIdx * 13.dp.toPx()
                        val lw = slotW * (0.48f - lineIdx * 0.08f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.80f),
                            start = Offset(slotX + 16.dp.toPx(), ly),
                            end = Offset(slotX + 16.dp.toPx() + lw, ly),
                            strokeWidth = 3.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(slotX, slot2Y),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.68f),
                        topLeft = Offset(slotX, slot2Y),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx())
                    )

                    // Breathing golden corner crop brackets
                    val pad = 10.dp.toPx() * breatheScale
                    val bLen = 22.dp.toPx()
                    val bStroke = 3.dp.toPx()
                    val bColor = style.valueLight
                    drawLine(bColor, Offset(left - pad, top - pad), Offset(left - pad + bLen, top - pad), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left - pad, top - pad), Offset(left - pad, top - pad + bLen), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left + sheetW + pad, top - pad), Offset(left + sheetW + pad - bLen, top - pad), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left + sheetW + pad, top - pad), Offset(left + sheetW + pad, top - pad + bLen), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left - pad, top + sheetH + pad), Offset(left - pad + bLen, top + sheetH + pad), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left - pad, top + sheetH + pad), Offset(left - pad, top + sheetH + pad - bLen), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left + sheetW + pad, top + sheetH + pad), Offset(left + sheetW + pad - bLen, top + sheetH + pad), bStroke, StrokeCap.Round)
                    drawLine(bColor, Offset(left + sheetW + pad, top + sheetH + pad), Offset(left + sheetW + pad, top + sheetH + pad - bLen), bStroke, StrokeCap.Round)

                    // Full-width calibration laser beam gliding smoothly
                    val scanY = top + sheetH * scanOsc
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, style.valueLight, Color.White, style.valueLight, Color.Transparent)
                        ),
                        start = Offset(w * 0.04f, scanY),
                        end = Offset(w * 0.96f, scanY),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Interactive Luminous Touch Ripple Ring wherever the user taps on the full screen!
            val rippleC = tapRippleCenter
            val rp = tapRippleProgress.value
            if (rippleC != null && rp < 0.99f) {
                val maxR = minDim * 0.42f
                drawCircle(
                    color = style.valueLight.copy(alpha = (1f - rp) * 0.72f),
                    radius = 18.dp.toPx() + rp * maxR,
                    center = rippleC,
                    style = Stroke(width = (3.5f * (1f - rp) + 1f).dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = (1f - rp) * 0.25f),
                    radius = 12.dp.toPx() + rp * maxR * 0.55f,
                    center = rippleC
                )
            }
        }

        // 2. Seamless Top & Bottom Vignette Scrims (Keeps edge-to-edge cinema look while ensuring ultra-crisp text)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.46f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF04140E).copy(alpha = 0.72f),
                            Color(0xFF030F0A).copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // 3. Orbiting Floating Glass Badges positioned gracefully across the full-screen canvas
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 92.dp, start = 20.dp)
                .offset(y = (floatY * 0.65f).dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.30f))
                .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(50))
                .padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = style.valueLight,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = scene.orbitBadgeA,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp, top = 120.dp)
                .offset(y = (-floatY * 0.65f).dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.30f))
                .border(1.dp, style.valueLight.copy(alpha = 0.50f), RoundedCornerShape(50))
                .padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = style.valueLight,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = scene.orbitBadgeB,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }

        // 4. Giant Hovering Interactive Sculpted Golden Medallion aligned to the Canvas Focal Core (~42% Y)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 136.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset(y = floatY.dp)
                    .scale(breatheScale * medallionTapBump.value)
                    .size(112.dp)
                    .shadow(26.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(style.valueLight, style.valueDark)
                        )
                    )
                    .border(3.dp, Color.White.copy(alpha = 0.92f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = scene.icon,
                    contentDescription = scene.title,
                    tint = style.valueInk,
                    modifier = Modifier.size(52.dp)
                )
            }
        }

        // 5. Full-Screen Editorial Headline + Subtitle + Frosted Highlight Chips sitting seamlessly above Bottom Nav
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 92.dp)
                .graphicsLayer {
                    translationX = pageOffset * -28f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = scene.title,
                fontSize = 27.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = scene.subtitle,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = Color.White.copy(alpha = 0.84f),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 380.dp)
            )

            Row(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthMiniHighlightChip(text = scene.highlightA)
                AuthMiniHighlightChip(text = scene.highlightB)
            }
        }
    }
}

@Composable
private fun AuthMiniHighlightChip(
    text: String
) {
    val style = LocalAppVisualStyle.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = style.valueLight,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Page 3 — Grand Finale Full-Screen Sign-In & Guest Gate.
 * Appears automatically after the 3 full-screen animated feature slides finish flipping,
 * or immediately when the user swipes/taps "تخطي للدخول".
 */
@Composable
private fun AuthFinaleSignInPage(
    isDark: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onSkipSignIn: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val infiniteTransition = rememberInfiniteTransition(label = "auth_finale_motion")

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "finale_orbit"
    )
    val emblemFloat by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "finale_float"
    )
    val sheenShift by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "finale_sheen"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 76.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Living Orbital Hero Emblem + Radiant Brand Wordmark «هويتي»
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.43f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                style.primaryBright.copy(alpha = 0.28f),
                                style.valueLight.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = c,
                            radius = r * 1.18f
                        ),
                        radius = r * 1.18f,
                        center = c
                    )

                    rotate(degrees = orbitAngle, pivot = c) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    style.primaryBright.copy(alpha = 0.90f),
                                    style.valueLight.copy(alpha = 0.95f),
                                    Color.Transparent
                                ),
                                center = c
                            ),
                            startAngle = 0f,
                            sweepAngle = 165f,
                            useCenter = false,
                            topLeft = Offset(c.x - r, c.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = style.valueLight,
                            radius = 4.dp.toPx(),
                            center = Offset(c.x + r, c.y)
                        )
                    }

                    rotate(degrees = -orbitAngle * 0.72f, pivot = c) {
                        drawArc(
                            color = style.valueLight.copy(alpha = 0.58f),
                            startAngle = 180f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 1.12f, c.y - r * 1.12f),
                            size = Size(r * 2.24f, r * 2.24f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Floating 3D Sculptural Smart ID App Icon
                AnimatedHawiyatiIconBadge(
                    size = 112.dp,
                    cornerRadius = 30.dp,
                    borderWidth = 2.2.dp,
                    shadowElevation = 22.dp,
                    enableFloat3D = true,
                    modifier = Modifier.offset(y = emblemFloat.dp)
                )
            }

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
                            fontSize = 42.sp
                        )
                    ) {
                        append("هويتي")
                    }
                },
                textAlign = TextAlign.Center
            )

            Text(
                text = "استوديو الهويات والمستمسكات الرسمية الذكي",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = style.ink,
                textAlign = TextAlign.Center
            )

            Text(
                text = "اختر طريقتك للبدء — احفظ وثائقك سحابياً أو ابدأ فوراً كزائر بالوضع المحلي الكامل.",
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = style.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp)
            )

            // Clean Feature Summary Pills
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthShowcaseScene.entries.forEach { scene ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(style.cardSurface)
                            .border(1.dp, style.cardBorder, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = scene.icon,
                            contentDescription = scene.shortTitle,
                            tint = if (isDark) style.valueLight else style.primaryBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = scene.shortTitle,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.ink
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Elevated Sign-In / Guest Action Deck
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .shadow(if (isDark) 10.dp else 16.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(style.cardSurface)
                .border(1.2.dp, style.cardBorder, RoundedCornerShape(30.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x22D9383A))
                        .border(1.dp, Color(0x66D9383A), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = if (isDark) Color(0xFFFF8A8A) else Color(0xFFB42325),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Primary Luminous Google Sign-In CTA with Live Sweeping Light Sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(14.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(style.barGradientStart, style.barGradientEnd)
                        )
                    )
                    .border(1.3.dp, style.valueLight.copy(alpha = 0.70f), RoundedCornerShape(20.dp))
                    .bouncyClickable(enabled = !isLoading, pressedScale = 0.96f, onClick = onGoogleSignIn)
                    .testTag("google_sign_in_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bx = size.width * sheenShift
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            startX = bx - size.width * 0.28f,
                            endX = bx + size.width * 0.28f
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "جارٍ الاتصال بحساب Google…",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    } else {
                        GoogleLogoBadge()
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "تسجيل الدخول بحساب Google",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Secondary Guest / Full Local Mode CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(style.primaryBright.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(1.2.dp, style.cardBorder, RoundedCornerShape(18.dp))
                    .bouncyClickable(enabled = !isLoading, pressedScale = 0.96f, onClick = onSkipSignIn)
                    .padding(horizontal = 14.dp)
                    .testTag("skip_sign_in_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "الدخول كزائر",
                    tint = if (isDark) style.highlightAccent else style.primaryDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = "الدخول كزائر (وضع محلي كامل)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = if (isDark) style.ink else style.primaryDeep
                )
            }

            Text(
                text = "يمكنك تسجيل الدخول أو ربط المزامنة السحابية في أي وقت لاحقاً من الإعدادات.",
                fontSize = 11.5.sp,
                color = style.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun GoogleLogoBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val stroke = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Butt)
            // Google 4-color G arcs
            drawArc(
                color = Color(0xFFEA4335),
                startAngle = -45f,
                sweepAngle = -95f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = Color(0xFFFBBC05),
                startAngle = -140f,
                sweepAngle = -80f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = Color(0xFF34A853),
                startAngle = 140f,
                sweepAngle = -95f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = 45f,
                sweepAngle = -50f,
                useCenter = false,
                style = stroke
            )
            drawLine(
                color = Color(0xFF4285F4),
                start = center,
                end = center.copy(x = size.width),
                strokeWidth = 3.2.dp.toPx()
            )
        }
    }
}

@Composable
fun GoogleUserAccountChip(
    user: FirebaseUser,
    cloudSyncedCount: Int,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val textColor = if (isDark) InkDark else InkLight
    val mutedColor = if (isDark) MutedDark else MutedLight

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) GlassDark else GlassLight)
            .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("google_account_chip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        UserAvatarCircle(
            photoUrl = user.photoUrl?.toString(),
            displayName = user.displayName ?: user.email ?: "مستخدم",
            sizeDp = 34
        )
        Column(modifier = Modifier.widthIn(max = 180.dp)) {
            Text(
                text = user.displayName?.takeIf { it.isNotBlank() } ?: "حساب Google متصل",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "متصل بالسحابة",
                    tint = EmeraldBright,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = user.email ?: "متزامن ($cloudSyncedCount)",
                    fontSize = 11.sp,
                    color = mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GoogleGuestAccountChip(
    isDark: Boolean,
    onClick: () -> Unit
) {
    val textColor = if (isDark) InkDark else InkLight
    val mutedColor = if (isDark) MutedDark else MutedLight

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) GlassDark else GlassLight)
            .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("google_guest_sign_in_chip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GoogleLogoBadge(modifier = Modifier.size(32.dp))
        Column(modifier = Modifier.widthIn(max = 190.dp)) {
            Text(
                text = "تسجيل الدخول بحساب Google",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "وضع محلي • اضغط للمزامنة السحابية",
                fontSize = 10.sp,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UserAvatarCircle(
    photoUrl: String?,
    displayName: String,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldBright))),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initial = displayName.trim().firstOrNull()?.uppercase() ?: "G"
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp * 0.44f).sp
            )
        }
    }
}

@Composable
fun GoogleAccountModal(
    user: FirebaseUser,
    cloudSyncedCount: Int,
    localVaultCount: Int,
    isDark: Boolean,
    isSyncing: Boolean,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val textColor = if (isDark) InkDark else InkLight
    val mutedColor = if (isDark) MutedDark else MutedLight

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = if (isDark) SurfaceDarkModal else Color.White,
            tonalElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UserAvatarCircle(
                    photoUrl = user.photoUrl?.toString(),
                    displayName = user.displayName ?: user.email ?: "مستخدم",
                    sizeDp = 68
                )

                Text(
                    text = user.displayName?.takeIf { it.isNotBlank() } ?: "مستخدم Google",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    textAlign = TextAlign.Center
                )

                if (!user.email.isNullOrBlank()) {
                    Text(
                        text = user.email ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedColor,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldBright.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "حساب موثق",
                        tint = EmeraldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "حساب Google متصل وموثّق",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) MintHighlight else EmeraldDeep
                    )
                }

                HorizontalDivider(
                    color = if (isDark) BorderDark else BorderLight,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Cloud Sync Status Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color.White.copy(alpha = 0.04f) else EmeraldDeep.copy(alpha = 0.05f))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "حالة المزامنة السحابية",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = textColor
                        )
                        Text(
                            text = "محفوظ سحابياً: $cloudSyncedCount مستمسك • محلياً: $localVaultCount",
                            fontSize = 12.sp,
                            color = mutedColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = "السحابة",
                        tint = EmeraldBright,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Sync Now Button
                Button(
                    onClick = onSyncNow,
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sync_cloud_vault_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جارٍ المزامنة السحابية…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "مزامنة الآن",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مزامنة الحافظة مع حساب Google الآن", fontWeight = FontWeight.Bold)
                    }
                }

                // Sign Out Button
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("google_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "تسجيل الخروج",
                        tint = Color(0xFFD9383A),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تسجيل الخروج من حساب Google",
                        color = Color(0xFFD9383A),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
