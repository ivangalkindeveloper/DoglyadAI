package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.SettingsAIDB
import kotlinx.serialization.Serializable

@Serializable
data class SettingsAI
constructor(
    val transcriberType: TranscriberType =
        TranscriberType.speechRecognizer,
    val transcriptParserType: TranscriptParserType =
        TranscriptParserType.server,
    val selectedNeuralModelId: String? = null,
    val isMarkdown: Boolean,
    val temperature: Double? = null,
    val maxTokens: Int? = null,
) {
    fun toDB(): SettingsAIDB =
        SettingsAIDB(
            transcriberType.name,
            transcriptParserType.name,
            selectedNeuralModelId,
            isMarkdown,
            temperature,
            maxTokens,
        )

    companion object {
        fun fromDB(
            db: SettingsAIDB,
        ): SettingsAI =
            SettingsAI(
                TranscriberType.entries.firstOrNull { it.name == db.transcriberType?.trim() }
                    ?: TranscriberType.speechRecognizer,
                TranscriptParserType.entries.firstOrNull {
                    it.name == db.transcriptParserType?.trim()
                } ?: TranscriptParserType.server,
                db.selectedNeuralModelId,
                db.isMarkdown,
                db.temperature,
                db.maxTokens,
            )
    }
}
