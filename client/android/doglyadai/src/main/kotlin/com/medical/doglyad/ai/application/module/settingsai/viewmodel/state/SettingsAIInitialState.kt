package com.medical.doglyad.ai.module.settingsai

class SettingsAIInitialState constructor() : SettingsAIStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is SettingsAIInitialState

    override fun hashCode(): Int = javaClass.hashCode()
}
