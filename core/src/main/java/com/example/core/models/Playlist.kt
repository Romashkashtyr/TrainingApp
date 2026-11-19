package com.example.core.models

data class Playlist(
    val id: Long,
    val name: String,
    val exercises: List<WorkoutExercise>
)
