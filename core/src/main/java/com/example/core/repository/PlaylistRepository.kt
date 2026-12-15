package com.example.core.repository

import com.example.core.models.Playlist
import com.example.core.models.WorkoutExercise
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    suspend fun createPlaylist(name: String, exercises: List<WorkoutExercise>)
    fun observePlaylists(): Flow<List<Playlist>>
    suspend fun getPlaylistById(id: Long): Playlist?
    suspend fun addExerciseToPlaylist(playlistId: Long, exerciseId: String)
    suspend fun removeExerciseFromPlaylist(playlistId: Long, exerciseId: String)
    suspend fun deletePlaylist(playlistId: Long)
}
