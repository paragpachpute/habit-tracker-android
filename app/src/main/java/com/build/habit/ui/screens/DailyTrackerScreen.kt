package com.build.habit.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.isSystemInDarkTheme
import com.build.habit.ui.theme.DarkDragHighlight
import com.build.habit.ui.theme.DarkMintGreen
import com.build.habit.ui.theme.DarkMintGreenLight
import com.build.habit.ui.theme.DarkMintGreenLighter
import com.build.habit.ui.theme.DarkPaleLavender
import com.build.habit.ui.theme.DarkPaleLavenderLight
import com.build.habit.ui.theme.DragHighlight
import com.build.habit.ui.theme.MintGreen
import com.build.habit.ui.theme.MintGreenDark
import com.build.habit.ui.theme.MintGreenLighter
import com.build.habit.ui.theme.PaleLavender
import com.build.habit.ui.theme.PaleLavenderLight
import com.build.habit.ui.theme.ProgressBlueGreen
import com.build.habit.ui.theme.ProgressFullGreen
import com.build.habit.ui.theme.ProgressLightGreen
import com.build.habit.ui.theme.ProgressPurple
import com.build.habit.ui.theme.ProgressPurpleBlue
import com.build.habit.ui.viewmodel.DailyTrackerUiState
import com.build.habit.ui.viewmodel.DailyTrackerViewModel
import com.build.habit.ui.viewmodel.HabitWithCompletion
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun DailyTrackerScreen(
    viewModel: DailyTrackerViewModel,
    onNavigateToHabits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.habits.isEmpty() && !uiState.isLoading) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            GlobalStreakHeader(
                streak = uiState.globalStreak,
                progress = uiState.todayProgress
            )

            Spacer(modifier = Modifier.height(16.dp))

            DateSelector(
                selectedDate = uiState.selectedDate,
                canNavigateForward = uiState.canNavigateForward,
                onPreviousDay = { viewModel.navigateToPreviousDay() },
                onNextDay = { viewModel.navigateToNextDay() },
                onTodayClick = { viewModel.navigateToToday() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            EmptyHabitsMessage(onAddHabitClick = onNavigateToHabits)
        }
    } else {
        HabitsListWithHeader(
            uiState = uiState,
            onToggleCompletion = { viewModel.toggleHabitCompletion(it) },
            onReorder = { reorderedHabits ->
                viewModel.reorderHabits(reorderedHabits.map { it.habit })
            },
            onPreviousDay = { viewModel.navigateToPreviousDay() },
            onNextDay = { viewModel.navigateToNextDay() },
            onTodayClick = { viewModel.navigateToToday() },
            modifier = modifier
        )
    }
}


@Composable
private fun GlobalStreakHeader(
    streak: Int,
    progress: Float
) {
    val isDarkTheme = isSystemInDarkTheme()
    val headerBgColor = if (isDarkTheme) DarkPaleLavenderLight else PaleLavenderLight
    val streakCircleColor = if (isDarkTheme) DarkPaleLavender else PaleLavender

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = headerBgColor
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Global Streak",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(streakCircleColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$streak",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("global_streak_value")
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "days",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Keep it up!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Today's Progress",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Gradient progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = when {
                                        progress < 0.25f -> listOf(ProgressPurple, ProgressPurple)
                                        progress < 0.50f -> listOf(ProgressPurple, ProgressPurpleBlue)
                                        progress < 0.70f -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen)
                                        progress < 0.90f -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen, ProgressLightGreen)
                                        else -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen, ProgressLightGreen, ProgressFullGreen)
                                    }
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${(progress * 100).toInt()}% complete (70% needed for streak)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("progress_text")
            )
        }
    }
}

