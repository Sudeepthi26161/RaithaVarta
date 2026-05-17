package com.raithavarta.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tips")
data class Tip(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val body: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String = "",
    @ColumnInfo(name = "crop_type")
    val cropType: String,
    val source: String,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,
    @ColumnInfo(name = "is_success_story")
    val isSuccessStory: Boolean = false,
    @ColumnInfo(name = "farmer_name")
    val farmerName: String? = null,
    @ColumnInfo(name = "result_text")
    val resultText: String? = null,
    @ColumnInfo(name = "user_name")
    val userName: String? = null,
    @ColumnInfo(name = "user_phone")
    val userPhone: String? = null,
    @ColumnInfo(name = "user_image_url")
    val userImageUrl: String? = null,
    @ColumnInfo(name = "created_date")
    val createdDate: Long = System.currentTimeMillis()
)
