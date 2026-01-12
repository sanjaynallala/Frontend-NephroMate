package com.example.nephromateai.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.data.model.KidneyRiskRequest
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import com.example.nephromateai.ui.theme.TextDarkGray
import com.example.nephromateai.ui.theme.TextSlateGray
import com.example.nephromateai.utils.PdfGenerator

@Composable
fun AnalysisResultScreen(
    modifier: Modifier = Modifier,
    isCkdDetected: Boolean,
    riskScore: Float,
    requestData: KidneyRiskRequest? = null,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val context = LocalContext.current
    
    // Determine colors based on status
    val statusColor = if (isCkdDetected) Color(0xFFFFC107) else Color(0xFF4CAF50)
    val statusIcon = if (isCkdDetected) Icons.Default.Warning else Icons.Default.Face
    val statusText = if (isCkdDetected) "ATTENTION" else "SAFE"
    val titleText = if (isCkdDetected) "CKD Detected" else "No CKD Detected"
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                    .shadow(2.dp, RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDarkGray
                )
            }
            
            Text(
                text = "Analysis Result",
                color = TextDarkGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            
            Spacer(modifier = Modifier.size(40.dp)) // Balance back button
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Icon Hero
        Box(contentAlignment = Alignment.Center) {
            // Glow effect (Subtle shadow instead of radial gradient for cleaner look)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(16.dp, CircleShape, spotColor = statusColor.copy(alpha = 0.4f))
                    .background(Color.Transparent, CircleShape)
            )
            
            // Circle container
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = "Status",
                        tint = statusColor,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            // Attention/Safe Badge
            Surface(
                color = statusColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 12.dp)
                    .shadow(2.dp, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = statusText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Title
        Text(
            text = titleText,
            color = TextDarkGray,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = if (isCkdDetected) 
                "Preliminary analysis indicates signs consistent with Chronic Kidney Disease."
            else 
                "Your values appear to be within the normal range for healthy kidney function.",
            color = TextSlateGray,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- RISK SCORE SECTION ---
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color(0x1A000000))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Risk Score",
                    color = TextDarkGray,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                // Risk Gauge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(200.dp, 120.dp) // Half circle height
                ) {
                    RiskGauge(score = riskScore)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (riskScore > 70) "High Risk" else if (riskScore > 40) "Moderate Risk" else "Low Risk",
                    color = TextDarkGray,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score: ${riskScore.toInt()}/100",
                    color = TextSlateGray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RiskLabel("Low", if (riskScore <= 40) Color(0xFF4CAF50) else Color(0xFFE2E8F0))
                    RiskLabel("Moderate", if (riskScore > 40 && riskScore <= 70) Color(0xFFFFC107) else Color(0xFFE2E8F0))
                    RiskLabel("High", if (riskScore > 70) Color(0xFFFF5722) else Color(0xFFE2E8F0))
                }
            }
        }
        // --- END RISK SCORE SECTION ---

        Spacer(modifier = Modifier.height(24.dp))

        // Summary Card
        Surface(
            color = ButtonBlue.copy(alpha = 0.05f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ButtonBlue.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        tint = ButtonBlue,
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White, CircleShape)
                            .padding(4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI SUMMARY",
                        color = ButtonBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (riskScore > 70)
                        "High risk indicators detected. Please consult a nephrologist immediately."
                    else if (isCkdDetected)
                        "Our AI has detected markers in your input data that deviate from healthy baselines. Please review the detailed breakdown for specifics on eGFR and Creatinine levels."
                    else
                        "Great news! Your indicators suggest healthy kidney function. Keep maintaining a balanced diet and staying hydrated.",
                    color = TextDarkGray,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Buttons
        Column(modifier = Modifier.fillMaxWidth()) {
            // Download Button
            OutlinedButton(
                onClick = {
                    PdfGenerator.generateReportPdf(
                        context = context,
                        report = null,
                        riskScore = riskScore,
                        isCkd = isCkdDetected,
                        manualInput = requestData
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextDarkGray
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                 Icon(
                     imageVector = Icons.Default.Download, 
                     contentDescription = null, 
                     modifier = Modifier.size(20.dp),
                     tint = TextSlateGray
                 )
                 Spacer(modifier = Modifier.width(8.dp))
                 Text(
                    text = "Download Report",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = ButtonBlue.copy(alpha = 0.25f)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                 Text(
                    text = "Back to Home",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Disclaimer
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = TextSlateGray,
                modifier = Modifier.size(16.dp).offset(y = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "This AI estimation is not a clinical diagnosis. Please consult a nephrologist for confirmation.",
                color = TextSlateGray,
                fontSize = 12.sp,
                textAlign = TextAlign.Start,
                lineHeight = 18.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun RiskLabel(text: String, color: Color) {
    Text(
        text = text,
        color = if (color == Color(0xFFE2E8F0)) TextSlateGray.copy(alpha = 0.5f) else color, // Dim inactive text
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun RiskGauge(score: Float) {
    Canvas(modifier = Modifier.size(200.dp, 100.dp)) {
        val width = size.width
        val height = size.height * 2
        val strokeWidth = 20.dp.toPx()
        
        // Background Arc
        drawArc(
            color = Color(0xFFF1F5F9), // Light Slate 100 for track
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(width, height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progress Arc (Orange)
        val progressAngle = (score / 100f) * 180f
        
        // Dynamic color based on score
        val progressColor = when {
            score <= 40 -> Color(0xFF4CAF50) // Green
            score <= 70 -> Color(0xFFFFC107) // Amber
            else -> Color(0xFFFF5722) // Red
        }
        
        drawArc(
            color = progressColor,
            startAngle = 180f,
            sweepAngle = progressAngle,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(width, height),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Preview
@Composable
fun AnalysisResultScreenPreview() {
    NephromateAITheme {
        AnalysisResultScreen(
            isCkdDetected = true,
            riskScore = 85.5f,
            onNavigateBack = {},
            onNavigateHome = {}
        )
    }
}

