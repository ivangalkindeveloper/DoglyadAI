package com.medical.doglyad.ai.network

import java.util.Locale
import okhttp3.Request

class DLocaleInterceptor
constructor(
    private val preferredLanguageIdentifiers: List<String> =
        listOf(
            Locale.getDefault().toLanguageTag(),
        ),
) : DHttpInterceptorInterface {
    override suspend fun adapt(
        urlRequest: Request,
    ): Request =
        urlRequest
            .newBuilder()
            .header(
                DHttpHeader.acceptLanguage,
                preferredLanguageIdentifiers.joinToString(
                    ", ",
                ),
            )
            .build()
}
