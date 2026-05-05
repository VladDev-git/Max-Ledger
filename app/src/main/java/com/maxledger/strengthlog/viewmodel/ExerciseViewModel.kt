package com.maxledger.strengthlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout
import com.maxledger.strengthlog.domain.repository.UnitPreferencesRepository
import com.maxledger.strengthlog.domain.repository.WorkoutRepository
import com.maxledger.strengthlog.ui.theme.state.ExerciseUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExerciseViewModel(
    private val repository: WorkoutRepository,
    private val preferencesRepository: UnitPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.unitFlow.collectLatest { unit ->
                _uiState.update { it.copy(unit = unit) }
            }
        }
    }

    fun bind(type: ExerciseType) {
        if (_uiState.value.type == type && observeJob != null) return

        observeJob?.cancel()
        _uiState.update {
            it.copy(
                type = type,
                title = type.toTitle()
            )
        }

        observeJob = viewModelScope.launch {
            repository.getWorkoutsByType(type).collectLatest { workouts ->
                _uiState.update {
                    it.copy(
                        workouts = workouts,
                        maxWeight = workouts.maxOfOrNull { item -> item.weight } ?: 0f
                    )
                }
            }
        }
    }

    fun addWorkout(weight: Float, note: String?, date: Long) {
        if (weight <= 0f) return
        viewModelScope.launch {
            repository.insertWorkout(
                Workout(
                    type = _uiState.value.type,
                    weight = weight,
                    note = note,
                    date = date
                )
            )
        }
    }

    fun updateWorkout(workout: Workout, weight: Float, note: String?, date: Long) {
        if (weight <= 0f) return
        viewModelScope.launch {
            repository.updateWorkout(
                workout.copy(
                    weight = weight,
                    note = note?.takeIf { it.isNotBlank() },
                    date = date
                )
            )
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
        }
    }

    private fun ExerciseType.toTitle(): String {
        return when (this) {
            ExerciseType.BENCH -> "Bench Press"
            ExerciseType.SQUAT -> "Squat"
            ExerciseType.DEADLIFT -> "Deadlift"
        }
    }
}