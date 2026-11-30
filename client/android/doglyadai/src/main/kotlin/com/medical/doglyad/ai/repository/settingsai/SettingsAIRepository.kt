package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.SettingsAIDB
import com.medical.doglyad.ai.domain.SettingsAI
import kotlinx.serialization.json.Json

class SettingsAIRepository
constructor(
    private val database:
        com.medical.doglyad.ai.database.DDatabaseSettingsAIInterface,
    private val json: Json,
) : SettingsAIRepositoryInterface {
    override suspend fun getSettings(): SettingsAI? {
        val raw = database.getSettingsAIData() ?: return null
        return SettingsAI.fromDB(
            json.decodeFromString<SettingsAIDB>(
                raw,
            ),
        )
    }

    override suspend fun saveSettings(
        settings: SettingsAI,
    ) =
        database.setSettingsAIData(
            json.encodeToString(
                settings.toDB(),
            ),
        )
}
