package com.example.main.domain.usecase

import com.example.main.domain.repository.Playlist
import com.example.main.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlaylistsUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    operator fun invoke(): Flow<List<Playlist>> {
        return repository.observePlaylists()
    }
}
