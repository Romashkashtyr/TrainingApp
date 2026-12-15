package com.example.trainings.domain.usecases

import com.example.core.models.FullExercise
import com.example.core.repository.TrainingsRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: TrainingsRepository
) {
    suspend operator fun invoke(
        exercise: FullExercise
    ): Boolean {
        val isFavorite = repository.isFavorite(exercise.id)

        if (isFavorite) {
            repository.removeFavorite(exercise.id)
            return false
        }

        repository.addFavorite(exercise)
        return true
    }

    suspend fun isFavorite(id: String): Boolean {
        return repository.isFavorite(id)
    }
}
