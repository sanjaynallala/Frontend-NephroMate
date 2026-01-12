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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SmokeFree
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.nephromateai.ui.theme.NephromateAITheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthGuidanceScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.health_guidance_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.btn_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Stay Hydrated
            GuidanceCard(
                icon = Icons.Default.WaterDrop,
                title = stringResource(id = R.string.guidance_hydrate_title),
                body = stringResource(id = R.string.guidance_hydrate_body),
                iconTint = Color(0xFF2196F3), // Blue
                iconBgColor = Color(0xFF15232E) // Dark Blueish
            )

            // Eat Healthy
            GuidanceCard(
                icon = Icons.Default.Restaurant,
                title = stringResource(id = R.string.guidance_eat_title),
                body = stringResource(id = R.string.guidance_eat_body),
                iconTint = Color(0xFF4CAF50), // Green
                iconBgColor = Color(0xFF1B2E21) // Dark Greenish
            )

            // Keep Active
            GuidanceCard(
                icon = Icons.Default.DirectionsRun,
                title = stringResource(id = R.string.guidance_active_title),
                body = stringResource(id = R.string.guidance_active_body),
                iconTint = Color(0xFFFF9800), // Orange
                iconBgColor = Color(0xFF2E2415) // Dark Orangish
            )

            // Monitor Blood Pressure
            GuidanceCard(
                icon = Icons.Default.MonitorHeart,
                title = stringResource(id = R.string.guidance_bp_title),
                body = stringResource(id = R.string.guidance_bp_body),
                iconTint = Color(0xFFF44336), // Red
                iconBgColor = Color(0xFF2E1515) // Dark Reddish
            )

            // Don't Smoke
            GuidanceCard(
                icon = Icons.Default.SmokeFree,
                title = stringResource(id = R.string.guidance_smoke_title),
                body = stringResource(id = R.string.guidance_smoke_body),
                iconTint = Color(0xFF9E9E9E), // Grey
                iconBgColor = Color(0xFF212121) // Dark Greyish
            )

            // Caution with Pills
            GuidanceCard(
                icon = Icons.Default.MedicalServices,
                title = stringResource(id = R.string.guidance_pills_title),
                body = stringResource(id = R.string.guidance_pills_body),
                iconTint = Color(0xFF9C27B0), // Purple
                iconBgColor = Color(0xFF26152B) // Dark Purplish
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GuidanceCard(
    icon: ImageVector,
    title: String,
    body: String,
    iconTint: Color,
    iconBgColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color = iconBgColor, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview
@Composable
fun HealthGuidanceScreenPreview() {
    NephromateAITheme {
        HealthGuidanceScreen(onNavigateBack = {})
    }
}
