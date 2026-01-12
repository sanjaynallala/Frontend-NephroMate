package com.example.nephromateai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.R
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import com.example.nephromateai.ui.theme.TextDarkGray
import com.example.nephromateai.ui.theme.TextSlateGray
import androidx.compose.ui.platform.LocalContext
import com.example.nephromateai.utils.PdfGenerator
import com.example.nephromateai.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.Locale

data class Report(
    val date: String,
    val riskLevel: RiskLevel,
    val riskScore: Int,
    val descriptionRes: Int,
    val rawReport: com.example.nephromateai.data.model.FetchedReportItem // Storing raw data to pass
)

enum class RiskLevel {
    HIGH, MODERATE, LOW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyReportsScreen(
    onNavigateBack: () -> Unit,
    onReportClick: (RootReportData) -> Unit 
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var reports by remember { mutableStateOf<List<Report>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Fetch Reports
    androidx.compose.runtime.LaunchedEffect(Unit) {
        try {
            android.util.Log.d("MyReports", "Starting fetch...")
            val sessionManager = com.example.nephromateai.utils.SessionManager(context)
            val userId = sessionManager.getUserDetails()["id"] ?: ""
            val response = com.example.nephromateai.data.network.RetrofitClient.instance.getReports(userId)
            android.util.Log.d("MyReports", "Response Code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                android.util.Log.d("MyReports", "Status: ${body.status}, Data Size: ${body.data.size}")
                
                val fetchedItems = body.data
                
                // Convert to UI Report objects
                reports = fetchedItems.filter { 
                    it.userId == null || it.userId == userId || it.userId == "0" // Keep backward compatibility or strict match
                }.map { item ->
                    // 1. Create Request Object
                    val request = com.example.nephromateai.data.model.KidneyRiskRequest(
                        creatinine = item.creatinine.toDoubleOrNull() ?: 0.0,
                        eGFR = item.egfr.toDoubleOrNull() ?: 0.0,
                        potassium = item.potassium.toDoubleOrNull() ?: 0.0,
                        hemoglobin = item.hemoglobin.toDoubleOrNull() ?: 0.0,
                        albumin = item.albumin.toDoubleOrNull() ?: 0.0,
                        sodium = item.sodium.toDoubleOrNull() ?: 0.0,
                        calcium = item.calcium.toDoubleOrNull() ?: 0.0,
                        phosphorus = item.phosphorus.toDoubleOrNull() ?: 0.0
                    )
                    
                    // 2. Calculate Risk
                    val result = com.example.nephromateai.utils.CKDCalculator.predict(request)
                    
                    // 3. Map to Risk Level
                    val percentage = result.riskScore.toInt() 
                    
                    val level = when {
                        result.isCkd -> RiskLevel.HIGH // CKD detected = High Risk
                        percentage > 40 -> RiskLevel.MODERATE
                        else -> RiskLevel.LOW
                    }
                    
                    val desc = when(level) {
                        RiskLevel.HIGH -> R.string.report_desc_high
                        RiskLevel.MODERATE -> R.string.report_desc_moderate
                        RiskLevel.LOW -> R.string.report_desc_low
                    }
                    
                    val dateStr = item.reportDate
                    val finalDate = if (dateStr == null || dateStr.equals("null", ignoreCase = true) || dateStr.isBlank()) {
                        "Unknown Date"
                    } else {
                        try {
                            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                            val outputFormat = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault())
                            val parsedDate = inputFormat.parse(dateStr)
                            if (parsedDate != null) outputFormat.format(parsedDate) else dateStr
                        } catch (e: Exception) {
                            dateStr // Fallback if parsing fails
                        }
                    }
                    
                    Report(finalDate, level, percentage, desc, item)
                }.reversed() // Show newest first
            } else {
                errorMessage = "Failed: ${response.code()} ${response.message()}"
                android.util.Log.e("MyReports", "Fetch failed: ${response.code()}")
            }
        } catch (e: Exception) {
            errorMessage = "Error: ${e.message}"
            android.util.Log.e("MyReports", "Exception fetching reports", e)
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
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
                        contentDescription = stringResource(id = R.string.btn_back),
                        tint = TextDarkGray
                    )
                }
                
                Text(
                    text = stringResource(id = R.string.my_reports_title),
                    color = TextDarkGray,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.size(40.dp))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.hint_search_reports),
                        color = TextSlateGray,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextSlateGray
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ButtonBlue,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedTextColor = TextDarkGray,
                    unfocusedTextColor = TextDarkGray,
                    cursorColor = ButtonBlue,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Reports List
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator(color = ButtonBlue)
                }
            } else if (errorMessage != null) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = errorMessage ?: "Unknown Error",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (reports.isEmpty()) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No records found.",
                        color = TextSlateGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f) // Take remaining space
                ) {
                    val filteredReports = if (searchQuery.isBlank()) reports else reports.filter { 
                        it.date.contains(searchQuery, ignoreCase = true) 
                    }
                    
                    items(filteredReports) { report ->
                        ReportCard(report, onClick = { 
                            onReportClick(
                                RootReportData(
                                    item = report.rawReport,
                                    riskScore = report.riskScore.toFloat(),
                                    isCkd = report.riskLevel == RiskLevel.HIGH
                                )
                            ) 
                        })
                    }
                    item { 
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// Helper for passing data out easily
data class RootReportData(
    val item: com.example.nephromateai.data.model.FetchedReportItem,
    val riskScore: Float,
    val isCkd: Boolean
)

@Composable
fun ReportCard(report: Report, onClick: () -> Unit) {
    val context = LocalContext.current
    val riskColor = when (report.riskLevel) {
        RiskLevel.HIGH -> Color(0xFFD32F2F) // Red
        RiskLevel.MODERATE -> Color(0xFFF57C00) // Orange
        RiskLevel.LOW -> Color(0xFF388E3C) // Green
    }

    val riskBadgeText = when (report.riskLevel) {
        RiskLevel.HIGH -> R.string.badge_high_risk
        RiskLevel.MODERATE -> R.string.badge_moderate_risk
        RiskLevel.LOW -> R.string.badge_low_risk
    }

    val ckdStatusText = when (report.riskLevel) {
        RiskLevel.HIGH -> stringResource(id = R.string.status_yes)
        RiskLevel.MODERATE -> stringResource(id = R.string.status_possible)
        RiskLevel.LOW -> stringResource(id = R.string.status_no)
    }

    val ckdIcon = when (report.riskLevel) {
        RiskLevel.HIGH -> Icons.Default.Warning
        RiskLevel.MODERATE -> Icons.Default.Info 
        RiskLevel.LOW -> Icons.Default.CheckCircle
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x1A000000))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Date and Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.label_report_date),
                        color = TextSlateGray,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = report.date,
                        color = TextDarkGray,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Download Button
                    IconButton(
                        onClick = { 
                            PdfGenerator.generateReportPdf(
                                context = context,
                                report = report.rawReport,
                                riskScore = report.riskScore.toFloat(),
                                isCkd = report.riskLevel == RiskLevel.HIGH
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Report",
                            tint = TextSlateGray
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = riskColor.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, riskColor)
                    ) {
                        Text(
                            text = stringResource(id = riskBadgeText),
                            color = riskColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // CKD Detected Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Color(0xFFF8FAFC), 
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.label_ckd_detected),
                            color = TextSlateGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = ckdStatusText,
                                color = TextDarkGray,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = ckdIcon,
                                contentDescription = null,
                                tint = riskColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Risk Score Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Color(0xFFF8FAFC), 
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.label_risk_score),
                            color = TextSlateGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${report.riskScore}%",
                            color = TextDarkGray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = stringResource(id = report.descriptionRes),
                color = TextSlateGray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Preview
@Composable
fun MyReportsScreenPreview() {
    NephromateAITheme {
    MyReportsScreen(onNavigateBack = {}, onReportClick = {})
    }
}
