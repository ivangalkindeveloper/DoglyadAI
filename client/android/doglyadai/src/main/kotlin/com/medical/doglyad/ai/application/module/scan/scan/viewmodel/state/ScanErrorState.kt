package com.medical.doglyad.ai.module.scan

data class ScanErrorState
constructor(
    private val error: Throwable,
) : ScanStateInterface
