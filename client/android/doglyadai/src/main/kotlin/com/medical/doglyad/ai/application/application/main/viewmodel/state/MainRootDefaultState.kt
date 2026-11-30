package com.medical.doglyad.ai.application.root

class MainRootDefaultState constructor() : MainRootStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is MainRootDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
