package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferences
import com.example.data.local.UserEntity
import com.example.ui.components.ClinicalDropdownField
import com.example.ui.components.MedicareConfirmDialog
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LightTeal
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.BackendConnectionState
import com.example.util.ReportExporter
import kotlinx.coroutines.launch

@Composable
fun ProfileSettingsScreen(
    user: UserEntity,
    preferences: AppPreferences,
    backendState: BackendConnectionState,
    onUpdateProfile: (String, Int, String, Double?, Double?, String, Boolean) -> Unit,
    onUpdateConsent: (Boolean) -> Unit,
    onSaveAndTestBackend: (String, Boolean) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onExportJson: suspend () -> Result<String>,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fullName by remember(user.id) { mutableStateOf(user.fullName) }
    var ageText by remember(user.id) { mutableStateOf(user.age?.toString() ?: "") }
    var gender by remember(user.id) { mutableStateOf(user.gender.ifBlank { "Prefer not to say" }) }
    var heightText by remember(user.id) { mutableStateOf(user.heightCm?.toString() ?: "") }
    var weightText by remember(user.id) { mutableStateOf(user.weightKg?.toString() ?: "") }
    var conditions by remember(user.id) { mutableStateOf(user.knownConditions) }
    var profileError by remember { mutableStateOf<String?>(null) }

    var backendUrl by remember(preferences.mlBackendUrl) { mutableStateOf(preferences.mlBackendUrl) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val genderOptions = listOf(
        "Prefer not to say" to "Prefer not to say",
        "Female" to "Female",
        "Male" to "Male",
        "Non-binary" to "Non-binary"
    )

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
                        text = "Profile & Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                }
            }

            // ML Backend Configuration Card
            item {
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
                        Text(
                            text = "ML Backend Configuration (FastAPI)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Text(
                            text = "Connect your deployed Python FastAPI + Scikit-learn service (e.g. http://10.0.2.2:8000 for local emulator or https://your-service-url).",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        OutlinedTextField(
                            value = backendUrl,
                            onValueChange = { backendUrl = it },
                            label = { Text("FastAPI Base URL") },
                            placeholder = { Text("http://10.0.2.2:8000") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ml_backend_url_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryTeal,
                                unfocusedBorderColor = BorderColor
                            )
                        )

                        Button(
                            onClick = { onSaveAndTestBackend(backendUrl, preferences.demoModeEnabled) },
                            enabled = !backendState.isTesting,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryTeal,
                                contentColor = Color.White
                            )
                        ) {
                            if (backendState.isTesting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Testing Connection...")
                            } else {
                                Text("Save & Test Connection")
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (backendState.isConnected) SuccessContainer else NavySurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Status: ${backendState.statusMessage}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (backendState.isConnected) SuccessGreen else PrimaryText
                                )
                                backendState.modelsInfo?.diabetes?.let { d ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Diabetes Model: ${d.selectedModel} (Test ROC-AUC: ${d.selectedMetrics?.testRocAuc ?: "N/A"})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryText
                                    )
                                }
                                backendState.modelsInfo?.heartDisease?.let { h ->
                                    Text(
                                        text = "Heart Model: ${h.selectedModel} (Test ROC-AUC: ${h.selectedMetrics?.testRocAuc ?: "N/A"})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryText
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Demo Mode (Offline Parameter Check)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrimaryText
                                )
                                Text(
                                    text = "Only used when FastAPI is unavailable. Clearly labelled as non-ML educational screening with no probability score.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = preferences.demoModeEnabled,
                                onCheckedChange = onToggleDemoMode,
                                colors = SwitchDefaults.colors(checkedTrackColor = PrimaryTeal),
                                modifier = Modifier.testTag("demo_mode_switch")
                            )
                        }
                    }
                }
            }

            // Personal Profile Card
            item {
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
                        Text(
                            text = "Personal Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; profileError = null },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it; profileError = null },
                            label = { Text("Age (years)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ClinicalDropdownField(
                            label = "Gender",
                            description = "Optional demographic profile field.",
                            options = genderOptions,
                            selectedValue = gender,
                            onSelected = { gender = it },
                            error = null
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it; profileError = null },
                                label = { Text("Height (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it; profileError = null },
                                label = { Text("Weight (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        OutlinedTextField(
                            value = conditions,
                            onValueChange = { conditions = it },
                            label = { Text("Known Conditions / Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        if (profileError != null) {
                            Text(profileError!!, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                        }
                        Button(
                            onClick = {
                                val age = ageText.trim().toIntOrNull()
                                val h = heightText.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()
                                val w = weightText.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()
                                when {
                                    fullName.trim().length < 2 -> profileError = "Enter your full name."
                                    age == null || age !in 18..120 -> profileError = "Enter a valid age (18–120)."
                                    heightText.isNotBlank() && (h == null || h !in 80.0..250.0) -> profileError = "Height must be 80–250 cm."
                                    weightText.isNotBlank() && (w == null || w !in 25.0..300.0) -> profileError = "Weight must be 25–300 kg."
                                    else -> onUpdateProfile(fullName, age, gender, h, w, conditions, user.consentGiven)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy, contentColor = Color.White)
                        ) {
                            Text("Save Profile")
                        }
                    }
                }
            }

            // Privacy & Data Controls Card
            item {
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
                        Text(
                            text = "Privacy, Account & Data Export",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Health-Data Processing Consent", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
                                Text(
                                    "Required to run and save diabetes or heart disease assessments locally.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = user.consentGiven,
                                onCheckedChange = onUpdateConsent,
                                colors = SwitchDefaults.colors(checkedTrackColor = PrimaryTeal)
                            )
                        }

                        OutlinedButton(
                            onClick = { showChangePasswordDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Change Account Password", color = PrimaryNavy)
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    onExportJson()
                                        .onSuccess { json ->
                                            ReportExporter.shareJsonExport(context, json)
                                                .onFailure { onShowMessage("Export failed: ${it.message}") }
                                        }
                                        .onFailure { onShowMessage("Export failed: ${it.message}") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryTeal)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export My Health Data (JSON)", color = PrimaryTeal)
                        }

                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("logout_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryText)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Log Out", color = PrimaryText)
                        }

                        OutlinedButton(
                            onClick = { showDeleteAccountDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = DangerContainer),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp), tint = DangerRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete Account & All Data", color = DangerRed)
                        }
                    }
                }
            }
        }
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onChangePassword = onChangePassword,
            onDismiss = { showChangePasswordDialog = false },
            onSuccess = {
                showChangePasswordDialog = false
                onShowMessage("Password updated successfully.")
            }
        )
    }

    if (showLogoutDialog) {
        MedicareConfirmDialog(
            title = "Log Out?",
            message = "Your local assessment records will remain safely stored on this device for when you log back in.",
            confirmText = "Log Out",
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showDeleteAccountDialog) {
        MedicareConfirmDialog(
            title = "Delete Account Permanently?",
            message = "This will permanently delete your profile and all saved diabetes and heart disease assessments on this device. This action cannot be undone.",
            confirmText = "Delete Everything",
            isDestructive = true,
            onConfirm = {
                showDeleteAccountDialog = false
                onDeleteAccount()
            },
            onDismiss = { showDeleteAccountDialog = false }
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var currentPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        title = { Text("Change Password", color = PrimaryNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                }
                OutlinedTextField(
                    value = currentPwd,
                    onValueChange = { currentPwd = it; errorMsg = null },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it; errorMsg = null },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPwd,
                    onValueChange = { confirmPwd = it; errorMsg = null },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (newPwd != confirmPwd) {
                    errorMsg = "New passwords do not match."
                    return@Button
                }
                onChangePassword(currentPwd, newPwd) { res ->
                    res.onSuccess { onSuccess() }
                        .onFailure { errorMsg = it.message ?: "Unable to update password." }
                }
            }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
