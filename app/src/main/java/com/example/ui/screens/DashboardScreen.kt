package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferences
import com.example.data.local.AssessmentEntity
import com.example.data.local.UserEntity
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.MlBackendStatusBanner
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.LightTeal
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.util.ReportExporter

@Composable
fun DashboardScreen(
    user: UserEntity,
    assessments: List<AssessmentEntity>,
    preferences: AppPreferences,
    isMlConnected: Boolean,
    onStartDiabetes: () -> Unit,
    onStartHeart: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAssessmentDetail: (String) -> Unit
) {
    val firstName = user.fullName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Patient" }
    val bmiDisplay = if (user.heightCm != null && user.heightCm > 0 && user.weightKg != null && user.weightKg > 0) {
        val hM = user.heightCm / 100.0
        String.format("%.1f kg/m²", user.weightKg / (hM * hM))
    } else {
        "Not set"
    }
    val latestDate = assessments.firstOrNull()?.let { ReportExporter.formatTimestamp(it.createdAt) } ?: "No checks yet"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 800.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Welcome back, $firstName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Smarter Health Insights. Better Awareness.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                }
            }

            item {
                MlBackendStatusBanner(
                    backendUrl = preferences.mlBackendUrl,
                    isConnected = isMlConnected,
                    demoModeEnabled = preferences.demoModeEnabled,
                    onConfigureClick = onOpenSettings
                )
            }

            // Health Assessment Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Health Assessment Overview",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OverviewMetricTile(
                                label = "Total Screenings",
                                value = assessments.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            OverviewMetricTile(
                                label = "Profile BMI",
                                value = bmiDisplay,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Last Assessment: $latestDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }
            }

            // Primary Risk Assessment Cards
            item {
                Text(
                    text = "Risk Assessments",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryNavy
                )
            }

            item {
                AssessmentLaunchCard(
                    title = "Diabetes Risk Assessment",
                    subtitle = "8-feature screening aligned with the Pima Indians Diabetes model (glucose, BP, insulin, BMI, pedigree, age).",
                    icon = Icons.Default.Bloodtype,
                    accentColor = PrimaryTeal,
                    buttonText = "Start Diabetes Assessment",
                    testTag = "launch_diabetes_button",
                    onClick = onStartDiabetes
                )
            }

            item {
                AssessmentLaunchCard(
                    title = "Heart Disease Risk Assessment",
                    subtitle = "11-feature cardiovascular screening aligned with the UCI Heart Disease dataset (BP, cholesterol, ECG, angina, ST slope).",
                    icon = Icons.Default.Favorite,
                    accentColor = PrimaryNavy,
                    buttonText = "Start Heart Assessment",
                    testTag = "launch_heart_button",
                    onClick = onStartHeart
                )
            }

            // Quick Actions
            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionChip(
                        icon = Icons.Default.Analytics,
                        label = "Analytics",
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionChip(
                        icon = Icons.Default.History,
                        label = "History",
                        onClick = onOpenHistory,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionChip(
                        icon = Icons.Default.Tune,
                        label = "ML Config",
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Assessment History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Assessment History",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryNavy
                    )
                    if (assessments.isNotEmpty()) {
                        TextButton(onClick = onOpenHistory) {
                            Text("View All", color = PrimaryTeal)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (assessments.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "No assessments recorded yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select Diabetes or Heart Disease Risk Assessment above to run your first screening.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        assessments.take(3).forEach { item ->
                            RecentAssessmentRow(
                                assessment = item,
                                onClick = { onOpenAssessmentDetail(item.id) }
                            )
                        }
                    }
                }
            }

            // Health Information Section
            item {
                Text(
                    text = "Health Awareness Information",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryNavy
                )
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InfoBullet(
                            title = "Understanding Blood Glucose & HbA1c",
                            body = "Routine fasting blood sugar and HbA1c tests performed at a certified laboratory remain the clinical standard for evaluating diabetes risk."
                        )
                        InfoBullet(
                            title = "Cardiovascular Prevention Basics",
                            body = "Tracking resting blood pressure, lipid panels, and exercise tolerance with a healthcare provider helps detect modifiable heart risks early."
                        )
                        InfoBullet(
                            title = "Model Score Limitations",
                            body = "Statistical screening models reflect historical dataset patterns and cannot account for your complete clinical examination or medical history."
                        )
                    }
                }
            }

            item {
                MedicalDisclaimerCard()
            }
        }
    }
}

@Composable
private fun OverviewMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = AppBackground,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryNavy,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AssessmentLaunchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    buttonText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(LightTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryNavy
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                )
            ) {
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CardBackground,
            contentColor = PrimaryNavy
        ),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryTeal)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun RecentAssessmentRow(
    assessment: AssessmentEntity,
    onClick: () -> Unit
) {
    val typeLabel = if (assessment.type == "DIABETES") "Diabetes Screening" else "Heart Disease Screening"
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = typeLabel, style = MaterialTheme.typography.titleSmall, color = PrimaryNavy)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ReportExporter.formatTimestamp(assessment.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = assessment.riskCategory,
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Medium
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavySurface
            ) {
                Text(
                    text = assessment.probability?.let { "${(it * 100).toInt()}%" } ?: "Demo",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryNavy,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoBullet(title: String, body: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = PrimaryText)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
    }
}
