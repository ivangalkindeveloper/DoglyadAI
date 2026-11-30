package com.medical.doglyad.ai.module.readymadetemplatelist
data class ReadyMadeTemplateListErrorState
constructor(
    private val error: Throwable,
) : ReadyMadeTemplateListStateInterface
