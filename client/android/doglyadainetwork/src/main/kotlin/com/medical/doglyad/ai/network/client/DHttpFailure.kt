package com.medical.doglyad.ai.network

object DHttpFailure {
    fun statusCode(
        error: Throwable,
    ): Int? = (error as? DHttpError)?.status
}
