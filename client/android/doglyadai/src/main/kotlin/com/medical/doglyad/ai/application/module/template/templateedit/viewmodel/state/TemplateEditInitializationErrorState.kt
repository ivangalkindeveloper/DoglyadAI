package com.medical.doglyad.ai.module.templateedit
data class TemplateEditInitializationErrorState
constructor(
    private val error: Throwable,
) : TemplateEditStateInterface
