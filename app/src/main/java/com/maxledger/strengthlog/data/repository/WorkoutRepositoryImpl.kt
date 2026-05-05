package com.maxledger.strengthlog.data.repository

import com.maxledger.strengthlog.data.dao.WorkoutDao
import com.maxledger.strengthlog.data.mapper.toDomain
import com.maxledger.strengthlog.data.mapper.toEntity
import com.maxledger.strengthlog.domain.model.ExerciseType
import com.maxledger.strengthlog.domain.model.Workout
import com.maxledger.strengthlog.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutRepositoryImpl(
    private val workoutDao: WorkoutDao
) : WorkoutRepository {

    override fun getWorkoutsByType(type: ExerciseType): Flow<List<Workout>> {
        return workoutDao.getWorkoutsByType(type.name).map { items ->
            items.map { it.toDomain() }
        }
    }

    override fun getAllWorkouts(): Flow<List<Workout>> {
        return workoutDao.getAllWorkouts().map { items ->
            items.map { it.toDomain() }
        }
    }

    override suspend fun insertWorkout(workout: Workout) {
        workoutDao.insertWorkout(workout.toEntity())
    }

    override suspend fun deleteWorkout(workout: Workout) {
        workoutDao.deleteWorkout(workout.toEntity())
    }

    override suspend fun updateWorkout(workout: Workout) {
        workoutDao.updateWorkout(workout.toEntity())
    }
}