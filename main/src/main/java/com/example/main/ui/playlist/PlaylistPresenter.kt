package com.example.main.ui.playlist

import com.example.core.base.BasePresenter
import com.example.main.domain.usecase.ObservePlaylistsUseCase
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import moxy.InjectViewState
import javax.inject.Inject

@InjectViewState
class PlaylistPresenter @Inject constructor(
    private val observePlaylistsUseCase: ObservePlaylistsUseCase
) : BasePresenter<PlaylistView>() {

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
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
}
