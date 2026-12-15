package com.example.core.providers

import com.example.core.ExerciseInfo
import com.example.core.repository.TrainingsRepository

interface ExercisesProvider {

    suspend fun getExercises(): List<ExerciseInfo>

    suspend fun getExerciseById(id: String): ExerciseInfo

    fun getRepository(): TrainingsRepository
}