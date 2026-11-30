package com.medical.doglyad.ai.application.l10n

sealed class L10NError constructor() : Exception() {
    data class MissingKey
    constructor(
        val key: L10NKey,
    ) : L10NError()
}
