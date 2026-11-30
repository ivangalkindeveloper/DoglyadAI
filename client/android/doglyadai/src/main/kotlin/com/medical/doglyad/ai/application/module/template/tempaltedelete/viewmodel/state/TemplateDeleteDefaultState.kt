package com.medical.doglyad.ai.module.templatedelete
class TemplateDeleteDefaultState constructor() : TemplateDeleteStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
