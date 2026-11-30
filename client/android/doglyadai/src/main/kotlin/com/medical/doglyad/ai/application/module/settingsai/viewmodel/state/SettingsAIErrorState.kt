package com.medical.doglyad.ai.module.settingsai

data class SettingsAIErrorState
constructor(
    private val error: Throwable,
) : SettingsAIStateInterface
