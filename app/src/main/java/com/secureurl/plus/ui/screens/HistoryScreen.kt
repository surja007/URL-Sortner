package com.secureurl.plus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.secureurl.plus.data.local.entity.ShortUrlEntity
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.*
import com.secureurl.plus.ui.viewmodel.UrlViewModel

@Composable
fun HistoryScreen(
    viewModel: UrlViewModel,
    onBack: () -> Unit,
    onNavigateToAnalytics: (String) -> Unit,
    onTestLink: (String) -> Unit = {}
) {
    val urls by viewModel.allUrls.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        CyberBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                
                Text(
                    text = "HISTORY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyan
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (urls.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No URLs yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = NeonCyan.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(urls, key = { it.id }) { url ->
                        UrlHistoryItem(
                            url = url,
                            onDelete = { viewModel.deleteUrl(url) },
                            onViewAnalytics = { onNavigateToAnalytics(url.shortCode) },
                            onTestLink = { onTestLink(url.shortCode) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UrlHistoryItem(
    url: ShortUrlEntity,
    onDelete: () -> Unit,
    onViewAnalytics: () -> Unit,
    onTestLink: () -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    NeonCard(
        glowColor = when {
            !url.isActive -> NeonPink
            url.expirationTimestamp != null && url.expirationTimestamp < System.currentTimeMillis() -> NeonPink
            else -> NeonCyan
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = url.shortCode,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonGreen
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = url.originalUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan.copy(alpha = 0.7f),
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Clicks",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${url.clickCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    }
                    
                    if (url.passwordHash != null) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Protected",
                            tint = NeonPink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    SecurityBadge(score = url.securityScore)
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onTestLink,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = "Test Link",
                        tint = UltraViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                IconButton(
                    onClick = onViewAnalytics,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Analytics",
                        tint = NeonGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = NeonPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete URL?", color = NeonCyan) },
            text = { Text("This action cannot be undone.", color = NeonCyan.copy(alpha = 0.7f)) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("DELETE", color = NeonPink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCEL", color = NeonCyan)
                }
            },
            containerColor = DarkCharcoal
        )
    }
}
