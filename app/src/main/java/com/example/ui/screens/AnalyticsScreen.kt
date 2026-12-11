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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AssessmentEntity
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.ProbabilityTrendChart
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CardBackground
import com.example.ui.theme.LightTeal
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DateRangeFilter(val label: String, val days: Long?) {
    ALL("All Time", null),
    DAYS_7("7 Days", 7L),
    DAYS_30("30 Days", 30L),
    DAYS_90("90 Days", 90L)
}

@Composable
fun AnalyticsScreen(
    assessments: List<AssessmentEntity>
) {
    var selectedRange by remember { mutableStateOf(DateRangeFilter.ALL) }
    val now = remember { System.currentTimeMillis() }

    val filtered = remember(assessments, selectedRange) {
        val cutoff = selectedRange.days?.let { now - it * 24L * 60L * 60L * 1000L }
        if (cutoff == null) assessments else assessments.filter { it.createdAt >= cutoff }
    }

    val diabetesAll = remember(filtered) { filtered.filter { it.type == "DIABETES" }.sortedBy { it.createdAt } }
    val heartAll = remember(filtered) { filtered.filter { it.type == "HEART_DISEASE" }.sortedBy { it.createdAt } }

    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    val diabetesPoints = remember(diabetesAll) {
        diabetesAll.mapNotNull { a ->
            a.probability?.let { dateFormat.format(Date(a.createdAt)) to it }
        }
    }
    val heartPoints = remember(heartAll) {
        heartAll.mapNotNull { a ->
            a.probability?.let { dateFormat.format(Date(a.createdAt)) to it }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Health Analytics",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Review assessment counts, score trends, and historical comparisons.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateRangeFilter.entries.forEach { range ->
                        FilterChip(
                            selected = selectedRange == range,
                            onClick = { selectedRange = range },
                            label = { Text(range.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LightTeal,
                                selectedLabelColor = PrimaryNavy
                            )
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavySurface,
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Important: Changes in model-estimated scores reflect differences in entered inputs and do not indicate actual clinical improvement or deterioration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Summary counts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnalyticsCountCard(
                        title = "Diabetes Checks",
                        count = diabetesAll.size,
                        accent = PrimaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsCountCard(
                        title = "Heart Checks",
                        count = heartAll.size,
                        accent = PrimaryNavy,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Diabetes Trend Chart
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Diabetes Model Probability Trend",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Displays probability scores returned by connected ML models.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ProbabilityTrendChart(
                            points = diabetesPoints,
                            lineColor = PrimaryTeal,
                            emptyMessage = if (diabetesAll.isEmpty()) {
                                "No diabetes assessments in this date range."
                            } else {
                                "Demo Mode screenings do not generate ML probability trends. Connect the FastAPI ML backend for probability charts."
                            }
                        )
                    }
                }
            }

            // Heart Disease Trend Chart
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Heart Disease Model Probability Trend",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Displays probability scores returned by connected ML models.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ProbabilityTrendChart(
                            points = heartPoints,
                            lineColor = PrimaryNavy,
                            emptyMessage = if (heartAll.isEmpty()) {
                                "No heart disease assessments in this date range."
                            } else {
                                "Demo Mode screenings do not generate ML probability trends. Connect the FastAPI ML backend for probability charts."
                            }
                        )
                    }
                }
            }

            // Historical Comparison Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Historical Result Comparison",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryNavy
                        )
                        ComparisonSection("Diabetes", diabetesAll)
                        HorizontalDivider(color = BorderColor)
                        ComparisonSection("Heart Disease", heartAll)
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
private fun AnalyticsCountCard(
    title: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ComparisonSection(
    label: String,
    items: List<AssessmentEntity>
) {
    if (items.size < 2) {
        Text(
            text = "$label: Complete at least 2 $label assessments in this range to compare latest vs. previous entries.",
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
        )
        return
    }
    val previous = items[items.size - 2]
    val latest = items.last()
    val prevScore = previous.probability?.let { "${(it * 100).toInt()}%" } ?: "Demo"
    val latestScore = latest.probability?.let { "${(it * 100).toInt()}%" } ?: "Demo"

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = "$label Comparison", style = MaterialTheme.typography.titleSmall, color = PrimaryText)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Previous", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
                Text(previous.riskCategory, style = MaterialTheme.typography.bodySmall, color = PrimaryText)
                Text("Score: $prevScore", style = MaterialTheme.typography.bodySmall, color = PrimaryNavy)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("Latest", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
                Text(latest.riskCategory, style = MaterialTheme.typography.bodySmall, color = PrimaryText)
                Text("Score: $latestScore", style = MaterialTheme.typography.bodySmall, color = PrimaryTeal)
            }
        }
    }
}
