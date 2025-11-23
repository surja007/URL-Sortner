package com.secureurl.plus

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.secureurl.plus.data.local.database.AppDatabase
import com.secureurl.plus.data.remote.api.RetrofitInstance
import com.secureurl.plus.data.repository.UrlRepository
import com.secureurl.plus.ui.navigation.NavGraph
import com.secureurl.plus.ui.theme.SecureURLTheme
import com.secureurl.plus.ui.viewmodel.UrlViewModel
import com.secureurl.plus.ui.viewmodel.UrlViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: UrlViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database and repository
        val database = AppDatabase.getDatabase(applicationContext)
        val apiKey = BuildConfig.GEMINI_API_KEY.takeIf { it.isNotBlank() } ?: "demo_key"
        val repository = UrlRepository(
            shortUrlDao = database.shortUrlDao(),
            analyticsDao = database.analyticsDao(),
            geminiApi = RetrofitInstance.geminiApi,
            apiKey = apiKey
        )
        
        // Initialize ViewModel
        val factory = UrlViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[UrlViewModel::class.java]
        
        setContent {
            SecureURLTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    // Handle deep link
                    LaunchedEffect(Unit) {
                        handleDeepLink(intent, navController)
                    }
                    
                    NavGraph(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
    
    private fun handleDeepLink(intent: Intent?, navController: androidx.navigation.NavHostController) {
        intent?.data?.let { uri ->
            when {
                // Handle https://surl.app/abc123
                uri.host == "surl.app" -> {
                    val shortCode = uri.pathSegments.firstOrNull()
                    if (!shortCode.isNullOrBlank()) {
                        // Navigate to redirect screen
                        navController.navigate("redirect/$shortCode") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                }
                // Handle secureurl://open?code=abc123
                uri.scheme == "secureurl" && uri.host == "open" -> {
                    val shortCode = uri.getQueryParameter("code")
                    if (!shortCode.isNullOrBlank()) {
                        navController.navigate("redirect/$shortCode") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                }
            }
        }
    }
}
