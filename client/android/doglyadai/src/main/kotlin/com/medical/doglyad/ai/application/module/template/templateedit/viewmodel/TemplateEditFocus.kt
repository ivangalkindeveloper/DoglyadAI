package com.medical.doglyad.ai.module.templateedit
sealed class TemplateEditFocus private constructor() {
    data object name : TemplateEditFocus()

    data object content : TemplateEditFocus()
}
