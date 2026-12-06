package com.example.shortlist.ui.screens

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Skip Firebase initialisation in Android Studio Preview.
    val isPreview = LocalInspectionMode.current

    val auth = remember(isPreview) {
        if (isPreview) null else FirebaseAuth.getInstance()
    }

    val focusManager = LocalFocusManager.current
    val latestOnSignUpSuccess by rememberUpdatedState(onSignUpSuccess)

    var email by rememberSaveable { mutableStateOf("") }

    // Passwords stay in memory and are not saved in screen state.
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var signUpError by remember { mutableStateOf<String?>(null) }

    // Prevent callbacks from navigating after this screen is removed.
    val screenActive = remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        screenActive.value = true

        onDispose {
            screenActive.value = false
        }
    }

    BackHandler {
        if (!isLoading) {
            onLoginClick()
        }
    }

    // Show content immediately in Preview.
    // Keep the fade-in animation when running the app.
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

    fun createAccount() {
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

        passwordError = when {
            password.isEmpty() ->
                "Create a password."

            password.length < 6 ->
                "Use at least 6 characters."

            else -> null
        }

        confirmPasswordError = when {
            confirmPassword.isEmpty() ->
                "Confirm your password."

            confirmPassword != password ->
                "Passwords do not match."

            else -> null
        }

        signUpError = null

        if (
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            return
        }

        focusManager.clearFocus()
        isLoading = true

        // Firebase enforces any additional password policy
        // configured for your project.
        firebaseAuth.createUserWithEmailAndPassword(
            cleanEmail,
            password
        ).addOnCompleteListener { task ->
            if (screenActive.value) {
                isLoading = false

                if (task.isSuccessful) {
                    password = ""
                    confirmPassword = ""
                    latestOnSignUpSuccess()
                } else {
                    when (val exception = task.exception) {
                        is FirebaseAuthWeakPasswordException -> {
                            passwordError = exception.reason
                                ?: "Choose a stronger password."
                        }

                        is FirebaseAuthInvalidCredentialsException -> {
                            emailError = "Check your email address."
                        }

                        is FirebaseAuthUserCollisionException -> {
                            signUpError =
                                "Unable to create this account. Try signing in instead."
                        }

                        is FirebaseNetworkException -> {
                            signUpError =
                                "Check your internet connection and try again."
                        }

                        is FirebaseTooManyRequestsException -> {
                            signUpError =
                                "Too many attempts. Please try again later."
                        }

                        else -> {
                            signUpError =
                                "Unable to create your account. Please try again."
                        }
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
                .padding(
                    horizontal = 24.dp,
                    vertical = 32.dp
                )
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
                text = "Your next story\nstarts here.",
                color = Color.White,
                fontSize = 32.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Create an account and bring your shots together.",
                color = secondaryText,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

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
                        text = "Create your account",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Start planning your next film with ShortList.",
                        color = secondaryText,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            signUpError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text("Email address") },
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = {
                            emailError?.let { message ->
                                Text(message)
                            }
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
                            confirmPasswordError = null
                            signUpError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text("Password") },
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = {
                            Text(
                                text = passwordError
                                    ?: "Use at least 6 characters.",
                                color = if (passwordError != null) {
                                    errorColor
                                } else {
                                    secondaryText
                                }
                            )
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
                                    text = if (passwordVisible) {
                                        "Hide"
                                    } else {
                                        "Show"
                                    },
                                    color = accent
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                            signUpError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text("Confirm password") },
                        singleLine = true,
                        isError = confirmPasswordError != null,
                        supportingText = {
                            confirmPasswordError?.let { message ->
                                Text(message)
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                enabled = !isLoading,
                                onClick = {
                                    confirmPasswordVisible =
                                        !confirmPasswordVisible
                                }
                            ) {
                                Text(
                                    text = if (confirmPasswordVisible) {
                                        "Hide"
                                    } else {
                                        "Show"
                                    },
                                    color = accent
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { createAccount() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    signUpError?.let { message ->
                        Text(
                            text = message,
                            color = errorColor,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = { createAccount() },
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
                                text = "Create account",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    TextButton(
                        onClick = onLoginClick,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Already have an account? Sign in",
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
    name = "Sign Up Screen",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun SignUpScreenPreview() {
    ShortListTheme {
        SignUpScreen(
            onSignUpSuccess = {},
            onLoginClick = {}
        )
    }
}