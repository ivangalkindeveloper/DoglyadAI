package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.SettingsAI
import com.medical.doglyad.ai.repository.SettingsAIRepositoryInterface

class InitializationSettingsRepositoryDouble
constructor(
    private val delegate: SettingsAIRepositoryInterface,
) : SettingsAIRepositoryInterface {
    var saveCount = 0
    var beforeSave: () -> Unit = {}

    override suspend fun getSettings(): SettingsAI? = delegate.getSettings()

    override suspend fun saveSettings(
        settings: SettingsAI,
    ) {
        saveCount++
        beforeSave()
        delegate.saveSettings(
            settings,
        )
    }
}
