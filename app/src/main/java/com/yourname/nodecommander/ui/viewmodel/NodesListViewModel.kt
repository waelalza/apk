package com.yourname.nodecommander.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.nodecommander.data.SettingsManager
import com.yourname.nodecommander.data.model.Node
import com.yourname.nodecommander.data.model.NodeType
import com.yourname.nodecommander.data.repository.NodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class NodesListViewModel(
    private val settingsManager: SettingsManager,
    private val repository: NodeRepository
) : ViewModel() {

    private val _nodes = MutableStateFlow<List<Node>>(emptyList())
    val nodes: StateFlow<List<Node>> = _nodes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadNodes()
    }

    fun loadNodes() {
        val vpsUrl = settingsManager.vpsUrl
        val piUrl = settingsManager.piUrl

        _nodes.value = listOf(
            Node(
                id = "vps",
                name = "VPS",
                baseUrl = vpsUrl,
                status = null
            ),
            Node(
                id = "pi",
                name = "Raspberry Pi 5",
                baseUrl = piUrl,
                status = null
            )
        )
    }

    fun refreshNodeStatus(nodeId: String) {
        val node = _nodes.value.find { it.id == nodeId } ?: return
        val apiKey = settingsManager.apiKey

        if (apiKey.isEmpty() || node.baseUrl.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getNodeStatus(node, apiKey)
            _isLoading.value = false

            result.onSuccess { status ->
                _nodes.value = _nodes.value.map {
                    if (it.id == nodeId) {
                        it.copy(status = status, lastSeen = Date())
                    } else {
                        it
                    }
                }
            }.onFailure {
                // Keep existing status, just update lastSeen
                _nodes.value = _nodes.value.map {
                    if (it.id == nodeId) {
                        it.copy(status = null, lastSeen = Date())
                    } else {
                        it
                    }
                }
            }
        }
    }

    fun refreshAllNodes() {
        _nodes.value.forEach { node ->
            refreshNodeStatus(node.id)
        }
    }
}

