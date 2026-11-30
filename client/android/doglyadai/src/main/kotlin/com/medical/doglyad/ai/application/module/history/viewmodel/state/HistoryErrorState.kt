package com.medical.doglyad.ai.module.history

data class HistoryErrorState
constructor(
    private val error: Throwable,
) : HistoryStateInterface
