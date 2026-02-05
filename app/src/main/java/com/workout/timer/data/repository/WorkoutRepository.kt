package com.workout.timer.data.repository

import com.workout.timer.data.dao.CompletedWorkoutDao
import com.workout.timer.data.dao.WorkoutDao
import com.workout.timer.data.entities.CompletedWorkout
import com.workout.timer.data.entities.Exercise
import com.workout.timer.data.entities.WorkoutSession
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val completedWorkoutDao: CompletedWorkoutDao
) {

    // ── Sessions ──
    fun getAllSessions(): Flow<List<WorkoutSession>> = workoutDao.getAllSessions()
    suspend fun getSessionById(id: Long): WorkoutSession? = workoutDao.getSessionById(id)
    suspend fun insertSession(session: WorkoutSession): Long = workoutDao.insertSession(session)
    suspend fun updateSession(session: WorkoutSession) = workoutDao.updateSession(session)
    suspend fun deleteSession(session: WorkoutSession) = workoutDao.deleteSession(session)

    // ── Exercises ──
    fun getExercisesForSession(sessionId: Long): Flow<List<Exercise>> =
        workoutDao.getExercisesForSession(sessionId)

    suspend fun getExercisesForSessionOnce(sessionId: Long): List<Exercise> =
        workoutDao.getExercisesForSessionOnce(sessionId)

    suspend fun insertExercise(exercise: Exercise): Long = workoutDao.insertExercise(exercise)
    suspend fun updateExercise(exercise: Exercise) = workoutDao.updateExercise(exercise)
    suspend fun deleteExercise(exercise: Exercise) = workoutDao.deleteExercise(exercise)

    suspend fun deleteExercisesForSession(sessionId: Long) =
        workoutDao.deleteExercisesForSession(sessionId)

    // ── Completed Workouts ──
    // DAO: suspend fun getAllCompleted(): List<CompletedWorkout>
    suspend fun getAllCompleted(): List<CompletedWorkout> =
        completedWorkoutDao.getAllCompleted()

    // DAO: suspend fun getCompletedInRange(startTime, endTime): List<CompletedWorkout>
    suspend fun getCompletedInRange(startTime: Long, endTime: Long): List<CompletedWorkout> =
        completedWorkoutDao.getCompletedInRange(startTime, endTime)

    // DAO: suspend fun insert(completedWorkout: CompletedWorkout)
    suspend fun insertCompleted(completedWorkout: CompletedWorkout) =
        completedWorkoutDao.insert(completedWorkout)

    // DAO: suspend fun delete(completedWorkout: CompletedWorkout)
    suspend fun deleteCompleted(completedWorkout: CompletedWorkout) =
        completedWorkoutDao.delete(completedWorkout)
}
