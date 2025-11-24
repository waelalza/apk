package com.yourname.nodecommander.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourname.nodecommander.data.model.Node

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeDetailScreen(
    node: Node?,
    isLoading: Boolean,
    actionMessage: String?,
    onRefresh: () -> Unit,
    onExecuteAction: (String) -> Unit,
    onBack: () -> Unit,
    onClearMessage: () -> Unit
) {
    if (node == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Node not found")
        }
        return
    }

    val status = node.status
    val isOnline = status != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(node.name) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        if (actionMessage != null) {
            LaunchedEffect(actionMessage) {
                kotlinx.coroutines.delay(3000)
                onClearMessage()
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (actionMessage != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = actionMessage,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (isOnline && status != null) {
                // Hostname & Uptime
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = status.hostname,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Uptime: ${status.uptime}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // System Resources
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "System Resources",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // CPU
                            ResourceBar(
                                label = "CPU",
                                percent = status.cpuPercent,
                                used = null,
                                total = null
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // RAM
                            ResourceBar(
                                label = "RAM",
                                percent = status.memPercent,
                                used = status.memUsed,
                                total = status.memTotal
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Disk
                            ResourceBar(
                                label = "Disk",
                                percent = status.diskPercent,
                                used = status.diskUsed,
                                total = status.diskTotal
                            )
                        }
                    }
                }

                // Services
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Services",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            status.services.forEach { service ->
                                ServiceItem(
                                    serviceName = service.name,
                                    status = service.status,
                                    onRestart = {
                                        val actionName = when {
                                            service.name == "docker" -> "restart_docker"
                                            service.name == "tailscaled" -> "restart_tailscale"
                                            service.name == "my-bot.service" -> "restart_bot"
                                            service.name.startsWith("wg-quick") -> "restart_wireguard"
                                            else -> null
                                        }
                                        if (actionName != null) {
                                            onExecuteAction(actionName)
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                // Actions
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Actions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            ActionButton(
                                text = "Reboot Node",
                                onClick = { onExecuteAction("reboot_node") },
                                color = Color(0xFFF44336)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ActionButton(
                                text = "Restart Docker",
                                onClick = { onExecuteAction("restart_docker") }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ActionButton(
                                text = "Restart Tailscale",
                                onClick = { onExecuteAction("restart_tailscale") }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ActionButton(
                                text = "Restart Bot",
                                onClick = { onExecuteAction("restart_bot") }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ActionButton(
                                text = "Update System",
                                onClick = { onExecuteAction("update_system") }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            ActionButton(
                                text = "Restart WireGuard",
                                onClick = { onExecuteAction("restart_wireguard") }
                            )
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = "Node is offline or unreachable",
                            modifier = Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResourceBar(
    label: String,
    percent: Double,
    used: Long?,
    total: Long?
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = if (used != null && total != null) {
                    "${String.format("%.1f", percent)}% (${formatBytes(used)} / ${formatBytes(total)})"
                } else {
                    "${String.format("%.1f", percent)}%"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
        LinearProgressIndicator(
            progress = { (percent / 100f).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .padding(top = 8.dp),
            color = when {
                percent > 80 -> Color(0xFFF44336)
                percent > 50 -> Color(0xFFFF9800)
                else -> Color(0xFF4CAF50)
            },
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun ServiceItem(
    serviceName: String,
    status: String,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = when (status) {
                    "active" -> Color(0xFF4CAF50)
                    "failed" -> Color(0xFFF44336)
                    else -> Color(0xFFFF9800)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = status.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Text(
                text = serviceName,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        TextButton(onClick = onRestart) {
            Text("Restart")
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> String.format("%.2f GB", gb)
        mb >= 1 -> String.format("%.2f MB", mb)
        kb >= 1 -> String.format("%.2f KB", kb)
        else -> "$bytes B"
    }
}

