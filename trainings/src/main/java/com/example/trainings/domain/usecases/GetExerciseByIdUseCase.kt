package com.example.trainings.domain.usecases

import com.example.core.models.FullExercise
import com.example.core.repository.TrainingsRepository
import javax.inject.Inject

class GetExerciseByIdUseCase @Inject constructor(
    private val repository: TrainingsRepository
){
    suspend operator fun invoke(id: String): FullExercise {
        return repository.getExerciseById(id)
    }
}
