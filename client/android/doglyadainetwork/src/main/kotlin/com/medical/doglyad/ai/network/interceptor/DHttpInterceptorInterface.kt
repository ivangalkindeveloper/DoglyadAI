package com.medical.doglyad.ai.network

import okhttp3.Request

fun interface DHttpInterceptorInterface {
    suspend fun adapt(
        urlRequest: Request,
    ): Request
}
