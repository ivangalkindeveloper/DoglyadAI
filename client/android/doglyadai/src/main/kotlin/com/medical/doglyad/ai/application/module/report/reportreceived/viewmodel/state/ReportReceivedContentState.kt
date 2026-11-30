package com.medical.doglyad.ai.module.reportreceived

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport

data class ReportReceivedContentState
constructor(
    override val report: UltrasoundExaminationReport,
) : ReportReceivedStateInterface
