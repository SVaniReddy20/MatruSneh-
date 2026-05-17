package com.matrusneh.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.matrusneh.app.data.AppDatabase
import com.matrusneh.app.data.DailySummary
import com.matrusneh.app.data.KickEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KickViewModel(application: Application) : AndroidViewModel(application) {

    private val kickDao = AppDatabase.getDatabase(application).kickDao()

    // Date formatter — used throughout the ViewModel
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Today's date string (e.g. "2026-05-14")
    val today: String get() = dateFormat.format(Date())

    // LiveData: real-time count of kicks today
    val todayKickCount: LiveData<Int> = kickDao.getKickCountForDate(today)

    // LiveData: list of individual kicks today (for the log RecyclerView)
    val todayKicks: LiveData<List<KickEntity>> = kickDao.getKicksForDate(today)

    // LiveData: last 7 days of summaries for the bar chart
    val weeklySummary: LiveData<List<DailySummary>> = kickDao.getWeeklySummary()

    // --- Debounce Logic ---
    // Prevents "double tap" registrations
    private var lastTapTimeMs = 0L
    private val DEBOUNCE_INTERVAL_MS = 1000L   // 1 second

    /**
     * Called when user taps the kick button.
     * Returns true if the kick was logged, false if debounced.
     */
    fun onKickButtonPressed(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastTapTimeMs < DEBOUNCE_INTERVAL_MS) {
            // Too fast — this is a double tap. Ignore it.
            return false
        }
        lastTapTimeMs = now

        // Log the kick in Room DB on a background coroutine
        viewModelScope.launch {
            kickDao.insertKick(KickEntity(date = today))
        }
        return true
    }

    /**
     * Reset all kicks for today (new session).
     */
    fun resetTodayKicks() {
        viewModelScope.launch {
            kickDao.deleteKicksForDate(today)
        }
    }
}
