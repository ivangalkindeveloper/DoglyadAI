package com.medical.doglyad.ai.module.worksettings

data class WorkSettingsErrorState
constructor(
    private val error: Throwable,
) : WorkSettingsStateInterface
