package com.example.trainings

import com.example.core.ExerciseInfo
import com.example.core.providers.ExercisesProvider
import com.example.core.repository.TrainingsRepository
import com.example.trainings.domain.usecases.GetCombineDataAndImageTrainings
import com.example.trainings.domain.usecases.GetExerciseByIdUseCase
import javax.inject.Inject

class ExercisesProviderImpl @Inject constructor(
    private val getCombineDataAndImageTrainings: GetCombineDataAndImageTrainings,
    private val getExerciseByIdUseCase: GetExerciseByIdUseCase,
    private val trainingsRepository: TrainingsRepository
): ExercisesProvider {
    override suspend fun getExercises(): List<ExerciseInfo> {
        // Вызываем с forceApi = false, чтобы использовать только кеш БД на экране плейлистов
        return getCombineDataAndImageTrainings(forceApi = false).map { exercise ->
            ExerciseInfo(
                id = exercise.id,
                name = exercise.name ?: "",
                description = exercise.description,
                imageUrl = exercise.imageUrl ?: "",
                muscleNames = exercise.primaryMuscles.map { it.name }
            )
        }
    }

    override suspend fun getExerciseById(id: String): ExerciseInfo {
        val exercise = getExerciseByIdUseCase(id)
        return ExerciseInfo(
            id = exercise.id,
            name = exercise.name ?: "",
            description = exercise.description,
            imageUrl = exercise.imageUrl ?: "",
            muscleNames = exercise.primaryMuscles.map { it.name }
        )
    }

    override fun getRepository(): TrainingsRepository {
        return trainingsRepository
    }
}
