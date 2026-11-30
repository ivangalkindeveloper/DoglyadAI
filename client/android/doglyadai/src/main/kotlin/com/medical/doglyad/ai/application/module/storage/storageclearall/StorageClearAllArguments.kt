package com.medical.doglyad.ai.module.storageclearall

import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class StorageClearAllArguments
constructor(
    val onConfirm: (() -> Unit)? = null,
) : RouteArgumentsProtocol
