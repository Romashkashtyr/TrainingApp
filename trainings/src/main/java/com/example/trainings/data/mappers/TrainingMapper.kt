package com.example.trainings.data.mappers

import com.example.core.models.Exercise
import com.example.core.models.FullExercise
import com.example.core.models.Muscle
import com.example.database.models.training_modules.ExerciseDbo
import com.example.database.models.training_modules.FavoriteExerciseDbo
import com.example.database.models.training_modules.PrimaryMusclesDbo
import com.example.trainings.data.local.modelsDTO.ExerciseDto

object TrainingMapper {

    fun FullExercise.toFavoriteExerciseDbo(): FavoriteExerciseDbo {
        return FavoriteExerciseDbo(
            id = this.id
        )
    }

    fun List<ExerciseDto>.toExerciseList(): List<Exercise> {
        return this.map { it.toExercise() }
    }

    fun List<ExerciseDto>.toExerciseDboList(): List<ExerciseDbo> {
        return this.map { it.toExerciseDbo() }
    }

    fun List<ExerciseDbo>.toExerciseListFromDbo(): List<Exercise> {
        return this.map { it.toExercise() }
    }

    fun ExerciseDto.toExercise(): Exercise {
        return Exercise(
            id = id,
            name = name,
            primaryMuscles = primaryMuscles.map { it.name }
        )
    }

    fun ExerciseDto.toExerciseDbo(): ExerciseDbo {
        return ExerciseDbo(
            id = id,
            primaryMuscles = primaryMuscles.map {
                PrimaryMusclesDbo(
                    id = it.id,
                    name = it.name
                )
            },
            name = name,
            description = description
        )
    }

    fun ExerciseDbo.toExercise(): Exercise {
        return Exercise(
            id = id,
            name = name,
            primaryMuscles = primaryMuscles.map { it.name }
        )
    }

    fun ExerciseDbo.toFullExercise(imageUrl: String, isFavorite: Boolean): FullExercise {
        return FullExercise(
            id = id,
            name = name,
            description = description,
            imageUrl = imageUrl,
            primaryMuscles = primaryMuscles.map { Muscle(it.name) },
            isFavorite = isFavorite
        )
    }

    fun ExerciseDto.toFullExercise(imageUrl: String, isFavorite: Boolean): FullExercise {
        return FullExercise(
            id = id,
            name = name,
            description = description,
            imageUrl = imageUrl,
            primaryMuscles = primaryMuscles.map { Muscle(it.name) },
            isFavorite = isFavorite
        )
    }
}
