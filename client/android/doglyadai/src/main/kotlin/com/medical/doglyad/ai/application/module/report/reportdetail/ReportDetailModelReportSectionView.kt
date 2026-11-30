package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.ui.*

@Composable
fun ReportDetailModelReportSectionView(
    title: String,
    text: String,
    collapsedLineLimit: Int,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        DText(
            title,
            font = theme.typography.linkSmall,
            color = theme.color.grayscalePlacehold,
        )
        ReportDetailExpandableMarkdownView(
            text,
            theme.color.grayscaleBackground,
            collapsedLineLimit,
            isDisabled = isDisabled,
        )
    }
}
