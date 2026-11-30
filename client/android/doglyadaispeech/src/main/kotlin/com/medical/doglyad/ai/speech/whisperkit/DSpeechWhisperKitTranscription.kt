package com.medical.doglyad.ai.speech

class DSpeechWhisperKitTranscription constructor() {
    private val segments = mutableListOf<String>()

    val rawText: String
        get() =
            segments.joinToString(
                " ",
            )

    fun append(
        text: String,
    ) {
        val segment =
            text
                .replace(
                    Regex(
                        "<\\|[^|]*\\|>",
                    ),
                    "",
                )
                .trim()
        if (segment.isNotEmpty())
            segments.add(
                segment,
            )
    }

    fun clear() = segments.clear()
}
