package com.maxledger.strengthlog.domain.repository

import com.maxledger.strengthlog.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow

interface UnitPreferencesRepository {
    val unitFlow: Flow<WeightUnit>
    suspend fun setUnit(unit: WeightUnit)
}