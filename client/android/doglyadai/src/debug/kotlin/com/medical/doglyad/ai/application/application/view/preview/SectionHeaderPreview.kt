package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 SectionHeaderView LocalizedTitle",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun SectionHeaderPreview01() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            SectionHeaderView(
                fixture.l10n[L10NKey.historyTitle],
            )
        }
    }
}

@Preview(
    name = "02 SectionHeaderView ConfigurationTitle",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun SectionHeaderPreview02() {
    PreviewableModifier { fixture ->
        Box(
            Modifier.padding(
                16.dp,
            ),
        ) {
            SectionHeaderView(
                fixture.examinationType.title,
            )
        }
    }
}
