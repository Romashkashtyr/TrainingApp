package com.example.main.domain.usecase

import com.example.core.models.WorkoutExercise
import com.example.core.repository.PlaylistRepository
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(name: String, exercises: List<WorkoutExercise>) {
        repository.createPlaylist(name, exercises)
    }
}