@Composable
private fun DateSelector(
    selectedDate: LocalDate,
    canNavigateForward: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit
) {
    val today = LocalDate.now()
    val isToday = selectedDate == today

    // Format: "Wednesday, Feb 5"
    val dayFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    val formattedDate = selectedDate.format(dayFormatter)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous day button
        IconButton(
            onClick = onPreviousDay,
            modifier = Modifier
                .size(32.dp)
                .testTag("previous_day_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous day",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        // Date display
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .testTag("date_display")
                .then(
                    if (!isToday) {
                        Modifier.clickable(onClick = onTodayClick)
                    } else {
                        Modifier
                    }
                )
        )

        // Next day button
        IconButton(
            onClick = onNextDay,
            enabled = canNavigateForward,
            modifier = Modifier
                .size(32.dp)
                .testTag("next_day_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next day",
                tint = if (canNavigateForward) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                }
            )
        }
    }
}

@Composable
private fun EmptyHabitsMessage(onAddHabitClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "\uD83C\uDF31",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No habits yet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Start your journey by adding your first habit. Small steps lead to big changes!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onAddHabitClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Add Your First Habit",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitsListWithHeader(
    uiState: DailyTrackerUiState,
    onToggleCompletion: (String) -> Unit,
    onReorder: (List<HabitWithCompletion>) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localHabits by remember(uiState.habits) { mutableStateOf(uiState.habits) }
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // Offset by 1 for date selector item
        val fromIndex = from.index - 1
        val toIndex = to.index - 1
        if (fromIndex >= 0 && toIndex >= 0) {
            localHabits = localHabits.toMutableList().apply {
                add(toIndex, removeAt(fromIndex))
            }
        }
    }

    // Calculate raw collapse progress based on scroll offset
    val maxScrollDistance = 200f
    val rawCollapseProgress by remember {
        derivedStateOf {
            if (lazyListState.firstVisibleItemIndex > 0) {
                1f
            } else {
                val scrollOffset = lazyListState.firstVisibleItemScrollOffset.toFloat()
                (scrollOffset / maxScrollDistance).coerceIn(0f, 1f)
            }
        }
    }

    // Animate the collapse progress for smooth transitions
    val collapseProgress by animateFloatAsState(
        targetValue = rawCollapseProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "collapse_progress"
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Morphing Header
        MorphingStreakHeader(
            streak = uiState.globalStreak,
            progress = uiState.todayProgress,
            collapseProgress = collapseProgress
        )

        LazyColumn(
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 200.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Date Selector
            item(key = "date_selector") {
                DateSelector(
                    selectedDate = uiState.selectedDate,
                    canNavigateForward = uiState.canNavigateForward,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onTodayClick = onTodayClick
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Habits list
            items(localHabits, key = { it.habit.id }) { habitWithCompletion ->
                ReorderableItem(reorderableLazyListState, key = habitWithCompletion.habit.id) { isDragging ->
                    HabitItem(
                        habitWithCompletion = habitWithCompletion,
                        onToggle = { onToggleCompletion(habitWithCompletion.habit.id) },
                        isDragging = isDragging,
                        modifier = Modifier.longPressDraggableHandle(
                            onDragStopped = {
                                onReorder(localHabits)
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MorphingStreakHeader(
    streak: Int,
    progress: Float,
    collapseProgress: Float
) {
    val isDarkTheme = isSystemInDarkTheme()
    val headerBgColor = if (isDarkTheme) DarkPaleLavenderLight else PaleLavenderLight
    val streakCircleColor = if (isDarkTheme) DarkPaleLavender else PaleLavender

    // Animate all dimension values for smooth transitions
    val currentHeight by animateDpAsState(
        targetValue = lerp(240.dp, 56.dp, collapseProgress),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "height"
    )

    val currentCircleSize by animateDpAsState(
        targetValue = lerp(80.dp, 36.dp, collapseProgress),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "circle_size"
    )

    val currentFontSize = lerp(32f, 16f, collapseProgress).sp

    val currentPadding by animateDpAsState(
        targetValue = lerp(20.dp, 12.dp, collapseProgress),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "padding"
    )

    val currentCornerRadius by animateDpAsState(
        targetValue = lerp(16.dp, 0.dp, collapseProgress),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "corner_radius"
    )

    val currentHorizontalMargin by animateDpAsState(
        targetValue = lerp(16.dp, 0.dp, collapseProgress),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "horizontal_margin"
    )

    // Smooth alpha transitions using graphicsLayer
    val expandedAlpha by animateFloatAsState(
        targetValue = if (collapseProgress < 0.5f) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "expanded_alpha"
    )

    val collapsedAlpha by animateFloatAsState(
        targetValue = if (collapseProgress > 0.5f) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "collapsed_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = currentHorizontalMargin)
            .padding(bottom = 8.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(currentHeight),
            colors = CardDefaults.cardColors(
                containerColor = headerBgColor
            ),
            shape = RoundedCornerShape(currentCornerRadius)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = currentPadding, vertical = currentPadding)
            ) {
                // Expanded layout (centered, vertical)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = expandedAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Global Streak",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(currentCircleSize)
                                .clip(CircleShape)
                                .background(streakCircleColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$streak",
                                fontSize = currentFontSize,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("global_streak_value")
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "days",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Keep it up!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        if (progress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = when {
                                                progress < 0.25f -> listOf(ProgressPurple, ProgressPurple)
                                                progress < 0.50f -> listOf(ProgressPurple, ProgressPurpleBlue)
                                                progress < 0.70f -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen)
                                                progress < 0.90f -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen, ProgressLightGreen)
                                                else -> listOf(ProgressPurple, ProgressPurpleBlue, ProgressBlueGreen, ProgressLightGreen, ProgressFullGreen)
                                            }
                                        )
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${(progress * 100).toInt()}% complete (70% needed for streak)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("progress_text")
                    )
                }

                // Collapsed layout (horizontal, row)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = collapsedAlpha },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Streak on the left
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(streakCircleColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$streak",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("global_streak_value")
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "day streak",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Progress on the right
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            if (progress > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = when {
                                                    progress < 0.50f -> listOf(ProgressPurple, ProgressPurpleBlue)
                                                    progress < 0.70f -> listOf(ProgressPurple, ProgressBlueGreen)
                                                    else -> listOf(ProgressPurple, ProgressFullGreen)
                                                }
                                            )
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// Helper function for linear interpolation
private fun lerp(start: androidx.compose.ui.unit.Dp, end: androidx.compose.ui.unit.Dp, fraction: Float): androidx.compose.ui.unit.Dp {
    return start + (end - start) * fraction
}

private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction
}

@Composable
private fun HabitItem(
    habitWithCompletion: HabitWithCompletion,
    onToggle: () -> Unit,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val dragHighlightColor = if (isDarkTheme) DarkDragHighlight else DragHighlight
    val completedBgColor = if (isDarkTheme) DarkMintGreenLighter else MintGreenLighter
    val completedIconBgColor = if (isDarkTheme) DarkMintGreen.copy(alpha = 0.3f) else MintGreen.copy(alpha = 0.3f)

    // Animate scale when dragging
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        label = "drag_scale"
    )

    Card(
        onClick = onToggle,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("habit_item_${habitWithCompletion.habit.id}")
            .then(
                if (isDragging) {
                    Modifier.border(
                        width = 2.dp,
                        color = dragHighlightColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isDragging -> dragHighlightColor.copy(alpha = 0.3f)
                habitWithCompletion.isCompletedToday -> completedBgColor
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDragging) 12.dp else 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon/Emoji first
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            isDragging -> dragHighlightColor
                            habitWithCompletion.isCompletedToday -> completedIconBgColor
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = habitWithCompletion.habit.icon ?: "\uD83C\uDFAF", // Default target emoji
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Text in the middle
            Text(
                text = habitWithCompletion.habit.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            // Checkbox on the right
            Checkbox(
                checked = habitWithCompletion.isCompletedToday,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = if (isDarkTheme) DarkMintGreen else MintGreen,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("checkbox_${habitWithCompletion.habit.id}")
            )
        }
    }
}
