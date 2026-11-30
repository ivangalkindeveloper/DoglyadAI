package com.medical.doglyad.ai.module.storageclearprotocols

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class StorageClearProtocolsArguments
constructor(
    val onConfirm: (() -> Unit)? = null,
) : RouteArgumentsProtocol
