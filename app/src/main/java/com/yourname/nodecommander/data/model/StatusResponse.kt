package com.yourname.nodecommander.data.model

import com.squareup.moshi.Json

data class StatusResponse(
    @Json(name = "hostname") val hostname: String,
    @Json(name = "uptime") val uptime: String,
    @Json(name = "cpu_percent") val cpuPercent: Double,
    @Json(name = "mem_percent") val memPercent: Double,
    @Json(name = "mem_used") val memUsed: Long,
    @Json(name = "mem_total") val memTotal: Long,
    @Json(name = "disk_percent") val diskPercent: Double,
    @Json(name = "disk_used") val diskUsed: Long,
    @Json(name = "disk_total") val diskTotal: Long,
    @Json(name = "services") val services: List<ServiceStatus>
)

data class ServiceStatus(
    @Json(name = "name") val name: String,
    @Json(name = "status") val status: String
)

data class ActionRequest(
    @Json(name = "action") val action: String
)

data class ActionResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String,
    @Json(name = "output") val output: String? = null,
    @Json(name = "error") val error: String? = null
)

