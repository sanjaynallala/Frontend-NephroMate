package com.example.nephromateai.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.R
import com.example.nephromateai.ui.theme.AiReadyGreen
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import com.example.nephromateai.data.model.FetchedReportItem
import com.example.nephromateai.utils.PdfGenerator
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Download

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportSummaryScreen(
    report: FetchedReportItem?,
    riskScore: Float,
    isCkd: Boolean,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    if (report == null) {
        // Fallback or Loading
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Report data unavailable", color = Color.White)
        }
        return
    }

    val riskColor = when {
        isCkd -> Color(0xFFD32F2F) // Red
        riskScore > 40 -> Color(0xFFF57C00) // Orange
        else -> Color(0xFF388E3C) // Green
    }
    
    val riskLabel = when {
        isCkd -> "High Risk Detected"
        riskScore > 40 -> "Moderate Risk"
        else -> "Low Risk"
    }

    val allValues = listOf(
        ReportValue("Creatinine", report.creatinine, "mg/dL", "0.7 - 1.3", 0.7, 1.3, false),
        ReportValue("eGFR", report.egfr, "mL/min", "> 90", 90.0, 999.0, true),
        ReportValue("Albumin", report.albumin, "mg/L", "< 30", 0.0, 30.0, false),
        ReportValue("Hemoglobin", report.hemoglobin, "g/dL", "13.5 - 17.5", 13.5, 17.5, false),
        ReportValue("Potassium", report.potassium, "mEq/L", "3.5 - 5.0", 3.5, 5.0, false),
        ReportValue("Sodium", report.sodium, "mEq/L", "135 - 145", 135.0, 145.0, false),
        ReportValue("Calcium", report.calcium, "mg/dL", "8.5 - 10.5", 8.5, 10.5, false),
        ReportValue("Phosphorus", report.phosphorus, "mg/dL", "2.5 - 4.5", 2.5, 4.5, false)
    )

    val abnormalValues = allValues.filter {
        getStatus(it.value.toDoubleOrNull(), it.min, it.max, it.higherIsBetter) != "NORMAL"
    }

    // Generate Dynamic Insight
    val insightText = if (abnormalValues.isEmpty()) {
        "Great news! all your kidney health indicators are within the normal range. Maintain your current healthy lifestyle, stay hydrated, and continue regular check-ups."
    } else {
        buildString {
            append("Attention Required:\n")
            abnormalValues.forEach { item ->
                when (item.label) {
                    "Creatinine" -> append("• High Creatinine suggests reduced kidney filtration. Hydrate well and limit protein.\n")
                    "eGFR" -> append("• Low eGFR indicates declined kidney function. Consult a nephrologist.\n")
                    "Albumin" -> append("• Elevated Albumin may signal kidney stress. Monitor blood pressure.\n")
                    "Potassium" -> append("• Abnormal Potassium levels. Avoid high-potassium foods like bananas if high.\n")
                    "Sodium" -> append("• Sodium imbalance detected. regulate salt intake.\n")
                    "Hemoglobin" -> append("• Low Hemoglobin (Anemia) is common in CKD. Iron-rich foods or supplements may help.\n")
                    "Calcium" -> append("• Calcium levels are out of range. Check Vitamin D and bone health.\n")
                    "Phosphorus" -> append("• Abnormal Phosphorus. Limit processed foods and dairy.\n")
                }
            }
            append("Please consult your doctor for a detailed treatment plan.")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Report Summary",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        PdfGenerator.generateReportPdf(
                            context = context,
                            report = report,
                            riskScore = riskScore,
                            isCkd = isCkd
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Report",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A)
                )
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. RISK ASSESSMENT CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCkd) Icons.Default.Warning else Icons.Default.Info,
                            contentDescription = null,
                            tint = riskColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RISK ASSESSMENT",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = riskLabel,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Analyzed on ${report.reportDate ?: "Unknown Date"}",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Risk Score",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${riskScore.toInt()}/100" + if (isCkd) " (High)" else "",
                            color = riskColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LinearProgressIndicator(
                        progress = { riskScore / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        color = riskColor,
                        trackColor = Color(0xFF334155),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 2. AI INSIGHT CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2444)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E88E5).copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_kidney),
                            contentDescription = null,
                            tint = Color(0xFF42A5F5),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Health Insights & Recommendations",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = insightText,
                                color = Color(0xFFB0BEC5),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 3. KEY ABNORMAL VALUES (Only shown if any)
            if (abnormalValues.isNotEmpty()) {
                Text(
                    text = "Abnormal Indicators",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                abnormalValues.forEach { item ->
                    ValueItemCard(
                        label = item.label,
                        value = item.value,
                        unit = item.unit,
                        normalRange = item.normalRange,
                        status = getStatus(item.value.toDoubleOrNull(), item.min, item.max, item.higherIsBetter)
                    )
                }
            } else {
                Text(
                    text = "All Key Indicators Normal",
                    color = AiReadyGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

data class ReportValue(
    val label: String,
    val value: String,
    val unit: String,
    val normalRange: String,
    val min: Double,
    val max: Double,
    val higherIsBetter: Boolean
)

// Helper to determine status string (HIGH, LOW, NORMAL)
fun getStatus(value: Double?, min: Double, max: Double, higherIsBetter: Boolean): String {
    if (value == null) return "NORMAL"
    return if (higherIsBetter) {
        if (value < min) "LOW" else "NORMAL"
    } else {
        if (value > max) "HIGH" else if (value < min) "LOW" else "NORMAL"
    }
}

@Composable
fun ValueItemCard(
    label: String,
    value: String,
    unit: String,
    normalRange: String,
    status: String
) {
    val statusColor = when(status) {
        "HIGH", "ELEVATED" -> Color(0xFFEF5350) // Red
        "LOW" -> if (label == "eGFR") Color(0xFFEF5350) else Color(0xFFFFCA28)
        else -> Color(0xFF66BB6A) // Green
    }
    
    val statusBg = statusColor.copy(alpha = 0.1f)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon placeholder
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF334155),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                         Icon(
                             painter = painterResource(id = R.drawable.ic_kidney),
                             contentDescription = null,
                             modifier = Modifier.size(20.dp),
                             tint = Color(0xFF94A3B8)
                         )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$value $unit • Normal: $normalRange",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = status,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF64748B)
                )
            }
        }
    }
}
