package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.utility.mock.ExpandableContentPreviewFixture
import com.medical.doglyad.ai.utility.modifier.PreviewableModifier

@Preview(
    name = "01 ExpandableContentView OneLine",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview01() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .short,
            )
        }
    }
}

@Preview(
    name = "02 ExpandableContentView ThreeLines",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview02() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .threeLines,
            )
        }
    }
}

@Preview(
    name = "03 ExpandableContentView FourLines",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview03() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .fourLines,
            )
        }
    }
}

@Preview(
    name = "04 ExpandableContentView LongTextWide",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview04() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario.long,
            )
        }
    }
}

@Preview(
    name = "05 ExpandableContentView LongTextNarrow",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview05() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .narrow,
            )
        }
    }
}

@Preview(
    name = "06 ExpandableContentView OneLineLimit",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview06() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .singleLineLimit,
            )
        }
    }
}

@Preview(
    name = "07 ExpandableContentView Markdown",
    locale = "ru",
    widthDp = 390,
)
@Composable
fun ExpandableContentPreview07() {
    PreviewableModifier { fixture ->
        Box {
            ExpandableContentPreviewView(
                ExpandableContentPreviewFixture.Scenario
                    .markdown,
            )
        }
    }
}
