package com.medical.doglyad.ai.database

interface DDatabaseSettingsAIInterface {
    suspend fun getSettingsAIData(): String?

    suspend fun setSettingsAIData(
        value: String,
    )
}
