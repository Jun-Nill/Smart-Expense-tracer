package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SettingsManager
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandGreenLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    settingsManager: SettingsManager,
    onAuthSuccess: () -> Unit
) {
    var isLoginMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var showForgotDialog by remember { mutableStateOf(false) }
    var recoverEmail by remember { mutableStateOf("") }
    var recoverSentMsg by remember { mutableStateOf("") }

    val context = LocalContext.current
    val currentLang by settingsManager.language.collectAsState()

    val isDark = isSystemInDarkTheme()
    val gradientBrush = remember(isDark) {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF0C101A), Color(0xFF141F35))
            } else {
                listOf(Color(0xFFEBF2FA), Color(0xFFD6E4F0))
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Animated Icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Lock",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isLoginMode) {
                    if (currentLang == "bn") "লগইন করুন" else "Welcome Back"
                } else {
                    if (currentLang == "bn") "নতুন অ্যাকাউন্ট" else "Create Account"
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (currentLang == "bn") "স্মার্ট এক্সপেন্স ট্র্যাকার" else "Smart Expense Tracker",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMsg.isNotEmpty()) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Input Fields
            AnimatedVisibility(
                visible = !isLoginMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (currentLang == "bn") "নাম" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("auth_name_field")
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(if (currentLang == "bn") "ইমেইল" else "Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("auth_email_field")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (currentLang == "bn") "পাসওয়ার্ড" else "Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("auth_password_field")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { showForgotDialog = true },
                    modifier = Modifier.testTag("auth_forgot_button")
                ) {
                    Text(
                        text = if (currentLang == "bn") "পাসওয়ার্ড ভুলে গেছেন?" else "Forgot Password?",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Action Button
            Button(
                onClick = {
                    if (email.isEmpty() || password.isEmpty() || (!isLoginMode && name.isEmpty())) {
                        errorMsg = if (currentLang == "bn") "সবগুলো ঘর পূরণ করুন!" else "Please fill all required fields!"
                        return@Button
                    }
                    if (password.length < 6) {
                        errorMsg = if (currentLang == "bn") "পাসওয়ার্ড কমপক্ষে ৬ ডিজিটের হতে হবে!" else "Password must be at least 6 characters!"
                        return@Button
                    }

                    // Authenticate and save session
                    val displayUser = if (isLoginMode) "Smart Finance User" else name
                    settingsManager.setLoginState(true, email, displayUser)
                    onAuthSuccess()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit_button")
            ) {
                Text(
                    text = if (isLoginMode) {
                        if (currentLang == "bn") "লগইন" else "Login"
                    } else {
                        if (currentLang == "bn") "নিবন্ধন করুন" else "Sign Up"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google Sign-In Integrator (Automatic login simulation)
            OutlinedButton(
                onClick = {
                    settingsManager.setLoginState(true, "google_user@gmail.com", "Google Account User")
                    onAuthSuccess()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_google_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (currentLang == "bn") "গুগল অ্যাকাউন্ট দিয়ে লগইন" else "Sign In with Google",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle Modes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isLoginMode) {
                        if (currentLang == "bn") "নতুন অ্যাকাউন্ট তৈরি করতে চান? " else "Don't have an account? "
                    } else {
                        if (currentLang == "bn") "ইতিমধ্যে অ্যাকাউন্ট আছে? " else "Already have an account? "
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                TextButton(
                    onClick = {
                        isLoginMode = !isLoginMode
                        errorMsg = ""
                    },
                    modifier = Modifier.testTag("auth_toggle_mode")
                ) {
                    Text(
                        text = if (isLoginMode) {
                            if (currentLang == "bn") "সাইন আপ" else "Register"
                        } else {
                            if (currentLang == "bn") "লগইন" else "Login"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Forgot Password recover Dialog
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false; recoverSentMsg = "" },
            title = {
                Text(
                    text = if (currentLang == "bn") "পাসওয়ার্ড পুনর্নির্মাণ" else "Reset Password",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (currentLang == "bn") "আপনার নিবন্ধিত ইমেইলটি নিচে লিখুন। আমরা আপনাকে পাসওয়ার্ড পরিবর্তনের লিংক পাঠাব।" else "Enter your email address and we'll send a virtual verification token to recover.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = recoverEmail,
                        onValueChange = { recoverEmail = it },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (recoverSentMsg.isNotEmpty()) {
                        Text(
                            text = recoverSentMsg,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (recoverEmail.isEmpty()) return@Button
                        recoverSentMsg = if (currentLang == "bn") "পুনর্নির্মাণ লিংক পাঠানো হয়েছে!" else "Password reset simulation sent to your inbox!"
                    }
                ) {
                    Text(if (currentLang == "bn") "পাঠান" else "Send Recovery Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false; recoverSentMsg = "" }) {
                    Text(if (currentLang == "bn") "বন্ধ করুন" else "Close")
                }
            }
        )
    }
}
