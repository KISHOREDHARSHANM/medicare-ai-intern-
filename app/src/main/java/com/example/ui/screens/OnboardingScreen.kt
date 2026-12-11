package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.ui.components.ClinicalDropdownField
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LightTeal
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText

@Composable
fun OnboardingScreen(
    user: UserEntity,
    onSaveOnboarding: (
        fullName: String,
        age: Int,
        gender: String,
        heightCm: Double?,
        weightKg: Double?,
        knownConditions: String,
        consentGiven: Boolean
    ) -> Unit,
    onLogout: () -> Unit
) {
    var fullName by remember { mutableStateOf(user.fullName) }
    var ageText by remember { mutableStateOf(user.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(user.gender.ifBlank { "Prefer not to say" }) }
    var heightText by remember { mutableStateOf(user.heightCm?.toString() ?: "") }
    var weightText by remember { mutableStateOf(user.weightKg?.toString() ?: "") }
    var hasHypertension by remember { mutableStateOf(false) }
    var hasFamilyDiabetes by remember { mutableStateOf(false) }
    var hasFamilyHeart by remember { mutableStateOf(false) }
    var isSmoker by remember { mutableStateOf(false) }
    var consentChecked by remember { mutableStateOf(user.consentGiven) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val genderOptions = listOf(
        "Prefer not to say" to "Prefer not to say (Optional)",
        "Female" to "Female",
        "Male" to "Male",
        "Non-binary" to "Non-binary"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Health Profile Setup",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryNavy
                )
                TextButton(onClick = onLogout) {
                    Text("Sign Out", color = SecondaryText)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Personalize your screening profile before running your first assessment.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LightTeal,
                border = BorderStroke(1.dp, PrimaryTeal.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = PrimaryTeal
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Why We Collect This Information",
                            style = MaterialTheme.typography.titleSmall,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Age, height, weight, and basic health history help prefill screening forms (like BMI) and contextualize educational results. Your records stay stored locally on your device and are never shared with third-party AI chat services.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMsg = null },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryTeal,
                            unfocusedBorderColor = BorderColor
                        )
                    )

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it; errorMsg = null },
                        label = { Text("Age (years, 18–120) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_age_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryTeal,
                            unfocusedBorderColor = BorderColor
                        )
                    )

                    ClinicalDropdownField(
                        label = "Gender (Optional)",
                        description = "Used only to help prefill applicable clinical fields.",
                        options = genderOptions,
                        selectedValue = gender,
                        onSelected = { gender = it },
                        error = null
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it; errorMsg = null },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryTeal,
                                unfocusedBorderColor = BorderColor
                            )
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it; errorMsg = null },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryTeal,
                                unfocusedBorderColor = BorderColor
                            )
                        )
                    }

                    Text(
                        text = "Basic Health Profile (Optional)",
                        style = MaterialTheme.typography.titleSmall,
                        color = PrimaryText
                    )

                    ConditionCheckRow("Known high blood pressure", hasHypertension) { hasHypertension = it }
                    ConditionCheckRow("Family history of diabetes", hasFamilyDiabetes) { hasFamilyDiabetes = it }
                    ConditionCheckRow("Family history of heart disease", hasFamilyHeart) { hasFamilyHeart = it }
                    ConditionCheckRow("Current or recent smoker", isSmoker) { isSmoker = it }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { consentChecked = !consentChecked; errorMsg = null }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = consentChecked,
                            onCheckedChange = { consentChecked = it; errorMsg = null },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal),
                            modifier = Modifier.testTag("onboarding_consent_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "I consent to local processing of my entered health parameters for educational risk assessment and understand Medicare AI does not provide a medical diagnosis. *",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryText
                        )
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }

                    Button(
                        onClick = {
                            val cleanName = fullName.trim()
                            val age = ageText.trim().toIntOrNull()
                            val height = heightText.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()
                            val weight = weightText.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()

                            when {
                                cleanName.length < 2 -> errorMsg = "Please enter your full name."
                                age == null || age !in 18..120 -> errorMsg = "Enter a valid age between 18 and 120."
                                heightText.isNotBlank() && (height == null || height !in 80.0..250.0) ->
                                    errorMsg = "Enter height between 80 and 250 cm."
                                weightText.isNotBlank() && (weight == null || weight !in 25.0..300.0) ->
                                    errorMsg = "Enter weight between 25 and 300 kg."
                                !consentChecked ->
                                    errorMsg = "Please confirm consent to health-data processing to continue."
                                else -> {
                                    val conditions = buildList {
                                        if (hasHypertension) add("High blood pressure")
                                        if (hasFamilyDiabetes) add("Family history of diabetes")
                                        if (hasFamilyHeart) add("Family history of heart disease")
                                        if (isSmoker) add("Smoker")
                                    }.joinToString(", ")
                                    onSaveOnboarding(
                                        cleanName,
                                        age,
                                        gender,
                                        height,
                                        weight,
                                        conditions,
                                        true
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("onboarding_submit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Complete Setup & Continue", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConditionCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = PrimaryText
        )
    }
}
