package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class BillingPrice
constructor(
    val amountMinor: Int,
    val oldAmountMinor: Int,
    val currencyIso2Code: String,
)
