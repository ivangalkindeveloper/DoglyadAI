package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import com.medical.doglyad.ai.domain.UltrasoundExaminationType

interface SelectUltrasoundExaminationTypeStateInterface {
    val recentTypeIds: List<String>
    val currentValue: UltrasoundExaminationType?

    fun copy(
        recentTypeIds: List<String> = this.recentTypeIds,
        currentValue: UltrasoundExaminationType? =
            this.currentValue,
    ): SelectUltrasoundExaminationTypeContentState
}
