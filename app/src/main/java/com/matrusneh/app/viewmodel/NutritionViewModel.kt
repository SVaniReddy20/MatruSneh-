package com.matrusneh.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.matrusneh.app.data.AppDatabase
import com.matrusneh.app.data.NutritionEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NutritionViewModel(application: Application) : AndroidViewModel(application) {

    private val nutritionDao = AppDatabase.getDatabase(application).nutritionDao()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val today: String get() = dateFormat.format(Date())

    // LiveData: all nutrition items for today
    val todayItems: LiveData<List<NutritionEntity>> = nutritionDao.getItemsForDate(today)

    // LiveData: count of checked items (for progress bar + home screen summary)
    val checkedCount: LiveData<Int> = nutritionDao.getCheckedCountForDate(today)

    /**
     * Called when user taps a food item checkbox.
     * Toggles the item's checked state.
     */
    fun toggleItem(itemId: String, currentlyChecked: Boolean) {
        viewModelScope.launch {
            nutritionDao.upsertItem(
                NutritionEntity(
                    itemId = itemId,
                    date = today,
                    isChecked = !currentlyChecked
                )
            )
        }
    }

    /**
     * Sets checked state of an item explicitly.
     */
    fun setItemChecked(itemId: String, isChecked: Boolean) {
        viewModelScope.launch {
            nutritionDao.upsertItem(
                NutritionEntity(
                    itemId = itemId,
                    date = today,
                    isChecked = isChecked
                )
            )
        }
    }
}
