package com.medical.doglyad.ai.utility.subscription

import com.medical.doglyad.ai.database.DSecurityDatabaseInterface
import com.medical.doglyad.ai.network.DHttpInterceptorInterface
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request

class BillingHttpInterceptor
constructor(
    baseUrl: String,
    private val baseVersionPrefix: String,
    private val securityDatabase: DSecurityDatabaseInterface,
) : DHttpInterceptorInterface {
    private val baseUrl = baseUrl.toHttpUrl()

    override suspend fun adapt(
        urlRequest: Request,
    ): Request {
        val url = urlRequest.url
        if (
            url.scheme != baseUrl.scheme ||
                url.host != baseUrl.host ||
                url.port != baseUrl.port ||
                !url.encodedPath.startsWith(
                    baseUrl.encodedPath.trimEnd(
                        '/',
                    ) + baseVersionPrefix + "/",
                )
        )
            return urlRequest
        val accessToken = securityDatabase.fetchBillingIdentity()?.accessToken ?: return urlRequest
        return urlRequest
            .newBuilder()
            .header(
                "Authorization",
                "Bearer $accessToken",
            )
            .build()
    }
}
