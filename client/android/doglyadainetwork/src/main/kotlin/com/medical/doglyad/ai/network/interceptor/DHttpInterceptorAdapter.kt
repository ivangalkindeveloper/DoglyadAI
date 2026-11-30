package com.medical.doglyad.ai.network

import okhttp3.Request

internal class DHttpInterceptorAdapter
constructor(
    private val interceptors: List<DHttpInterceptorInterface>,
) {
    suspend fun adapt(
        urlRequest: Request,
    ): Request {
        var adapted = urlRequest
        for (interceptor in interceptors) adapted =
            interceptor.adapt(
                adapted,
            )
        return adapted
    }
}
