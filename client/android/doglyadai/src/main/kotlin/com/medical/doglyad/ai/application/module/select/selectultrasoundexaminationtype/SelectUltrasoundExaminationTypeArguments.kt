package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import com.medical.doglyad.ai.domain.UltrasoundExaminationType
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class SelectUltrasoundExaminationTypeArguments
constructor(
    val currentValue: UltrasoundExaminationType? = null,
    val onSelected:
        suspend (UltrasoundExaminationType) -> Unit,
) : RouteArgumentsProtocol
