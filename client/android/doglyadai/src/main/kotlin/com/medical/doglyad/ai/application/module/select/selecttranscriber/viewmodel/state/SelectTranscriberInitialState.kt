package com.medical.doglyad.ai.module.selecttranscriber

import com.medical.doglyad.ai.domain.TranscriberType

data class SelectTranscriberInitialState
constructor(
    override val options: List<TranscriberType> = emptyList(),
) : SelectTranscriberStateInterface
