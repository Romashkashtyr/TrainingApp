package com.example.trainings.ui.rc_view_training


import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.example.core.BuildConfig
import com.example.core.extensions.loadExerciseImage
import com.example.core.models.FullExercise
import com.example.trainings.R
import com.example.trainings.databinding.ItemTrainingBinding

class TrainingAdapter(
    private val onDetailClick: (FullExercise) -> Unit,
    private val onFavoriteClick: (FullExercise) -> Unit,
    private val onAddToPlaylistClick: (FullExercise) -> Unit,
) : ListAdapter<FullExercise, TrainingAdapter.TrainingViewHolder>(DiffCallback()) {

    private val addedItems = mutableSetOf<String>()
    private var fullList = listOf<FullExercise>()

    private var expandedItems = mutableSetOf<String>()

    inner class TrainingViewHolder(
        private val binding: ItemTrainingBinding,
    ) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FullExercise) {
            binding.trainingName.text = item.name ?: "No name"
            binding.trainingDescription.text = item.description
            binding.musclesGroupName.text = item.primaryMuscles.joinToString { it.name }


            binding.imageProgress.visibility = View.VISIBLE

            binding.favoriteIcon.setImageResource(
                if (item.isFavorite)
                    R.drawable.baseline_favorite_filled_24
                else R.drawable.baseline_favorite_24
            )

            binding.favoriteIcon.setOnClickListener {
                onFavoriteClick(item)
            }

            val isAdded = addedItems.contains(item.id)
            binding.addToPlaylist.setImageResource(
                if (isAdded) R.drawable.ic_check_24 else R.drawable.ic_add_24
            )

            binding.addToPlaylist.setOnClickListener {
                onAddToPlaylistClick(item)
            }

            val imageUrl = item.imageUrl ?: ""

            Glide.with(binding.root.context)
                .load(buildGlideUrl(imageUrl))
                .into(binding.exerciseImage)


            binding.exerciseImage.loadExerciseImage(
                buildGlideUrl(imageUrl),
                binding.imageProgress
            )

            val isExpanded = expandedItems.contains(item.id)

            if (isExpanded) {
                binding.trainingDescription.maxLines = Int.MAX_VALUE
                binding.trainingDescription.ellipsize = null
                binding.toggleDescription.setText(R.string.hide)
            } else {
                binding.trainingDescription.maxLines = 3
                binding.trainingDescription.ellipsize = TextUtils.TruncateAt.END
                binding.toggleDescription.setText(R.string.show_more)
            }

            binding.toggleDescription.setOnClickListener {
                if (adapterPosition == RecyclerView.NO_POSITION) return@setOnClickListener

                if (expandedItems.contains(item.id)) {
                    expandedItems.remove(item.id)
                } else {
                    expandedItems.add(item.id)
                }


                notifyItemChanged(adapterPosition)
            }

            binding.root.setOnClickListener {
                Log.d("CLICK", "clicked ${item.name}")
                onDetailClick(item)
            }
        }

        fun updateAddedState(isAdded: Boolean) {
            binding.addToPlaylist.setImageResource(
                if (isAdded) R.drawable.ic_check_24 else R.drawable.ic_add_24
            )
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainingViewHolder {
        val binding = ItemTrainingBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)
        return TrainingViewHolder(binding)
    }


    override fun onBindViewHolder(holder: TrainingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(
        holder: TrainingViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.contains("ADDED")) {
            val item = getItem(position)
            addedItems.add(item.id)
            holder.updateAddedState(true)
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    fun updateList(newItems: List<FullExercise>) {
        submitList(newItems)
    }

    private fun buildGlideUrl(startUrl: String): GlideUrl =
        GlideUrl(
            startUrl,
            LazyHeaders.Builder()
                .addHeader("Accept", "application/json")
                .addHeader("x-api-key", BuildConfig.TRAINING_API_KEY)
                .build()
        )

}