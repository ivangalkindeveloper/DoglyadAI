package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.medical.doglyad.ai.application.view.ExpandableContentView
import com.medical.doglyad.ai.ui.DMarkdown

@Composable
fun ReportDetailExpandableMarkdownView(
    text: String,
    backgroundColor: Color,
    collapsedLineLimit: Int = 3,
    onTapContent: (() -> Unit)? = null,
    isDisabled: Boolean = false,
) {
    ExpandableContentView(
        text,
        backgroundColor,
        collapsedLineLimit,
        onTapContent = onTapContent,
        content = {
            DMarkdown(
                text,
            )
        },
        isDisabled = isDisabled,
    )
}
