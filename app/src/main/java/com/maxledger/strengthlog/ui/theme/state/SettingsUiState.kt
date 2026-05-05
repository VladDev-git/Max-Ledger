package com.maxledger.strengthlog.ui.theme.state

import com.maxledger.strengthlog.domain.model.WeightUnit

data class SettingsUiState(
    val selectedUnit: WeightUnit = WeightUnit.KG
)
