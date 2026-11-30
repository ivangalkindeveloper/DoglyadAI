package com.medical.doglyad.ai.module.share
data class ShareErrorState
constructor(
    private val error: Throwable,
) : ShareStateInterface
