package com.secureurl.plus.data.repository

import com.secureurl.plus.data.local.dao.AnalyticsDao
import com.secureurl.plus.data.local.dao.ShortUrlDao
import com.secureurl.plus.data.local.entity.AnalyticsEntity
import com.secureurl.plus.data.local.entity.ShortUrlEntity
import com.secureurl.plus.data.remote.api.*
import kotlinx.coroutines.flow.Flow
import org.mindrot.jbcrypt.BCrypt
import java.util.*

class UrlRepository(
    private val shortUrlDao: ShortUrlDao,
    private val analyticsDao: AnalyticsDao,
    private val geminiApi: GeminiApi,
    private val apiKey: String
) {
    fun getAllUrls(): Flow<List<ShortUrlEntity>> = shortUrlDao.getAllUrls()
    
    fun getActiveUrls(): Flow<List<ShortUrlEntity>> = shortUrlDao.getActiveUrls()
    
    suspend fun getUrlByShortCode(shortCode: String): ShortUrlEntity? =
        shortUrlDao.getUrlByShortCode(shortCode)
    
    suspend fun createShortUrl(
        originalUrl: String,
        customAlias: String? = null,
        password: String? = null,
        expirationHours: Int? = null
    ): ShortUrlEntity {
        val shortCode = customAlias ?: generateShortCode()
        val passwordHash = password?.let { BCrypt.hashpw(it, BCrypt.gensalt()) }
        val expirationTimestamp = expirationHours?.let {
            System.currentTimeMillis() + (it * 3600000L)
        }
        
        val entity = ShortUrlEntity(
            shortCode = shortCode,
            originalUrl = originalUrl,
            customAlias = customAlias,
            passwordHash = passwordHash,
            expirationTimestamp = expirationTimestamp
        )
        
        shortUrlDao.insertUrl(entity)
        return entity
    }
    
    suspend fun analyzeUrlSecurity(url: String): SecurityAnalysis {
        return try {
            val prompt = """
                Analyze this URL for security threats: $url
                
                Check for:
                1. Phishing patterns
                2. Malware indicators
                3. Suspicious domains
                4. Known malicious patterns
                
                Respond in this exact format:
                SCORE: [SAFE/SUSPICIOUS/DANGEROUS]
                REASON: [brief explanation]
                THREATS: [comma-separated list or NONE]
            """.trimIndent()
            
            val request = GeminiRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = prompt)))
                )
            )
            
            val response = geminiApi.analyzeUrl(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            parseSecurityAnalysis(text ?: "")
        } catch (e: Exception) {
            SecurityAnalysis(SecurityScore.SAFE, "Analysis unavailable", emptyList())
        }
    }
    
    private fun parseSecurityAnalysis(text: String): SecurityAnalysis {
        val scoreRegex = "SCORE:\\s*(SAFE|SUSPICIOUS|DANGEROUS)".toRegex(RegexOption.IGNORE_CASE)
        val reasonRegex = "REASON:\\s*(.+?)(?=THREATS:|$)".toRegex(RegexOption.IGNORE_CASE)
        val threatsRegex = "THREATS:\\s*(.+)".toRegex(RegexOption.IGNORE_CASE)
        
        val score = scoreRegex.find(text)?.groupValues?.get(1)?.uppercase()?.let {
            SecurityScore.valueOf(it)
        } ?: SecurityScore.SAFE
        
        val reason = reasonRegex.find(text)?.groupValues?.get(1)?.trim() ?: "No issues detected"
        
        val threatsText = threatsRegex.find(text)?.groupValues?.get(1)?.trim() ?: "NONE"
        val threats = if (threatsText.equals("NONE", ignoreCase = true)) {
            emptyList()
        } else {
            threatsText.split(",").map { it.trim() }
        }
        
        return SecurityAnalysis(score, reason, threats)
    }
    
    suspend fun verifyPassword(shortCode: String, password: String): Boolean {
        val entity = shortUrlDao.getUrlByShortCode(shortCode) ?: return false
        val hash = entity.passwordHash ?: return true
        return BCrypt.checkpw(password, hash)
    }
    
    suspend fun incrementClickCount(shortCode: String) {
        shortUrlDao.incrementClickCount(shortCode)
    }
    
    suspend fun deleteUrl(url: ShortUrlEntity) {
        shortUrlDao.deleteUrl(url)
        analyticsDao.deleteAnalyticsByShortCode(url.shortCode)
    }
    
    suspend fun trackClick(shortCode: String, userAgent: String? = null) {
        val analytics = AnalyticsEntity(
            shortCode = shortCode,
            userAgent = userAgent,
            browser = extractBrowser(userAgent),
            os = extractOS(userAgent)
        )
        analyticsDao.insertAnalytics(analytics)
        incrementClickCount(shortCode)
    }
    
    fun getAnalytics(shortCode: String): Flow<List<AnalyticsEntity>> =
        analyticsDao.getAnalyticsByShortCode(shortCode)
    
    private fun generateShortCode(): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6).map { chars.random() }.joinToString("")
    }
    
    private fun extractBrowser(userAgent: String?): String {
        if (userAgent == null) return "Unknown"
        return when {
            userAgent.contains("Chrome") -> "Chrome"
            userAgent.contains("Firefox") -> "Firefox"
            userAgent.contains("Safari") -> "Safari"
            userAgent.contains("Edge") -> "Edge"
            else -> "Other"
        }
    }
    
    private fun extractOS(userAgent: String?): String {
        if (userAgent == null) return "Unknown"
        return when {
            userAgent.contains("Android") -> "Android"
            userAgent.contains("iPhone") || userAgent.contains("iPad") -> "iOS"
            userAgent.contains("Windows") -> "Windows"
            userAgent.contains("Mac") -> "macOS"
            userAgent.contains("Linux") -> "Linux"
            else -> "Other"
        }
    }
}
