package com.matrusneh.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nutrition")
data class NutritionEntity(
    @PrimaryKey
    val itemId: String,       // e.g. "ragi", "dal", "spinach"
    val date: String,         // Format: "2026-05-14"
    val isChecked: Boolean = false
)
