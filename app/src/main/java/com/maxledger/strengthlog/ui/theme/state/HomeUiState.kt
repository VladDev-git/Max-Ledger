package com.maxledger.strengthlog.ui.theme.state

import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.WeightUnit
import com.maxledger.strengthlog.domain.model.Workout

data class ExerciseCardState(
    val type: ExerciseType,
    val title: String,
    val latestWeight: Float?
)

data class HomeUiState(
    val currentDate: String = "",
    val workouts: List<Workout> = emptyList(),
    val cards: List<ExerciseCardState> = emptyList(),
    val unit: WeightUnit = WeightUnit.KG
)