package com.example.trainings.domain.usecases

import com.example.core.models.FullExercise
import com.example.core.models.Muscle
import com.example.core.repository.TrainingsRepository
import javax.inject.Inject

class GetCombineDataAndImageTrainings @Inject constructor(
    private val repository: TrainingsRepository
) {
    suspend operator fun invoke(forceApi: Boolean = true): List<FullExercise> {
        val exercises = if (forceApi) {
            repository.loadExercises()
        } else {
            repository.getCachedExercises() ?: emptyList()
        }
        val favoriteIds = repository.getFavoriteIds()
        
        return exercises.map { exercise ->
            FullExercise(
                id = exercise.id,
                name = exercise.name,
                description = null, // В кратком списке описания может не быть
                imageUrl = repository.getExerciseImageUrl(id = exercise.id),
                primaryMuscles = exercise.primaryMuscles.map { Muscle(it) },
                isFavorite = favoriteIds.contains(exercise.id)
            )
        }
    }
}
