package com.medical.doglyad.ai.module.templatedelete

import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class TemplateDeleteArguments
constructor(
    val onConfirm: () -> Unit,
) : RouteArgumentsProtocol
