package com.medical.doglyad.ai.ui

data class DStreamingMarkdownBlock
constructor(
    val id: String,
    val content: Content,
    val reveals: List<Reveal>,
) {
    data class Content
    constructor(
        val kind: Kind,
        val markdown: String,
        val inlines: List<Inline>,
        val indent: Int = 0,
        val marker: String? = null,
        val topMargin: Double = 0.0,
        val bottomMargin: Double = 16.0,
    ) {
        val text: String
            get() =
                inlines.joinToString(
                    "",
                ) {
                    it.text
                }

        sealed class Kind private constructor() {
            data object Paragraph : Kind()

            data class Heading
            constructor(
                val level: Int,
            ) : Kind()

            data object Fallback : Kind()
        }

        data class Inline
        constructor(
            val text: String,
            val style: Style,
            val link: String?,
        ) {
            @JvmInline
            value class Style
            constructor(
                private val rawValue: Int,
            ) {
                operator fun contains(
                    other: Style,
                ): Boolean = rawValue and other.rawValue != 0

                fun union(
                    other: Style,
                ): Style =
                    Style(
                        rawValue or other.rawValue,
                    )

                companion object {
                    val strong =
                        Style(
                            1,
                        )
                    val emphasis =
                        Style(
                            2,
                        )
                    val code =
                        Style(
                            4,
                        )
                    val strikethrough =
                        Style(
                            8,
                        )
                }
            }
        }
    }

    data class Reveal
    constructor(
        val range: IntRange,
        val date: Double,
    ) {
        fun opacity(
            date: Double,
        ): Double =
            ((date - this.date) / duration).coerceIn(
                0.0,
                1.0,
            )

        companion object {
            const val duration = 0.15
        }
    }
}
