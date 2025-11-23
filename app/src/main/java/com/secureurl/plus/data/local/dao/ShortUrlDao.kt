package com.secureurl.plus.data.local.dao

import androidx.room.*
import com.secureurl.plus.data.local.entity.ShortUrlEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShortUrlDao {
    @Query("SELECT * FROM short_urls ORDER BY createdAt DESC")
    fun getAllUrls(): Flow<List<ShortUrlEntity>>
    
    @Query("SELECT * FROM short_urls WHERE shortCode = :shortCode LIMIT 1")
    suspend fun getUrlByShortCode(shortCode: String): ShortUrlEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUrl(url: ShortUrlEntity): Long
    
    @Update
    suspend fun updateUrl(url: ShortUrlEntity)
    
    @Delete
    suspend fun deleteUrl(url: ShortUrlEntity)
    
    @Query("UPDATE short_urls SET clickCount = clickCount + 1 WHERE shortCode = :shortCode")
    suspend fun incrementClickCount(shortCode: String)
    
    @Query("SELECT * FROM short_urls WHERE isActive = 1 AND (expirationTimestamp IS NULL OR expirationTimestamp > :currentTime)")
    fun getActiveUrls(currentTime: Long = System.currentTimeMillis()): Flow<List<ShortUrlEntity>>
}
