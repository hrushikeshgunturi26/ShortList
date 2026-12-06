package com.example.shortlist.ui.screens

import android.util.Patterns
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shortlist.ui.theme.ShortListTheme
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Android Studio previews do not initialise Firebase.
    val isPreview = LocalInspectionMode.current

    val auth = remember(isPreview) {
        if (isPreview) null else FirebaseAuth.getInstance()
    }

    val focusManager = LocalFocusManager.current
    val latestOnLoginSuccess by rememberUpdatedState(onLoginSuccess)

    var email by rememberSaveable { mutableStateOf("") }

    // Keep the password only in memory, not in saved screen state.
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }

    // Ignore callbacks belonging to a screen that has been removed.
    val screenActive = remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        screenActive.value = true

        onDispose {
            screenActive.value = false
        }
    }

    // Show content immediately in Preview; animate when running the app.
    val entranceAlpha = remember(isPreview) {
        Animatable(if (isPreview) 1f else 0f)
    }

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            entranceAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700)
            )
        }
    }

    val accent = Color(0xFFA78BFA)
    val secondaryText = Color(0xFFCBD5E1)
    val errorColor = Color(0xFFFFB4AB)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = secondaryText,
        focusedBorderColor = accent,
        unfocusedBorderColor = Color(0xFF64748B),
        focusedLabelColor = accent,
        unfocusedLabelColor = secondaryText,
        cursorColor = accent,
        errorBorderColor = errorColor,
        errorLabelColor = errorColor,
        errorSupportingTextColor = errorColor
    )

    fun login() {
        if (isLoading || isPreview) return
        val firebaseAuth = auth ?: return

        val cleanEmail = email.trim()

        emailError = when {
            cleanEmail.isEmpty() ->
                "Enter your email address."

            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                "Enter a valid email address."

            else -> null
        }

        passwordError = if (password.isEmpty()) {
            "Enter your password."
        } else {
            null
        }

        loginError = null

        if (emailError != null || passwordError != null) return

        focusManager.clearFocus()
        isLoading = true

        // Do not trim passwords: spaces may be part of the password.
        firebaseAuth.signInWithEmailAndPassword(cleanEmail, password)
            .addOnCompleteListener { task ->
                if (screenActive.value) {
                    isLoading = false

                    if (task.isSuccessful) {
                        password = ""
                        latestOnLoginSuccess()
                    } else {
                        loginError = when (task.exception) {
                            is FirebaseNetworkException ->
                                "Check your internet connection and try again."

                            is FirebaseTooManyRequestsException ->
                                "Too many attempts. Please try again later."

                            else ->
                                "Unable to sign in. Check your email and password and try again."
                        }
                    }
                }
            }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF251B45),
                        Color(0xFF101827)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .graphicsLayer {
                    alpha = entranceAlpha.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SHORTLIST",
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Every great film\nstarts with a plan.",
                color = Color.White,
                fontSize = 32.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your projects. Your shots. Your next story.",
                color = secondaryText,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B)
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Welcome back",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Sign in to continue planning your next film.",
                        color = secondaryText,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            loginError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text("Email address") },
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = emailError?.let { message ->
                            { Text(message) }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            loginError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text("Password") },
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = passwordError?.let { message ->
                            { Text(message) }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                enabled = !isLoading,
                                onClick = {
                                    passwordVisible = !passwordVisible
                                }
                            ) {
                                Text(
                                    text = if (passwordVisible) "Hide" else "Show",
                                    color = accent
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { login() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    loginError?.let { message ->
                        Text(
                            text = message,
                            color = errorColor,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = { login() },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7C3AED),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF5B4291),
                            disabledContentColor = Color.White
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Sign in",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    TextButton(
                        onClick = onSignUpClick,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "New to ShortList? Create an account",
                            color = accent,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Plan with purpose. Shoot with confidence.",
                color = secondaryText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(
    name = "Login Screen",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun LoginScreenPreview() {
    ShortListTheme {
        LoginScreen(
            onLoginSuccess = {},
            onSignUpClick = {}
        )
    }
}