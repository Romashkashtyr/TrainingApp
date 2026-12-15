package com.example.database.repository

import com.example.core.ExerciseInfo
import com.example.core.models.Playlist
import com.example.core.models.WorkoutExercise
import com.example.core.providers.ExercisesProvider
import com.example.core.repository.PlaylistRepository
import com.example.database.TrainingRoomDatabase
import com.example.database.models.main_modules.PlaylistDb
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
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
        return flow {
            val allExercises = exercisesProvider.getExercises()
            database.workoutDao().observePlaylists().mapLatest {
                it.map { db ->
                    mapToDomain(db, allExercises)
                }
            }.collect {
                emit(it)
            }
        }
    }

    override suspend fun getPlaylistById(id: Long): Playlist? {
        val allExercises = exercisesProvider.getExercises()
        return database.workoutDao().getPlaylistById(id)?.let { mapToDomain(it, allExercises) }
    }

    override suspend fun addExerciseToPlaylist(playlistId: Long, exerciseId: String) {
        val playlist = database.workoutDao().getPlaylistById(playlistId) ?: return
        if (playlist.exerciseIds.contains(exerciseId)) return

        val updatedIds = playlist.exerciseIds.toMutableList().apply {
            add(exerciseId)
        }
        database.workoutDao().updatePlaylist(playlist.copy(exerciseIds = updatedIds))
    }

    override suspend fun removeExerciseFromPlaylist(playlistId: Long, exerciseId: String) {
        val playlist = database.workoutDao().getPlaylistById(playlistId) ?: return
        val updatedIds = playlist.exerciseIds.toMutableList().apply {
            remove(exerciseId)
        }
        database.workoutDao().updatePlaylist(playlist.copy(exerciseIds = updatedIds))
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        database.workoutDao().deletePlaylist(playlistId)
    }

    private fun mapToDomain(db: PlaylistDb, allExercises: List<ExerciseInfo>): Playlist {
        val playlistExercises = db.exerciseIds.mapNotNull { id ->
            allExercises.find { it.id == id }?.let {
                WorkoutExercise(
                    exerciseId = it.id,
                    exerciseName = it.name,
                    description = it.description,
                    imageUrl = it.imageUrl,
                    durationSeconds = 30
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
