package com.example.database.models.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.database.models.main_modules.WorkoutHistoryDb
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workout_history ORDER BY date DESC")
    fun observeHistory(): Flow<List<WorkoutHistoryDb>>

    @androidx.room.Insert
    suspend fun insertPlaylist(playlist: com.example.database.models.main_modules.PlaylistDb)

    @Query("SELECT * FROM playlists")
    fun observePlaylists(): Flow<List<com.example.database.models.main_modules.PlaylistDb>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getPlaylistById(id: Long): com.example.database.models.main_modules.PlaylistDb?
}
