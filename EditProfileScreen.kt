package com.example.nephromateai.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.data.model.UpdateProfileRequest
import com.example.nephromateai.data.network.RetrofitClient
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme
import com.example.nephromateai.utils.SessionManager
import kotlinx.coroutines.launch

@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onNavigateSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    
    // Load initial data from session
    val userDetails = sessionManager.getUserDetails()
    val initialName = userDetails["name"] ?: ""
    val initialEmail = userDetails["email"] ?: ""
    val userId = userDetails["id"] ?: ""

    // State for fields
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var age by remember { mutableStateOf(userDetails["age"] ?: "") }
    var gender by remember { mutableStateOf(userDetails["gender"] ?: "") }
    var height by remember { mutableStateOf(userDetails["height"] ?: "") }
    var weight by remember { mutableStateOf(userDetails["weight"] ?: "") }
    
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Edit Profile",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Form Fields
        EditProfileField(
            label = "Full Name",
            value = name,
            onValueChange = { name = it }
        )

        // Email is used as ID, so it shouldn't be editable usually, 
        // but if the design calls for it, backend must handle it. 
        // Here we disable it visually or just treat it as read-only if we want to be safe, 
        // BUT the user asked to edit details. 
        // However, our update logic uses `email_or_mobile` as the WHERE clause key.
        // So we should probably NOT let them change email here, or we need a different API.
        // For now, let's make it Read Only for safety.
        EditProfileField(
            label = "Email / Mobile (ID)",
            value = email,
            onValueChange = { }, // No-op
            readOnly = true
        )

        EditProfileField(
            label = "Age",
            value = age,
            onValueChange = { age = it },
            keyboardType = KeyboardType.Number
        )

        EditProfileField(
            label = "Gender",
            value = gender,
            onValueChange = { gender = it }
        )

        EditProfileField(
            label = "Height (cm)",
            value = height,
            onValueChange = { height = it },
            keyboardType = KeyboardType.Decimal
        )

        EditProfileField(
            label = "Weight (kg)",
            value = weight,
            onValueChange = { weight = it },
            keyboardType = KeyboardType.Decimal
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        if (isLoading) {
            CircularProgressIndicator(color = ButtonBlue)
        } else {
            Button(
                onClick = {
                    scope.launch {
                        // VALIDATION: Check for invalid session
                        if (email == "user@example.com" || email == "User" || email.isBlank()) {
                            Toast.makeText(context, "Invalid Session. Please Log Out and Log In again.", Toast.LENGTH_LONG).show()
                            return@launch
                        }

                        isLoading = true
                        Toast.makeText(context, "Updating profile for: $email", Toast.LENGTH_SHORT).show()
                        
                        try {
                            // SANITIZATION: Handle empty numeric fields to avoid SQL errors
                            val safeAge = if (age.isBlank()) "0" else age
                            val safeHeight = if (height.isBlank()) "0" else height
                            val safeWeight = if (weight.isBlank()) "0" else weight

                            val request = UpdateProfileRequest(
                                email_or_mobile = email, // Use the non-editable email as key
                                full_name = name,
                                age = safeAge,
                                gender = gender,
                                height = safeHeight,
                                weight = safeWeight
                            )
                            val response = RetrofitClient.instance.updateProfile(request)
                            if (response.isSuccessful && response.body()?.status == "success") {
                                // Update Local Session
                                sessionManager.saveUserSession(
                                    id = userId,
                                    name = name,
                                    email = email,
                                    age = safeAge,
                                    gender = gender,
                                    height = safeHeight,
                                    weight = safeWeight
                                )
                                Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                                onNavigateSuccess()
                            } else {
                                val msg = response.body()?.message ?: "Update failed"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Save Changes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun EditProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            readOnly = readOnly,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (readOnly) Color.Transparent else ButtonBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                cursorColor = ButtonBlue
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}
