package com.medical.doglyad.ai.neuralmodel

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

class DNeuralUltrasoundGeminiNanoModelProvider
constructor(
    private val proposalPrompt: String,
    private val parameters: DNeuralGenerationParameters,
) : DNeuralUltrasoundGeminiNanoModelProviderInterface {
    override suspend fun isAvailable(): Boolean {
        if (proposalPrompt.isBlank()) return false
        currentCoroutineContext().ensureActive()
        val model = Generation.getClient()
        return try {

            model.checkStatus() == FeatureStatus.AVAILABLE &&
                model.isStructuredOutputFeatureAvailable()
        } catch (
        error: CancellationException,
        ) {
            throw error
        } catch (
        _: GenAiException,
        ) {
            false
        } finally {
            model.close()
        }
    }

    override fun makeModel(): DNeuralUltrasoundModelInterface =
        DNeuralUltrasoundModelGeminiNano(
            proposalPrompt,
            parameters,
        )
}
