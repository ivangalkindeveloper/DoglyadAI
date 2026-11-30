package com.medical.doglyad.ai.module.templatelist

import com.medical.doglyad.ai.domain.*

data class TemplateListContentState
constructor(
    val templates: List<UltrasoundExaminationTemplate>,
) : TemplateListStateInterface
