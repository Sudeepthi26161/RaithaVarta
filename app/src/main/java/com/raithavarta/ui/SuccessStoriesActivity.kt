package com.raithavarta.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.raithavarta.R
import com.raithavarta.data.TipDatabase
import com.raithavarta.databinding.ActivityListBinding
import com.raithavarta.ui.adapters.TipListAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SuccessStoriesActivity : BaseActivity() {
    private lateinit var binding: ActivityListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.title.text = getString(R.string.success_stories)
        binding.backButton.setOnClickListener { finish() }
        val adapter = TipListAdapter()
        binding.tipList.layoutManager = LinearLayoutManager(this)
        binding.tipList.adapter = adapter

        lifecycleScope.launch {
            val tips = withContext(Dispatchers.IO) {
                TipDatabase.getInstance(this@SuccessStoriesActivity).tipDao().getSuccessStories()
            }
            binding.emptyState.text = if (tips.isEmpty()) getString(R.string.no_success_stories) else ""
            adapter.submitTips(tips)
        }
    }
}
