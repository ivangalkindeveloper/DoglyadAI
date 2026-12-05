package com.medical.doglyad.ai.network

import okhttp3.Request

class DAppVersionInterceptor
constructor(
    private val version: String,
) : DHttpInterceptorInterface {
    override suspend fun adapt(
        urlRequest: Request,
    ): Request =
        urlRequest
            .newBuilder()
            .header(
                DHttpHeader.appPlatform,
                "android",
            )
            .header(
                DHttpHeader.appVersion,
                version,
            )
            .build()
}
