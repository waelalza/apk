package com.yourname.nodecommander.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.nodecommander.data.SettingsManager
import com.yourname.nodecommander.data.api.RetrofitFactory
import com.yourname.nodecommander.data.api.NodeApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsManager: SettingsManager
) : ViewModel() {

    val vpsUrl = MutableStateFlow(settingsManager.vpsUrl)
    val piUrl = MutableStateFlow(settingsManager.piUrl)
    val apiKey = MutableStateFlow(settingsManager.apiKey)

    private val _testResult = MutableStateFlow<String?>(null)
    val testResult: StateFlow<String?> = _testResult.asStateFlow()

    fun saveSettings() {
        settingsManager.vpsUrl = vpsUrl.value
        settingsManager.piUrl = piUrl.value
        settingsManager.apiKey = apiKey.value
    }

    fun testConnection(url: String) {
        val apiKeyValue = apiKey.value
        if (url.isEmpty() || apiKeyValue.isEmpty()) {
            _testResult.value = "URL and API key required"
            return
        }

        viewModelScope.launch {
            _testResult.value = "Testing..."
            try {
                val api = RetrofitFactory.create(url, allowUnsafeSSL = true)
                val response = api.getStatus(apiKeyValue)
                
                if (response.isSuccessful) {
                    _testResult.value = "✓ Connection successful!"
                } else {
                    _testResult.value = "✗ Failed: ${response.code()}"
                }
            } catch (e: Exception) {
                _testResult.value = "✗ Error: ${e.message}"
            }
        }
    }

    fun clearTestResult() {
        _testResult.value = null
    }
}

