package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.application.l10n.L10NKey
import kotlinx.serialization.Serializable

@Serializable
enum class TranscriptParserType {
    geminiNano,
    server;

    val titleKey: L10NKey
        get() =
            when (this) {
                geminiNano -> L10NKey.selectTranscriptParserGeminiNanoTitle
                server -> L10NKey.selectTranscriptParserServerTitle
            }

    val descriptionKey: L10NKey
        get() =
            when (this) {
                geminiNano -> L10NKey.selectTranscriptParserGeminiNanoDescription
                server -> L10NKey.selectTranscriptParserServerDescription
            }
}
