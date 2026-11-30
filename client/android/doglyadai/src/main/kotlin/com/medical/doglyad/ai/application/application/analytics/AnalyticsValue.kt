package com.medical.doglyad.ai.application.analytics

sealed class AnalyticsValue private constructor() {
    data class Bool
    constructor(
        val value: Boolean,
    ) : AnalyticsValue()

    data class Double
    constructor(
        val value: kotlin.Double,
    ) : AnalyticsValue()

    data class Int
    constructor(
        val value: kotlin.Int,
    ) : AnalyticsValue()

    data class String
    constructor(
        val value: kotlin.String,
    ) : AnalyticsValue()

    val firebaseValue: Any
        get() =
            when (this) {
                is Bool -> if (value) 1L else 0L
                is Double -> value
                is Int -> value.toLong()
                is String -> value
            }
}
