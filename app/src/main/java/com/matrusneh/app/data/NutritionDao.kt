package com.matrusneh.app.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface NutritionDao {

    // Insert or update a nutrition item (upsert)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: NutritionEntity)

    // Get all checked items for a date
    @Query("SELECT * FROM nutrition WHERE date = :date")
    fun getItemsForDate(date: String): LiveData<List<NutritionEntity>>

    // Get count of checked items for a date
    @Query("SELECT COUNT(*) FROM nutrition WHERE date = :date AND isChecked = 1")
    fun getCheckedCountForDate(date: String): LiveData<Int>
}
