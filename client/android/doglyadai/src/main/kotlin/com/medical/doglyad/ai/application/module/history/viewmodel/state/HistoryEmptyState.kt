package com.medical.doglyad.ai.module.history

class HistoryEmptyState constructor() : HistoryStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
