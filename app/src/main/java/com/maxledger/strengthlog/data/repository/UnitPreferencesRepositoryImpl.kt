package com.maxledger.strengthlog.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maxledger.strengthlog.domain.model.WeightUnit
import com.maxledger.strengthlog.domain.repository.UnitPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class UnitPreferencesRepositoryImpl(
    private val context: Context
) : UnitPreferencesRepository {

    override val unitFlow: Flow<WeightUnit> = context.dataStore.data.map { prefs ->
        when (prefs[UNIT_KEY]) {
            WeightUnit.LB.name -> WeightUnit.LB
            else -> WeightUnit.KG
        }
    }

    override suspend fun setUnit(unit: WeightUnit) {
        context.dataStore.edit { prefs ->
            prefs[UNIT_KEY] = unit.name
        }
    }

    private companion object {
        val UNIT_KEY = stringPreferencesKey("weight_unit")
    }
}