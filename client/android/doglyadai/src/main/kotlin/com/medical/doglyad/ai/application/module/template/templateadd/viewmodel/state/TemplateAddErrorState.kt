package com.medical.doglyad.ai.module.templateadd
data class TemplateAddErrorState
constructor(
    private val error: Throwable,
) : TemplateAddStateInterface
