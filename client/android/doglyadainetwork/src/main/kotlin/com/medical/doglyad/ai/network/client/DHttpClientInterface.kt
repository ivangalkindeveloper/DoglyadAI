package com.medical.doglyad.ai.network

import kotlinx.coroutines.flow.Flow

interface DHttpClientInterface {
    fun updateConfiguration(
        timeoutIntervalForRequest: Double,
        timeoutIntervalForResource: Double,
    )

    suspend fun get(
        endPoint: String,
        queryParameters: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): String

    suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String> = emptyMap(),
        body: String? = null,
        headers: Map<String, String> = emptyMap(),
    ): String

    suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String> = emptyMap(),
        data: ByteArray,
        headers: Map<String, String> = emptyMap(),
    ): String

    suspend fun serverEvents(
        endPoint: String,
        queryParameters: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): Flow<DServerEvent>
}
