package com.medical.doglyad.ai.module.templateedit
data class TemplateEditErrorState
constructor(
    private val error: Throwable,
) : TemplateEditStateInterface
