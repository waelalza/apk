package com.yourname.nodecommander.data.api

import com.yourname.nodecommander.data.model.ActionRequest
import com.yourname.nodecommander.data.model.ActionResponse
import com.yourname.nodecommander.data.model.StatusResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface NodeApiService {
    @GET("/api/status")
    suspend fun getStatus(
        @Header("X-API-Key") apiKey: String
    ): Response<StatusResponse>

    @POST("/api/action")
    suspend fun executeAction(
        @Header("X-API-Key") apiKey: String,
        @Body request: ActionRequest
    ): Response<ActionResponse>
}

