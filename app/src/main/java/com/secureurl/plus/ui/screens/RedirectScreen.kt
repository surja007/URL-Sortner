package com.secureurl.plus.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.secureurl.plus.data.local.entity.ShortUrlEntity
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RedirectScreen(
    shortCode: String,
    url: ShortUrlEntity?,
    onVerifyPassword: (String) -> Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var isRedirecting by remember { mutableStateOf(false) }
    var redirectError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    // Check if URL exists and is valid
    LaunchedEffect(url) {
        if (url == null) {
            delay(2000)
            onBack()
            return@LaunchedEffect
        }
        
        // Check expiration
        val isExpired = url.expirationTimestamp?.let { it < System.currentTimeMillis() } ?: false
        if (isExpired || !url.isActive) {
            delay(2000)
            return@LaunchedEffect
        }
        
        // Check if password protected
        if (url.passwordHash != null) {
            showPasswordDialog = true
        } else {
            // Redirect immediately
            delay(1000)
            val success = redirectToUrl(context, url.originalUrl)
            if (!success) {
                redirectError = "Could not open URL. Please check the URL format."
            }
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        CyberBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                url == null -> {
                    ErrorMessage(
                        title = "404",
                        message = "Short URL not found",
                        onBack = onBack
                    )
                }
                url.expirationTimestamp?.let { it < System.currentTimeMillis() } == true -> {
                    ErrorMessage(
                        title = "EXPIRED",
                        message = "This link has expired",
                        onBack = onBack
                    )
                }
                !url.isActive -> {
                    ErrorMessage(
                        title = "INACTIVE",
                        message = "This link is no longer active",
                        onBack = onBack
                    )
                }
                showPasswordDialog -> {
                    PasswordPrompt(
                        password = password,
                        onPasswordChange = { 
                            password = it
                            passwordError = false
                        },
                        passwordError = passwordError,
                        onSubmit = {
                            if (onVerifyPassword(password)) {
                                showPasswordDialog = false
                                isRedirecting = true
                                scope.launch {
                                    delay(1000)
                                    val success = redirectToUrl(context, url.originalUrl)
                                    if (!success) {
                                        redirectError = "Could not open URL. Please check the URL format."
                                        isRedirecting = false
                                    }
                                }
                            } else {
                                passwordError = true
                            }
                        },
                        onCancel = onBack
                    )
                }
                isRedirecting -> {
                    RedirectingAnimation(url.originalUrl)
                }
                redirectError != null -> {
                    ErrorMessage(
                        title = "ERROR",
                        message = redirectError ?: "Unknown error",
                        onBack = onBack
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorMessage(
    title: String,
    message: String,
    onBack: () -> Unit
) {
    NeonCard(glowColor = NeonPink) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = NeonPink
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = NeonPink.copy(alpha = 0.7f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        NeonButton(
            text = "GO BACK",
            onClick = onBack,
            color = NeonCyan
        )
    }
}

@Composable
private fun PasswordPrompt(
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: Boolean,
    onSubmit: () -> Unit,
    onCancel: () -> Unit
) {
    NeonCard(glowColor = NeonPink) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Password Protected",
            tint = NeonPink,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "PASSWORD REQUIRED",
            style = MaterialTheme.typography.titleLarge,
            color = NeonPink,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "This link is password protected",
            style = MaterialTheme.typography.bodyMedium,
            color = NeonCyan.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        NeonTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Enter Password",
            glowColor = if (passwordError) NeonPink else NeonCyan
        )
        
        if (passwordError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Incorrect password",
                style = MaterialTheme.typography.bodySmall,
                color = NeonPink
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NeonButton(
                text = "CANCEL",
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                color = NeonCyan
            )
            
            NeonButton(
                text = "SUBMIT",
                onClick = onSubmit,
                modifier = Modifier.weight(1f),
                color = NeonGreen,
                enabled = password.isNotBlank()
            )
        }
    }
}

@Composable
private fun RedirectingAnimation(url: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "redirect")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    NeonCard(glowColor = NeonGreen) {
        Text(
            text = "REDIRECTING...",
            style = MaterialTheme.typography.titleLarge,
            color = NeonGreen,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LoadingShimmer()
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = url,
            style = MaterialTheme.typography.bodySmall,
            color = NeonCyan.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private fun redirectToUrl(context: android.content.Context, url: String): Boolean {
    return try {
        // Ensure URL has a protocol
        val formattedUrl = when {
            url.startsWith("http://") || url.startsWith("https://") -> url
            else -> "https://$url"
        }
        
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl))
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        
        // Check if there's an app that can handle this intent
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            true
        } else {
            // Try with http if https doesn't work
            val httpUrl = "http://${url.removePrefix("https://").removePrefix("http://")}"
            val httpIntent = Intent(Intent.ACTION_VIEW, Uri.parse(httpUrl))
            httpIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            
            if (httpIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(httpIntent)
                true
            } else {
                false
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
