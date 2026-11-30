package com.medical.doglyad.ai.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.*

object DStreamingMarkdownTextRenderer {
    fun text(
        block: DStreamingMarkdownBlock,
        date: Double,
        color: DColor,
        textColor: Color?,
        textStyle: TextStyle? = null,
    ): AnnotatedString {
        val result = AnnotatedString.Builder()
        block.content.inlines.forEach { inline ->
            val start = result.length
            result.append(
                inline.text,
            )
            val end = result.length
            val style =
                DMarkdownThemeFactory.make(
                    block.content.kind,
                    inline.style,
                    inline.link,
                    color,
                    textColor,
                    textStyle,
                )
            result.addStyle(
                style,
                start,
                end,
            )
            inline.link?.let { link ->
                result.addLink(
                    LinkAnnotation.Url(
                        link,
                    ),
                    start,
                    end,
                )
            }
            block.reveals.forEach { reveal ->
                val lower =
                    maxOf(
                        start,
                        reveal.range.first,
                    )
                val upper =
                    minOf(
                        end,
                        reveal.range.last + 1,
                    )
                val opacity =
                    reveal
                        .opacity(
                            date,
                        )
                        .toFloat()
                if (lower < upper && opacity < 1f)
                    result.addStyle(
                        SpanStyle(
                            color =
                                style.color.copy(
                                    alpha =
                                        style.color.alpha *
                                            opacity,
                                ),
                            background =
                                if (style.background.isSpecified)
                                    style.background.copy(
                                        alpha =
                                            style.background.alpha *
                                                opacity,
                                    )
                                else Color.Unspecified,
                        ),
                        lower,
                        upper,
                    )
            }
        }
        return result.toAnnotatedString()
    }
}
