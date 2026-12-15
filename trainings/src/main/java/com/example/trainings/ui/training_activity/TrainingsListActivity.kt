package com.example.trainings.ui.training_activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.core.base.BaseActivity
import com.example.core.models.Playlist
import com.example.core.navigation.RouterHolder.router
import com.example.core.navigation.Screen
import com.example.trainings.R
import com.example.core.models.FullExercise
import com.example.trainings.databinding.ActivityTrainingsListBinding
import com.example.trainings.di.TrainingComponent
import com.example.trainings.ui.fragment_detail_training.ExerciseDetailFragment
import com.example.trainings.ui.rc_view_training.TrainingAdapter
import moxy.ktx.moxyPresenter
import javax.inject.Inject
import javax.inject.Provider

class TrainingsListActivity : BaseActivity(), TrainingsView, ExerciseDetailFragment.DetailsListener {
    private lateinit var binding: ActivityTrainingsListBinding
    private lateinit var trainingAdapter: TrainingAdapter


    @Inject
    lateinit var trainingFactory: Provider<TrainingsPresenter>

    private val presenter by moxyPresenter { trainingFactory.get() }

    override fun onCreate(savedInstanceState: Bundle?) {
        TrainingComponent.getTrainingInstance().inject(this)
        super.onCreate(savedInstanceState)
        binding = ActivityTrainingsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initOnBackPressedCallback()

        initRecyclerView()
        initSearchListeners()

    }

    override fun showLoading() {
        // binding.trainingPgBar.visibility = View.VISIBLE
    }

    override fun stopLoading() {
        // binding.trainingPgBar.visibility = View.GONE
    }

    override fun showExercises(exercises: List<FullExercise>) {
        Log.d("TrainingsDebug", "showExercises вызван. Получено элементов: ${exercises.size}")

        if (exercises.isEmpty()) {
            Log.d("TrainingsDebug", "ВНИМАНИЕ: Список упражнений пустой!")
        } else {
            Log.d(
                "TrainingsDebug",
                "Первый элемент: ${exercises.firstOrNull()?.name?.firstOrNull()}"
            )
        }

        trainingAdapter.updateList(exercises)

    }

    private fun initAdapter() {
        trainingAdapter = TrainingAdapter(
            onDetailClick = { exercise ->
                openDetailFragment(exercise.id)
            },
            onFavoriteClick = { exercise ->
                presenter.onFavoriteClicked(exercise)
            },
            onAddToPlaylistClick = { exercise ->
                presenter.onAddToPlaylistClicked(exercise)
            }
        )
    }

    override fun showPlaylistSelection(
        playlists: List<Playlist>,
        exercise: FullExercise
    ) {
        val names = playlists.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.select_playlist)
            .setItems(names) { _, which ->
                val selectedPlaylist = playlists[which]
                presenter.addExerciseToPlaylist(selectedPlaylist.id, exercise.id)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun openDetailFragment(id: String) {

        binding.fragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
            .replace(
                binding.fragmentContainer.id,
                ExerciseDetailFragment.newInstance(id, this)
            )
            .addToBackStack(null)
            .commit()
    }

    private fun initRecyclerView() {
        initAdapter()
        binding.rcViewTraining.apply {
            layoutManager = LinearLayoutManager(this@TrainingsListActivity)
            adapter = trainingAdapter
        }
    }

    private fun initOnBackPressedCallback() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (supportFragmentManager.backStackEntryCount > 0) {
                        supportFragmentManager.popBackStack()

                        binding.fragmentContainer.visibility = View.GONE
                    } else {
                        finish()
                    }
                }

            }
        )

        supportFragmentManager.addOnBackStackChangedListener {
            if (supportFragmentManager.backStackEntryCount == 0) {
                binding.fragmentContainer.visibility = View.GONE
            }
        }

        binding.arrowBack.setOnClickListener {
            router.navigateTo(Screen.Main(this))
            finish()
        }
    }

    private fun initSearchListeners() {
        binding.searchButton.setOnClickListener {
            val query = binding.searchExercise.text.toString()
            presenter.search(query)
        }

        binding.searchExercise.addTextChangedListener {
            presenter.search(it.toString())
            binding.rcViewTraining.scrollToPosition(0)
        }
    }

    override fun onFavoriteChange(id: String, isFavorite: Boolean) {
        presenter.updateExercise(id, isFavorite)
    }

    override fun updateExerciseAddedState(exerciseId: String) {
        val exercises = trainingAdapter.currentList.toMutableList()
        val index = exercises.indexOfFirst { it.id == exerciseId }
        if (index != -1) {
            // No easy way to mark it in FullExercise without a field.
            // But we can trigger a visual feedback.
            trainingAdapter.notifyItemChanged(index, "ADDED")
        }
    }


    companion object {
        fun getIntent(fromContext: Context): Intent =
            Intent(fromContext, TrainingsListActivity::class.java)
    }

}