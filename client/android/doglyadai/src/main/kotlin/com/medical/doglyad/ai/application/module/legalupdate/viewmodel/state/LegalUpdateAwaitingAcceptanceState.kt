package com.medical.doglyad.ai.module.legalupdate

class LegalUpdateAwaitingAcceptanceState constructor() : LegalUpdateStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is LegalUpdateAwaitingAcceptanceState

    override fun hashCode(): Int = javaClass.hashCode()
}
