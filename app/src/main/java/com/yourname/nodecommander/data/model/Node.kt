package com.yourname.nodecommander.data.model

import java.util.Date

data class Node(
    val id: String,
    val name: String,
    val baseUrl: String,
    var status: NodeStatus? = null,
    var lastSeen: Date? = null
)

data class NodeStatus(
    val hostname: String,
    val uptime: String,
    val cpuPercent: Double,
    val memPercent: Double,
    val memUsed: Long,
    val memTotal: Long,
    val diskPercent: Double,
    val diskUsed: Long,
    val diskTotal: Long,
    val services: List<ServiceStatus>
)

enum class NodeType {
    VPS,
    RASPBERRY_PI
}

