package com.example.main.data.repository

import com.example.core.ExerciseInfo
import com.example.core.providers.ExercisesProvider
import com.example.database.TrainingRoomDatabase
import com.example.database.models.main_modules.PlaylistDb
import com.example.main.data.entitieModules.WorkoutExercise
import com.example.main.domain.repository.Playlist
import com.example.main.domain.repository.PlaylistRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistRepositoryImpl @Inject constructor(
    private val database: TrainingRoomDatabase,
    private val exercisesProvider: ExercisesProvider
) : PlaylistRepository {

    override suspend fun createPlaylist(name: String, exercises: List<WorkoutExercise>) {
        val playlistDb = PlaylistDb(
            name = name,
            exerciseIds = exercises.map { it.exerciseId }
        )
        database.workoutDao().insertPlaylist(playlistDb)
    }

    override fun observePlaylists(): Flow<List<Playlist>> {
        return database.workoutDao().observePlaylists().flatMapLatest { list ->
            flow {
                val allExercises = exercisesProvider.getExercises()
                emit(list.map { db -> mapToDomain(db, allExercises) })
            }
        }
    }

    override suspend fun getPlaylistById(id: Long): Playlist? {
        val allExercises = exercisesProvider.getExercises()
        return database.workoutDao().getPlaylistById(id)?.let { mapToDomain(it, allExercises) }
    }

    private fun mapToDomain(db: PlaylistDb, allExercises: List<ExerciseInfo>): Playlist {
        val playlistExercises = db.exerciseIds.mapNotNull { id ->
            allExercises.find { it.id == id }?.let {
                WorkoutExercise(
                    exerciseId = it.id,
                    exerciseName = it.name,
                    description = it.description,
                    imageUrl = it.imageUrl,
                    durationSeconds = 30 // Default duration
                )
            }
        }
        return Playlist(
            id = db.id,
            name = db.name,
            exercises = playlistExercises
        )
    }
}
