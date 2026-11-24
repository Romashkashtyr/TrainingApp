package com.example.trainings.ui.fragment_favorites

import com.example.core.base.BaseView
import com.example.core.models.Playlist
import com.example.trainings.data.response.FullExercise
import moxy.viewstate.strategy.alias.AddToEndSingle

interface FavoritesView: BaseView {

    @AddToEndSingle
    fun showExercises(exercises: List<FullExercise>)

    @AddToEndSingle
    fun showLoading()

    @AddToEndSingle
    fun stopLoading()

    @AddToEndSingle
    fun showPlaylistSelection(playlists: List<Playlist>, exercise: FullExercise)
}