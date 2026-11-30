package com.medical.doglyad.ai.module.reportreceived

import com.medical.doglyad.ai.domain.UltrasoundExaminationReport
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class ReportReceivedArguments
constructor(
    val isReportNavigationAvailable: Boolean = true,
    val report: UltrasoundExaminationReport,
) : RouteArgumentsProtocol
