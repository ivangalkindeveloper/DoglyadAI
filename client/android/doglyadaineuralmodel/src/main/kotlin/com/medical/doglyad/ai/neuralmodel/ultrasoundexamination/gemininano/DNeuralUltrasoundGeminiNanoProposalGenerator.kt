package com.medical.doglyad.ai.neuralmodel

import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.*

class DNeuralUltrasoundGeminiNanoProposalGenerator
constructor(
    private val proposalPrompt: String,
    private val parameters: DNeuralGenerationParameters,
) : DNeuralUltrasoundProposalGeneratorInterface {
    override suspend fun prewarm() {
        currentCoroutineContext().ensureActive()
        val model = Generation.getClient()
        try {
            model.warmup()
        } finally {
            model.close()
        }
    }

    override suspend fun generateProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundProposalGenerationResponse {
        if (proposalPrompt.isBlank()) throw DNeuralModelError.proposalPromptUnavailable
        currentCoroutineContext().ensureActive()
        val model = Generation.getClient()
        try {
            val schema = buildJsonObject {
                put(
                    "type",
                    "object",
                )
                putJsonObject(
                    "properties",
                ) {
                    put(
                        "proposals",
                        DNeuralUltrasoundGeminiNanoProposalItem
                            .arraySchema(
                                request.localization.schema,
                            ),
                    )
                }
                putJsonArray(
                    "required",
                ) {
                    add(
                        "proposals",
                    )
                }
            }

            val prompt =
                proposalPrompt +
                    "\n<schema>" +
                    schema.toString() +
                    "</schema>\n" +
                    DNeuralUltrasoundProposalGenerationConfig
                        .userPrompt(
                            request,
                        )
            val baseRequest =
                generateContentRequest(
                    TextPart(
                        prompt,
                    ),
                ) {
                    temperature = parameters.temperature.toFloat()
                    candidateCount = 1
                    maxOutputTokens = parameters.maxTokens
                }
            val typedRequest =
                generateTypedContentRequest(
                    baseRequest,
                    DNeuralUltrasoundGeminiNanoProposalResponse::class,
                    false,
                )
            val tokenCount =
                model
                    .countTokens(
                        typedRequest,
                    )
                    .totalTokens
            if (
                tokenCount.toLong() + parameters.maxTokens >
                    minOf(
                        parameters.maxContextTokens,
                        model.getTokenLimit(),
                    )
            ) {
                throw GenAiException(
                    "Dictation exceeds the local model context",
                    null,
                    GenAiException.ErrorCode
                        .REQUEST_TOO_LARGE,
                )
            }
            currentCoroutineContext().ensureActive()
            val candidate =
                model
                    .generateContent(
                        typedRequest,
                    )
                    .candidates
                    .firstOrNull()
            currentCoroutineContext().ensureActive()
            if (
                candidate?.finishReason != TypedCandidate.TypedFinishReason.STOP ||
                    candidate.response == null
            ) {
                throw GenAiException(
                    "Incomplete structured dictation response",
                    null,
                    GenAiException.ErrorCode
                        .STRUCTURED_OUTPUT_RESPONSE_ERROR,
                )
            }
            return DNeuralUltrasoundProposalGenerationResponse
                .fromGeminiNano(
                    checkNotNull(
                            candidate.response,
                        )
                        .proposals,
                )
        } finally {
            model.close()
        }
    }
}
