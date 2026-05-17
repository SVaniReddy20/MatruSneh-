package com.matrusneh.app.data

// Used by Room @Query to return aggregated kick data per day
data class DailySummary(
    val date: String,
    val count: Int
)
