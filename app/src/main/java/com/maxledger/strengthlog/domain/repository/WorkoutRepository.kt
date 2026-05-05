package com.maxledger.strengthlog.domain.repository

import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    fun getWorkoutsByType(type: ExerciseType): Flow<List<Workout>>
    fun getAllWorkouts(): Flow<List<Workout>>
    suspend fun insertWorkout(workout: Workout)
    suspend fun deleteWorkout(workout: Workout)
    suspend fun updateWorkout(workout: Workout)
}