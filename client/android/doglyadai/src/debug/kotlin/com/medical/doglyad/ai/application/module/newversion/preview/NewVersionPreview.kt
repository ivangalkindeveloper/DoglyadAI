package com.medical.doglyad.ai.module.newversion

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.utility.store.StoreType

@Preview(
    name = "01 NewVersionDefaultState MandatoryUpdate",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun NewVersionPreview01() =
    NewVersionPreviewView(
        NewVersionDefaultState(
            StoreType.ruStore,
        ),
    )

@Preview(
    name = "02 NewVersionDefaultState UnknownStore",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun NewVersionPreview02() =
    NewVersionPreviewView(
        NewVersionDefaultState(
            null,
        ),
    )
