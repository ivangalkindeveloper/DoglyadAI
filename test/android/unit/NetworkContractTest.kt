package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.network.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class NetworkContractTest constructor() {
    @Test
    fun postKeepsQueryBodyAndHeadersSeparateForBothPayloadKinds() = runBlocking {
        MockWebServer().use { server ->
            val client =
                DHttpClient(
                    baseUrl =
                        server
                            .url(
                                "/",
                            )
                            .toString(),
                )
            server.enqueue(
                MockResponse()
                    .setBody(
                        "{}",
                    ),
            )
            client.post(
                endPoint = "/json",
                queryParameters =
                    mapOf(
                        "locale" to "ru",
                    ),
                body = "{\"value\":7}",
                headers =
                    mapOf(
                        "X-Request-ID" to "json-request",
                    ),
            )
            val jsonRequest = server.takeRequest()
            assertEquals(
                "POST",
                jsonRequest.method,
            )
            assertEquals(
                "/v1/json?locale=ru",
                jsonRequest.path,
            )
            assertEquals(
                "{\"value\":7}",
                jsonRequest.body.readUtf8(),
            )
            assertEquals(
                "json-request",
                jsonRequest.getHeader(
                    "X-Request-ID",
                ),
            )
            assertEquals(
                "application/json",
                jsonRequest.getHeader(
                    "Content-Type",
                ),
            )

            server.enqueue(
                MockResponse()
                    .setBody(
                        "{}",
                    ),
            )
            val audio =
                byteArrayOf(
                    0,
                    127,
                    -128,
                    -1,
                )
            client.post(
                endPoint = "/audio",
                queryParameters =
                    mapOf(
                        "locale" to "ru",
                    ),
                data = audio,
                headers =
                    mapOf(
                        "X-Request-ID" to "audio-request",
                        "content-type" to
                            "application/octet-stream",
                    ),
            )
            val audioRequest = server.takeRequest()
            assertEquals(
                "POST",
                audioRequest.method,
            )
            assertEquals(
                "/v1/audio?locale=ru",
                audioRequest.path,
            )
            assertArrayEquals(
                audio,
                audioRequest.body.readByteArray(),
            )
            assertEquals(
                "audio-request",
                audioRequest.getHeader(
                    "X-Request-ID",
                ),
            )
            assertEquals(
                "application/octet-stream",
                audioRequest.getHeader(
                    "Content-Type",
                ),
            )
            server.enqueue(
                MockResponse()
                    .setBody(
                        "{}",
                    ),
            )
            client.post(
                endPoint = "/raw",
                data =
                    byteArrayOf(
                        123,
                        125,
                    ),
            )
            assertEquals(
                "application/json",
                server
                    .takeRequest()
                    .getHeader(
                        "Content-Type",
                    ),
            )
        }
    }

    @Test
    fun protectedRequestCarriesAppCheckBearerAndLocale() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody(
                        "{}",
                    ),
            )
            val client =
                DHttpClient(
                    baseUrl =
                        server
                            .url(
                                "/",
                            )
                            .toString(),
                    baseVersionPrefix = "/v1",
                    interceptors =
                        listOf(
                            com.medical.doglyad.ai.utility.appcheck
                                .AppCheckHttpInterceptor(
                                    { "app-check" },
                                    ),
                            com.medical.doglyad.ai.utility.subscription
                                .BillingHttpInterceptor(
                                    server
                                        .url(
                                            "/",
                                        )
                                        .toString(),
                                    "/v1",
                                    makeSecurityDatabase(
                                        "owner-secret",
                                    ),
                                ),
                            com.medical.doglyad.ai.network
                                .DLocaleInterceptor(
                                    listOf(
                                        "ru",
                                    ),
                                ),
                        ),
                    json = Json,
                )
            client.get(
                "/application_config",
            )
            val request = server.takeRequest()
            assertEquals(
                "/v1/application_config",
                request.path,
            )
            assertEquals(
                "app-check",
                request.getHeader(
                    "X-Firebase-AppCheck",
                ),
            )
            assertEquals(
                "Bearer owner-secret",
                request.getHeader(
                    "Authorization",
                ),
            )
            assertEquals(
                "ru",
                request.getHeader(
                    "Accept-Language",
                ),
            )
        }
    }

    @Test
    fun sameOriginRegistrationUsesTheExistingOwnerIdentity() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody(
                        "{}",
                    ),
            )
            DHttpClient(
                    baseUrl =
                        server
                            .url(
                                "/",
                            )
                            .toString(),
                    baseVersionPrefix = "/v1",
                    interceptors =
                        listOf(
                            com.medical.doglyad.ai.utility.appcheck
                                .AppCheckHttpInterceptor(
                                    { "app-check" },
                                    ),
                            com.medical.doglyad.ai.utility.subscription
                                .BillingHttpInterceptor(
                                    server
                                        .url(
                                            "/",
                                        )
                                        .toString(),
                                    "/v1",
                                    makeSecurityDatabase(
                                        "owner-secret",
                                    ),
                                ),
                            com.medical.doglyad.ai.network
                                .DLocaleInterceptor(
                                    listOf(
                                        "en",
                                    ),
                                ),
                        ),
                    json = Json,
                )
                .post(
                    endPoint = "/subscriptions/register",
                )
            assertEquals(
                "Bearer owner-secret",
                server
                    .takeRequest()
                    .getHeader(
                        "Authorization",
                    ),
            )
        }
    }

    @Test
    fun applicationErrorRetainsCodeAndRequestId() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setResponseCode(
                        429,
                    )
                    .setHeader(
                        "Retry-After",
                        "5",
                    )
                    .setBody(
                        """{"code":"quotaExceeded","detail":"Quota","requestId":"id"}""",
                    ),
            )
            val error =
                try {
                    DHttpClient(
                            baseUrl =
                                server
                                    .url(
                                        "/",
                                    )
                                    .toString(),
                            baseVersionPrefix = "/v1",
                            interceptors =
                                listOf(
                                    com.medical.doglyad.ai.utility.appcheck
                                        .AppCheckHttpInterceptor(
                                            { "token" },
                                            ),
                                    com.medical.doglyad.ai.utility.subscription
                                        .BillingHttpInterceptor(
                                            server
                                                .url(
                                                    "/",
                                                )
                                                .toString(),
                                            "/v1",
                                            makeSecurityDatabase(),
                                        ),
                                    com.medical.doglyad.ai.network
                                        .DLocaleInterceptor(
                                            listOf(
                                                "ru",
                                            ),
                                        ),
                                ),
                            json = Json,
                        )
                        .get(
                            "/test",
                        )
                    null
                } catch (
                error: DHttpError,
                ) {
                    error
                }
            assertEquals(
                429,
                error?.status,
            )
            assertEquals(
                "quotaExceeded",
                error?.response?.code,
            )
            assertEquals(
                "id",
                error?.response?.requestId,
            )
            assertEquals(
                "5",
                error?.retryAfter,
            )
        }
    }

    @Test
    fun missingAppCheckNeverSendsRequest() = runBlocking {
        MockWebServer().use { server ->
            try {
                DHttpClient(
                        baseUrl =
                            server
                                .url(
                                    "/",
                                )
                                .toString(),
                        baseVersionPrefix = "/v1",
                        interceptors =
                            listOf(
                                com.medical.doglyad.ai.utility.appcheck
                                    .AppCheckHttpInterceptor(
                                        { "" },
                                        ),
                                com.medical.doglyad.ai.utility.subscription
                                    .BillingHttpInterceptor(
                                        server
                                            .url(
                                                "/",
                                            )
                                            .toString(),
                                        "/v1",
                                        makeSecurityDatabase(),
                                    ),
                                com.medical.doglyad.ai.network
                                    .DLocaleInterceptor(
                                        listOf(
                                            "ru",
                                        ),
                                    ),
                            ),
                        json = Json,
                    )
                    .get(
                        "/test",
                    )
                fail()
            } catch (
            _: IllegalStateException,
            ) {}
            assertEquals(
                0,
                server.requestCount,
            )
        }
    }

    @Test
    fun cancellationCancelsPendingHttpCall() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setSocketPolicy(
                        SocketPolicy.NO_RESPONSE,
                    ),
            )
            val job = launch {
                DHttpClient(
                        baseUrl =
                            server
                                .url(
                                    "/",
                                )
                                .toString(),
                        baseVersionPrefix = "/v1",
                        interceptors =
                            listOf(
                                com.medical.doglyad.ai.utility.appcheck
                                    .AppCheckHttpInterceptor(
                                        { "token" },
                                        ),
                                com.medical.doglyad.ai.utility.subscription
                                    .BillingHttpInterceptor(
                                        server
                                            .url(
                                                "/",
                                            )
                                            .toString(),
                                        "/v1",
                                        makeSecurityDatabase(),
                                    ),
                                com.medical.doglyad.ai.network
                                    .DLocaleInterceptor(
                                        listOf(
                                            "ru",
                                        ),
                                    ),
                            ),
                        json = Json,
                    )
                    .get(
                        "/test",
                    )
            }
            delay(
                100,
            )
            job.cancelAndJoin()
            assertTrue(
                job.isCancelled,
            )
        }
    }

    private suspend fun makeSecurityDatabase(
        accessToken: String? = null,
    ): com.medical.doglyad.ai.database.DSecurityDatabase {
        val database =
            com.medical.doglyad.ai.database
                .DSecurityDatabase(
                    MemoryKeyValueStore(),
                )
        if (accessToken != null) {
            database.setBillingIdentity(
                com.medical.doglyad.ai.database
                    .BillingIdentityDB(
                        "owner",
                        accessToken,
                    ),
            )
        }
        return database
    }
}
