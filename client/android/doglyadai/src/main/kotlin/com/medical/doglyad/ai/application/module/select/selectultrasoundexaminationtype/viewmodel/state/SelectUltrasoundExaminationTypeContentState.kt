package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import com.medical.doglyad.ai.domain.UltrasoundExaminationType

class SelectUltrasoundExaminationTypeContentState
constructor(
    recentTypeIds: List<String> = emptyList(),
    override val currentValue: UltrasoundExaminationType? =
        null,
) : SelectUltrasoundExaminationTypeStateInterface {
    override val recentTypeIds = recentTypeIds.toList()

    override fun copy(
        recentTypeIds: List<String>,
        currentValue: UltrasoundExaminationType?,
    ): SelectUltrasoundExaminationTypeContentState =
        SelectUltrasoundExaminationTypeContentState(
            recentTypeIds,
            currentValue,
        )

    override fun equals(
        other: Any?,
    ): Boolean =
        other is SelectUltrasoundExaminationTypeContentState &&
            recentTypeIds == other.recentTypeIds &&
            currentValue == other.currentValue

    override fun hashCode(): Int = 31 * recentTypeIds.hashCode() + (currentValue?.hashCode() ?: 0)
}
