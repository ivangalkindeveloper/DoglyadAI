package com.medical.doglyad.ai.module.templateadd
class TemplateAddInitialState constructor() : TemplateAddStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
