package com.medical.doglyad.ai.module.importmedia

class ImportMediaDefaultState constructor() : ImportMediaStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ImportMediaDefaultState

    override fun hashCode(): Int = javaClass.hashCode()
}
