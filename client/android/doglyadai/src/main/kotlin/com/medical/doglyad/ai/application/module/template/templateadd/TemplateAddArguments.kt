package com.medical.doglyad.ai.module.templateadd

import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class TemplateAddArguments
constructor(
    val onTemplatesChanged: (() -> Unit)? = null,
    val onAddSuccess: (suspend (UltrasoundExaminationTemplate) -> Unit)? =
        null,
) : RouteArgumentsProtocol
