package com.secureurl.plus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analytics")
data class AnalyticsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val shortCode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val referer: String? = null,
    val country: String? = null,
    val browser: String? = null,
    val os: String? = null
)
