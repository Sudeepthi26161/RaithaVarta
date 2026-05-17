package com.raithavarta.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.raithavarta.R
import com.raithavarta.data.Tip
import com.raithavarta.databinding.ItemListTipBinding
import com.raithavarta.utils.Constants
import com.raithavarta.utils.TextTranslationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class TipListAdapter : RecyclerView.Adapter<TipListAdapter.TipViewHolder>() {
    private var tips: List<Tip> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        return TipViewHolder(ItemListTipBinding.inflate(LayoutInflater.from(parent.context), parent, false))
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

    class TipViewHolder(private val binding: ItemListTipBinding) : RecyclerView.ViewHolder(binding.root) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var bindJob: Job? = null

        fun dispose() {
            bindJob?.cancel()
            scope.coroutineContext.cancelChildren()
        }

        fun bind(tip: Tip) {
            bindJob?.cancel()
            binding.root.tag = tip.id
            binding.cropType.text = if (tip.isSuccessStory) itemView.context.getString(R.string.success_story_badge) else Constants.cropLabel(itemView.context, tip.cropType)
            binding.title.text = tip.title
            binding.body.text = tip.body
            binding.source.text = itemView.context.getString(R.string.source_format, tip.source)
            binding.resultText.text = tip.resultText.orEmpty()

            bindJob = scope.launch {
                val translatedTitle = TextTranslationUtils.translateForDisplay(itemView.context, tip.title)
                val translatedBody = TextTranslationUtils.translateForDisplay(itemView.context, tip.body)
                val translatedSource = TextTranslationUtils.translateForDisplay(itemView.context, tip.source)
                val translatedResult = tip.resultText?.let { TextTranslationUtils.translateForDisplay(itemView.context, it) }.orEmpty()

                if (binding.root.tag == tip.id) {
                    binding.title.text = translatedTitle
                    binding.body.text = translatedBody
                    binding.source.text = itemView.context.getString(R.string.source_format, translatedSource)
                    binding.resultText.text = translatedResult
                }
            }
        }
    }
}
