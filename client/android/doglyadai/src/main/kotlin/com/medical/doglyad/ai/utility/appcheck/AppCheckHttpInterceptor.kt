package com.medical.doglyad.ai.utility.appcheck

import com.medical.doglyad.ai.network.*
import okhttp3.Request

class AppCheckHttpInterceptor
constructor(
    private val getToken: suspend () -> String,
) : DHttpInterceptorInterface {
    override suspend fun adapt(
        urlRequest: Request,
    ): Request {
        val token = getToken()
        check(
            token.isNotBlank(),
        ) {
            "Firebase App Check returned an empty token"
        }
        return urlRequest
            .newBuilder()
            .header(
                DHttpHeader.firebaseAppCheck,
                token,
            )
            .build()
    }
}
