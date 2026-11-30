package com.medical.doglyad.ai.module.reportreceived

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport

data class ReportReceivedLoadingState
constructor(
    override val report: UltrasoundExaminationReport,
) : ReportReceivedStateInterface
