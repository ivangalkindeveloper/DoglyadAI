package com.medical.doglyad.ai.module.reportdetail

class ReportDetailGenerationLoadingState constructor() : ReportDetailStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ReportDetailGenerationLoadingState

    override fun hashCode(): Int = javaClass.hashCode()
}
