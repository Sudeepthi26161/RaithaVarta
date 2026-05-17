package com.raithavarta.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.raithavarta.R
import com.raithavarta.data.Tip
import com.raithavarta.data.TipDatabase
import com.raithavarta.databinding.ActivityMainBinding
import com.raithavarta.ui.adapters.TipsAdapter
import com.raithavarta.utils.Constants
import com.raithavarta.utils.LocaleHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : BaseActivity(), TipsAdapter.Actions {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TipsAdapter
    private val dao by lazy { TipDatabase.getInstance(this).tipDao() }
    private var selectedFilter = "All"
    private var currentTips: List<Tip> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentLang = LocaleHelper.getLanguage(this)
        binding.langButton.text = if (currentLang == "en") "ಕನ್ನಡ" else "English"
        binding.langButton.setOnClickListener {
            val nextLang = if (currentLang == "en") "kn" else "en"
            LocaleHelper.setLocale(this, nextLang)
            recreate()
        }

        adapter = TipsAdapter(this)
        binding.tipsPager.adapter = adapter
        binding.tipsPager.offscreenPageLimit = 1
        binding.tipsPager.setPageTransformer { page, position ->
            page.alpha = 0.55f + (1 - kotlin.math.abs(position)).coerceIn(0f, 1f) * 0.45f
            page.scaleY = 0.9f + (1 - kotlin.math.abs(position)).coerceIn(0f, 1f) * 0.1f
        }
        binding.tipsPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = updateProgress(position)
        })

        setupChips()
        setupBottomNavigation()
        loadTips(
            savedInstanceState?.getString(KEY_FILTER) ?: "All",
            savedInstanceState?.getInt(KEY_POSITION) ?: 0
        )
    }

    override fun onResume() {
        super.onResume()
        // Refresh tips in case a new one was added
        loadTips(selectedFilter, binding.tipsPager.currentItem)
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_FILTER, selectedFilter)
        outState.putInt(KEY_POSITION, binding.tipsPager.currentItem)
        super.onSaveInstanceState(outState)
    }

    private fun setupChips() {
        Constants.cropFilters.forEach { crop ->
            val chip = layoutInflater.inflate(R.layout.item_filter_chip, binding.filterChips, false) as Chip
            chip.text = getString(crop.labelRes)
            chip.tag = crop.key
            chip.isChecked = crop.key == selectedFilter
            chip.setOnClickListener { loadTips(crop.key) }
            binding.filterChips.addView(chip)
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_saved -> {
                    startActivity(Intent(this, SavedTipsActivity::class.java))
                    true
                }
                R.id.nav_stories -> {
                    startActivity(Intent(this, SuccessStoriesActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                R.id.nav_add -> {
                    startActivity(Intent(this, AddTipsActivity::class.java))
                    true
                }
                else -> false
            }
        }
        // Set home as selected by default
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun loadTips(filter: String, targetPosition: Int = 0) {
        selectedFilter = filter
        updateChipSelection()
        lifecycleScope.launch {
            currentTips = withContext(Dispatchers.IO) {
                if (filter == "All") dao.getAllTips() else dao.getTipsByCrop(filter)
            }
            adapter.submitTips(currentTips)
            if (currentTips.isNotEmpty() && filter == "All" && targetPosition == 0) {
                Toast.makeText(this@MainActivity, getString(R.string.offline_mode_format, currentTips.size), Toast.LENGTH_SHORT).show()
            }
            binding.emptyState.text = if (currentTips.isEmpty()) getString(R.string.no_tips) else ""
            val position = targetPosition.coerceIn(0, (currentTips.size - 1).coerceAtLeast(0))
            binding.tipsPager.setCurrentItem(position, false)
            updateProgress(position)
        }
    }

    private fun updateChipSelection() {
        for (index in 0 until binding.filterChips.childCount) {
            val chip = binding.filterChips.getChildAt(index) as Chip
            chip.isChecked = chip.tag == selectedFilter
        }
    }

    private fun updateProgress(position: Int) {
        binding.progressCounter.text = if (currentTips.isEmpty()) {
            getString(R.string.no_tips)
        } else {
            getString(R.string.tip_progress, position + 1, currentTips.size)
        }
    }

    override fun onFavoriteClicked(tip: Tip) {
        lifecycleScope.launch {
            val updated = tip.copy(isFavorite = !tip.isFavorite)
            withContext(Dispatchers.IO) { dao.updateTip(updated) }
            val message = if (updated.isFavorite) R.string.saved_to_favorites else R.string.removed_from_favorites
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
            loadTips(selectedFilter, binding.tipsPager.currentItem)
        }
    }

    override fun onShareClicked(tip: Tip) = shareTip(tip)

    private fun shareTip(tip: Tip) {
        val text = "${tip.title}\n\n${tip.body}\n\n${getString(R.string.source_format, tip.source)}\n\n${getString(R.string.share_footer)}"
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }, getString(R.string.share_tip)))
    }


    companion object {
        private const val KEY_FILTER = "selected_filter"
        private const val KEY_POSITION = "current_position"
    }
}
