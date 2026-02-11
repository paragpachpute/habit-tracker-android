package com.build.habit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.isSystemInDarkTheme
import com.build.habit.ui.theme.DarkHeatmapDark
import com.build.habit.ui.theme.DarkHeatmapEmpty
import com.build.habit.ui.theme.DarkHeatmapFull
import com.build.habit.ui.theme.DarkHeatmapLight
import com.build.habit.ui.theme.DarkHeatmapMedium
import com.build.habit.ui.theme.DarkMintGreen
import com.build.habit.ui.theme.DarkSoftPeach
import com.build.habit.ui.theme.HeatmapDark
import com.build.habit.ui.theme.HeatmapEmpty
import com.build.habit.ui.theme.HeatmapFilled
import com.build.habit.ui.theme.HeatmapFull
import com.build.habit.ui.theme.HeatmapLight
import com.build.habit.ui.theme.HeatmapMedium
import com.build.habit.ui.theme.MintGreen
import com.build.habit.ui.theme.MintGreenLight
import com.build.habit.ui.theme.PaleLavenderLight
import com.build.habit.ui.theme.SoftPeach
import com.build.habit.ui.viewmodel.DayStatus
import com.build.habit.ui.viewmodel.HabitStats
import com.build.habit.ui.viewmodel.StatisticsViewModel
import com.build.habit.ui.viewmodel.TimePeriod

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        HabitSelector(
            habits = uiState.habits,
            selectedHabitId = uiState.selectedHabitId,
            onSelectHabit = { viewModel.selectHabit(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TimePeriodSelector(
            selectedPeriod = uiState.selectedTimePeriod,
            onSelectPeriod = { viewModel.selectTimePeriod(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        HeatmapCard(
            data = uiState.heatmapData,
            timePeriod = uiState.selectedTimePeriod,
            isGlobalView = uiState.selectedHabitId == null
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.selectedHabitStats != null) {
            HabitStatsCard(stats = uiState.selectedHabitStats!!)
        } else {
            GlobalStatsInfo()
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TimePeriodSelector(
    selectedPeriod: TimePeriod,
    onSelectPeriod: (TimePeriod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimePeriod.entries.forEach { period ->
            FilterChip(
                selected = selectedPeriod == period,
                onClick = { onSelectPeriod(period) },
                label = { Text(period.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("time_period_${period.name.lowercase()}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitSelector(
    habits: List<com.build.habit.data.entity.Habit>,
    selectedHabitId: String?,
    onSelectHabit: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedHabit = habits.find { it.id == selectedHabitId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedHabit?.name ?: "All Habits (Global View)",
            onValueChange = {},
            readOnly = true,
            label = { Text("Filter by Habit") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .testTag("habit_filter_dropdown")
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("All Habits (Global View)") },
                onClick = {
                    onSelectHabit(null)
                    expanded = false
                }
            )
            habits.forEach { habit ->
                DropdownMenuItem(
                    text = { Text(habit.name) },
                    onClick = {
                        onSelectHabit(habit.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Get color based on completion rate for global view (gradient from gray to green)
private fun getHeatmapColor(dayStatus: DayStatus, isGlobalView: Boolean, isDarkTheme: Boolean): Color {
    return if (isGlobalView) {
        when {
            dayStatus.completionRate == 0f -> if (isDarkTheme) DarkHeatmapEmpty else HeatmapEmpty
            dayStatus.completionRate < 0.34f -> if (isDarkTheme) DarkHeatmapLight else HeatmapLight
            dayStatus.completionRate < 0.67f -> if (isDarkTheme) DarkHeatmapMedium else HeatmapMedium
            dayStatus.completionRate < 1f -> if (isDarkTheme) DarkHeatmapDark else HeatmapDark
            else -> if (isDarkTheme) DarkHeatmapFull else HeatmapFull
        }
    } else {
        // Per-habit view: just completed or not
        val emptyColor = if (isDarkTheme) DarkHeatmapEmpty else HeatmapEmpty
        val filledColor = if (isDarkTheme) DarkHeatmapMedium else HeatmapFilled
        if (dayStatus.isSuccessful) filledColor else emptyColor
    }
}

@Composable
private fun HeatmapCard(
    data: List<DayStatus>,
    timePeriod: TimePeriod,
    isGlobalView: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${timePeriod.label} Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isGlobalView) {
                    "Color intensity shows habit completion rate"
                } else {
                    "Green = habit completed that day"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (timePeriod) {
                TimePeriod.WEEK -> {
                    WeekDayLabels()
                    Spacer(modifier = Modifier.height(8.dp))
                    WeekHeatmapGrid(data = data, isGlobalView = isGlobalView)
                }
                TimePeriod.MONTH -> {
                    MonthHeatmapGrid(data = data, isGlobalView = isGlobalView)
                }
                TimePeriod.YEAR -> {
                    YearHeatmapGrid(data = data, isGlobalView = isGlobalView)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HeatmapLegend(isGlobalView = isGlobalView)
        }
    }
}

@Composable
private fun WeekHeatmapGrid(data: List<DayStatus>, isGlobalView: Boolean) {
    val isDarkTheme = isSystemInDarkTheme()
    val emptyColor = if (isDarkTheme) DarkHeatmapEmpty else HeatmapEmpty
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        data.forEach { dayStatus ->
            val color = getHeatmapColor(dayStatus, isGlobalView, isDarkTheme)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${dayStatus.date.dayOfMonth}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (color == emptyColor) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun MonthHeatmapGrid(data: List<DayStatus>, isGlobalView: Boolean) {
    val isDarkTheme = isSystemInDarkTheme()
    val emptyColor = if (isDarkTheme) DarkHeatmapEmpty else HeatmapEmpty
    val rows = data.chunked(7)

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEach { rowData ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowData.forEach { dayStatus ->
                    val color = getHeatmapColor(dayStatus, isGlobalView, isDarkTheme)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${dayStatus.date.dayOfMonth}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (color == emptyColor) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                // Fill remaining cells in last row if needed
                repeat(7 - rowData.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun YearHeatmapGrid(data: List<DayStatus>, isGlobalView: Boolean) {
    val isDarkTheme = isSystemInDarkTheme()
    // Group data by month for stacked monthly views
    val dataByMonth = data.groupBy {
        "${it.date.month.name.take(3)} ${it.date.year}"
    }.toList().reversed() // Most recent first

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        dataByMonth.forEach { (monthLabel, monthData) ->
            MonthBlock(
                monthLabel = monthLabel,
                data = monthData.sortedBy { it.date },
                isGlobalView = isGlobalView,
                isDarkTheme = isDarkTheme
            )
        }
    }
}

@Composable
private fun MonthBlock(
    monthLabel: String,
    data: List<DayStatus>,
    isGlobalView: Boolean,
    isDarkTheme: Boolean
) {
    val itemsPerRow = 10

    Column {
        Text(
            text = monthLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))

        val rows = data.chunked(itemsPerRow)
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rows.forEach { rowData ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowData.forEach { dayStatus ->
                        val color = getHeatmapColor(dayStatus, isGlobalView, isDarkTheme)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                    // Fill remaining cells in last row with invisible spacers
                    repeat(itemsPerRow - rowData.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekDayLabels() {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        days.forEach { day ->
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
private fun HeatmapLegend(isGlobalView: Boolean) {
    val isDarkTheme = isSystemInDarkTheme()
    val legendColors = if (isDarkTheme) {
        listOf(DarkHeatmapEmpty, DarkHeatmapLight, DarkHeatmapMedium, DarkHeatmapDark, DarkHeatmapFull)
    } else {
        listOf(HeatmapEmpty, HeatmapLight, HeatmapMedium, HeatmapDark, HeatmapFull)
    }
    val emptyColor = if (isDarkTheme) DarkHeatmapEmpty else HeatmapEmpty
    val filledColor = if (isDarkTheme) DarkHeatmapMedium else HeatmapFilled

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Less",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))

        if (isGlobalView) {
            // Show gradient legend for global view
            legendColors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
        } else {
            // Simple two-color legend for per-habit view
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(emptyColor)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(filledColor)
            )
            Spacer(modifier = Modifier.width(2.dp))
        }

        Text(
            text = "More",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HabitStatsCard(stats: HabitStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = stats.habit.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            val isDarkTheme = isSystemInDarkTheme()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = "${stats.currentStreak}",
                    label = "Current Streak",
                    color = if (isDarkTheme) DarkMintGreen else MintGreen,
                    testTag = "habit_streak_value"
                )
                StatItem(
                    value = "${stats.allTimeCompletionPercentage.toInt()}%",
                    label = "Completion Rate",
                    color = if (isDarkTheme) DarkSoftPeach else SoftPeach,
                    testTag = "habit_completion_rate"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Completed ${stats.totalCompletions} out of ${stats.totalDays} days since created",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    testTag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(color)
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GlobalStatsInfo() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Global View",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "The heatmap shows your daily habit completion rate with color intensity. Darker green means more habits completed. Select a specific habit above to see its individual statistics.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
