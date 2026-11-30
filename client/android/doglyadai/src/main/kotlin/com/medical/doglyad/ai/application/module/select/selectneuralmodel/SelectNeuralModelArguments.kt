package com.medical.doglyad.ai.module.selectneuralmodel

import com.medical.doglyad.ai.domain.UltrasoundExaminationNeuralModel
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class SelectNeuralModelArguments
constructor(
    val currentValue: UltrasoundExaminationNeuralModel?,
    val onSelected:
        suspend (UltrasoundExaminationNeuralModel) -> Unit,
) : RouteArgumentsProtocol
