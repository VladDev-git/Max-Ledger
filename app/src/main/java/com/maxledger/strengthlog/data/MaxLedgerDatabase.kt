package com.maxledger.strengthlog.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.maxledger.strengthlog.data.dao.WorkoutDao

@Database(entities = [WorkoutEntity::class], version = 1, exportSchema = false)
abstract class MaxLedgerDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
}