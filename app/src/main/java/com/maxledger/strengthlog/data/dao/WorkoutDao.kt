package com.maxledger.strengthlog.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.maxledger.strengthlog.data.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity)

    @Update
    suspend fun updateWorkout(workout: WorkoutEntity)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    @Query("SELECT * FROM workouts WHERE type = :type ORDER BY date ASC")
    fun getWorkoutsByType(type: String): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY date ASC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>
}