package com.secureurl.plus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.secureurl.plus.data.local.entity.ShortUrlEntity
import com.secureurl.plus.data.remote.api.SecurityAnalysis
import com.secureurl.plus.data.repository.UrlRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class UrlViewModel(private val repository: UrlRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UrlUiState())
    val uiState: StateFlow<UrlUiState> = _uiState.asStateFlow()
    
    val allUrls: StateFlow<List<ShortUrlEntity>> = repository.getAllUrls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    fun updateOriginalUrl(url: String) {
        _uiState.update { it.copy(originalUrl = url) }
    }
    
    fun updateCustomAlias(alias: String) {
        _uiState.update { it.copy(customAlias = alias) }
    }
    
    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }
    
    fun updateExpirationHours(hours: Int?) {
        _uiState.update { it.copy(expirationHours = hours) }
    }
    
    fun analyzeUrl() {
        val url = _uiState.value.originalUrl
        if (url.isBlank()) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            try {
                val analysis = repository.analyzeUrlSecurity(url)
                _uiState.update {
                    it.copy(
                        securityAnalysis = analysis,
                        isAnalyzing = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAnalyzing = false, error = e.message) }
            }
        }
    }
    
    fun createShortUrl() {
        val state = _uiState.value
        if (state.originalUrl.isBlank()) {
            _uiState.update { it.copy(error = "URL cannot be empty") }
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true) }
            try {
                val shortUrl = repository.createShortUrl(
                    originalUrl = state.originalUrl,
                    customAlias = state.customAlias.takeIf { it.isNotBlank() },
                    password = state.password.takeIf { it.isNotBlank() },
                    expirationHours = state.expirationHours
                )
                _uiState.update {
                    it.copy(
                        createdUrl = shortUrl,
                        isCreating = false,
                        showResult = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isCreating = false, error = e.message) }
            }
        }
    }
    
    fun deleteUrl(url: ShortUrlEntity) {
        viewModelScope.launch {
            repository.deleteUrl(url)
        }
    }
    
    fun resetState() {
        _uiState.value = UrlUiState()
    }
    
    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
    
    suspend fun verifyPassword(shortCode: String, password: String): Boolean {
        return repository.verifyPassword(shortCode, password)
    }
}

data class UrlUiState(
    val originalUrl: String = "",
    val customAlias: String = "",
    val password: String = "",
    val expirationHours: Int? = null,
    val securityAnalysis: SecurityAnalysis? = null,
    val isAnalyzing: Boolean = false,
    val isCreating: Boolean = false,
    val createdUrl: ShortUrlEntity? = null,
    val showResult: Boolean = false,
    val error: String? = null
)
