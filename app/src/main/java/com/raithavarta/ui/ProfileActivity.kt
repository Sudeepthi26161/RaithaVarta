package com.raithavarta.ui

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.raithavarta.R
import com.raithavarta.databinding.ActivityProfileBinding
import com.raithavarta.utils.Constants

class ProfileActivity : BaseActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var isEditMode = false
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this)
                .load(it)
                .circleCrop()
                .into(binding.profileImage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
         super.onCreate(savedInstanceState)
         binding = ActivityProfileBinding.inflate(layoutInflater)
         setContentView(binding.root)

         sharedPreferences = getSharedPreferences("RaithaVartaProfile", Context.MODE_PRIVATE)

         binding.backButton.setOnClickListener { finish() }
         
         binding.editButton.setOnClickListener {
             toggleEditMode(!isEditMode)
         }

         binding.changePictureFab.setOnClickListener { pickImage.launch("image/*") }
         binding.profileImage.setOnClickListener { pickImage.launch("image/*") }
         binding.saveButton.setOnClickListener { saveProfile() }

         // Setup district spinner
         val districts = Constants.karnatakaDistricts
         binding.districtSpinner.adapter = ArrayAdapter(
             this,
             android.R.layout.simple_spinner_item,
             districts
         ).also { adapter ->
             adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
         }

         binding.btnNotifications.setOnClickListener {
             Toast.makeText(this, getString(R.string.notifications), Toast.LENGTH_SHORT).show()
         }
         binding.btnDownloadRecipes.setOnClickListener {
             Toast.makeText(this, getString(R.string.download_recipes_pdfs), Toast.LENGTH_SHORT).show()
         }
         binding.btnExportData.setOnClickListener {
             Toast.makeText(this, getString(R.string.export_farming_data), Toast.LENGTH_SHORT).show()
         }

         loadProfile()
         toggleEditMode(false)
     }

    private fun loadProfile() {
        val name = sharedPreferences.getString("farmer_name", "")
        val phone = sharedPreferences.getString("phone_number", "")
        val district = sharedPreferences.getString("district", "Shivamogga")
        val imageUriString = sharedPreferences.getString("profile_image", null)

        binding.nameInput.setText(name)
        binding.phoneInput.setText(phone)
        
        val districtIndex = Constants.karnatakaDistricts.indexOf(district).coerceAtLeast(0)
        binding.districtSpinner.setSelection(districtIndex)
        
        binding.displayName.text = if (name.isNullOrBlank()) getString(R.string.farmer_name_placeholder) else name
        binding.displayPhone.text = if (phone.isNullOrBlank()) getString(R.string.phone_number_placeholder) else phone
        binding.displayDistrict.text = district

        if (imageUriString != null) {
            selectedImageUri = Uri.parse(imageUriString)
            Glide.with(this)
                .load(selectedImageUri)
                .placeholder(R.drawable.ic_profile)
                .circleCrop()
                .into(binding.profileImage)
        }
    }

    private fun toggleEditMode(edit: Boolean) {
        isEditMode = edit
        binding.editContainer.visibility = if (edit) View.VISIBLE else View.GONE
        binding.displayContainer.visibility = if (edit) View.GONE else View.VISIBLE
        binding.changePictureFab.visibility = if (edit) View.VISIBLE else View.GONE
        binding.editButton.text = if (edit) getString(R.string.cancel) else getString(R.string.edit)
    }

    private fun saveProfile() {
        val name = binding.nameInput.text.toString().trim()
        val phone = binding.phoneInput.text.toString().trim()
        val district = binding.districtSpinner.selectedItem.toString()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show()
            return
        }

        sharedPreferences.edit().apply {
            putString("farmer_name", name)
            putString("phone_number", phone)
            putString("district", district)
            selectedImageUri?.let { putString("profile_image", it.toString()) }
            apply()
        }

        Toast.makeText(this, getString(R.string.profile_updated), Toast.LENGTH_SHORT).show()
        loadProfile()
        toggleEditMode(false)
    }
}
