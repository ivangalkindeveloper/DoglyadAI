package com.medical.doglyad.ai.module.templateedit
class TemplateEditInitialState constructor() : TemplateEditStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
