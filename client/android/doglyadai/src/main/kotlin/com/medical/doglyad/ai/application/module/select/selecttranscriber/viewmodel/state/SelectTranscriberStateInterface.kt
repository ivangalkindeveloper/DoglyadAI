package com.medical.doglyad.ai.module.selecttranscriber

import com.medical.doglyad.ai.domain.TranscriberType

sealed interface SelectTranscriberStateInterface {
    val options: List<TranscriberType>
}
