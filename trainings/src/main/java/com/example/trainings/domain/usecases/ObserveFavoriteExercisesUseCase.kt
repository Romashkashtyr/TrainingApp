package com.example.trainings.domain.usecases

import com.example.core.models.FullExercise
import com.example.core.repository.TrainingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavoriteExercisesUseCase @Inject constructor(
    private val repository: TrainingsRepository
) {
    operator fun invoke(): Flow<List<FullExercise>> {
        return repository.observeFavoriteExercises()
    }
}
