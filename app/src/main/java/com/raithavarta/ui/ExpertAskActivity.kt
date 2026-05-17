package com.raithavarta.ui

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.raithavarta.databinding.ActivityExpertAskBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ExpertAskActivity : BaseActivity() {
    private lateinit var binding: ActivityExpertAskBinding
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.selectedImage.visibility = View.VISIBLE
            binding.uploadPlaceholder.visibility = View.GONE
            Glide.with(this).load(it).into(binding.selectedImage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpertAskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener { finish() }
        binding.uploadCard.setOnClickListener { pickImage.launch("image/*") }
        
        binding.submitButton.setOnClickListener {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload a leaf photo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            simulateExpertReview()
        }
    }

    private fun simulateExpertReview() {
        binding.submitButton.isEnabled = false
        binding.reviewingState.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            delay(4000)
            if (!isFinishing) {
                Toast.makeText(this@ExpertAskActivity, "Diagnosis submitted! Expert will contact you soon.", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }
}
