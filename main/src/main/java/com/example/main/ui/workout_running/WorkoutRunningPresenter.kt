package com.example.main.ui.workout_running

import android.os.CountDownTimer
import android.util.Log
import com.example.core.base.BaseFragmentPresenter
import com.example.core.repository.PlaylistRepository
import com.example.core.models.WorkoutExercise as CoreWorkoutExercise
import com.example.main.data.entitieModules.WorkoutExercise
import com.example.main.data.entitieModules.WorkoutLevel
import com.example.main.data.entitieModules.WorkoutType
import com.example.main.domain.usecase.GetWorkoutHistoryUseCase
import com.example.main.domain.usecase.GetWorkoutUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WorkoutRunningPresenter @Inject constructor(
    private val getWorkoutUseCase: GetWorkoutUseCase,
    private val playlistRepository: PlaylistRepository
): BaseFragmentPresenter<WorkoutRunningView>()  {

    private var workout: List<WorkoutExercise> = emptyList()

    private var currentExerciseIndex = 0

    private var countDownTimer: CountDownTimer? = null

    fun loadWorkout(type: WorkoutType, level: WorkoutLevel) {
        launch {
            try {
                val result = getWorkoutUseCase(
                    type = type,
                    level = level
                )
                setupWorkout(result)
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    fun loadPlaylist(id: Long) {
        launch {
            try {
                val playlist = playlistRepository.getPlaylistById(id)
                if (playlist != null) {
                    val mappedExercises = playlist.exercises.map { coreEx ->
                        WorkoutExercise(
                            exerciseId = coreEx.exerciseId,
                            exerciseName = coreEx.exerciseName,
                            imageUrl = coreEx.imageUrl,
                            durationSeconds = coreEx.durationSeconds,
                            description = ""
                        )
                    }
                    setupWorkout(mappedExercises)
                } else {
                    handleError(Exception("Плейлист не найден"))
                }
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    fun loadPlaylist(exercises: List<WorkoutExercise>) {
        setupWorkout(exercises)
    }

    private fun setupWorkout(exercises: List<WorkoutExercise>) {
        workout = exercises
        currentExerciseIndex = 0
        launch {
            onMainThread {
                if (workout.isEmpty()) {
                    viewState.showError("В тренировке нет упражнений")
                    return@onMainThread
                }
                showCurrentExercise()
            }
        }
    }

    private fun handleError(e: Exception) {
        launch {
            onMainThread {
                viewState.showError(e.message ?: "Не удалось загрузить тренировку")
            }
        }
    }

    private fun showCurrentExercise() {
        Log.d(
            "WorkoutDebug",
            "showCurrentExercise: index=$currentExerciseIndex, size=${workout.size}"
        )

        if (currentExerciseIndex >= workout.size) {
            stopTimer()
            viewState.showWorkoutFinished()
            return
        }

        val exercise = workout[currentExerciseIndex]

        Log.d(
            "WorkoutDebug",
            """
        INDEX = $currentExerciseIndex
        ID = ${exercise.exerciseId}
        NAME = ${exercise.exerciseName}
        IMAGE = ${exercise.imageUrl}
        DURATION = ${exercise.durationSeconds}
        """.trimIndent()
        )

        viewState.showExercise(
            exercise = exercise,
            position = currentExerciseIndex,
            total = workout.size
        )

        startTimer(
            exercise.durationSeconds
        )
    }

    private fun startTimer(durationSeconds: Int) {
        stopTimer()
        viewState.updateTimer(
            durationSeconds
        )
        countDownTimer = object : CountDownTimer(
            durationSeconds * 1000L,
            1000L
        ) {
            override fun onTick(
                millisUntilFinished: Long
            ) {
                val seconds =
                    (millisUntilFinished / 1000L)
                        .toInt()
                viewState.updateTimer(
                    seconds
                )
            }
            override fun onFinish() {
                currentExerciseIndex++
                if (currentExerciseIndex >= workout.size) {
                    viewState.showWorkoutFinished()
                    return
                }
                showCurrentExercise()
            }
        }.start()
    }

    fun nextExercise() {
        Log.d(
            "WorkoutDebug",
            "nextExercise: index=$currentExerciseIndex, size=${workout.size}"
        )
        if (workout.isEmpty()) {
            return
        }
        stopTimer()
        currentExerciseIndex++
        showCurrentExercise()
    }

    fun stopWorkout() {
        stopTimer()
    }

    private fun stopTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    override fun onDestroy() {
        stopTimer()
        super.onDestroy()
    }
}