package com.medical.doglyad.ai.module.legalupdate

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name =
        "01 LegalUpdateAwaitingAcceptanceState ConsentNotSelected",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun LegalUpdatePreview01() =
    LegalUpdatePreviewView(
        LegalUpdateAwaitingAcceptanceState(),
        isLegalAccepted = false,
    )

@Preview(
    name =
        "02 LegalUpdateAwaitingAcceptanceState ConsentSelected",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun LegalUpdatePreview02() =
    LegalUpdatePreviewView(
        LegalUpdateAwaitingAcceptanceState(),
        isLegalAccepted = true,
    )

@Preview(
    name = "03 LegalUpdateErrorState ConsentSaveFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun LegalUpdatePreview03() =
    LegalUpdatePreviewView(
        LegalUpdateErrorState(
            java.io.IOException(
                "Preview",
            ),
        ),
        isLegalAccepted = true,
    )
