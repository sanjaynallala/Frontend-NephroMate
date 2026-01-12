package com.example.nephromateai.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.R
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme

@Composable
fun LogoutSuccessScreen(
    onLoginAgainClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Dark background directly as per design
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        
        // Header Logo
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Placeholder logo icon
             Surface(
                color = ButtonBlue.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(32.dp)
            ) {
                 Box(contentAlignment = Alignment.Center) {
                     Icon(
                         imageVector = Icons.Default.Info, // Placeholder
                         contentDescription = null,
                         tint = ButtonBlue,
                         modifier = Modifier.size(20.dp)
                     )
                 }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "NEPHROMATE AI",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Central Graphic
        Box(contentAlignment = Alignment.Center) {
            // Outer glow circles (simulated with Canvas or multiple circles)
            Canvas(modifier = Modifier.size(200.dp)) {
                drawCircle(
                    color = ButtonBlue.copy(alpha = 0.1f),
                    radius = size.minDimension / 2
                )
                 drawCircle(
                    color = ButtonBlue.copy(alpha = 0.05f),
                    radius = size.minDimension / 2.5f
                )
            }
            
            // Inner Circle Container
            Surface(
                shape = CircleShape,
                color = Color(0xFF1E293B),
                modifier = Modifier.size(140.dp)
            ) {
                 Box(contentAlignment = Alignment.Center) {
                     // Wave effect placeholder (simplified)
                     
                     // Lock Icon
                     Icon(
                         imageVector = Icons.Filled.Lock, // Or Outlined.Lock based on preference
                         contentDescription = null,
                         tint = ButtonBlue,
                         modifier = Modifier.size(48.dp)
                     )
                 }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Text Content
        Text(
            text = stringResource(id = R.string.logout_success_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(id = R.string.logout_success_message),
            fontSize = 16.sp,
            color = Color(0xFF94A3B8), // TextGrey equivalent
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Login Again Button
        Button(
            onClick = onLoginAgainClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(id = R.string.btn_login_again),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // App Version
        Text(
            text = stringResource(id = R.string.app_version_label),
            color = Color(0xFF64748B), // Darker grey
            fontSize = 12.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview
@Composable
fun LogoutSuccessScreenPreview() {
    NephromateAITheme {
        LogoutSuccessScreen(onLoginAgainClick = {})
    }
}
