package com.medical.doglyad.ai.neuralmodel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class DNeuralUltrasoundModelGeminiNano
constructor(
    private val generator:
        DNeuralUltrasoundProposalGeneratorInterface,
) : DNeuralUltrasoundModelInterface {
    constructor(
        proposalPrompt: String,
        parameters: DNeuralGenerationParameters,
    ) : this(
        DNeuralUltrasoundGeminiNanoProposalGenerator(
            proposalPrompt,
            parameters,
        ),
    )

    override suspend fun prewarm() {
        generator.prewarm()
    }

    override suspend fun parseProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal {
        currentCoroutineContext().ensureActive()
        val processor =
            DNeuralUltrasoundProposalProcessor(
                request,
            )
        try {
            val generated =
                generator.generateProposals(
                    request,
                )
            currentCoroutineContext().ensureActive()
            return processor.process(
                generated,
                DNeuralDictationProposalSource.localModel,
            )
        } catch (
        error: CancellationException,
        ) {
            throw error
        } catch (
        error: Exception,
        ) {
            currentCoroutineContext().ensureActive()
            val deterministic = processor.deterministic
            if (deterministic.proposals.isEmpty()) throw error
            return deterministic
        }
    }
}
