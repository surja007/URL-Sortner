package com.secureurl.plus.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.secureurl.plus.ui.components.*
import com.secureurl.plus.ui.theme.*
import com.secureurl.plus.ui.viewmodel.UrlViewModel

@Composable
fun ResultScreen(
    viewModel: UrlViewModel,
    onBack: () -> Unit,
    onTestLink: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val shortUrl = uiState.createdUrl
    
    if (shortUrl == null) {
        LaunchedEffect(Unit) {
            onBack()
        }
        return
    }
    
    val fullShortUrl = "https://surl.app/${shortUrl.shortCode}"
    val customSchemeUrl = "secureurl://open?code=${shortUrl.shortCode}"
    val qrBitmap = remember(shortUrl.shortCode) {
        generateQRCode(fullShortUrl)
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.resetState()
                    onBack()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan
                    )
                }
                
                Text(
                    text = "✨ URL CREATED ✨",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonGreen
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Result Card
            NeonCard(glowColor = NeonGreen) {
                Text(
                    text = "SHORT URL",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonGreen.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = fullShortUrl,
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonGreen
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "✨ Click this URL anywhere to auto-redirect!",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonGreen.copy(alpha = 0.8f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Alternative: $customSchemeUrl",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan.copy(alpha = 0.5f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                NeonDivider(color = NeonGreen)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "ORIGINAL URL",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = shortUrl.originalUrl,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonCyan.copy(alpha = 0.8f),
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { copyToClipboard(context, shortUrl.originalUrl) }
                    ) {
                        Text(
                            text = "Copy Original URL",
                            color = NeonCyan.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                if (shortUrl.passwordHash != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Protected",
                            tint = NeonPink,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Password Protected",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonPink
                        )
                    }
                }
                
                if (shortUrl.expirationTimestamp != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Expires",
                            tint = UltraViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Expires: ${formatTimestamp(shortUrl.expirationTimestamp)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UltraViolet
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // QR Code
            qrBitmap?.let { bitmap ->
                NeonCard(glowColor = UltraViolet) {
                    Text(
                        text = "QR CODE",
                        style = MaterialTheme.typography.titleMedium,
                        color = UltraViolet,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier
                            .size(200.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonButton(
                    text = "COPY",
                    onClick = {
                        copyToClipboard(context, fullShortUrl)
                    },
                    modifier = Modifier.weight(1f),
                    color = NeonCyan
                )
                
                NeonButton(
                    text = "SHARE",
                    onClick = {
                        shareUrl(context, fullShortUrl)
                    },
                    modifier = Modifier.weight(1f),
                    color = NeonGreen
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            NeonButton(
                text = "TEST LINK",
                onClick = {
                    onTestLink(shortUrl.shortCode)
                },
                modifier = Modifier.fillMaxWidth(),
                color = UltraViolet
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            NeonButton(
                text = "CREATE ANOTHER",
                onClick = {
                    viewModel.resetState()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                color = NeonCyan
            )
        }
    }
}

private fun generateQRCode(text: String): Bitmap? {
    return try {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Short URL", text)
    clipboard.setPrimaryClip(clip)
}

private fun shareUrl(context: Context, url: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_TEXT, url)
    }
    context.startActivity(android.content.Intent.createChooser(intent, "Share URL"))
}

private fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
    return format.format(date)
}
