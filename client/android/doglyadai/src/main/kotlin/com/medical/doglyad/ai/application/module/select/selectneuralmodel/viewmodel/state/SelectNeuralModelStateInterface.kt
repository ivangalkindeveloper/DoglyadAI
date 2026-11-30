package com.medical.doglyad.ai.module.selectneuralmodel

import com.medical.doglyad.ai.domain.UltrasoundExaminationNeuralModel

sealed interface SelectNeuralModelStateInterface {
    val currentValue: UltrasoundExaminationNeuralModel?
}
