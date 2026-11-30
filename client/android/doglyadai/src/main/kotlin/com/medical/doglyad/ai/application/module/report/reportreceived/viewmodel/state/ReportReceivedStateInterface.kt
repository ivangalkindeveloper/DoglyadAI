package com.medical.doglyad.ai.module.reportreceived

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport

sealed interface ReportReceivedStateInterface {
    val report: UltrasoundExaminationReport
}
