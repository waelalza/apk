package com.yourname.nodecommander.data.repository

import com.yourname.nodecommander.data.api.RetrofitFactory
import com.yourname.nodecommander.data.model.ActionRequest
import com.yourname.nodecommander.data.model.Node
import com.yourname.nodecommander.data.model.NodeStatus
import com.yourname.nodecommander.data.model.StatusResponse
import java.io.IOException

class NodeRepository {
    suspend fun getNodeStatus(node: Node, apiKey: String): Result<NodeStatus> {
        return try {
            val api = RetrofitFactory.create(node.baseUrl, allowUnsafeSSL = true)
            val response = api.getStatus(apiKey)
            
            if (response.isSuccessful && response.body() != null) {
                val statusResponse = response.body()!!
                val nodeStatus = NodeStatus(
                    hostname = statusResponse.hostname,
                    uptime = statusResponse.uptime,
                    cpuPercent = statusResponse.cpuPercent,
                    memPercent = statusResponse.memPercent,
                    memUsed = statusResponse.memUsed,
                    memTotal = statusResponse.memTotal,
                    diskPercent = statusResponse.diskPercent,
                    diskUsed = statusResponse.diskUsed,
                    diskTotal = statusResponse.diskTotal,
                    services = statusResponse.services
                )
                Result.success(nodeStatus)
            } else {
                Result.failure(IOException("Failed to get status: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeAction(node: Node, apiKey: String, action: String): Result<String> {
        return try {
            val api = RetrofitFactory.create(node.baseUrl, allowUnsafeSSL = true)
            val response = api.executeAction(apiKey, ActionRequest(action))
            
            if (response.isSuccessful && response.body() != null) {
                val actionResponse = response.body()!!
                if (actionResponse.success) {
                    Result.success(actionResponse.message)
                } else {
                    Result.failure(IOException(actionResponse.error ?: "Action failed"))
                }
            } else {
                Result.failure(IOException("Failed to execute action: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

