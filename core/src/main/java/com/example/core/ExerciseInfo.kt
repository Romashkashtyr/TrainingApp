package com.example.core

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseInfo (
    val id: String,
    val name: String,
    val description: String?,
    val imageUrl: String,
    val muscleNames: List<String>
)
