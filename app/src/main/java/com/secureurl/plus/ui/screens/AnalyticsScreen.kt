package com.secureurl.plus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.*

@Composable
fun AnalyticsScreen(
    shortCode: String,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CyberBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan
                    )
                }
                
                Column {
                    Text(
                        text = "ANALYTICS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NeonCyan
                    )
                    Text(
                        text = shortCode,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonGreen
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonCard(
                    modifier = Modifier.weight(1f),
                    glowColor = NeonGreen
                ) {
                    Text(
                        text = "TOTAL CLICKS",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreen.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.displaySmall,
                        color = NeonGreen
                    )
                }
                
                NeonCard(
                    modifier = Modifier.weight(1f),
                    glowColor = UltraViolet
                ) {
                    Text(
                        text = "TODAY",
                        style = MaterialTheme.typography.labelMedium,
                        color = UltraViolet.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.displaySmall,
                        color = UltraViolet
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Browser Stats
            NeonCard(glowColor = NeonCyan) {
                Text(
                    text = "BROWSER STATS",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                listOf("Chrome" to 0, "Firefox" to 0, "Safari" to 0, "Other" to 0).forEach { (browser, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = browser,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan.copy(alpha = 0.8f)
                        )
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonGreen
                        )
                    }
                    if (browser != "Other") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // OS Stats
            NeonCard(glowColor = NeonPink) {
                Text(
                    text = "OPERATING SYSTEM",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonPink
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                listOf("Android" to 0, "iOS" to 0, "Windows" to 0, "Other" to 0).forEach { (os, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = os,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonPink.copy(alpha = 0.8f)
                        )
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonGreen
                        )
                    }
                    if (os != "Other") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
