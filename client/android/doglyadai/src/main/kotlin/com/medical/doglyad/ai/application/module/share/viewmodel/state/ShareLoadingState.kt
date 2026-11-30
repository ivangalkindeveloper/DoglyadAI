package com.medical.doglyad.ai.module.share
class ShareLoadingState constructor() : ShareStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
