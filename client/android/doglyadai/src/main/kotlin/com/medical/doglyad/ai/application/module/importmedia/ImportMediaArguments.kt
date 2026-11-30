package com.medical.doglyad.ai.module.importmedia

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class ImportMediaArguments
constructor(
    val onTapCamera: () -> Unit,
    val onTapGallery: () -> Unit,
) : RouteArgumentsProtocol
