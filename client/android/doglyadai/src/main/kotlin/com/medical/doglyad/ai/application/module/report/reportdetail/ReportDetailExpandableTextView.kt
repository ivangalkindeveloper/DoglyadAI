package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.medical.doglyad.ai.application.view.ExpandableContentView
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportDetailExpandableTextView(
    text: String,
    backgroundColor: Color,
    collapsedLineLimit: Int = 3,
) {
    ExpandableContentView(
        text,
        backgroundColor,
        collapsedLineLimit,
        collapsedFontSize = 14f,
        collapsedLineSpacing = 0f,
        onTapContent = null,
        content = {
            DText(
                text,
                font = DTheme.current.typography.textSmall,
            )
        },
    )
}
