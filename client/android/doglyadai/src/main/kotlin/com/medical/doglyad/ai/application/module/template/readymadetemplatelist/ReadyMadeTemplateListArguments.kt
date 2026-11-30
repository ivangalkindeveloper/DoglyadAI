package com.medical.doglyad.ai.module.readymadetemplatelist

import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class ReadyMadeTemplateListArguments
constructor(
    val onTemplateSelected:
        (UltrasoundExaminationReadyMadeTemplate) -> Unit,
) : RouteArgumentsProtocol
