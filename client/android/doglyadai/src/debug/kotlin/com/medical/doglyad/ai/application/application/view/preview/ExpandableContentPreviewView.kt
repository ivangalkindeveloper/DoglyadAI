package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ExpandableContentPreviewFixture

@Composable
fun ExpandableContentPreviewView(
    scenario: ExpandableContentPreviewFixture.Scenario,
) {
    val fixture =
        ExpandableContentPreviewFixture(
            scenario,
        )
    val theme = DTheme.current
    Box(
        Modifier.padding(
            theme.size.s16,
        ),
    ) {
        Box(
            Modifier.width(
                fixture.width.dp,
            ),
        ) {
            DCardBackground(
                theme.size.cardCornerRadius,
                theme.color.grayscaleInput,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier.padding(
                    theme.size.s16,
                ),
            ) {
                ExpandableContentView(
                    fixture.text,
                    theme.color.grayscaleInput,
                    fixture.collapsedLineLimit,
                    onTapContent = null,
                    content = {
                        if (fixture.isMarkdown)
                            DMarkdown(
                                fixture.text,
                            )
                        else
                            DText(
                                fixture.text,
                                theme.typography.textMedium
                                    .copy(
                                        lineHeight = 18.4.sp,
                                    ),
                                theme.color.grayscaleHeader,
                            )
                    },
                )
            }
        }
    }
}
