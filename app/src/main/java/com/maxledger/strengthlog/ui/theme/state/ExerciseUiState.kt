package com.maxledger.strengthlog.ui.theme.state

import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.WeightUnit
import com.maxledger.strengthlog.domain.model.Workout

data class ExerciseUiState(
    val type: ExerciseType = ExerciseType.BENCH,
    val title: String = "Bench Press",
    val workouts: List<Workout> = emptyList(),
    val maxWeight: Float = 0f,
    val unit: WeightUnit = WeightUnit.KG
)