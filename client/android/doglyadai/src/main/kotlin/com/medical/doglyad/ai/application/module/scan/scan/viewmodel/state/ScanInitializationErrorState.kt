package com.medical.doglyad.ai.module.scan

data class ScanInitializationErrorState
constructor(
    private val error: Throwable,
) : ScanStateInterface
