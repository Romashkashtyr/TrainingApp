package com.example.main.ui.playlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.core.base.BaseFragment
import com.example.main.databinding.FragmentPlaylistBinding
import com.example.main.di.MainComponent
import com.example.core.models.Playlist
import androidx.appcompat.app.AlertDialog
import android.widget.EditText
import moxy.ktx.moxyPresenter
import javax.inject.Inject
import javax.inject.Provider

import androidx.lifecycle.lifecycleScope
import com.example.main.R
import com.example.main.ui.workout_running.WorkoutRunningFragment
import kotlinx.coroutines.launch

class PlaylistFragment : BaseFragment(), PlaylistView {

    private var _binding: FragmentPlaylistBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var presenterProvider: Provider<PlaylistPresenter>

    private val presenter by moxyPresenter { presenterProvider.get() }

    private val adapter = PlaylistAdapter(
        onClick = { playlist ->
            val workoutRunningFragment = WorkoutRunningFragment.newInstance(playlist.id)

            parentFragmentManager.beginTransaction()
                .replace(R.id.mainFragmentContainer, workoutRunningFragment)
                .addToBackStack(null)
                .commit()
        },
        onDeleteClick = { playlist ->
            showDeletePlaylistDialog(playlist)
        }
    )

    private fun showDeletePlaylistDialog(playlist: Playlist) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_playlist)
            .setMessage(getString(R.string.delete_playlist_message, playlist.name))
            .setPositiveButton(R.string.delete) { _, _ ->
                presenter.deletePlaylist(playlist.id)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    init {
        MainComponent.getMainInstance().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.addPlaylistFab.setOnClickListener {
            showCreatePlaylistDialog()
        }
    }

    private fun showCreatePlaylistDialog() {
        val editText = EditText(requireContext()).apply {
            hint = getString(R.string.playlist_name_hint)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.create_playlist)
            .setView(editText)
            .setPositiveButton(android.R.string.ok) { dialog, _ ->
                val name = editText.text.toString()
                if (name.isNotBlank()) {
                    presenter.createPlaylist(name)
                }
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun showPlaylists(playlists: List<Playlist>) {
        binding.emptyState.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
        adapter.submitList(playlists)
    }

    override fun showEmptyState() {
        binding.emptyState.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    override fun showToast(message: Int) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = PlaylistFragment()
    }
}
