package com.medical.doglyad.ai.module.templatelist
class TemplateListInitialState constructor() : TemplateListStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
