package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.formatPhoneDisplay
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.startPhoneNumberVerification
import com.example.firebase.verifyPhoneAuthCode
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthStep {
    MAIN,
    PHONE_INPUT,
    CODE_INPUT
}

private val NeonCyan = Color(0xFF38BDF8)
private val NeonViolet = Color(0xFF818CF8)
private val DeepBlack = Color(0xFF030509)
private val GlassSurface = Color(0xFF121622)

private val TeacherCoverRows: List<List<Int>> = listOf(
    listOf(
        R.drawable.img_hoca_01,
        R.drawable.img_hoca_02,
        R.drawable.img_hoca_03,
        R.drawable.img_hoca_06,
        R.drawable.img_hoca_07,
        R.drawable.img_hoca_09
    ),
    listOf(
        R.drawable.img_hoca_10,
        R.drawable.img_hoca_11,
        R.drawable.img_hoca_new_01,
        R.drawable.img_hoca_new_02,
        R.drawable.img_hoca_new_03
    ),
    listOf(
        R.drawable.img_hoca_new_04,
        R.drawable.img_hoca_new_05,
        R.drawable.img_hoca_new_06,
        R.drawable.img_hoca_new_07,
        R.drawable.img_hoca_new_08,
        R.drawable.img_hoca_tarih
    )
)

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authStep by remember { mutableStateOf(AuthStep.MAIN) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var isPhoneLoading by remember { mutableStateOf(false) }
    var isAutoChecking by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var phoneInput by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var sentPhoneDisplay by remember { mutableStateOf("") }
    var resendCountdown by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isAutoChecking = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isAutoChecking = false
            },
            scope = scope
        )
    }

    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown -= 1
        }
    }

    val sendCodeAction: (PhoneAuthProvider.ForceResendingToken?) -> Unit = { token ->
        errorMessage = null
        isPhoneLoading = true
        startPhoneNumberVerification(
            context = context,
            rawPhoneNumber = phoneInput,
            scope = scope,
            resendToken = token,
            onCodeSent = { vId, newToken, formatted ->
                isPhoneLoading = false
                verificationId = vId
                resendToken = newToken
                sentPhoneDisplay = formatPhoneDisplay(formatted)
                resendCountdown = 60
                otpCode = ""
                authStep = AuthStep.CODE_INPUT
            },
            onAutoVerified = {
                isPhoneLoading = false
                onAuthSuccess()
            },
            onError = { msg ->
                isPhoneLoading = false
                errorMessage = msg
            }
        )
    }

    val verifyCodeAction: () -> Unit = {
        val vId = verificationId
        if (vId == null) {
            errorMessage = "Oturum süresi doldu. Lütfen tekrar kod iste."
        } else {
            errorMessage = null
            isPhoneLoading = true
            verifyPhoneAuthCode(
                verificationId = vId,
                code = otpCode,
                scope = scope,
                onAuthSuccess = {
                    isPhoneLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isPhoneLoading = false
                    errorMessage = msg
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF020408),
                        Color(0xFF070B14),
                        Color(0xFF04060B),
                        Color(0xFF020306)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        // Subtle ambient neon radial glow
        NeonHorizonBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Hero section: transparent animated teacher covers behind glowing "TYT" + Grok horizon + "Mezuna kalmamak_"
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // All teacher covers fly in rapidly from right to left, then settle as transparent mini-thumbnails
                    AnimatedTeacherCollageBackdrop(
                        modifier = Modifier.fillMaxSize()
                    )

                    // Soft dark vignette behind TYT title so typography pops cleanly
                    Box(
                        modifier = Modifier
                            .size(width = 230.dp, height = 110.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        DeepBlack.copy(alpha = 0.78f),
                                        DeepBlack.copy(alpha = 0.40f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Big glowing "TYT" title (Grok style)
                    Text(
                        text = "TYT",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 68.sp,
                            letterSpacing = 6.sp,
                            color = Color.White,
                            shadow = Shadow(
                                color = NeonCyan.copy(alpha = 0.65f),
                                offset = Offset(0f, 0f),
                                blurRadius = 28f
                            )
                        )
                    )
                }

                // Subtle neon curved horizon line (like Grok's dark grid arc)
                NeonHorizonArc(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Blinking monospace tagline: "Mezuna kalmamak_"
                BlinkingTagline(text = "Mezuna kalmamak")
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Auth Action Section
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFEF4444).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCA5A5),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = authStep,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 6 })
                            .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 6 })
                    },
                    label = "auth_step_transition"
                ) { step ->
                    when (step) {
                        AuthStep.MAIN -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Google Sign-In Pill Button
                                NeonGlassPillButton(
                                    onClick = {
                                        errorMessage = null
                                        isGoogleLoading = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isGoogleLoading = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isGoogleLoading = false
                                                errorMessage = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = {
                                                isGoogleLoading = false
                                            }
                                        )
                                    },
                                    enabled = !isGoogleLoading && !isAutoChecking,
                                    isLoading = isGoogleLoading || isAutoChecking,
                                    label = if (isAutoChecking) "Yükleniyor..." else "Google ile Devam Et",
                                    accentColor = NeonCyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("google_sign_in_button"),
                                    leadingIcon = {
                                        GoogleGMark(modifier = Modifier.size(20.dp))
                                    }
                                )

                                // Phone Number Sign-In Pill Button
                                NeonGlassPillButton(
                                    onClick = {
                                        errorMessage = null
                                        authStep = AuthStep.PHONE_INPUT
                                    },
                                    enabled = !isGoogleLoading && !isAutoChecking,
                                    isLoading = false,
                                    label = "Telefon Numarası ile Devam Et",
                                    accentColor = NeonViolet,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_sign_in_button"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                )
                            }
                        }

                        AuthStep.PHONE_INPUT -> {
                            NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = {
                                            errorMessage = null
                                            authStep = AuthStep.MAIN
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Geri",
                                            tint = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Telefon Numarası",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { input ->
                                        val filtered = input.filter { it.isDigit() || it == '+' || it == ' ' }
                                        if (filtered.length <= 16) phoneInput = filtered
                                    },
                                    placeholder = {
                                        Text(
                                            text = "5XX XXX XX XX",
                                            color = Color.White.copy(alpha = 0.35f),
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    },
                                    prefix = {
                                        if (!phoneInput.trim().startsWith("+")) {
                                            Text(
                                                text = "+90 ",
                                                color = NeonCyan,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (!isPhoneLoading) sendCodeAction(null)
                                        }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                                        focusedContainerColor = DeepBlack.copy(alpha = 0.55f),
                                        unfocusedContainerColor = DeepBlack.copy(alpha = 0.40f),
                                        cursorColor = NeonCyan
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_number_input")
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NeonGlassPillButton(
                                    onClick = { sendCodeAction(null) },
                                    enabled = !isPhoneLoading && phoneInput.filter { it.isDigit() }.length >= 10,
                                    isLoading = isPhoneLoading,
                                    label = "Kod Gönder",
                                    accentColor = NeonCyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("send_phone_code_button")
                                )
                            }
                        }

                        AuthStep.CODE_INPUT -> {
                            NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                errorMessage = null
                                                authStep = AuthStep.PHONE_INPUT
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Geri",
                                                tint = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = sentPhoneDisplay,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            if (resendCountdown == 0 && !isPhoneLoading) {
                                                sendCodeAction(resendToken)
                                            }
                                        },
                                        enabled = resendCountdown == 0 && !isPhoneLoading
                                    ) {
                                        Text(
                                            text = if (resendCountdown > 0) "${resendCountdown}s" else "Tekrar",
                                            color = if (resendCountdown == 0) NeonCyan else Color.White.copy(alpha = 0.4f),
                                            fontSize = 13.sp,
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { input ->
                                        val digits = input.filter { it.isDigit() }.take(6)
                                        otpCode = digits
                                        if (digits.length == 6 && !isPhoneLoading) {
                                            verifyCodeAction()
                                        }
                                    },
                                    placeholder = {
                                        Text(
                                            text = "• • • • • •",
                                            color = Color.White.copy(alpha = 0.35f),
                                            fontFamily = JetBrainsMonoFamily,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 22.sp,
                                        letterSpacing = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (!isPhoneLoading) verifyCodeAction()
                                        }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                                        focusedContainerColor = DeepBlack.copy(alpha = 0.55f),
                                        unfocusedContainerColor = DeepBlack.copy(alpha = 0.40f),
                                        cursorColor = NeonCyan
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_code_input")
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NeonGlassPillButton(
                                    onClick = verifyCodeAction,
                                    enabled = !isPhoneLoading && otpCode.length == 6,
                                    isLoading = isPhoneLoading,
                                    label = "Giriş Yap",
                                    accentColor = NeonCyan,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("verify_phone_code_button")
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * All teacher covers swoop in rapidly from right to left on entry,
 * then settle as a semi-transparent mosaic behind the "TYT" hero title.
 */
@Composable
private fun AnimatedTeacherCollageBackdrop(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        var globalIndex = 0
        TeacherCoverRows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEach { drawableRes ->
                    val itemIndex = globalIndex++
                    TeacherFlyInThumbnail(
                        drawableRes = drawableRes,
                        index = itemIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherFlyInThumbnail(
    drawableRes: Int,
    index: Int
) {
    val offsetX = remember { Animatable(900f) }
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.82f) }

    LaunchedEffect(Unit) {
        delay(index * 40L)
        launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 0.38f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                translationX = offsetX.value
                alpha = alphaAnim.value
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 0.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.12f),
                        NeonViolet.copy(alpha = 0.45f)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun NeonHorizonBackdrop(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon_glow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Canvas(modifier = modifier) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = glowPulse),
                    NeonViolet.copy(alpha = glowPulse * 0.45f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.28f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.5f, size.height * 0.28f)
        )
    }
}

@Composable
private fun NeonHorizonArc(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val y = size.height * 0.45f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    NeonCyan.copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.65f),
                    NeonViolet.copy(alpha = 0.45f),
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.06f, y),
            end = Offset(size.width * 0.94f, y),
            strokeWidth = 1.6f
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                startY = y,
                endY = size.height
            ),
            topLeft = Offset(size.width * 0.12f, y),
            size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height - y)
        )
    }
}

