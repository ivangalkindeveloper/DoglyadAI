package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.medical.doglyad.ai.neuralmodel.*

@Serializable
data class LocaleConfig constructor(
    val defaultCode: String,
    val codes: List<String>,
)
