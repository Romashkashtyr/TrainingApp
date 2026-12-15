package com.example.trainings.ui.training_activity

import com.example.core.base.BaseView
import com.example.core.models.FullExercise
import moxy.viewstate.strategy.AddToEndSingleStrategy
import moxy.viewstate.strategy.StateStrategyType


@StateStrategyType(value = AddToEndSingleStrategy::class)
interface TrainingsView : BaseView {

    fun showLoading()

    fun stopLoading()

    fun showExercises(exercises: List<FullExercise>)

    fun showPlaylistSelection(playlists: List<com.example.core.models.Playlist>, exercise: FullExercise)

    fun updateExerciseAddedState(exerciseId: String)
}