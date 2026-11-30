package com.medical.doglyad.ai.module.selectneuralmodel

import com.medical.doglyad.ai.domain.UltrasoundExaminationNeuralModel

data class SelectNeuralModelInitialState
constructor(
    override val currentValue: UltrasoundExaminationNeuralModel? =
        null,
) : SelectNeuralModelStateInterface
