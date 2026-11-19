package com.example.main.ui.playlist

import com.example.core.base.BaseView
import com.example.core.models.Playlist
import moxy.viewstate.strategy.alias.AddToEndSingle

interface PlaylistView : BaseView {
    @AddToEndSingle
    fun showPlaylists(playlists: List<Playlist>)

    @AddToEndSingle
    fun showEmptyState()
}
