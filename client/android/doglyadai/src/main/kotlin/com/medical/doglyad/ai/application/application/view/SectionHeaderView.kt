package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.medical.doglyad.ai.ui.*

@Composable
fun SectionHeaderView(
    title: String,
) {
    val theme = DTheme.current
    Row(
        Modifier.fillMaxWidth()
            .testTag(
                "sectionHeader.$title",
            )
            .padding(
                top = theme.size.s4,
                bottom = theme.size.s8,
            ),
    ) {
        Box {
            DCardBackground(
                theme.size.s48,
                theme.color.grayscaleBackgroundWeak.copy(
                    alpha = .5f,
                ),
                material = DMaterial.ultraThinMaterial,
                modifier = Modifier.matchParentSize(),
            )
            DText(
                title,
                theme.typography.linkXSmall,
                modifier =
                    Modifier.padding(
                        horizontal = theme.size.s12,
                        vertical = theme.size.s8,
                    ),
            )
        }
        Spacer(
            Modifier.weight(
                1f,
            ),
        )
    }
}
