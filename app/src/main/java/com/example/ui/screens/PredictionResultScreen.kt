package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AssessmentEntity
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.UrgentCareWarningCard
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LightTeal
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.ReportExporter
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictionResultScreen(
    assessment: AssessmentEntity?,
    patientName: String,
    onRetake: (String) -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Assessment Result", color = PrimaryNavy) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground)
            )
        }
    ) { innerPadding ->
        if (assessment == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Assessment record not found.", color = SecondaryText)
            }
            return@Scaffold
        }

        val inputPairs = remember(assessment.inputsJson) {
            val list = mutableListOf<Pair<String, String>>()
            runCatching {
                val obj = JSONObject(assessment.inputsJson)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    list.add(k to obj.optString(k))
                }
            }
            list
        }

        val recommendations = remember(assessment.recommendationsJson) {
            val list = mutableListOf<String>()
            runCatching {
                val arr = JSONArray(assessment.recommendationsJson)
                for (i in 0 until arr.length()) {
                    list.add(arr.optString(i))
                }
            }
            list
        }

        val (badgeBg, badgeText) = when {
            assessment.isDemoMode -> WarningContainer to WarningAmber
            assessment.riskCategory.contains("Lower", ignoreCase = true) -> SuccessContainer to SuccessGreen
            assessment.riskCategory.contains("Moderate", ignoreCase = true) -> WarningContainer to WarningAmber
            else -> DangerContainer to DangerRed
        }

        val diseaseTitle = if (assessment.type == "DIABETES") {
            "Diabetes Risk Assessment"
        } else {
            "Heart Disease Risk Assessment"
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Outcome Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = diseaseTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ReportExporter.formatTimestamp(assessment.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            color = badgeBg,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = assessment.riskCategory,
                                style = MaterialTheme.typography.titleMedium,
                                color = badgeText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (assessment.probability != null && !assessment.isDemoMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Model-Estimated Probability",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryText
                                )
                                Text(
                                    text = String.format("%.1f%%", assessment.probability * 100),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PrimaryNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        } else {
                            Surface(
                                color = WarningContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Probability Score: Not available (Demo Mode / No ML model connected). Connect the FastAPI Scikit-learn service in Profile & Settings for validated probability estimates.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrimaryText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Text(
                            text = "Model: ${assessment.modelName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Text(
                            text = "Schema / Dataset: ${assessment.datasetName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        if (assessment.testRocAuc != null) {
                            Text(
                                text = "Held-Out Test ROC-AUC: ${String.format("%.3f", assessment.testRocAuc)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryTeal
                            )
                        }
                    }
                }

                // Plain-English Explanation
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Understanding This Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = assessment.summaryText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PrimaryText
                        )
                    }
                }

                // General Awareness Recommendations
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "General Health Awareness Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        recommendations.forEach { rec ->
                            Text(
                                text = "• $rec",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // Input Summary
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Input Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        inputPairs.forEachIndexed { idx, (key, value) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryText,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PrimaryText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (idx < inputPairs.lastIndex) {
                                HorizontalDivider(color = BorderColor)
                            }
                        }
                    }
                }

                UrgentCareWarningCard()
                MedicalDisclaimerCard()

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { ReportExporter.printAssessmentReport(context, assessment, patientName) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryNavy)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryNavy)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print / PDF", color = PrimaryNavy)
                    }

                    OutlinedButton(
                        onClick = {
                            ReportExporter.shareAssessmentPdf(context, assessment, patientName)
                                .onFailure { onShowMessage("Unable to share PDF: ${it.message}") }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryTeal)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share PDF", color = PrimaryTeal)
                    }
                }

                Button(
                    onClick = { onRetake(assessment.type) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNavy,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retake Assessment")
                }
            }
        }
    }
}
