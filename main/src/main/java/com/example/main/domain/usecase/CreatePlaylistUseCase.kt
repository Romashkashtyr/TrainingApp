package com.example.main.domain.usecase

import com.example.main.data.entitieModules.WorkoutExercise
import com.example.main.domain.repository.PlaylistRepository
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(name: String, exercises: List<WorkoutExercise>) {
        repository.createPlaylist(name, exercises)
    }
}
