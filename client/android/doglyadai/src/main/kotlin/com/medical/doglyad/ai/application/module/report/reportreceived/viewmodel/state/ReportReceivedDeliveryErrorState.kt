package com.medical.doglyad.ai.module.reportreceived

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport

data class ReportReceivedDeliveryErrorState
constructor(
    override val report: UltrasoundExaminationReport,
    private val error: Throwable,
) : ReportReceivedStateInterface
