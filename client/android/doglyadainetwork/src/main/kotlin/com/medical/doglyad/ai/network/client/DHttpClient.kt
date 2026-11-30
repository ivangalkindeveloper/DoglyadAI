package com.medical.doglyad.ai.network

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.*
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class DHttpClient
constructor(
    private val baseUrl: String,
    private val baseVersionPrefix: String = "/v1",
    private val interceptors: List<DHttpInterceptorInterface> =
        emptyList(),
    private val json: Json = Json {
        ignoreUnknownKeys = true
    },
    private var client: OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(
                30,
                TimeUnit.SECONDS,
            )
            .readTimeout(
                300,
                TimeUnit.SECONDS,
            )
            .callTimeout(
                300,
                TimeUnit.SECONDS,
            )
            .followRedirects(
                false,
            )
            .build(),
) : DHttpClientInterface {
    override fun updateConfiguration(
        timeoutIntervalForRequest: Double,
        timeoutIntervalForResource: Double,
    ) {
        require(
            timeoutIntervalForRequest > 0 &&
                timeoutIntervalForResource > 0,
        )
        client =
            client
                .newBuilder()
                .readTimeout(
                    (timeoutIntervalForRequest * 1000)
                        .toLong(),
                    TimeUnit.MILLISECONDS,
                )
                .callTimeout(
                    (timeoutIntervalForResource * 1000)
                        .toLong(),
                    TimeUnit.MILLISECONDS,
                )
                .build()
    }

    override suspend fun get(
        endPoint: String,
        queryParameters: Map<String, String>,
        headers: Map<String, String>,
    ): String =
        execute(
            buildRequest(
                "GET",
                endPoint,
                null,
                "application/json",
                queryParameters,
                headers,
            ),
        )

    override suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String>,
        body: String?,
        headers: Map<String, String>,
    ): String =
        execute(
            buildRequest(
                "POST",
                endPoint,
                body?.toByteArray(),
                "application/json",
                queryParameters,
                headers,
            ),
        )

    override suspend fun post(
        endPoint: String,
        queryParameters: Map<String, String>,
        data: ByteArray,
        headers: Map<String, String>,
    ): String =
        execute(
            buildRequest(
                "POST",
                endPoint,
                data,
                "application/json",
                queryParameters,
                headers,
            ),
        )

    override suspend fun serverEvents(
        endPoint: String,
        queryParameters: Map<String, String>,
        headers: Map<String, String>,
    ): Flow<DServerEvent> {
        val request =
            buildRequest(
                    "GET",
                    endPoint,
                    null,
                    "application/json",
                    queryParameters,
                    headers,
                )
                .newBuilder()
                .header(
                    "Accept",
                    "text/event-stream",
                )
                .build()
        return callbackFlow {
            val call =
                client
                    .newBuilder()
                    .readTimeout(
                        30,
                        TimeUnit.SECONDS,
                    )
                    .build()
                    .newCall(
                        request,
                    )
            call.enqueue(
                object : Callback {
                    override fun onFailure(
                        call: Call,
                        error: IOException,
                    ) {
                        close(
                            error,
                        )
                    }

                    override fun onResponse(
                        call: Call,
                        response: Response,
                    ) {
                        response.use {
                            try {
                                if (!it.isSuccessful)
                                    throw responseError(
                                        it,
                                    )
                                val decoder = DServerEventDecoder()
                                val source =
                                    checkNotNull(
                                            it.body,
                                        )
                                        .source()
                                val chunk =
                                    ByteArray(
                                        8192,
                                    )
                                while (!call.isCanceled()) {
                                    val count =
                                        source.read(
                                            chunk,
                                        )
                                    if (count == -1) break
                                    for (event in
                                        decoder.append(
                                            chunk.copyOf(
                                                count,
                                            ),
                                        )) {
                                        if (
                                            trySend(
                                                    event,
                                                )
                                                .isFailure
                                        )
                                            throw IOException(
                                                "SSE consumer is unavailable",
                                            )
                                    }
                                }
                                decoder.finish()
                                close()
                            } catch (
                            error: Exception,
                            ) {
                                close(
                                    error,
                                )
                            }
                        }
                    }
                },
            )
            awaitClose { call.cancel() }
        }
    }

    private suspend fun buildRequest(
        method: String,
        endpoint: String,
        body: ByteArray?,
        contentType: String,
        query: Map<String, String>,
        headers: Map<String, String>,
    ): Request {
        val requestContentType =
            headers.entries
                .firstOrNull {
                    it.key.equals(
                        "Content-Type",
                        ignoreCase = true,
                    )
                }
                ?.value ?: contentType
        require(
            endpoint.startsWith(
                "/",
            ) &&
                !endpoint.startsWith(
                    "//",
                ) &&
                !endpoint.contains(
                    "..",
                ),
        )
        val url =
            (baseUrl.trimEnd(
                    '/',
                ) + baseVersionPrefix + endpoint)
                .toHttpUrl()
                .newBuilder()
                .apply {
                    query.toSortedMap().forEach { (key, value) ->
                        addQueryParameter(
                            key,
                            value,
                        )
                    }
                }
                .build()
        val request =
            Request.Builder()
                .url(
                    url,
                )
                .apply {
                    headers.forEach { (name, value) ->
                        header(
                            name,
                            value,
                        )
                    }
                    method(
                        method,
                        if (method == "GET") null
                        else
                            (body
                                    ?: ByteArray(
                                        0,
                                    ))
                                .toRequestBody(
                                    requestContentType
                                        .toMediaType(),
                                ),
                    )
                }
                .build()
        return DHttpInterceptorAdapter(
                interceptors,
            )
            .adapt(
                request,
            )
    }

    private suspend fun execute(
        request: Request,
    ): String = suspendCancellableCoroutine { continuation ->
        val call =
            client.newCall(
                request,
            )
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(
            object : Callback {
                override fun onFailure(
                    call: Call,
                    error: IOException,
                ) {
                    if (continuation.isActive)
                        continuation.resumeWithException(
                            error,
                        )
                }

                override fun onResponse(
                    call: Call,
                    response: Response,
                ) {
                    response.use {
                        try {
                            if (!it.isSuccessful)
                                throw responseError(
                                    it,
                                )
                            val text =
                                checkNotNull(
                                        it.body,
                                    )
                                    .string()
                            if (continuation.isActive)
                                continuation.resume(
                                    text,
                                )
                        } catch (
                        error: Exception,
                        ) {
                            if (continuation.isActive)
                                continuation
                                    .resumeWithException(
                                        error,
                                    )
                        }
                    }
                }
            },
        )
    }

    private fun responseError(
        response: Response,
    ): DHttpError {
        val body = response.body?.string().orEmpty()
        val error =
            runCatching {
                    json.decodeFromString<
                        DHttpErrorResponse
                    >(
                        body,
                    )
                }
                .getOrElse {
                    DHttpErrorResponse(
                        "httpError",
                        "",
                        response.header(
                            "X-Request-ID",
                        ),
                    )
                }
        return DHttpError(
            response.code,
            error,
            response.header(
                "Retry-After",
            ),
        )
    }
}
