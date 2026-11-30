package com.medical.doglyad.ai.module.readymadetemplatelist

import com.medical.doglyad.ai.domain.*

data class ReadyMadeTemplateListSuccessState
constructor(
    val templates:
        List<UltrasoundExaminationReadyMadeTemplate>,
) : ReadyMadeTemplateListStateInterface