@Composable
private fun BlinkingTagline(text: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                letterSpacing = 0.6.sp,
                color = Color.White.copy(alpha = 0.86f)
            )
        )
        Text(
            text = "_",
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NeonCyan
            ),
            modifier = Modifier.alpha(cursorAlpha)
        )
    }
}

@Composable
private fun NeonGlassPillButton(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = GlassSurface.copy(alpha = if (enabled) 0.72f else 0.42f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (enabled) 0.55f else 0.20f),
                    Color.White.copy(alpha = if (enabled) 0.22f else 0.10f),
                    accentColor.copy(alpha = if (enabled) 0.45f else 0.20f)
                )
            )
        ),
        modifier = modifier
            .height(56.dp)
            .drawBehind {
                if (enabled) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.12f),
                                Color.Transparent,
                                accentColor.copy(alpha = 0.12f)
                            )
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                    )
                }
            }
            .clip(shape)
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = accentColor,
                    strokeWidth = 2.2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
            } else if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    color = Color.White.copy(alpha = if (enabled) 0.96f else 0.5f)
                )
            )
        }
    }
}

@Composable
private fun NeonGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GlassSurface.copy(alpha = 0.68f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.40f),
                    Color.White.copy(alpha = 0.12f),
                    NeonViolet.copy(alpha = 0.35f)
                )
            )
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            content()
        }
    }
}

/**
 * Crisp minimalist white 'G' mark matching the Grok login button style.
 */
@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.19f
        val inset = stroke / 2f
        val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = Color.White,
            startAngle = -38f,
            sweepAngle = -282f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(
            color = Color.White,
            start = Offset(size.width * 0.52f, size.height * 0.52f),
            end = Offset(size.width - inset, size.height * 0.52f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
