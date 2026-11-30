package com.medical.doglyad.ai.module.templateadd
sealed class TemplateAddFocus private constructor() {
    data object name : TemplateAddFocus()

    data object content : TemplateAddFocus()
}
