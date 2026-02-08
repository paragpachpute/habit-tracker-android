package com.build.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.build.habit.data.entity.Habit
import com.build.habit.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitManagementUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HabitManagementViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _editingHabit = MutableStateFlow<Habit?>(null)
    val editingHabit: StateFlow<Habit?> = _editingHabit.asStateFlow()

    val uiState: StateFlow<HabitManagementUiState> = repository.getAllActiveHabits()
        .map { habits ->
            HabitManagementUiState(
                habits = habits,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HabitManagementUiState()
        )

    fun showAddDialog() {
        _showAddDialog.value = true
    }

    fun hideAddDialog() {
        _showAddDialog.value = false
    }

    fun showEditDialog(habit: Habit) {
        _editingHabit.value = habit
    }

    fun hideEditDialog() {
        _editingHabit.value = null
    }

    fun addHabit(name: String, icon: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createHabit(name.trim(), icon)
            hideAddDialog()
        }
    }

    fun updateHabit(id: String, name: String, icon: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateHabit(id, name.trim(), icon)
            hideEditDialog()
        }
    }

    fun deleteHabit(id: String) {
        viewModelScope.launch {
            repository.deleteHabit(id)
            hideEditDialog()
        }
    }
}
