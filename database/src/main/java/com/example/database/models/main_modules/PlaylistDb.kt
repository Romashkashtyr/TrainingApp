package com.example.database.models.main_modules

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistDb(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val exerciseIds: List<String>
)
