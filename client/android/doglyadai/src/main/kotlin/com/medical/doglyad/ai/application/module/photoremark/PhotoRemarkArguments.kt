package com.medical.doglyad.ai.module.photoremark

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class PhotoRemarkArguments
constructor(
    val title: String,
    val description: String,
) : RouteArgumentsProtocol
