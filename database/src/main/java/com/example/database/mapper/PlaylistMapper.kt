package com.example.database.mapper

import com.example.core.ExerciseInfo
import com.example.core.models.Playlist
import com.example.core.models.WorkoutExercise
import com.example.database.models.main_modules.PlaylistDb

object PlaylistMapper {
    fun mapToDomain(db: PlaylistDb, allExercises: List<ExerciseInfo>): Playlist {
        val playlistExercises = db.exerciseIds.mapNotNull { id ->
            allExercises.find { it.id == id }?.let {
                WorkoutExercise(
                    exerciseId = it.id,
                    exerciseName = it.name,
                    description = it.description,
                    imageUrl = it.imageUrl,
                    durationSeconds = 30
                )
            }
        }
        return Playlist(
            id = db.id,
            name = db.name,
            exercises = playlistExercises
        )
    }
}
