package com.medical.doglyad.ai.application.root

class ApplicationRootInitialState constructor() : ApplicationRootStateInterface {
    override val id = ApplicationRootViewType.splash

    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
