package com.medical.doglyad.ai.module.worksettings

class WorkSettingsInitialState constructor() : WorkSettingsStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is WorkSettingsInitialState

    override fun hashCode(): Int = javaClass.hashCode()
}
