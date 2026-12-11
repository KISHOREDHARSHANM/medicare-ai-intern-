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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AssessmentEntity
import com.example.ui.components.MedicareConfirmDialog
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LightTeal
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.WarningContainer
import com.example.util.ReportExporter

private enum class HistoryTypeFilter(val label: String, val typeKey: String?) {
    ALL("All", null),
    DIABETES("Diabetes", "DIABETES"),
    HEART("Heart Disease", "HEART_DISEASE")
}

@Composable
fun HistoryScreen(
    assessments: List<AssessmentEntity>,
    onViewDetails: (String) -> Unit,
    onDeleteAssessment: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf(HistoryTypeFilter.ALL) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(assessments, searchQuery, typeFilter) {
        assessments.filter { item ->
            val matchesType = typeFilter.typeKey == null || item.type == typeFilter.typeKey
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.riskCategory.lowercase().contains(q) ||
                item.modelName.lowercase().contains(q) ||
                item.type.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Assessment History",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Private screening records stored exclusively for your signed-in account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by risk category or model...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = BorderColor,
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground
                    )
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistoryTypeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = typeFilter == filter,
                            onClick = { typeFilter = filter },
                            label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LightTeal,
                                selectedLabelColor = PrimaryNavy
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = SecondaryText,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching assessments",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Completed diabetes and heart disease screenings will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    HistoryRecordCard(
                        assessment = item,
                        onView = { onViewDetails(item.id) },
                        onDeleteClick = { pendingDeleteId = item.id }
                    )
                }
            }
        }
    }

    pendingDeleteId?.let { idToDelete ->
        MedicareConfirmDialog(
            title = "Delete Assessment?",
            message = "This will permanently remove this assessment record from your device history.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteAssessment(idToDelete)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

@Composable
private fun HistoryRecordCard(
    assessment: AssessmentEntity,
    onView: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val typeLabel = if (assessment.type == "DIABETES") "Diabetes Assessment" else "Heart Disease Assessment"
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onView)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = typeLabel, style = MaterialTheme.typography.titleMedium, color = PrimaryNavy)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ReportExporter.formatTimestamp(assessment.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                Surface(
                    color = if (assessment.isDemoMode) WarningContainer else NavySurface,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (assessment.isDemoMode) "Demo Mode" else "ML Model",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = assessment.riskCategory,
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryTeal,
                fontWeight = FontWeight.SemiBold
            )
            if (assessment.probability != null && !assessment.isDemoMode) {
                Text(
                    text = "Model Probability: ${String.format("%.1f%%", assessment.probability * 100)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryText
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onView) {
                    Text("View Details", color = PrimaryNavy)
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete assessment",
                        tint = DangerRed
                    )
                }
            }
        }
    }
}
