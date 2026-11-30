package com.medical.doglyad.ai.neuralmodel

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class DNeuralUltrasoundModelServer
constructor(
    private val parseTranscript:
        suspend (
            String, String, String,
        ) -> DNeuralUltrasoundVoiceFormParseResponseDTO,
) : DNeuralUltrasoundModelInterface {
    override suspend fun prewarm() {}

    override suspend fun parseProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal {
        currentCoroutineContext().ensureActive()
        val selectedNeuralModelId =
            request.selectedNeuralModelId ?: throw DNeuralModelError.unavailable
        val response =
            parseTranscript(
                selectedNeuralModelId,
                request.examinationTypeId,
                request.text,
            )
        currentCoroutineContext().ensureActive()
        return process(
            response,
            request,
        )
    }

    companion object {
        fun process(
            response:
                DNeuralUltrasoundVoiceFormParseResponseDTO,
            request: DNeuralUltrasoundDictationParseRequest,
        ): DNeuralUltrasoundDictationProposal =
            DNeuralUltrasoundProposalProcessor(
                    request,
                )
                .process(
                    DNeuralUltrasoundProposalGenerationResponse(
                        response,
                    ),
                    DNeuralDictationProposalSource
                        .serverModel,
                )
    }
}
