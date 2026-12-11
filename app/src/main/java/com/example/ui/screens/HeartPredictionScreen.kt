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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.HeartFormState
import com.example.ui.components.ClinicalDropdownField
import com.example.ui.components.ClinicalNumberField
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.WarningContainer
import com.example.ui.viewmodel.PredictionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeartPredictionScreen(
    form: HeartFormState,
    errors: Map<String, String>,
    uiState: PredictionUiState,
    onUpdateForm: ((HeartFormState) -> HeartFormState) -> Unit,
    onPrefillFromProfile: () -> Unit,
    onReset: () -> Unit,
    onPredict: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Heart Disease Assessment", color = PrimaryNavy) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to dashboard",
                            tint = PrimaryNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardBackground)
            )
        }
    ) { innerPadding ->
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
                Text(
                    text = "UCI Heart Disease Clinical Features",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryNavy
                )
                Text(
                    text = "Every field maps directly to the 11-feature UCI Cleveland Heart Disease model schema.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )

                OutlinedButton(
                    onClick = onPrefillFromProfile,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PrimaryTeal)
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Prefill Age & Sex from Profile", color = PrimaryTeal)
                }

                if (uiState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.needsBackendConfig) WarningContainer else DangerContainer,
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.needsBackendConfig) "ML Service Not Configured" else "Prediction Error",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrimaryText
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = onOpenSettings) {
                                Text("Configure FastAPI / Demo Mode in Settings", color = PrimaryNavy)
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ClinicalNumberField(
                            label = "1. Age",
                            unit = "years",
                            description = "Patient age in years (18–120).",
                            value = form.age,
                            onValueChange = { v -> onUpdateForm { it.copy(age = v) } },
                            error = errors["age"],
                            keyboardType = KeyboardType.Number,
                            placeholder = "e.g., 54"
                        )

                        ClinicalDropdownField(
                            label = "2. Sex",
                            description = "Biological sex encoding used by the UCI Heart Disease dataset.",
                            options = listOf(0 to "Female (0)", 1 to "Male (1)"),
                            selectedValue = form.sex,
                            onSelected = { v -> onUpdateForm { it.copy(sex = v) } },
                            error = errors["sex"]
                        )

                        ClinicalDropdownField(
                            label = "3. Chest Pain Type (cp)",
                            description = "Nature of chest discomfort reported.",
                            options = listOf(
                                0 to "Typical Angina (0)",
                                1 to "Atypical Angina (1)",
                                2 to "Non-Anginal Pain (2)",
                                3 to "Asymptomatic / None (3)"
                            ),
                            selectedValue = form.chestPainType,
                            onSelected = { v -> onUpdateForm { it.copy(chestPainType = v) } },
                            error = errors["chestPainType"]
                        )

                        ClinicalNumberField(
                            label = "4. Resting Blood Pressure (trestbps)",
                            unit = "mm Hg",
                            description = "Systolic resting blood pressure on admission or rest (70–250 mm Hg).",
                            value = form.restingBp,
                            onValueChange = { v -> onUpdateForm { it.copy(restingBp = v) } },
                            error = errors["restingBp"],
                            placeholder = "e.g., 130"
                        )

                        ClinicalNumberField(
                            label = "5. Serum Cholesterol (chol)",
                            unit = "mg/dL",
                            description = "Total serum cholesterol level (100–600 mg/dL).",
                            value = form.cholesterol,
                            onValueChange = { v -> onUpdateForm { it.copy(cholesterol = v) } },
                            error = errors["cholesterol"],
                            placeholder = "e.g., 210"
                        )

                        ClinicalDropdownField(
                            label = "6. Fasting Blood Sugar > 120 mg/dL (fbs)",
                            description = "Whether fasting blood glucose exceeds 120 mg/dL.",
                            options = listOf(0 to "No (≤ 120 mg/dL)", 1 to "Yes (> 120 mg/dL)"),
                            selectedValue = form.fastingBloodSugarHigh,
                            onSelected = { v -> onUpdateForm { it.copy(fastingBloodSugarHigh = v) } },
                            error = errors["fastingBloodSugarHigh"]
                        )

                        ClinicalDropdownField(
                            label = "7. Resting Electrocardiographic Results (restecg)",
                            description = "Summary finding from a resting 12-lead ECG.",
                            options = listOf(
                                0 to "Normal (0)",
                                1 to "ST-T Wave Abnormality (1)",
                                2 to "Left Ventricular Hypertrophy (2)"
                            ),
                            selectedValue = form.restingEcg,
                            onSelected = { v -> onUpdateForm { it.copy(restingEcg = v) } },
                            error = errors["restingEcg"]
                        )

                        ClinicalNumberField(
                            label = "8. Maximum Heart Rate Achieved (thalach)",
                            unit = "bpm",
                            description = "Peak heart rate reached during exercise or stress testing (50–230 bpm).",
                            value = form.maxHeartRate,
                            onValueChange = { v -> onUpdateForm { it.copy(maxHeartRate = v) } },
                            error = errors["maxHeartRate"],
                            placeholder = "e.g., 150"
                        )

                        ClinicalDropdownField(
                            label = "9. Exercise-Induced Angina (exang)",
                            description = "Whether chest pain occurs during physical exertion.",
                            options = listOf(0 to "No (0)", 1 to "Yes (1)"),
                            selectedValue = form.exerciseAngina,
                            onSelected = { v -> onUpdateForm { it.copy(exerciseAngina = v) } },
                            error = errors["exerciseAngina"]
                        )

                        ClinicalNumberField(
                            label = "10. ST Depression Induced by Exercise (oldpeak)",
                            unit = "mm",
                            description = "ST segment depression relative to rest on ECG (0.0–8.0 mm).",
                            value = form.stDepression,
                            onValueChange = { v -> onUpdateForm { it.copy(stDepression = v) } },
                            error = errors["stDepression"],
                            placeholder = "e.g., 1.2"
                        )

                        ClinicalDropdownField(
                            label = "11. Slope of Peak Exercise ST Segment (slope)",
                            description = "Shape of the ST segment at peak exercise.",
                            options = listOf(
                                0 to "Upsloping (0)",
                                1 to "Flat (1)",
                                2 to "Downsloping (2)"
                            ),
                            selectedValue = form.stSlope,
                            onSelected = { v -> onUpdateForm { it.copy(stSlope = v) } },
                            error = errors["stSlope"]
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onReset,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("heart_reset_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text("Reset", color = PrimaryText)
                    }

                    Button(
                        onClick = onPredict,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .weight(2f)
                            .height(50.dp)
                            .testTag("heart_predict_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        )
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Evaluating...")
                        } else {
                            Text("Predict Risk", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                MedicalDisclaimerCard()
            }
        }
    }
}
