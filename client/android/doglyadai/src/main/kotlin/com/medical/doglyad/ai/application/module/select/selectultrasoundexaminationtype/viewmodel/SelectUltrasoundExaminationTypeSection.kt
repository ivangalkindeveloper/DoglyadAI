package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import com.medical.doglyad.ai.domain.UltrasoundExaminationType

class SelectUltrasoundExaminationTypeSection
constructor(
    val id: String,
    val title: String,
    types: List<UltrasoundExaminationType>,
) {
    val items =
        types.map {
            SelectUltrasoundExaminationTypeItem(
                "$id:${it.id}",
                it,
            )
        }
}
