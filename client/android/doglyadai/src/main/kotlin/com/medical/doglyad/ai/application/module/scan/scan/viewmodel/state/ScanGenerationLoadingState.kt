package com.medical.doglyad.ai.module.scan

data class ScanGenerationLoadingState
constructor(
    private val snapshot:
        com.medical.doglyad.ai.domain.UltrasoundExaminationDraftForm,
) : ScanStateInterface
