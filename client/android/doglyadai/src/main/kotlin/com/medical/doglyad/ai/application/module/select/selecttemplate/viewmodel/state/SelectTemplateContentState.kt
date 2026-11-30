package com.medical.doglyad.ai.module.selecttemplate

import com.medical.doglyad.ai.domain.UltrasoundExaminationTemplate

data class SelectTemplateContentState
constructor(
    val templates: List<UltrasoundExaminationTemplate>,
    val currentTemplateID: String?,
) : SelectTemplateStateInterface
