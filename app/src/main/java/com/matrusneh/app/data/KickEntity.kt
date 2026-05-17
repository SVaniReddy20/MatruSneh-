package com.matrusneh.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kicks")
data class KickEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String  // Format: "2026-05-14"
)
