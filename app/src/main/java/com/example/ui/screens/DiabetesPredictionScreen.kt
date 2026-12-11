package com.example.ui.screens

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
import com.example.domain.DiabetesFormState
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
fun DiabetesPredictionScreen(
    form: DiabetesFormState,
    errors: Map<String, String>,
    uiState: PredictionUiState,
    onUpdateForm: ((DiabetesFormState) -> DiabetesFormState) -> Unit,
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
                title = { Text("Diabetes Risk Assessment", color = PrimaryNavy) },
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
                    text = "Pima Indians Diabetes Clinical Parameters",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryNavy
                )
                Text(
                    text = "Enter actual measured values. Missing or zero values for glucose, blood pressure, skin thickness, insulin, and BMI are rejected rather than substituted.",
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
                    Text("Prefill Age & BMI from Profile", color = PrimaryTeal)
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
                            label = "1. Pregnancies",
                            unit = "count",
                            description = "Total number of times pregnant (enter 0 if none or not applicable).",
                            value = form.pregnancies,
                            onValueChange = { v -> onUpdateForm { it.copy(pregnancies = v) } },
                            error = errors["pregnancies"],
                            keyboardType = KeyboardType.Number,
                            placeholder = "e.g., 2",
                            modifier = Modifier.testTag("diabetes_pregnancies_input")
                        )

                        ClinicalNumberField(
                            label = "2. Glucose (2-Hour Oral Glucose Tolerance)",
                            unit = "mg/dL",
                            description = "Plasma glucose concentration measured 2 hours after an oral glucose tolerance test (40–600).",
                            value = form.glucose,
                            onValueChange = { v -> onUpdateForm { it.copy(glucose = v) } },
                            error = errors["glucose"],
                            placeholder = "e.g., 120",
                            modifier = Modifier.testTag("diabetes_glucose_input")
                        )

                        ClinicalNumberField(
                            label = "3. Blood Pressure (Diastolic)",
                            unit = "mm Hg",
                            description = "Resting diastolic blood pressure (bottom number, 30–180 mm Hg).",
                            value = form.bloodPressure,
                            onValueChange = { v -> onUpdateForm { it.copy(bloodPressure = v) } },
                            error = errors["bloodPressure"],
                            placeholder = "e.g., 72"
                        )

                        ClinicalNumberField(
                            label = "4. Triceps Skin Fold Thickness",
                            unit = "mm",
                            description = "Measured triceps skin fold thickness (5–99 mm).",
                            value = form.skinThickness,
                            onValueChange = { v -> onUpdateForm { it.copy(skinThickness = v) } },
                            error = errors["skinThickness"],
                            placeholder = "e.g., 24"
                        )

                        ClinicalNumberField(
                            label = "5. 2-Hour Serum Insulin",
                            unit = "µU/mL",
                            description = "2-hour serum insulin lab measurement (10–900 µU/mL).",
                            value = form.insulin,
                            onValueChange = { v -> onUpdateForm { it.copy(insulin = v) } },
                            error = errors["insulin"],
                            placeholder = "e.g., 95"
                        )

                        ClinicalNumberField(
                            label = "6. Body Mass Index (BMI)",
                            unit = "kg/m²",
                            description = "Weight in kilograms divided by height in meters squared (10.0–70.0).",
                            value = form.bmi,
                            onValueChange = { v -> onUpdateForm { it.copy(bmi = v) } },
                            error = errors["bmi"],
                            placeholder = "e.g., 26.4"
                        )

                        ClinicalNumberField(
                            label = "7. Diabetes Pedigree Function",
                            unit = "score",
                            description = "Hereditary risk score based on family diabetes history (0.05–2.50; ~0.20 low, ~0.50 moderate, 1.0+ strong family history).",
                            value = form.diabetesPedigree,
                            onValueChange = { v -> onUpdateForm { it.copy(diabetesPedigree = v) } },
                            error = errors["diabetesPedigree"],
                            placeholder = "e.g., 0.45"
                        )

                        ClinicalNumberField(
                            label = "8. Age",
                            unit = "years",
                            description = "Current age in years (18–120).",
                            value = form.age,
                            onValueChange = { v -> onUpdateForm { it.copy(age = v) } },
                            error = errors["age"],
                            keyboardType = KeyboardType.Number,
                            placeholder = "e.g., 36"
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
                            .testTag("diabetes_reset_button"),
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
                            .testTag("diabetes_predict_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryTeal,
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
