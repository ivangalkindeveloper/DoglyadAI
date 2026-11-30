package com.medical.doglyad.ai.network

class DHttpError
constructor(
    val status: Int,
    val response: DHttpErrorResponse,
    val retryAfter: String? = null,
) :
    Exception(
        response.code,
    ),
    DHttpErrorInterface
