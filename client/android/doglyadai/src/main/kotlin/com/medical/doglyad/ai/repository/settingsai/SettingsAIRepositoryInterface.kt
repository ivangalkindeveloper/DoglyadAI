package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*
import kotlinx.serialization.json.*

interface SettingsAIRepositoryInterface {
    suspend fun getSettings(): SettingsAI?

    suspend fun saveSettings(
        settings: SettingsAI,
    )
}
