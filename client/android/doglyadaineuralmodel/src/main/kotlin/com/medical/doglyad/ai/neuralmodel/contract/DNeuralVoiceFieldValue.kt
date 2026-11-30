package com.medical.doglyad.ai.neuralmodel

import java.time.LocalDate

sealed class DNeuralVoiceFieldValue protected constructor() {
    data class Text
    constructor(
        val value: String,
    ) : DNeuralVoiceFieldValue()

    data class Gender
    constructor(
        val value: DNeuralVoiceGender,
    ) : DNeuralVoiceFieldValue()

    data class Date
    constructor(
        val value: LocalDate,
    ) : DNeuralVoiceFieldValue()

    data class Number
    constructor(
        val value: Double,
    ) : DNeuralVoiceFieldValue()

    data class Boolean
    constructor(
        val value: kotlin.Boolean,
    ) : DNeuralVoiceFieldValue()

    companion object
}
