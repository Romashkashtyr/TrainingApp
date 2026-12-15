package com.example.core.repository

import com.example.core.models.Exercise
import com.example.core.models.FullExercise
import kotlinx.coroutines.flow.Flow

interface TrainingsRepository {

    suspend fun loadExercises(): List<Exercise>

    suspend fun getCachedExercises(): List<Exercise>?

    fun getExerciseImageUrl(id: String): String

    suspend fun addFavorite(exercise: FullExercise)

    suspend fun removeFavorite(id: String)

    suspend fun isFavorite(id: String): Boolean

    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    suspend fun getFavoriteIds(): List<String>

    suspend fun getExerciseById(id: String): FullExercise

    fun observeFavoriteExercises(): Flow<List<FullExercise>>
}
