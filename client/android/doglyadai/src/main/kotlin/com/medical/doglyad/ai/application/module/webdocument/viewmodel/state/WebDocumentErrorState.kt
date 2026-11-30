package com.medical.doglyad.ai.module.webdocument

data class WebDocumentErrorState
constructor(
    private val error: Throwable,
) : WebDocumentStateInterface
