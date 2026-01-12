package com.example.nephromateai.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import kotlinx.coroutines.delay

import kotlinx.coroutines.launch

@Composable
fun AnalyzingScreen(
    modifier: Modifier = Modifier,
    onNavigateNext: (Boolean, Float) -> Unit, // passed result: isCkd, riskScore
    onCancel: () -> Unit,
    requestData: com.example.nephromateai.data.model.KidneyRiskRequest?
) {
    var progress by remember { mutableStateOf(0f) }
    var statusText by remember { mutableStateOf("Connecting to AI Brain...") }
    var isComplete by remember { mutableStateOf(false) }
    var resultCkd by remember { mutableStateOf(false) }
    var resultScore by remember { mutableStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Coroutine scope for API calls
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (requestData == null) {
            errorMessage = "No data provided."
            return@LaunchedEffect
        }
    
        // Simulate visual steps while loading
        val progressJob = launch {
            val steps = 80
            for (i in 1..steps) {
                delay(30)
                progress = i / 100f
                if (i == 20) statusText = "Processing lab values..."
                if (i == 60) statusText = "Running inference model..."
            }
        }
        
        // Actual Analysis (Offline)
        try {
            // Using offline calculator - no internet needed!
            val result = com.example.nephromateai.utils.CKDCalculator.predict(requestData)
            
            resultCkd = result.isCkd
            resultScore = result.riskScore
            progress = 1.0f
            statusText = "Analysis Complete"
            isComplete = true
            
        } catch (e: Exception) {
            errorMessage = "Analysis Error: ${e.message}"
            statusText = "Failed"
            progressJob.cancel()
        }
    }

     // Auto-navigate when complete
    LaunchedEffect(isComplete) {
        if (isComplete) {
            delay(1500) // Show "Analysis Complete" for 1.5 seconds
            onNavigateNext(resultCkd, resultScore)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 100, easing = LinearEasing),
        label = "Progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Processing",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
            TextButton(
                onClick = onCancel,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text("Cancel", color = Color(0xFF94A3B8))
            }
        }

        Spacer(modifier = Modifier.height(60.dp))

        // Scanning Animation or Error Icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(280.dp)
        ) {
            if (errorMessage == null) {
                ScanningAnimation()
            } else {
                Surface(
                    color = Color.Red.copy(alpha = 0.1f),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.size(120.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                         Icon(
                            imageVector = Icons.Default.Info, // Error/Info
                            contentDescription = "Error",
                            tint = Color.Red,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Status Text
        Text(
            text = if (errorMessage != null) "Failed" else "Analyzing...",
            color = if (errorMessage != null) Color.Red else Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = errorMessage ?: "Please keep the app open",
            color = if (errorMessage != null) Color(0xFFEF5350) else Color(0xFF94A3B8),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        // Progress Section
        if (errorMessage == null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        color = ButtonBlue,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = ButtonBlue,
                    trackColor = Color(0xFF1E293B),
                    strokeCap = StrokeCap.Round,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))


        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ScanningAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    
    // Scanner Line Animation
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    // Pulse Animation
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color(0xFF1E293B).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        // Document Simulation
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Box(modifier = Modifier
                        .size(80.dp, 8.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.size(8.dp))
                    Box(modifier = Modifier
                        .size(50.dp, 8.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(4.dp)))
                }
            }
            
            repeat(3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(modifier = Modifier
                        .size(60.dp, 6.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(3.dp)))
                    Box(modifier = Modifier
                        .size(40.dp, 6.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(3.dp)))
                }
            }
        }

        // Overlay Gradient for Scan Line
        Canvas(modifier = Modifier.fillMaxSize()) {
            val yPos = size.height * scanLineY
            
            // Draw Scan Line
            drawLine(
                color = ButtonBlue.copy(alpha = 0.8f),
                start = Offset(0f, yPos),
                end = Offset(size.width, yPos),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw Glow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ButtonBlue.copy(alpha = 0f),
                        ButtonBlue.copy(alpha = 0.3f)
                    ),
                    startY = yPos - 50f,
                    endY = yPos
                ),
                topLeft = Offset(0f, yPos - 50f),
                size = androidx.compose.ui.geometry.Size(size.width, 50f)
            )
        }
    }
}

@Preview
@Composable
fun AnalyzingScreenPreview() {
    NephromateAITheme {
        AnalyzingScreen(onNavigateNext = { _, _ -> }, onCancel = {}, requestData = null)
    }
}
