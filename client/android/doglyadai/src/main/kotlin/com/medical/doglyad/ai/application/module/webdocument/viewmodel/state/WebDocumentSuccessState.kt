package com.medical.doglyad.ai.module.webdocument

class WebDocumentSuccessState constructor() : WebDocumentStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
