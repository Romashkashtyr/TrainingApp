package com.example.trainings.ui.fragment_favorites

import com.example.core.base.BasePresenter
import com.example.trainings.data.response.FullExercise
import com.example.trainings.domain.usecases.ObserveFavoriteExercisesUseCase
import com.example.trainings.domain.usecases.ToggleFavoriteUseCase
import com.example.core.repository.PlaylistRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import moxy.InjectViewState
import javax.inject.Inject

@InjectViewState
class FavoritesPresenter @Inject constructor(
    private val observeFavoriteExercisesUseCase: ObserveFavoriteExercisesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val playlistRepository: PlaylistRepository
) : BasePresenter<FavoritesView>() {

    private var observeJob: Job? = null

    private var allExercises = emptyList<FullExercise>()

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
        observeFavorites()
    }

    fun observeFavorites() {
        observeJob?.cancel()
        observeJob = launch {
            try {
                observeFavoriteExercisesUseCase()
                    .collect { exercises ->
                        allExercises = exercises
                        onMainThread {
                            viewState.showExercises(exercises)
                            viewState.stopLoading()
                        }
                    }
            } catch (e: Exception) {
                onMainThread {
                    viewState.showToast(e.message ?: "Error")
                    viewState.stopLoading()
                }
            }
        }
    }

    fun toggleFavorite(exercise: FullExercise) {
        launch {
            toggleFavoriteUseCase(exercise)
        }
    }

    fun search(query: String) {
        val filtered = if (query.isBlank()) {
            allExercises
        } else {
            allExercises.filter {
                if (it.name != null) {
                    it.name.contains(query, ignoreCase = true)
                } else {
                    it.description?.contains(query, ignoreCase = true) ?: false
                }
            }
        }
        viewState.showExercises(filtered)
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
                android.util.Log.e("FavoritesPresenter", "Error loading playlists", e)
            }
        }
    }

    fun addExerciseToPlaylist(playlistId: Long, exerciseId: String) {
        launch {
            try {
                playlistRepository.addExerciseToPlaylist(playlistId, exerciseId)
                onMainThread {
                    viewState.showToast(com.example.trainings.R.string.exercise_added_to_playlist)
                }
            } catch (e: Exception) {
                android.util.Log.e("FavoritesPresenter", "Error adding exercise to playlist", e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        observeJob?.cancel()
    }
}