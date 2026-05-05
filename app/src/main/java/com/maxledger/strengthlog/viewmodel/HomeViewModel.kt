package com.maxledger.strengthlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout
import com.maxledger.strengthlog.domain.repository.UnitPreferencesRepository
import com.maxledger.strengthlog.domain.repository.WorkoutRepository
import com.maxledger.strengthlog.ui.theme.state.ExerciseCardState
import com.maxledger.strengthlog.ui.theme.state.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class HomeViewModel(
    private val repository: WorkoutRepository,
    private val preferencesRepository: UnitPreferencesRepository
) : ViewModel() {

    private val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

    private val _uiState = MutableStateFlow(
        HomeUiState(
            currentDate = formatter.format(Instant.now().atZone(ZoneId.systemDefault()))
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeWorkouts()
        observeUnit()
    }

    fun addWorkout(type: ExerciseType, weight: Float, note: String?, date: Long) {
        if (weight <= 0f) return
        viewModelScope.launch {
            repository.insertWorkout(
                Workout(
                    type = type,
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

    private fun observeWorkouts() {
        viewModelScope.launch {
            repository.getAllWorkouts().collectLatest { workouts ->
                _uiState.update {
                    it.copy(
                        workouts = workouts,
                        cards = buildCards(workouts)
                    )
                }
            }
        }
    }

    private fun observeUnit() {
        viewModelScope.launch {
            preferencesRepository.unitFlow.collectLatest { unit ->
                _uiState.update { it.copy(unit = unit) }
            }
        }
    }

    private fun buildCards(workouts: List<Workout>): List<ExerciseCardState> {
        return ExerciseType.entries.map { type ->
            ExerciseCardState(
                type = type,
                title = when (type) {
                    ExerciseType.BENCH -> "Bench Press"
                    ExerciseType.SQUAT -> "Squat"
                    ExerciseType.DEADLIFT -> "Deadlift"
                },
                latestWeight = workouts.filter { it.type == type }.maxByOrNull { it.date }?.weight
            )
        }
    }
}