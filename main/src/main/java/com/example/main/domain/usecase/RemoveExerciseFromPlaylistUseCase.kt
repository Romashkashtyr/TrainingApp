package com.example.main.domain.usecase

import com.example.core.repository.PlaylistRepository
import javax.inject.Inject

class RemoveExerciseFromPlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(playlistId: Long, exerciseId: String) {
        repository.removeExerciseFromPlaylist(playlistId, exerciseId)
    }
}
