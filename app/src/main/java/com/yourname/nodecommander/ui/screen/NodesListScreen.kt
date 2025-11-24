package com.yourname.nodecommander.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourname.nodecommander.data.model.Node
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NodesListScreen(
    nodes: List<Node>,
    isLoading: Boolean,
    onNodeClick: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Title removed - now in TopAppBar
        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading && nodes.all { it.status == null }) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            nodes.forEach { node ->
                NodeCard(
                    node = node,
                    onClick = { onNodeClick(node.id) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun NodeCard(
    node: Node,
    onClick: () -> Unit
) {
    val status = node.status
    val isOnline = status != null
    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = node.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFF44336),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isOnline) "ONLINE" else "OFFLINE",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (!isOnline && node.lastSeen != null) {
                Text(
                    text = "Last seen: ${dateFormat.format(node.lastSeen)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (isOnline && status != null) {
                Spacer(modifier = Modifier.height(16.dp))

                // CPU
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CPU",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${status.cpuPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                LinearProgressIndicator(
                    progress = { status.cpuPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(top = 4.dp),
                    color = when {
                        status.cpuPercent > 80 -> Color(0xFFF44336)
                        status.cpuPercent > 50 -> Color(0xFFFF9800)
                        else -> Color(0xFF4CAF50)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // RAM
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RAM",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${status.memPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                LinearProgressIndicator(
                    progress = { status.memPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(top = 4.dp),
                    color = when {
                        status.memPercent > 80 -> Color(0xFFF44336)
                        status.memPercent > 50 -> Color(0xFFFF9800)
                        else -> Color(0xFF4CAF50)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Disk
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Disk",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${status.diskPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                LinearProgressIndicator(
                    progress = { status.diskPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(top = 4.dp),
                    color = when {
                        status.diskPercent > 80 -> Color(0xFFF44336)
                        status.diskPercent > 50 -> Color(0xFFFF9800)
                        else -> Color(0xFF4CAF50)
                    }
                )
            }
        }
    }
}

