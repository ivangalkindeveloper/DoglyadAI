package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.speech.DSpeechEngine
import kotlinx.serialization.Serializable

@Serializable
enum class TranscriberType {
    speechRecognizer,
    whisperKit,
    tOne;

    val titleKey: L10NKey
        get() =
            when (this) {
                speechRecognizer -> L10NKey.selectTranscriberSpeechRecognizerTitle
                whisperKit -> L10NKey.selectTranscriberWhisperKitTitle
                tOne -> L10NKey.selectTranscriberTOneTitle
            }

    val descriptionKey: L10NKey
        get() =
            when (this) {
                speechRecognizer -> L10NKey.selectTranscriberSpeechRecognizerDescription
                whisperKit -> L10NKey.selectTranscriberWhisperKitDescription
                tOne -> L10NKey.selectTranscriberTOneDescription
            }

    val speechEngine: DSpeechEngine
        get() =
            when (this) {
                speechRecognizer -> DSpeechEngine.speechRecognizer
                whisperKit -> DSpeechEngine.whisperKit
                tOne -> DSpeechEngine.tOne
            }
}
