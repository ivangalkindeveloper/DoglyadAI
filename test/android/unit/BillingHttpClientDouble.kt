package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.network.*
import kotlinx.coroutines.flow.Flow

class BillingHttpClientDouble constructor() : DHttpClientInterface {
    var requestCount = 0
    var read: suspend (String) -> String = {
        error(
            "Unexpected GET",
        )
    }
    var send: suspend (String, String?) -> String = { _, _ ->
        error(
            "Unexpected POST",
        )
    }

    override fun updateConfiguration(
        timeoutIntervalForRequest: Double,
        timeoutIntervalForResource: Double,
    ) {}

    override suspend fun get(
        endPoint: String,
        queryParameters: Map<String, String>,
        headers: Map<String, String>,
    ): String {
        requestCount++
        return read(
            endPoint,
        )
    }

    override suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String>,
        body: String?,
        headers: Map<String, String>,
    ): String {
        requestCount++
        return send(
            endPoint,
            body,
        )
    }

    override suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String>,
        data: ByteArray,
        headers: Map<String, String>,
    ): String =
        error(
            "Unexpected binary POST",
        )

    override suspend fun serverEvents(
        endPoint: String,
        queryParameters: Map<String, String>,
        headers: Map<String, String>,
    ): Flow<DServerEvent> =
        error(
            "Unexpected SSE",
        )
}
