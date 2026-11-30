package com.medical.doglyad.ai.neuralmodel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DNeuralUltrasoundModelFactory
constructor(
    private val geminiNanoProvider:
        DNeuralUltrasoundGeminiNanoModelProviderInterface,
    private val serverModel: DNeuralUltrasoundModelInterface,
) {
    private var geminiNanoModel: DNeuralUltrasoundModelInterface? = null
    private val lock = Mutex()

    constructor(
        proposalPrompt: String,
        parameters: DNeuralGenerationParameters,
        parseTranscript:
            suspend (
                String, String, String,
            ) -> DNeuralUltrasoundVoiceFormParseResponseDTO,
    ) : this(
        DNeuralUltrasoundGeminiNanoModelProvider(
            proposalPrompt,
            parameters,
        ),
        DNeuralUltrasoundModelServer(
            parseTranscript,
        ),
    )

    suspend fun isGeminiNanoAvailable(): Boolean = geminiNanoProvider.isAvailable()

    suspend fun model(
        isGeminiNano: Boolean,
    ): DNeuralUltrasoundModelInterface =
        lock.withLock {
            if (!isGeminiNano) {
                geminiNanoModel = null
                return@withLock serverModel
            }
            if (!geminiNanoProvider.isAvailable()) {
                geminiNanoModel = null
                throw DNeuralModelError.unavailable
            }
            currentCoroutineContext().ensureActive()
            geminiNanoModel ?: geminiNanoProvider.makeModel().also { geminiNanoModel = it }
        }

    suspend fun prewarm(
        isGeminiNano: Boolean,
    ) {
        try {
            model(
                    isGeminiNano,
                )
                .prewarm()
        } catch (
        error: CancellationException,
        ) {
            throw error
        } catch (
        _: Exception,
        ) {}
    }

    suspend fun unload() {
        lock.withLock { geminiNanoModel = null }
    }
}
