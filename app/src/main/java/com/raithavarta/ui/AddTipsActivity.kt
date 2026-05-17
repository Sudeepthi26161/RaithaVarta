package com.raithavarta.ui

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.raithavarta.R
import com.raithavarta.data.Tip
import com.raithavarta.data.TipDatabase
import com.raithavarta.databinding.ActivityAddTipsBinding
import com.raithavarta.utils.Constants
import com.raithavarta.utils.TextTranslationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddTipsActivity : BaseActivity() {
    private lateinit var binding: ActivityAddTipsBinding
    private val dao by lazy { TipDatabase.getInstance(this).tipDao() }
    private lateinit var sharedPreferences: SharedPreferences
    private var selectedImageUri: Uri? = null
    private val cropOptions by lazy { Constants.cropFilters.drop(1) }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.selectedImage.visibility = View.VISIBLE
            Glide.with(this).load(it).into(binding.selectedImage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTipsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("RaithaVartaProfile", Context.MODE_PRIVATE)

        binding.backButton.setOnClickListener { finish() }
        binding.uploadImageButton.setOnClickListener { pickImage.launch("image/*") }
        binding.submitButton.setOnClickListener { submitTip() }

        // Setup crop type spinner
        binding.cropTypeSpinner.adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cropOptions.map { getString(it.labelRes) }
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.cropTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selected = cropOptions[position]
                binding.otherCropLayout.visibility = if (selected.key == Constants.CROP_OTHERS) View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun submitTip() {
         val title = binding.tipTitleInput.text.toString().trim()
         val description = binding.tipBodyInput.text.toString().trim()
         val selectedCrop = cropOptions.getOrNull(binding.cropTypeSpinner.selectedItemPosition) ?: cropOptions.first()
         val otherCropText = binding.otherCropInput.text.toString().trim()
         val finalCropType = if (selectedCrop.key == Constants.CROP_OTHERS) otherCropText else selectedCrop.key

         if (title.isEmpty() || description.isEmpty() || finalCropType.isEmpty()) {
             Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show()
             return
         }

         lifecycleScope.launch {
             val translatedTitle = withContext(Dispatchers.IO) {
                 TextTranslationUtils.autoTranslate(title)
             }
             val translatedBody = withContext(Dispatchers.IO) {
                 TextTranslationUtils.autoTranslate(description)
             }
             val translatedCropType = withContext(Dispatchers.IO) {
                 if (selectedCrop.key == Constants.CROP_OTHERS) {
                     TextTranslationUtils.normalizeCropType(finalCropType)
                 } else {
                     selectedCrop.key
                 }
             }

             val userName = sharedPreferences.getString("farmer_name", "User")
             val userPhone = sharedPreferences.getString("phone_number", "")
             val userImageUrl = sharedPreferences.getString("profile_image", null)

             val newTip = Tip(
                 title = translatedTitle,
                 body = translatedBody,
                 imageUrl = selectedImageUri?.toString() ?: "",
                 cropType = translatedCropType,
                 source = userName ?: "User",
                 userName = userName,
                 userPhone = userPhone,
                 userImageUrl = userImageUrl
             )

             withContext(Dispatchers.IO) {
                 dao.insertTip(newTip)
             }

             Toast.makeText(this@AddTipsActivity, getString(R.string.tip_added_success), Toast.LENGTH_SHORT).show()
             finish()
         }
     }
}
