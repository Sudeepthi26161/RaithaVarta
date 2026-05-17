package com.raithavarta.utils

import android.content.Context
import com.raithavarta.R

data class CropFilter(val key: String, val labelRes: Int)

object Constants {
    const val CROP_ALL = "All"
    const val CROP_PADDY = "Paddy"
    const val CROP_COCONUT = "Coconut"
    const val CROP_TOMATO = "Tomato"
    const val CROP_VEGETABLES = "Vegetables"
    const val CROP_FRUITS = "Fruits"
    const val CROP_OTHERS = "Others"

    val cropFilters = listOf(
        CropFilter(CROP_ALL, R.string.crop_all),
        CropFilter(CROP_PADDY, R.string.crop_paddy),
        CropFilter(CROP_COCONUT, R.string.crop_coconut),
        CropFilter(CROP_TOMATO, R.string.crop_tomato),
        CropFilter(CROP_VEGETABLES, R.string.crop_vegetables),
        CropFilter(CROP_FRUITS, R.string.crop_fruits),
        CropFilter(CROP_OTHERS, R.string.crop_others)
    )

    val karnatakaDistricts = listOf(
        "Bagalkot", "Ballari", "Belagavi", "Bengaluru Rural", "Bengaluru Urban",
        "Bidar", "Chamarajanagar", "Chikkaballapur", "Chikkamagaluru", "Chitradurga",
        "Dakshina Kannada", "Davanagere", "Dharwad", "Gadag", "Hassan",
        "Haveri", "Kalaburagi", "Kodagu", "Kolar", "Koppal",
        "Mandya", "Mysuru", "Raichur", "Ramanagara", "Shivamogga",
        "Tumakuru", "Udupi", "Uttara Kannada", "Vijayanagara", "Vijayapura", "Yadgir"
    )

    fun cropLabel(context: Context, cropKey: String): String {
        return cropFilters.firstOrNull { it.key.equals(cropKey, ignoreCase = true) }
            ?.let { context.getString(it.labelRes) }
            ?: cropKey
    }
}
