package com.maxledger.strengthlog.data.mapper

import com.maxledger.strengthlog.data.WorkoutEntity
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout

fun WorkoutEntity.toDomain(): Workout = Workout(
    id = id,
    type = ExerciseType.valueOf(type),
    weight = weight,
    note = note,
    date = date
)

fun Workout.toEntity(): WorkoutEntity = WorkoutEntity(
    id = id,
    type = type.name,
    weight = weight,
    note = note,
    date = date
)