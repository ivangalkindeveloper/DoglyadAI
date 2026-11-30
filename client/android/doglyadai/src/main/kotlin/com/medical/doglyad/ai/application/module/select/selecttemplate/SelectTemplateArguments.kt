package com.medical.doglyad.ai.module.selecttemplate

import com.medical.doglyad.ai.domain.UltrasoundExaminationTemplate
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class SelectTemplateArguments
constructor(
    val templates: List<UltrasoundExaminationTemplate>,
    val currentValue: UltrasoundExaminationTemplate?,
    val onSelected:
        suspend (UltrasoundExaminationTemplate) -> Unit,
) : RouteArgumentsProtocol
