package com.raithavarta.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface TipDao {
    @Query("SELECT * FROM tips ORDER BY created_date DESC")
    suspend fun getAllTips(): List<Tip>

    @Query("SELECT * FROM tips WHERE crop_type = :cropType ORDER BY created_date DESC")
    suspend fun getTipsByCrop(cropType: String): List<Tip>

    @Query("SELECT * FROM tips WHERE is_favorite = 1 ORDER BY created_date DESC")
    suspend fun getFavoriteTips(): List<Tip>

    @Query("SELECT * FROM tips WHERE is_success_story = 1 ORDER BY created_date DESC")
    suspend fun getSuccessStories(): List<Tip>

    @Query("SELECT COUNT(*) FROM tips")
    suspend fun countTips(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tips: List<Tip>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: Tip)

    @Update
    suspend fun updateTip(tip: Tip)
}
