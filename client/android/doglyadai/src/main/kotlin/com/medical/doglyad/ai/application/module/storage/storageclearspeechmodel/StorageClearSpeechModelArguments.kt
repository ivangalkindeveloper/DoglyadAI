package com.medical.doglyad.ai.module.storageclearspeechmodel

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class StorageClearSpeechModelArguments
constructor(
    val onConfirm: (() -> Unit)? = null,
) : RouteArgumentsProtocol
