package com.medical.doglyad.ai.module.readymadetemplatelist
class ReadyMadeTemplateListLoadingState constructor() : ReadyMadeTemplateListStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
