package com.medical.doglyad.ai.module.selecttranscriptparser

data class SelectTranscriptParserDefaultState
constructor(
    override val isGeminiNanoAvailable: Boolean = false,
) : SelectTranscriptParserStateInterface
