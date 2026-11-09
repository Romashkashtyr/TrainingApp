package com.example.main.domain.repository

import com.example.main.data.entitieModules.WorkoutExercise
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    suspend fun createPlaylist(name: String, exercises: List<WorkoutExercise>)
    fun observePlaylists(): Flow<List<Playlist>>
    suspend fun getPlaylistById(id: Long): Playlist?
}

data class Playlist(
    val id: Long,
    val name: String,
    val exercises: List<WorkoutExercise>
)
