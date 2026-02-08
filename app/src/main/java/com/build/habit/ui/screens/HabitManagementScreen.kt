package com.build.habit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.isSystemInDarkTheme
import com.build.habit.data.entity.Habit
import com.build.habit.ui.theme.DarkMintGreen
import com.build.habit.ui.theme.DarkMintGreenLight
import com.build.habit.ui.theme.DarkPaleLavenderLight
import com.build.habit.ui.theme.MintGreen
import com.build.habit.ui.theme.MintGreenLight
import com.build.habit.ui.theme.PaleLavenderLight
import com.build.habit.ui.viewmodel.HabitManagementViewModel

// Common emojis for habits
private val habitEmojis = listOf(
    "\uD83C\uDFAF", // Target
    "\uD83D\uDCDA", // Books
    "\uD83C\uDFC3", // Running
    "\uD83E\uDDD8", // Yoga
    "\uD83D\uDCAA", // Muscle
    "\uD83D\uDE34", // Sleeping
    "\uD83C\uDF4E", // Apple
    "\uD83D\uDCA7", // Water drop
    "\u2615",       // Coffee
    "\uD83C\uDFB5", // Music
    "\u270D\uFE0F", // Writing
    "\uD83D\uDCBB", // Laptop
    "\uD83C\uDF1E", // Sun
    "\uD83C\uDF19", // Moon
    "\uD83D\uDC9A", // Green heart
    "\u2B50",       // Star
    "\uD83D\uDE80", // Rocket
    "\uD83C\uDF31", // Seedling
    "\uD83C\uDFE0", // House
    "\uD83D\uDEB4", // Biking
    "\uD83E\uDD57", // Salad
    "\uD83E\uDDC9", // Mate
    "\uD83D\uDCF5", // No phone
    "\uD83D\uDE4F", // Pray
    "\uD83D\uDC8A"  // Pill/Medicine
)

@Composable
fun HabitManagementScreen(
    viewModel: HabitManagementViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val showAddDialog by viewModel.showAddDialog.collectAsState()
    val editingHabit by viewModel.editingHabit.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Manage Habits",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.habits.isEmpty() && !uiState.isLoading) {
                EmptyHabitsMessage()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 200.dp)
                ) {
                    items(uiState.habits, key = { it.id }) { habit ->
                        HabitManagementItem(
                            habit = habit,
                            onEdit = { viewModel.showEditDialog(habit) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { viewModel.showAddDialog() },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_habit_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Habit")
        }
    }

    if (showAddDialog) {
        HabitDialog(
            title = "Add New Habit",
            initialName = "",
            initialIcon = null,
            onDismiss = { viewModel.hideAddDialog() },
            onConfirm = { name, icon -> viewModel.addHabit(name, icon) },
            onDelete = null
        )
    }

    editingHabit?.let { habit ->
        HabitDialog(
            title = "Edit Habit",
            initialName = habit.name,
            initialIcon = habit.icon,
            onDismiss = { viewModel.hideEditDialog() },
            onConfirm = { name, icon -> viewModel.updateHabit(habit.id, name, icon) },
            onDelete = { viewModel.deleteHabit(habit.id) }
        )
    }
}

@Composable
private fun EmptyHabitsMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No habits yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap + to add your first habit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HabitManagementItem(
    habit: Habit,
    onEdit: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val iconBgColor = if (isDarkTheme) DarkMintGreenLight else MintGreenLight

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("habit_management_item_${habit.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon/Emoji
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBgColor)
                    .testTag("habit_icon_${habit.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = habit.icon ?: "\uD83C\uDFAF",
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Name
            Text(
                text = habit.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            // Edit button
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_habit_button_${habit.id}")
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitDialog(
    title: String,
    initialName: String,
    initialIcon: String?,
    onDismiss: () -> Unit,
    onConfirm: (String, String?) -> Unit,
    onDelete: (() -> Unit)?
) {
    var habitName by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIcon) }
    var customEmoji by remember { mutableStateOf("") }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Habit?") },
            text = { Text("This will permanently delete the habit and all its history.") },
            confirmButton = {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false },
                    modifier = Modifier.testTag("cancel_delete_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                Column {
                    OutlinedTextField(
                        value = habitName,
                        onValueChange = { habitName = it },
                        label = { Text("Habit name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_name_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Choose an icon",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("emoji_grid")
                    ) {
                        habitEmojis.forEachIndexed { index, emoji ->
                            EmojiButton(
                                emoji = emoji,
                                isSelected = selectedIcon == emoji,
                                onClick = {
                                    selectedIcon = emoji
                                    customEmoji = ""
                                },
                                modifier = Modifier.testTag("emoji_button_$index")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Or type custom:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = customEmoji,
                            onValueChange = {
                                if (it.length <= 2) {
                                    customEmoji = it
                                    if (it.isNotEmpty()) {
                                        selectedIcon = it
                                    }
                                }
                            },
                            modifier = Modifier
                                .width(60.dp)
                                .testTag("custom_emoji_input"),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onConfirm(habitName, selectedIcon) },
                    enabled = habitName.isNotBlank(),
                    modifier = Modifier.testTag("confirm_habit_button")
                ) {
                    Text(if (title.contains("Add")) "Add" else "Save")
                }
            },
            dismissButton = {
                Row {
                    if (onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.testTag("delete_habit_button")
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_habit_button")
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}

@Composable
private fun EmojiButton(
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val selectedColor = if (isDarkTheme) DarkMintGreen else MintGreen
    val unselectedColor = if (isDarkTheme) DarkPaleLavenderLight else PaleLavenderLight

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) selectedColor
                else unselectedColor
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = 20.sp
        )
    }
}
