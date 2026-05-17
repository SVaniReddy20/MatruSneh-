package com.matrusneh.app.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface KickDao {

    // Insert a new kick record
    @Insert
    suspend fun insertKick(kick: KickEntity)

    // Get live count of kicks for a specific date (used in KickFragment)
    @Query("SELECT COUNT(*) FROM kicks WHERE date = :date")
    fun getKickCountForDate(date: String): LiveData<Int>

    // Get all kick records for a date, newest first (used in kick log)
    @Query("SELECT * FROM kicks WHERE date = :date ORDER BY timestamp DESC")
    fun getKicksForDate(date: String): LiveData<List<KickEntity>>

    // Get last 7 days of kick summaries for the bar chart
    @Query("SELECT date, COUNT(*) as count FROM kicks GROUP BY date ORDER BY date DESC LIMIT 7")
    fun getWeeklySummary(): LiveData<List<DailySummary>>

    // Delete all kicks for a date (reset session)
    @Query("DELETE FROM kicks WHERE date = :date")
    suspend fun deleteKicksForDate(date: String)
}
