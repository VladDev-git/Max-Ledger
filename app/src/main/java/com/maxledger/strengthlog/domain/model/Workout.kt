package com.maxledger.strengthlog.domain.model

data class Workout(
    val id: Long = 0,
    val type: ExerciseType,
    val weight: Float,
    val note: String? = null,
    val date: Long
)