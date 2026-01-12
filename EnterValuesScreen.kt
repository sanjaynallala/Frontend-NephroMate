package com.example.nephromateai.ui

import androidx.compose.foundation.background
import com.example.nephromateai.data.model.KidneyRiskRequest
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions


import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.ui.platform.LocalContext
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import com.example.nephromateai.ui.theme.TextDarkGray
import com.example.nephromateai.ui.theme.TextSlateGray
import android.app.DatePickerDialog
import android.widget.DatePicker
import java.util.Calendar
import androidx.compose.foundation.clickable

@Composable
fun EnterValuesScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onConfirmClick: (KidneyRiskRequest) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentDate = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    var reportDate by remember { mutableStateOf(currentDate) }
    var creatinine by remember { mutableStateOf("") }
    var eGFR by remember { mutableStateOf("") }
    var potassium by remember { mutableStateOf("") }
    var hemoglobin by remember { mutableStateOf("") }
    var albumin by remember { mutableStateOf("") }
    var sodium by remember { mutableStateOf("") }
    var calcium by remember { mutableStateOf("") }
    var phosphorus by remember { mutableStateOf("") }
    
    // OCR State
    var isAnalyzingImage by remember { mutableStateOf(false) }

    
    // Image Pickers
    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            isAnalyzingImage = true
            processImage(context, uri) { result ->
                isAnalyzingImage = false
                result?.let {
                   val parsedData = parseReportText(it)
                   creatinine = parsedData["creatinine"] ?: creatinine
                   eGFR = parsedData["eGFR"] ?: eGFR
                   potassium = parsedData["potassium"] ?: potassium
                   hemoglobin = parsedData["hemoglobin"] ?: hemoglobin
                   albumin = parsedData["albumin"] ?: albumin
                   sodium = parsedData["sodium"] ?: sodium
                   calcium = parsedData["calcium"] ?: calcium
                   phosphorus = parsedData["phosphorus"] ?: phosphorus
                }
            }
        }
    }


    
    var showError by remember { mutableStateOf(false) }
    
    // Coroutine scope for API calls
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
         // Header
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
                text = "Enter Health Data",
                color = TextDarkGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            
             Spacer(modifier = Modifier.size(40.dp)) // Balance the back button
        }

        Text(
            text = "Please enter the values below to match your medical report.",
            color = TextSlateGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        // Scan Options
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            
            Button(
                onClick = {
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, ButtonBlue)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = ButtonBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Upload report", fontSize = 14.sp, color = ButtonBlue)
            }
        }
        
        if (isAnalyzingImage) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Analyzing report image...",
                color = ButtonBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Form Container
        Surface(
             color = MaterialTheme.colorScheme.surface,
             shape = RoundedCornerShape(16.dp),
             shadowElevation = 0.dp, // Flat clean look or subtle shadow
             modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x1A000000))
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                // Report Date
                val calendar = Calendar.getInstance()
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH)
                val day = calendar.get(Calendar.DAY_OF_MONTH)

                val datePickerDialog = DatePickerDialog(
                    context,
                    { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDayOfMonth: Int ->
                        val selectedDate = java.time.LocalDate.of(selectedYear, selectedMonth + 1, selectedDayOfMonth)
                        reportDate = selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                    }, year, month, day
                )

                InputSection(
                    label = "Report Date",
                    value = reportDate,
                    onValueChange = { reportDate = it },
                    trailingIcon = {
                        Icon(
                            Icons.Default.DateRange, 
                            contentDescription = "Select Date", 
                            tint = TextSlateGray,
                            modifier = Modifier.clickable {
                                datePickerDialog.show()
                            }
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Lab Values
                LabValueInput(
                    label = "Creatinine",
                    value = creatinine,
                    onValueChange = { creatinine = it },
                    unit = "mg/dL",
                    helperText = "Normal Range: 0.7 - 1.3 mg/dL"
                )
                
                LabValueInput(
                    label = "eGFR",
                    value = eGFR,
                    onValueChange = { eGFR = it },
                    unit = "mL/min/1.73m²",
                    helperText = "Normal: > 90 mL/min/1.73m²"
                )

                LabValueInput(
                    label = "Potassium",
                    value = potassium,
                    onValueChange = { potassium = it },
                    unit = "mEq/L",
                    helperText = "Normal Range: 3.5 - 5.0 mEq/L"
                )

                LabValueInput(
                    label = "Hemoglobin",
                    value = hemoglobin,
                    onValueChange = { hemoglobin = it },
                    unit = "g/dL",
                    helperText = "Normal Range: 13.5 - 17.5 g/dL"
                )

                 LabValueInput(
                    label = "Albumin",
                    value = albumin,
                    onValueChange = { albumin = it },
                    unit = "mg/g",
                    helperText = "Normal: < 30 mg/g"
                )

                LabValueInput(
                    label = "Sodium",
                    value = sodium,
                    onValueChange = { sodium = it },
                    unit = "mEq/L",
                    helperText = "Normal Range: 135 - 145 mEq/L"
                )

                LabValueInput(
                    label = "Calcium",
                    value = calcium,
                    onValueChange = { calcium = it },
                    unit = "mg/dL",
                    helperText = "Normal Range: 8.5 - 10.5 mg/dL"
                )

                LabValueInput(
                    label = "Phosphorus",
                    value = phosphorus,
                    onValueChange = { phosphorus = it },
                    unit = "mg/dL",
                    helperText = "Normal Range: 2.5 - 4.5 mg/dL"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (showError) {
            Text(
                text = "Please enter all the values to proceed.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp),
                fontWeight = FontWeight.Medium
            )
        }

        Button(
            onClick = {
                // Validate inputs
                if (creatinine.isBlank() || eGFR.isBlank() || potassium.isBlank() || 
                    hemoglobin.isBlank() || albumin.isBlank() || sodium.isBlank() || 
                    calcium.isBlank() || phosphorus.isBlank()) {
                    showError = true
                } else {
                    showError = false
                    // Parse values safely
                    val request = KidneyRiskRequest(
                        creatinine = creatinine.toDoubleOrNull() ?: 0.0,
                        eGFR = eGFR.toDoubleOrNull() ?: 0.0,
                        potassium = potassium.toDoubleOrNull() ?: 0.0,
                        hemoglobin = hemoglobin.toDoubleOrNull() ?: 0.0,
                        albumin = albumin.toDoubleOrNull() ?: 0.0,
                        sodium = sodium.toDoubleOrNull() ?: 0.0,
                        calcium = calcium.toDoubleOrNull() ?: 0.0,
                        phosphorus = phosphorus.toDoubleOrNull() ?: 0.0
                    )
                    
                    // Save to Backend (Blocking wait to ensure it sends)
                    scope.launch {
                        // Change button to loading state (optional, but good UX)
                        // For now we just block interactions? 
                        // Actually, let's just wait.
                        
                        try {
                            val sessionManager = com.example.nephromateai.utils.SessionManager(context)
                            val userId = sessionManager.getUserDetails()["id"] ?: ""

                             val reportRequest = com.example.nephromateai.data.model.MedicalReportRequest(
                                userId = userId,
                                reportDate = reportDate,
                                creatinine = creatinine,
                                egfr = eGFR,
                                potassium = potassium,
                                hemoglobin = hemoglobin,
                                albumin = albumin,
                                sodium = sodium,
                                calcium = calcium,
                                phosphorus = phosphorus
                            )
                            val response = com.example.nephromateai.data.network.RetrofitClient.instance.saveReport(reportRequest)
                            if (response.isSuccessful) {
                                android.util.Log.d("EnterValues", "Report saved successfully")
                            } else {
                                android.util.Log.e("EnterValues", "Failed to save report: ${response.code()}")
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("EnterValues", "Error saving report", e)
                        } finally {
                            // Proceed to analysis regardless of save success/failure
                            onConfirmClick(request)
                        }
                    }
                }
            },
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
                text = "Confirm & Continue",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun LabValueInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    helperText: String? = null
) {
    InputSection(
        label = label,
        value = value,
        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) onValueChange(it) },
        unit = unit,
        keyboardType = KeyboardType.Decimal
    )
    if (helperText != null) {
        Text(
            text = helperText,
            color = TextSlateGray, // Updated to theme color
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
    } else {
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun InputSection(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    unit: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val commonTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextDarkGray,
        unfocusedTextColor = TextDarkGray,
        focusedContainerColor = Color.White, // Pure white for inputs
        unfocusedContainerColor = Color(0xFFF8FAFC), // Very light gray for idle
        focusedBorderColor = ButtonBlue,
        unfocusedBorderColor = Color(0xFFE2E8F0), // Light slate border
        focusedLabelColor = ButtonBlue,
        unfocusedLabelColor = TextSlateGray,
        cursorColor = ButtonBlue
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = TextDarkGray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = commonTextFieldColors,
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            trailingIcon = {
                if (unit != null) {
                    Box(
                        modifier = Modifier
                            .background(Color.Transparent) 
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = unit, color = TextSlateGray, fontSize = 14.sp)
                    }
                } else if (trailingIcon != null) {
                    trailingIcon()
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EnterValuesScreenPreview() {
    NephromateAITheme {
        EnterValuesScreen(onNavigateBack = {}, onConfirmClick = {})
    }
}



fun processImage(context: android.content.Context, uri: Uri, onResult: (com.google.mlkit.vision.text.Text?) -> Unit) {
    try {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                onResult(visionText)
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
                onResult(null)
            }
    } catch (e: Exception) {
        e.printStackTrace()
        onResult(null)
    }
}

fun parseReportText(visionText: com.google.mlkit.vision.text.Text): Map<String, String> {
    val results = mutableMapOf<String, String>()
    
    // Flatten all lines from all blocks for easier geometric search
    val allLines = visionText.textBlocks.flatMap { it.lines }
    
    val fieldKeywords = mapOf(
        "creatinine" to listOf("serum creatinine", "s.creatinine", "creatinine serum", "creatinine"),
        "eGFR" to listOf("glomerular filtration rate", "estimated gfr", "egfr", "gfr"),
        "potassium" to listOf("serum potassium", "potassium", "k+"),
        "hemoglobin" to listOf("haemoglobin", "hemoglobin", "hgb", "hb"),
        "albumin" to listOf("serum albumin", "s.albumin", "albumin"),
        "sodium" to listOf("serum sodium", "sodium", "na+"),
        "calcium" to listOf("serum calcium", "s.calcium", "calcium"),
        "phosphorus" to listOf("inorganic phosphorus", "serum phosphorus", "s.phosphorus", "phosphorous", "phosphorus", "phosphate", "po4")
    )

    // Regex definitions
    val numberRegex = Regex("""\d*\.?\d+""")
    // Masking patterns
    val noisePatterns = listOf(
        Regex("""\d{1,4}[-/]\d{1,2}[-/]\d{1,4}"""), // Dates
        Regex("""\d{1,2}:\d{2}"""), // Times
        Regex("""\d*\.?\d+\s*([-–~]|to)\s*\d*\.?\d+"""), // Ranges
        Regex("""[<>]\s*\d+(\.\d+)?"""), // Inequalities
        Regex("""1\.73\s*m2?""", RegexOption.IGNORE_CASE) // Unit noise
    )

    fun extractNumberFromText(text: String): String? {
        val sb = StringBuilder(text)
        // Mask noise
        for (pattern in noisePatterns) {
            pattern.findAll(text).forEach { match ->
                for (i in match.range) { 
                    if (i >= 0 && i < sb.length && sb[i] != '\n') sb[i] = ' '
                }
            }
        }
        val cleanText = sb.toString()
        val match = numberRegex.find(cleanText)
        var value = match?.value
        if (value != null && value.endsWith(".")) value = value.dropLast(1)
        if (value == ".") return null
        return value
    }

    // MAIN LOOP
    for ((key, keywords) in fieldKeywords) {
        if (results.containsKey(key)) continue
        
        // 1. Find the Line containing the keyword
        var targetLine: com.google.mlkit.vision.text.Text.Line? = null
        var foundKeyword = ""
        
        for (line in allLines) {
            val textLower = line.text.lowercase()
            for (kw in keywords) {
                if (textLower.contains(kw)) {
                    targetLine = line
                    foundKeyword = kw
                    break
                }
            }
            if (targetLine != null) break
        }
        
        if (targetLine != null) {
            val targetBox = targetLine.boundingBox ?: continue
            val targetCenterY = targetBox.centerY()
            val targetRight = targetBox.right
            val targetHeight = targetBox.height()
            
            // 2. Strategy A: Check if the value is IN the same line text (e.g. "Creatinine 2.4")
            // We only look 'after' the keyword index if possible, or just extract any valid number from the line 
            // provided it's not part of the keyword itself? simpler to just try extraction.
            val inLineValue = extractNumberFromText(targetLine.text)
            // But we must be careful: "Creatinine 0.6-1.3" -> inLineValue might suffice if mask works.
            // If "Creatinine" is the only text, inLineValue is null.
            
            // 3. Strategy B: Geometric Search for neighbors to the RIGHT
            val candidates = allLines.filter { otherLine ->
                val box = otherLine.boundingBox
                if (otherLine == targetLine || box == null) return@filter false
                
                // Vertical overlap: center of other line is within the vertical band of target line
                // Expand band slightly (e.g. 50% of height) to catch slight misalignments
                val verticalTolerance = targetHeight * 0.5
                val isVerticallyAligned = kotlin.math.abs(box.centerY() - targetCenterY) < (targetHeight + verticalTolerance)
                
                // Horizontal: MUST be to the right of the target label
                val isToTheRight = box.left > (targetBox.left + 10) // slight buffer
                
                isVerticallyAligned && isToTheRight
            }.sortedBy { 
                // Sort by distance from target's right edge (Reading order: Left -> Right)
                it.boundingBox!!.left 
            }
            
            // Combine current line + neighbors into a stream of text to check
            // We prioritize the neighbors closest to the label.
            // CAUTION: If "Result" is in a separate block, it will be the first neighbor.
            // If "Range" is the second neighbor.
            // If we find a number in neighbor 1, we stop.
            
            var finalValue: String? = null
            
            // First, try extracting from the line itself (if it contains number distinct from label)
            // But we must handle "Creatinine 0.6-1.3". Masking handles range.
            // If text is "Creatinine 2.4", masking leaves "Creatinine 2.4". Number is 2.4.
            if (inLineValue != null) {
                 finalValue = inLineValue
            } else {
                // Try neighbors
                for (neighbor in candidates) {
                    val valFromNeighbor = extractNumberFromText(neighbor.text)
                    if (valFromNeighbor != null) {
                        finalValue = valFromNeighbor
                        break // Found the closest number to the right
                    }
                }
            }
            
            if (finalValue != null) {
                results[key] = finalValue
                android.util.Log.d("OCR_GEO", "Match for $key: $finalValue")
            }
        }
    }
    
    return results
}
