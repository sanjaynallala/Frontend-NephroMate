package com.example.nephromateai.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nephromateai.R
import com.example.nephromateai.ui.theme.ButtonBlue
import com.example.nephromateai.ui.theme.NephromateAITheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisclaimerScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    /* No title in TopAppBar as per design, using custom header */
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.btn_back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = Color(0xFF1E3C72).copy(alpha = 0.3f), // Dark blue bg
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MedicalServices, // Initial icon
                    contentDescription = null,
                    tint = ButtonBlue,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = stringResource(id = R.string.disclaimer_header),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(id = R.string.disclaimer_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(id = R.string.disclaimer_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                
                // Card 1: Not a Diagnostic Tool (Orange)
                DisclaimerCard(
                    icon = Icons.Default.Warning,
                    title = stringResource(id = R.string.disclaimer_card1_title),
                    body = stringResource(id = R.string.disclaimer_card1_body),
                    iconColor = Color(0xFFFF9800),
                    tintColor = Color(0xFFFF9800).copy(alpha = 0.1f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Card 2: Professional Advice Required (Blue)
                DisclaimerCard(
                    icon = Icons.Outlined.LocalHospital, // Using hospital cross
                    title = stringResource(id = R.string.disclaimer_card2_title),
                    body = stringResource(id = R.string.disclaimer_card2_body),
                    iconColor = ButtonBlue,
                    tintColor = ButtonBlue.copy(alpha = 0.1f)
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                // Card 3: Emergency Situations (Red)
                DisclaimerCard(
                    icon = Icons.Default.MedicalServices, // Medical Services/Star of Life
                    title = stringResource(id = R.string.disclaimer_card3_title),
                    body = stringResource(id = R.string.disclaimer_card3_body),
                    iconColor = Color(0xFFE53935),
                    tintColor = Color(0xFFE53935).copy(alpha = 0.1f)
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                // Card 4: AI Limitations (Purple)
                DisclaimerCard(
                    icon = Icons.Default.Psychology, 
                    title = stringResource(id = R.string.disclaimer_card4_title),
                    body = stringResource(id = R.string.disclaimer_card4_body),
                    iconColor = Color(0xFF9C27B0),
                    tintColor = Color(0xFF9C27B0).copy(alpha = 0.1f)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DisclaimerCard(
    icon: ImageVector,
    title: String,
    body: String,
    iconColor: Color,
    tintColor: Color // Background tint for the card/icon area if needed, but here used for icon bg? Design shows dark cards.
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2329)), // Dark grey/blue card bg
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB0BEC5), // Light grey text
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Preview
@Composable
fun DisclaimerScreenPreview() {
    NephromateAITheme {
        DisclaimerScreen(onNavigateBack = {})
    }
}
