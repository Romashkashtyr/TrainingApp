package com.example.trainings.domain.usecases

import com.example.core.models.Exercise
import com.example.core.repository.TrainingsRepository
import javax.inject.Inject

class GetTrainingDataUseCase @Inject constructor(
    private val repository: TrainingsRepository
){
    suspend operator fun invoke(): List<Exercise> {
        return repository.loadExercises()
    }
}
