package com.raithavarta.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.raithavarta.R
import com.raithavarta.data.Tip
import com.raithavarta.databinding.ItemTipCardBinding
import com.raithavarta.utils.Constants
import com.raithavarta.utils.TextTranslationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancelChildren

class TipsAdapter(private val actions: Actions) : RecyclerView.Adapter<TipsAdapter.TipViewHolder>() {
    private var tips: List<Tip> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        return TipViewHolder(ItemTipCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) = holder.bind(tips[position])

    override fun onViewRecycled(holder: TipViewHolder) {
        holder.dispose()
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = tips.size

    fun submitTips(newTips: List<Tip>) {
        tips = newTips
        notifyDataSetChanged()
    }

    inner class TipViewHolder(private val binding: ItemTipCardBinding) : RecyclerView.ViewHolder(binding.root) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var bindJob: Job? = null

        fun dispose() {
            bindJob?.cancel()
            scope.coroutineContext.cancelChildren()
        }

        fun bind(tip: Tip) {
            bindJob?.cancel()
            binding.root.tag = tip.id
            binding.storyBadge.text = if (tip.isSuccessStory) itemView.context.getString(R.string.success_story_badge) else Constants.cropLabel(itemView.context, tip.cropType)
            binding.title.text = tip.title
            binding.body.text = tip.body
            binding.source.text = itemView.context.getString(R.string.source_format, tip.source)
            binding.resultText.text = tip.resultText.orEmpty()
            binding.resultText.visibility = if (tip.resultText.isNullOrBlank()) View.GONE else View.VISIBLE
            
            binding.favoriteButton.setImageResource(if (tip.isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border)
            binding.favoriteButton.setOnClickListener { actions.onFavoriteClicked(tip) }
            binding.shareButton.setOnClickListener { actions.onShareClicked(tip) }

            // Author info
            binding.userName.text = tip.userName ?: tip.source
            Glide.with(binding.userImage)
                .load(tip.userImageUrl)
                .placeholder(R.drawable.ic_profile)
                .circleCrop()
                .into(binding.userImage)

            // Main tip image
            Glide.with(binding.tipImage)
                .load(tip.imageUrl.ifBlank { R.drawable.placeholder_crop })
                .placeholder(R.drawable.placeholder_crop)
                .error(R.drawable.placeholder_crop)
                .centerCrop()
                .into(binding.tipImage)

            bindJob = scope.launch {
                val translatedTitle = TextTranslationUtils.translateForDisplay(itemView.context, tip.title)
                val translatedBody = TextTranslationUtils.translateForDisplay(itemView.context, tip.body)
                val translatedSource = TextTranslationUtils.translateForDisplay(itemView.context, tip.source)
                val translatedResult = tip.resultText?.let { TextTranslationUtils.translateForDisplay(itemView.context, it) }.orEmpty()

                if (binding.root.tag == tip.id) {
                    binding.title.text = translatedTitle
                    binding.body.text = translatedBody
                    binding.source.text = itemView.context.getString(R.string.source_format, translatedSource)
                    if (tip.resultText.isNullOrBlank()) {
                        binding.resultText.visibility = View.GONE
                    } else {
                        binding.resultText.text = translatedResult
                        binding.resultText.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    interface Actions {
        fun onFavoriteClicked(tip: Tip)
        fun onShareClicked(tip: Tip)
    }
}
