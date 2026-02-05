package com.workout.timer.data.dao

import androidx.room.*
import com.workout.timer.data.entities.CompletedWorkout

@Dao
interface CompletedWorkoutDao {
    
    @Query("SELECT * FROM completed_workouts ORDER BY completedAt DESC")
    suspend fun getAllCompleted(): List<CompletedWorkout>
    
    @Query("SELECT * FROM completed_workouts WHERE completedAt BETWEEN :startTime AND :endTime ORDER BY completedAt ASC")
    suspend fun getCompletedInRange(startTime: Long, endTime: Long): List<CompletedWorkout>
    
    @Insert
    suspend fun insert(completedWorkout: CompletedWorkout)
    
    @Delete
    suspend fun delete(completedWorkout: CompletedWorkout)
}
