package com.maxledger.strengthlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxledger.strengthlog.domain.model.WeightUnit
import com.maxledger.strengthlog.domain.repository.UnitPreferencesRepository
import com.maxledger.strengthlog.ui.theme.state.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: UnitPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.unitFlow.collectLatest { unit ->
                _uiState.update { it.copy(selectedUnit = unit) }
            }
        }
    }

    fun selectUnit(unit: WeightUnit) {
        viewModelScope.launch {
            preferencesRepository.setUnit(unit)
        }
    }
}