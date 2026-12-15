package com.example.core.models

import kotlinx.serialization.Serializable

@Serializable
data class FullExercise(
    val id: String,
    val name: String?,
    val description: String?,
    val imageUrl: String?,
    val primaryMuscles: List<Muscle> = emptyList(),
    val isFavorite: Boolean = false
)

@Serializable
data class Muscle(
    val name: String
)

@Serializable
data class Exercise(
    val id: String,
    val name: String?,
    val primaryMuscles: List<String> = emptyList()
)
