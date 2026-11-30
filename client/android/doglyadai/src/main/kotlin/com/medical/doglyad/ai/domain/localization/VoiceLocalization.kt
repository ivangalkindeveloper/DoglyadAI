package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundDictationLocalization
import com.medical.doglyad.ai.speech.DSpeechLexiconLocalization
import kotlinx.serialization.Serializable

@Serializable
data class VoiceLocalization
constructor(
    private val code: String,
    val dictation: DNeuralUltrasoundDictationLocalization,
    val speech: DSpeechLexiconLocalization,
)
