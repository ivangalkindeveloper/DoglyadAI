package com.medical.doglyad.ai.module.scanspeech

import com.medical.doglyad.ai.domain.UltrasoundExaminationType
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldProposal
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class ScanSpeechArguments
constructor(
    val examinationType: UltrasoundExaminationType,
    val onConfirm:
        ((
            List<DNeuralUltrasoundVoiceFieldProposal>
        ) -> Boolean)?,
) : RouteArgumentsProtocol
