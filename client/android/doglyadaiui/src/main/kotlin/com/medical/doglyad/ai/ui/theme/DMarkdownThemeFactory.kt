package com.medical.doglyad.ai.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

object DMarkdownThemeFactory {
    fun make(
        kind: DStreamingMarkdownBlock.Content.Kind,
        style: DStreamingMarkdownBlock.Content.Inline.Style,
        link: String?,
        color: DColor,
        textColor: Color?,
        textStyle: TextStyle? = null,
    ): SpanStyle {
        val primary = textColor ?: color.grayscaleHeader
        var family = textStyle?.fontFamily ?: DFontFamily.MontserratRegular.fontFamily
        var size = textStyle?.fontSize?.takeIf { it.isSpecified }?.value ?: 16f
        var foreground = primary
        when (kind) {
            is DStreamingMarkdownBlock.Content.Kind.Heading -> {
                size =
                    mapOf(
                        1 to 24f,
                        2 to 20f,
                        3 to 17f,
                        4 to 14f,
                        5 to 13f,
                        6 to 13f,
                    )[kind.level] ?: 16f
                family =
                    when {
                        kind.level <= 2 -> DFontFamily.MontserratBold.fontFamily
                        kind.level == 6 -> DFontFamily.MontserratMedium.fontFamily
                        else -> DFontFamily.MontserratSemiBold.fontFamily
                    }
                if (kind.level == 6)
                    foreground =
                        if (textColor == null) color.grayscaleLabel
                        else
                            primary.copy(
                                alpha = primary.alpha * .82f,
                            )
            }
            DStreamingMarkdownBlock.Content.Kind.Paragraph,
            DStreamingMarkdownBlock.Content.Kind.Fallback -> Unit
        }
        if (DStreamingMarkdownBlock.Content.Inline.Style.strong in style) {
            family = DFontFamily.MontserratSemiBold.fontFamily
            size = 14f
        }
        if (DStreamingMarkdownBlock.Content.Inline.Style.emphasis in style) size = 14f
        if (link != null) {
            family = DFontFamily.MontserratSemiBold.fontFamily
            size = 16f
        }
        val isCode = DStreamingMarkdownBlock.Content.Inline.Style.code in style
        val isStrike = DStreamingMarkdownBlock.Content.Inline.Style.strikethrough in style
        if (isStrike) foreground = color.grayscalePlacehold
        if (link != null) foreground = color.primaryDefaultWeak
        return SpanStyle(
            color = foreground,
            fontFamily =
                if (isCode) FontFamily.Monospace else family,
            fontSize =
                (if (isCode) size * .92f else size).sp,
            fontStyle =
                if (DStreamingMarkdownBlock.Content.Inline.Style.emphasis in style) FontStyle.Italic
                else
                    textStyle?.fontStyle ?: FontStyle.Normal,
            textDecoration =
                if (isStrike) TextDecoration.LineThrough
                else TextDecoration.None,
            background =
                if (isCode)
                    color.primaryDefaultStrong.copy(
                        alpha = .14f,
                    )
                else Color.Unspecified,
        )
    }
}
