package com.example.trainings.ui.training_activity

import android.util.Log
import com.example.core.base.BasePresenter
import com.example.core.models.FullExercise
import com.example.trainings.domain.usecases.GetCombineDataAndImageTrainings
import com.example.trainings.domain.usecases.ToggleFavoriteUseCase
import com.example.core.repository.PlaylistRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import moxy.InjectViewState
import javax.inject.Inject

@InjectViewState
class TrainingsPresenter @Inject constructor(
    private val useCase: GetCombineDataAndImageTrainings,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val playlistRepository: PlaylistRepository,
) : BasePresenter<TrainingsView>() {

    private var allExercises = emptyList<FullExercise>()
    private var currentQuery: String = ""

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
        loadExercises()
    }

    private fun withLoad(job: suspend () -> Unit) {
        launch {
            viewState.showLoading()
            try {
                job()
            } finally {
                viewState.stopLoading()
            }
        }
    }

    fun loadExercises() {
        Log.d("TrainingsDebug", "loadExercises() запущен")
        launch {
            viewState.showLoading()
            try {
                val data = useCase.invoke()
                allExercises = data
                Log.d("TrainingsDebug", "Презентер получил ${data.size} элементов")
                onMainThread {
                    applyFilter()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("TrainingsDebug", "Ошибка в презентере: ${e.message}", e)
                onMainThread {
                    viewState.showToast(e.message ?: "Error")
                }
            } finally {
                viewState.stopLoading()
            }
        }
    }

    fun search(query: String) {
        currentQuery = query
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = if (currentQuery.isBlank()) {
            allExercises
        } else {
            allExercises.filter {
                it.name?.contains(currentQuery, ignoreCase = true) == true ||
                        it.primaryMuscles.any { muscle ->
                            muscle.name.contains(currentQuery, ignoreCase = true)
                        }
            }
        }
        viewState.showExercises(filtered)
    }

    fun updateExercise(id: String, isFavorite: Boolean) {
        allExercises = allExercises.map {
            if (it.id == id) it.copy(isFavorite = isFavorite) else it
        }
        applyFilter()
    }

    fun onFavoriteClicked(exercise: FullExercise) {
        withLoad {
            try {
                toggleFavoriteUseCase(exercise)
                val updatedExercises = useCase.invoke()
                allExercises = updatedExercises
                onMainThread {
                    applyFilter()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                onMainThread {
                    viewState.showToast(e.message ?: "Error")
                }
            }
        }
    }

    fun onAddToPlaylistClicked(exercise: FullExercise) {
        launch {
            try {
                val playlists = playlistRepository.observePlaylists().first()
                if (playlists.isEmpty()) {
                    onMainThread {
                        viewState.showToast(com.example.trainings.R.string.no_playlists_found)
                    }
                } else {
                    onMainThread {
                        viewState.showPlaylistSelection(playlists, exercise)
                    }
                }
            } catch (e: Exception) {
                Log.e("TrainingsPresenter", "Error loading playlists", e)
            }
        }
    }

    fun addExerciseToPlaylist(playlistId: Long, exerciseId: String) {
        launch {
            try {
                playlistRepository.addExerciseToPlaylist(playlistId, exerciseId)
                onMainThread {
                    viewState.updateExerciseAddedState(exerciseId)
                    viewState.showToast(com.example.trainings.R.string.exercise_added_to_playlist)
                }
            } catch (e: Exception) {
                Log.e("TrainingsPresenter", "Error adding exercise to playlist", e)
            }
        }
    }
}
