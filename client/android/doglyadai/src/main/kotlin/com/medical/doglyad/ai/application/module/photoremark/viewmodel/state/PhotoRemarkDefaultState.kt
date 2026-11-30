package com.medical.doglyad.ai.module.photoremark

class PhotoRemarkDefaultState constructor() : PhotoRemarkStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
