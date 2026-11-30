package com.medical.doglyad.ai.module.templatelist
data class TemplateListErrorState
constructor(
    private val error: Throwable,
) : TemplateListStateInterface
