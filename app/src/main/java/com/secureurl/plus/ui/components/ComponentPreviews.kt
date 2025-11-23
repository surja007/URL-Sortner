package com.secureurl.plus.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.secureurl.plus.ui.theme.*

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun NeonButtonPreview() {
    SecureURLTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NeonButton(
                text = "SHORTEN URL",
                onClick = {},
                color = NeonCyan
            )
            
            NeonButton(
                text = "SCAN URL",
                onClick = {},
                color = NeonGreen
            )
            
            NeonButton(
                text = "DELETE",
                onClick = {},
                color = NeonPink
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun NeonCardPreview() {
    SecureURLTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            NeonCard(glowColor = NeonCyan) {
                androidx.compose.material3.Text(
                    text = "Neon Card Content",
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.Text(
                    text = "This is a holographic card with gradient borders",
                    color = NeonCyan.copy(alpha = 0.7f),
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun NeonTextFieldPreview() {
    SecureURLTheme {
        var text by remember { mutableStateOf("") }
        Box(modifier = Modifier.padding(16.dp)) {
            NeonTextField(
                value = text,
                onValueChange = { text = it },
                label = "Enter URL",
                glowColor = NeonCyan
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun GlitchTextPreview() {
    SecureURLTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            GlitchText(
                text = "SecureURL+",
                color = NeonCyan
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun SecurityBadgePreview() {
    SecureURLTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecurityBadge(score = "SAFE")
            SecurityBadge(score = "SUSPICIOUS")
            SecurityBadge(score = "DANGEROUS")
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun NeonTogglePreview() {
    SecureURLTheme {
        var checked by remember { mutableStateOf(false) }
        Box(modifier = Modifier.padding(16.dp)) {
            NeonToggle(
                checked = checked,
                onCheckedChange = { checked = it },
                label = "Password Protection"
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun NeonDividerPreview() {
    SecureURLTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Text(
                text = "Section 1",
                color = NeonCyan
            )
            NeonDivider(color = NeonCyan)
            androidx.compose.material3.Text(
                text = "Section 2",
                color = NeonGreen
            )
            NeonDivider(color = NeonGreen)
            androidx.compose.material3.Text(
                text = "Section 3",
                color = NeonPink
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CyberBackgroundPreview() {
    SecureURLTheme {
        CyberBackground()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun LoadingShimmerPreview() {
    SecureURLTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            LoadingShimmer()
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun AllComponentsPreview() {
    SecureURLTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlitchText(text = "SecureURL+", color = NeonCyan)
            
            NeonCard(glowColor = NeonCyan) {
                var url by remember { mutableStateOf("") }
                NeonTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = "Enter URL"
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecurityBadge(score = "SAFE")
                    SecurityBadge(score = "SUSPICIOUS")
                }
            }
            
            NeonButton(
                text = "SHORTEN URL",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
