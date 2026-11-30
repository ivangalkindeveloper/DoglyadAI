package com.medical.doglyad.ai.module.requestlimitexceeded

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 RequestLimitExceededDefaultState DailyLimitReached",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun RequestLimitExceededPreview01() =
    RequestLimitExceededPreviewView(
        RequestLimitExceededDefaultState(),
    )
