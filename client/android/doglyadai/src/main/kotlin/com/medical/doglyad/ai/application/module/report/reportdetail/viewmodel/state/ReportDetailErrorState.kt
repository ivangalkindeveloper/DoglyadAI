package com.medical.doglyad.ai.module.reportdetail

data class ReportDetailErrorState
constructor(
    private val error: Throwable,
) : ReportDetailStateInterface
