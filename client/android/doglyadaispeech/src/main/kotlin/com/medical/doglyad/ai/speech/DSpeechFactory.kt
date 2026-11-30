package com.medical.doglyad.ai.speech

import android.content.Context
import java.util.Locale
import kotlinx.coroutines.*

object DSpeechFactory {
    fun isWhisperKitAvailable(): Boolean = DSpeechWhisperKitModel.isSupported()

    suspend fun availableAndroidEngine(
        context: Context,
        locale: Locale,
    ): DSpeechEngine? =
        if (
            DSpeechControllerSpeechRecognizer.isSupported(
                context,
                locale,
            )
        )
            DSpeechEngine.speechRecognizer
        else null

    suspend fun make(
        context: Context,
        engine: DSpeechEngine,
        locale: Locale,
        contextualStrings: List<String>,
        lexiconLocalization: DSpeechLexiconLocalization,
        transcribeAudio: (suspend (ByteArray) -> String)? =
            null,
    ): DSpeechControllerInterface =
        withContext(
            Dispatchers.Main.immediate,
        ) {
            currentCoroutineContext().ensureActive()
            when (engine) {
                DSpeechEngine.whisperKit -> {
                    if (!isWhisperKitAvailable()) throw DSpeechError()
                    DSpeechControllerWhisperKit(
                        context.applicationContext,
                        locale,
                        contextualStrings,
                        lexiconLocalization,
                    )
                }
                DSpeechEngine.tOne -> {
                    if (locale.language != "ru" || transcribeAudio == null) throw DSpeechError()
                    DSpeechControllerTOne(
                        context,
                        locale,
                        transcribeAudio,
                    )
                }
                DSpeechEngine.speechRecognizer -> {
                    if (
                        !DSpeechControllerSpeechRecognizer
                            .isSupported(
                                context,
                                locale,
                            )
                    )
                        throw DSpeechError()
                    currentCoroutineContext().ensureActive()
                    DSpeechControllerSpeechRecognizer(
                        context.applicationContext,
                        locale,
                        contextualStrings,
                        lexiconLocalization,
                    )
                }
            }
        }
}
