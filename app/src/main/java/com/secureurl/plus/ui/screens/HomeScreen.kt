package com.secureurl.plus.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.*
import com.secureurl.plus.ui.viewmodel.UrlViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: UrlViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToResult: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAdvancedOptions by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState.showResult) {
        if (uiState.showResult) {
            onNavigateToResult()
        }
    }
    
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlitchText(
                    text = "SecureURL+",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyan
                )
                
                IconButton(onClick = onNavigateToHistory) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "History",
                        tint = NeonCyan
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Info Card
            NeonCard(glowColor = NeonGreen.copy(alpha = 0.5f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Info",
                        tint = NeonGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "✨ Deep Link Enabled!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonGreen
                        )
                        Text(
                            text = "Click short URLs anywhere to auto-redirect",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Main Card
            NeonCard(glowColor = NeonCyan) {
                NeonTextField(
                    value = uiState.originalUrl,
                    onValueChange = { viewModel.updateOriginalUrl(it) },
                    label = "Enter URL to shorten",
                    glowColor = NeonCyan
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Security Analysis
                if (uiState.isAnalyzing) {
                    LoadingShimmer()
                } else if (uiState.securityAnalysis != null) {
                    SecurityBadge(
                        score = uiState.securityAnalysis!!.score.name,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.securityAnalysis!!.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan.copy(alpha = 0.7f)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonButton(
                        text = "SCAN URL",
                        onClick = { viewModel.analyzeUrl() },
                        modifier = Modifier.weight(1f),
                        color = NeonGreen,
                        enabled = uiState.originalUrl.isNotBlank() && !uiState.isAnalyzing
                    )
                    
                    IconButton(
                        onClick = { showAdvancedOptions = !showAdvancedOptions }
                    ) {
                        Icon(
                            imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Advanced",
                            tint = NeonCyan
                        )
                    }
                }
            }
            
            // Advanced Options
            AnimatedVisibility(visible = showAdvancedOptions) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    NeonCard(glowColor = UltraViolet) {
                        Text(
                            text = "ADVANCED OPTIONS",
                            style = MaterialTheme.typography.titleMedium,
                            color = UltraViolet
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        NeonTextField(
                            value = uiState.customAlias,
                            onValueChange = { viewModel.updateCustomAlias(it) },
                            label = "Custom Alias (optional)",
                            glowColor = UltraViolet
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        NeonTextField(
                            value = uiState.password,
                            onValueChange = { viewModel.updatePassword(it) },
                            label = "Password Protection (optional)",
                            glowColor = NeonPink
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Expiration Time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 24, 168, null).forEach { hours ->
                                val label = when (hours) {
                                    1 -> "1H"
                                    24 -> "1D"
                                    168 -> "7D"
                                    else -> "∞"
                                }
                                FilterChip(
                                    selected = uiState.expirationHours == hours,
                                    onClick = { viewModel.updateExpirationHours(hours) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonGreen.copy(alpha = 0.3f),
                                        selectedLabelColor = NeonGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Create Button
            NeonButton(
                text = if (uiState.isCreating) "CREATING..." else "SHORTEN URL",
                onClick = { viewModel.createShortUrl() },
                modifier = Modifier.fillMaxWidth(),
                color = NeonCyan,
                enabled = uiState.originalUrl.isNotBlank() && !uiState.isCreating
            )
            
            // Error Display
            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonPink
                )
            }
        }
    }
}
