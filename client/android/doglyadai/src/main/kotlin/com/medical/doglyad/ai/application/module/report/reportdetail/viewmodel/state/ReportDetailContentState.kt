package com.medical.doglyad.ai.module.reportdetail

class ReportDetailContentState constructor() : ReportDetailStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ReportDetailContentState

    override fun hashCode(): Int = javaClass.hashCode()
}
