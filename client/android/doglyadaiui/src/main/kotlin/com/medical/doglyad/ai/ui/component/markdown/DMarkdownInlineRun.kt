package com.medical.doglyad.ai.ui

internal sealed class DMarkdownInlineRun private constructor() {
    data class Text
    constructor(
        val inlines:
            List<DStreamingMarkdownBlock.Content.Inline>,
    ) : DMarkdownInlineRun()

    data class Image
    constructor(
        val source: String,
        val alternative: String,
        val link: String?,
    ) : DMarkdownInlineRun()
}
