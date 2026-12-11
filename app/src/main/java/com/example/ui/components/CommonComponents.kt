package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.util.ReportExporter

@Composable
fun MedicareLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(PrimaryNavy)
            .semantics { contentDescription = "Medicare AI Shield Logo" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.65f)) {
            val w = this.size.width
            val h = this.size.height
            // Medical cross
            val bar = w * 0.28f
            drawRect(
                color = Color.White,
                topLeft = Offset((w - bar) / 2f, 0f),
                size = androidx.compose.ui.geometry.Size(bar, h)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(0f, (h - bar) / 2f),
                size = androidx.compose.ui.geometry.Size(w, bar)
            )
            // Teal pulse line across horizontal bar
            val pulse = Path().apply {
                moveTo(0f, h * 0.5f)
                lineTo(w * 0.28f, h * 0.5f)
                lineTo(w * 0.38f, h * 0.65f)
                lineTo(w * 0.48f, h * 0.28f)
                lineTo(w * 0.58f, h * 0.72f)
                lineTo(w * 0.68f, h * 0.5f)
                lineTo(w, h * 0.5f)
            }
            drawPath(
                path = pulse,
                color = PrimaryTeal,
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun MedicalDisclaimerCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Medical disclaimer",
                tint = PrimaryNavy,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = ReportExporter.MEDICAL_DISCLAIMER,
                style = MaterialTheme.typography.bodySmall,
                color = PrimaryText
            )
        }
    }
}

@Composable
fun UrgentCareWarningCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DangerContainer,
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = "Urgent care warning",
                tint = DangerRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "When to Seek Urgent Medical Care",
                    style = MaterialTheme.typography.titleSmall,
                    color = DangerRed
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seek immediate emergency care if you experience chest pain or pressure, shortness of breath, dizziness, cold sweats, sudden weakness, confusion, or severe blurred vision.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryText
                )
            }
        }
    }
}

@Composable
fun MlBackendStatusBanner(
    backendUrl: String,
    isConnected: Boolean,
    demoModeEnabled: Boolean,
    onConfigureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isConnected -> SuccessContainer
        demoModeEnabled -> WarningContainer
        else -> CardBackground
    }
    val borderColor = when {
        isConnected -> SuccessGreen.copy(alpha = 0.4f)
        demoModeEnabled -> WarningAmber.copy(alpha = 0.5f)
        else -> BorderColor
    }
    val icon = when {
        isConnected -> Icons.Default.CheckCircle
        demoModeEnabled -> Icons.Default.Science
        else -> Icons.Default.CloudOff
    }
    val iconTint = when {
        isConnected -> SuccessGreen
        demoModeEnabled -> WarningAmber
        else -> SecondaryText
    }
    val title = when {
        isConnected -> "ML Service Connected"
        demoModeEnabled -> "Demo Mode Active (Offline Check)"
        backendUrl.isNotBlank() -> "ML Service Unreachable"
        else -> "ML Service Not Configured"
    }
    val subtitle = when {
        isConnected -> "FastAPI Scikit-learn models ready at $backendUrl"
        demoModeEnabled -> "Evaluates reference clinical ranges only — not a trained ML model."
        backendUrl.isNotBlank() -> "Unable to reach $backendUrl. Check server status or enable Demo Mode in Settings."
        else -> "Connect a FastAPI ML endpoint or enable clearly-labelled Demo Mode in Settings."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = onConfigureClick) {
                Text("Configure", color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ClinicalNumberField(
    label: String,
    unit: String,
    description: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Decimal,
    placeholder: String = ""
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = PrimaryText,
                modifier = Modifier.weight(1f)
            )
            if (unit.isNotBlank()) {
                Surface(
                    color = LightTeal,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            placeholder = {
                if (placeholder.isNotBlank()) {
                    Text(placeholder, color = SecondaryText.copy(alpha = 0.7f))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryTeal,
                unfocusedBorderColor = BorderColor,
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                errorBorderColor = DangerRed
            )
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = DangerRed
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ClinicalDropdownField(
    label: String,
    description: String,
    options: List<Pair<T, String>>,
    selectedValue: T?,
    onSelected: (T) -> Unit,
    error: String?,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedValue }?.second ?: "Select an option"

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = PrimaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
        )
        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                isError = error != null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    errorBorderColor = DangerRed
                )
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(CardBackground)
            ) {
                options.forEach { (value, display) ->
                    DropdownMenuItem(
                        text = { Text(display, style = MaterialTheme.typography.bodyMedium) },
                        onClick = {
                            onSelected(value)
                            expanded = false
                        }
                    )
                }
            }
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = DangerRed
            )
        }
    }
}

@Composable
fun ProbabilityTrendChart(
    points: List<Pair<String, Double>>,
    lineColor: Color,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .background(Color(0xFFFAFBFD), RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFFAFBFD), RoundedCornerShape(12.dp))
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            val w = size.width
            val h = size.height
            // Horizontal reference lines (0%, 50%, 100%)
            listOf(0f, 0.5f, 1f).forEach { ratio ->
                val y = h * (1f - ratio)
                drawLine(
                    color = BorderColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = if (points.size == 1) {
                val p = points.first().second.coerceIn(0.0, 1.0).toFloat()
                listOf(Offset(w / 2f, h * (1f - p)))
            } else {
                points.mapIndexed { idx, (_, prob) ->
                    val x = (idx.toFloat() / (points.size - 1).toFloat()) * w
                    val y = h * (1f - prob.coerceIn(0.0, 1.0).toFloat())
                    Offset(x, y)
                }
            }

            if (coords.size > 1) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().first,
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
            Text(
                text = "Latest: ${(points.last().second * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = lineColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = points.last().first,
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryText
            )
        }
    }
}

@Composable
fun MedicareConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        icon = if (isDestructive) {
            {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = DangerRed
                )
            }
        } else null,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = PrimaryText)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
        },
        confirmButton = {
            OutlinedButton(
                onClick = onConfirm,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isDestructive) DangerRed else PrimaryNavy,
                    contentColor = Color.White
                ),
                border = null
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        }
    )
}
