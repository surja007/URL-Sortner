package com.secureurl.plus.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.NeonCyan

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    Box(modifier = Modifier.fillMaxSize()) {
        CyberBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlitchText(
                text = "SecureURL+",
                color = NeonCyan
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            androidx.compose.material3.Text(
                text = "⚡ NEON CYBERPUNK URL SHORTENER ⚡",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = NeonCyan.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            NeonButton(
                text = "START",
                onClick = onStart,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
