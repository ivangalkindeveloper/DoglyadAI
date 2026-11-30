package com.medical.doglyad.ai.utility.extension

import com.medical.doglyad.ai.application.l10n.L10N
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.DMessageType
import com.medical.doglyad.ai.ui.DMessager

fun DMessager.showUnknownError(
    l10n: L10N,
) {
    show(
        DMessageType.error,
        l10n[L10NKey.errorUnknownTitle],
        l10n[L10NKey.errorUnknownDescription],
    )
}
