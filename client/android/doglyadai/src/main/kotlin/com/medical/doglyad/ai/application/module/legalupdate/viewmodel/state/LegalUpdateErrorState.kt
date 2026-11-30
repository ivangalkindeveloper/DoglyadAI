package com.medical.doglyad.ai.module.legalupdate

data class LegalUpdateErrorState
constructor(
    private val error: Throwable,
) : LegalUpdateStateInterface
