package com.example.core.models

data class WorkoutExercise(
    val exerciseId: String,
    val exerciseName: String,
    val description: String?,
    val imageUrl: String,
    val durationSeconds: Int
)
