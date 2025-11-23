package com.secureurl.plus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "short_urls")
data class ShortUrlEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val shortCode: String,
    val originalUrl: String,
    val customAlias: String? = null,
    val passwordHash: String? = null,
    val expirationTimestamp: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val securityScore: String = "SAFE", // SAFE, SUSPICIOUS, DANGEROUS
    val clickCount: Int = 0
)
