package com.medical.doglyad.ai.module.templateedit

import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class TemplateEditArguments
constructor(
    val templateId: String,
    val onTemplatesChanged: (() -> Unit)? = null,
) : RouteArgumentsProtocol
