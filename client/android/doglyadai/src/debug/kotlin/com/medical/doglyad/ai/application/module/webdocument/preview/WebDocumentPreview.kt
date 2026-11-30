package com.medical.doglyad.ai.module.webdocument

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.io.IOException

@Preview(
    name = "01 WebDocumentLoadingState LoadingDocument",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview01() =
    WebDocumentPreviewView(
        WebDocumentLoadingState(),
        WebDocumentPreviewDocument.privacyPolicy,
        false,
    )

@Preview(
    name =
        "02 WebDocumentLoadingState LoadingDocument ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview02() =
    WebDocumentPreviewView(
        WebDocumentLoadingState(),
        WebDocumentPreviewDocument.privacyPolicy,
        true,
    )

@Preview(
    name = "03 WebDocumentSuccessState PrivacyPolicy",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview03() =
    WebDocumentPreviewView(
        WebDocumentSuccessState(),
        WebDocumentPreviewDocument.privacyPolicy,
        false,
    )

@Preview(
    name =
        "04 WebDocumentSuccessState PrivacyPolicy ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview04() =
    WebDocumentPreviewView(
        WebDocumentSuccessState(),
        WebDocumentPreviewDocument.privacyPolicy,
        true,
    )

@Preview(
    name = "05 WebDocumentSuccessState TermsAndConditions",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview05() =
    WebDocumentPreviewView(
        WebDocumentSuccessState(),
        WebDocumentPreviewDocument.termsAndConditions,
        false,
    )

@Preview(
    name =
        "06 WebDocumentSuccessState TermsAndConditions ScrollEnd",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview06() =
    WebDocumentPreviewView(
        WebDocumentSuccessState(),
        WebDocumentPreviewDocument.termsAndConditions,
        true,
    )

@Preview(
    name = "07 WebDocumentErrorState DocumentRequestFailed",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun WebDocumentPreview07() =
    WebDocumentPreviewView(
        WebDocumentErrorState(
            IOException(),
        ),
        WebDocumentPreviewDocument.privacyPolicy,
        false,
    )
