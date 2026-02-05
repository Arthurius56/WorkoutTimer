package com.workout.timer.data.dao

import androidx.room.*
import com.workout.timer.data.entities.Exercise
import com.workout.timer.data.entities.WorkoutSession
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    
    // Sessions
    @Query("SELECT * FROM workout_sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<WorkoutSession>>
    
    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): WorkoutSession?
    
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long
    
    @Update
    suspend fun updateSession(session: WorkoutSession)
    
    @Delete
    suspend fun deleteSession(session: WorkoutSession)
    
    // Exercises
    @Query("SELECT * FROM exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    fun getExercisesForSession(sessionId: Long): Flow<List<Exercise>>
    
    @Query("SELECT * FROM exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getExercisesForSessionOnce(sessionId: Long): List<Exercise>
    
    @Insert
    suspend fun insertExercise(exercise: Exercise): Long
    
    @Update
    suspend fun updateExercise(exercise: Exercise)
    
    @Delete
    suspend fun deleteExercise(exercise: Exercise)
    
    @Query("DELETE FROM exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Long)
}
