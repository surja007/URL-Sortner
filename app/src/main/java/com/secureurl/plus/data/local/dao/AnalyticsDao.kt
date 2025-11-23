package com.secureurl.plus.data.local.dao

import androidx.room.*
import com.secureurl.plus.data.local.entity.AnalyticsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM analytics WHERE shortCode = :shortCode ORDER BY timestamp DESC")
    fun getAnalyticsByShortCode(shortCode: String): Flow<List<AnalyticsEntity>>
    
    @Query("SELECT COUNT(*) FROM analytics WHERE shortCode = :shortCode")
    suspend fun getClickCount(shortCode: String): Int
    
    @Insert
    suspend fun insertAnalytics(analytics: AnalyticsEntity)
    
    @Query("SELECT * FROM analytics WHERE shortCode = :shortCode AND timestamp >= :startTime")
    fun getAnalyticsInRange(shortCode: String, startTime: Long): Flow<List<AnalyticsEntity>>
    
    @Query("DELETE FROM analytics WHERE shortCode = :shortCode")
    suspend fun deleteAnalyticsByShortCode(shortCode: String)
}
