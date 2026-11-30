package com.medical.doglyad.ai.module.templatelist
class TemplateListEmptyState constructor() : TemplateListStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
