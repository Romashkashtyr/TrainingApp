package com.example.main.ui.playlist

import com.example.core.base.BasePresenter
import com.example.main.domain.usecase.CreatePlaylistUseCase
import com.example.main.domain.usecase.DeletePlaylistUseCase
import com.example.main.domain.usecase.ObservePlaylistsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moxy.InjectViewState
import javax.inject.Inject

@InjectViewState
class PlaylistPresenter @Inject constructor(
    private val observePlaylistsUseCase: ObservePlaylistsUseCase,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val deletePlaylistUseCase: DeletePlaylistUseCase
) : BasePresenter<PlaylistView>() {

    override fun onFirstViewAttach() {
        loadPlaylists()
    }

    private fun loadPlaylists() {
        launch {
            observePlaylistsUseCase().collect { playlists ->
                onMainThread {
                    if (playlists.isEmpty()) {
                        viewState.showEmptyState()
                    } else {
                        viewState.showPlaylists(playlists)
                    }
                }
            }
        }
    }

    fun createPlaylist(name: String) {
        launch {
            try {
                createPlaylistUseCase(name, emptyList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onMainThread {
                    viewState.showToast(e.message ?: "Error creating playlist")
                }
            }
        }
    }

    fun deletePlaylist(playlistId: Long) {
        launch {
            try {
                deletePlaylistUseCase(playlistId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onMainThread {
                    viewState.showToast(e.message ?: "Error deleting playlist")
                }
            }
        }
    }
}
