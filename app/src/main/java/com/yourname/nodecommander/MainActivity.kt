package com.yourname.nodecommander

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import com.yourname.nodecommander.data.SettingsManager
import com.yourname.nodecommander.data.repository.NodeRepository
import com.yourname.nodecommander.ui.screen.NodeDetailScreen
import com.yourname.nodecommander.ui.screen.NodesListScreen
import com.yourname.nodecommander.ui.screen.SettingsScreen
import com.yourname.nodecommander.ui.theme.NodeCommanderTheme
import com.yourname.nodecommander.ui.viewmodel.NodeDetailViewModel
import com.yourname.nodecommander.ui.viewmodel.NodesListViewModel
import com.yourname.nodecommander.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay

sealed class Screen {
    object NodesList : Screen()
    data class NodeDetail(val nodeId: String) : Screen()
    object Settings : Screen()
}

class MainActivity : ComponentActivity() {
    private lateinit var settingsManager: SettingsManager
    private lateinit var repository: NodeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settingsManager = SettingsManager(this)
        repository = NodeRepository()

        val nodesListViewModel: NodesListViewModel by viewModels {
            NodesListViewModelFactory(settingsManager, repository)
        }
        val settingsViewModel: SettingsViewModel by viewModels {
            SettingsViewModelFactory(settingsManager)
        }

        setContent {
            NodeCommanderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent(
                        nodesListViewModel = nodesListViewModel,
                        settingsViewModel = settingsViewModel,
                        repository = repository,
                        settingsManager = settingsManager
                    )
                }
            }
        }
    }
}

@Composable
fun AppContent(
    nodesListViewModel: NodesListViewModel,
    settingsViewModel: SettingsViewModel,
    repository: NodeRepository,
    settingsManager: SettingsManager
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.NodesList) }
    var nodeDetailViewModel: NodeDetailViewModel? by remember { mutableStateOf(null) }

    val nodes by nodesListViewModel.nodes.collectAsStateWithLifecycle()
    val isLoading by nodesListViewModel.isLoading.collectAsStateWithLifecycle()

    val vpsUrl by settingsViewModel.vpsUrl.collectAsStateWithLifecycle()
    val piUrl by settingsViewModel.piUrl.collectAsStateWithLifecycle()
    val apiKey by settingsViewModel.apiKey.collectAsStateWithLifecycle()
    val testResult by settingsViewModel.testResult.collectAsStateWithLifecycle()

    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle

    // Auto-refresh nodes list when on that screen
    LaunchedEffect(currentScreen) {
        if (currentScreen is Screen.NodesList) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    nodesListViewModel.refreshAllNodes()
                    delay(15000) // 15 seconds
                }
            }
        }
    }

    // Auto-refresh node detail when on that screen
    LaunchedEffect(currentScreen) {
        if (currentScreen is Screen.NodeDetail) {
            val nodeId = (currentScreen as Screen.NodeDetail).nodeId
            nodeDetailViewModel?.let { vm ->
                lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    while (true) {
                        vm.refreshStatus()
                        delay(15000) // 15 seconds
                    }
                }
            }
        }
    }

    when (currentScreen) {
        is Screen.NodesList -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("NodeCommander") },
                        actions = {
                            IconButton(onClick = { currentScreen = Screen.Settings }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                    )
                }
            ) { padding ->
                NodesListScreen(
                    nodes = nodes,
                    isLoading = isLoading,
                    onNodeClick = { nodeId ->
                        nodeDetailViewModel = NodeDetailViewModel(settingsManager, repository)
                        nodeDetailViewModel?.loadNode(nodeId)
                        currentScreen = Screen.NodeDetail(nodeId)
                    },
                    onRefresh = {
                        nodesListViewModel.refreshAllNodes()
                    },
                    modifier = Modifier.padding(padding)
                )
            }
        }

        is Screen.NodeDetail -> {
            val nodeId = (currentScreen as Screen.NodeDetail).nodeId
            val vm = nodeDetailViewModel ?: run {
                val newVm = NodeDetailViewModel(settingsManager, repository)
                newVm.loadNode(nodeId)
                nodeDetailViewModel = newVm
                newVm
            }

            val node by vm.node.collectAsStateWithLifecycle()
            val detailLoading by vm.isLoading.collectAsStateWithLifecycle()
            val actionMessage by vm.actionMessage.collectAsStateWithLifecycle()

            NodeDetailScreen(
                node = node,
                isLoading = detailLoading,
                actionMessage = actionMessage,
                onRefresh = { vm.refreshStatus() },
                onExecuteAction = { action -> vm.executeAction(action) },
                onBack = { currentScreen = Screen.NodesList },
                onClearMessage = { vm.clearActionMessage() }
            )
        }

        is Screen.Settings -> {
            SettingsScreen(
                vpsUrl = vpsUrl,
                piUrl = piUrl,
                apiKey = apiKey,
                testResult = testResult,
                onVpsUrlChange = { settingsViewModel.vpsUrl.value = it },
                onPiUrlChange = { settingsViewModel.piUrl.value = it },
                onApiKeyChange = { settingsViewModel.apiKey.value = it },
                onSave = {
                    settingsViewModel.saveSettings()
                    nodesListViewModel.loadNodes()
                },
                onTestVps = { settingsViewModel.testConnection(vpsUrl) },
                onTestPi = { settingsViewModel.testConnection(piUrl) },
                onBack = { currentScreen = Screen.NodesList }
            )
        }
    }

    // Add settings access - simple approach: long press on title or add FAB
    // For now, we'll add it as a simple text button overlay
    // In production, you'd use proper navigation or FAB
}

// ViewModel Factories
class NodesListViewModelFactory(
    private val settingsManager: SettingsManager,
    private val repository: NodeRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NodesListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NodesListViewModel(settingsManager, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class SettingsViewModelFactory(
    private val settingsManager: SettingsManager
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

