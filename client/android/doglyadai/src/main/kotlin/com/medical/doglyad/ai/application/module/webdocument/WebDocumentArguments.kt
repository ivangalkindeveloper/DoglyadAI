package com.medical.doglyad.ai.module.webdocument

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class WebDocumentArguments
constructor(
    val url: String,
    val title: String,
) : RouteArgumentsProtocol
