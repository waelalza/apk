package com.yourname.nodecommander.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.nodecommander.data.SettingsManager
import com.yourname.nodecommander.data.model.Node
import com.yourname.nodecommander.data.repository.NodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class NodeDetailViewModel(
    private val settingsManager: SettingsManager,
    private val repository: NodeRepository
) : ViewModel() {

    private val _node = MutableStateFlow<Node?>(null)
    val node: StateFlow<Node?> = _node.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun loadNode(nodeId: String) {
        val vpsUrl = settingsManager.vpsUrl
        val piUrl = settingsManager.piUrl

        val node = when (nodeId) {
            "vps" -> Node(id = "vps", name = "VPS", baseUrl = vpsUrl)
            "pi" -> Node(id = "pi", name = "Raspberry Pi 5", baseUrl = piUrl)
            else -> null
        }

        _node.value = node
        refreshStatus()
    }

    fun refreshStatus() {
        val node = _node.value ?: return
        val apiKey = settingsManager.apiKey

        if (apiKey.isEmpty() || node.baseUrl.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getNodeStatus(node, apiKey)
            _isLoading.value = false

            result.onSuccess { status ->
                _node.value = node.copy(status = status, lastSeen = Date())
            }.onFailure {
                _node.value = node.copy(status = null, lastSeen = Date())
            }
        }
    }

    fun executeAction(action: String) {
        val node = _node.value ?: return
        val apiKey = settingsManager.apiKey

        if (apiKey.isEmpty()) {
            _actionMessage.value = "API key not configured"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.executeAction(node, apiKey, action)
            _isLoading.value = false

            result.onSuccess { message ->
                _actionMessage.value = message
                // Refresh status after action
                refreshStatus()
            }.onFailure { error ->
                _actionMessage.value = "Error: ${error.message}"
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}

