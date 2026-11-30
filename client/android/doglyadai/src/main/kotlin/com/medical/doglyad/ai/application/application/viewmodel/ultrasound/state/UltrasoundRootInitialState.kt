package com.medical.doglyad.ai.application.viewmodel.ultrasound

class UltrasoundRootInitialState constructor() : UltrasoundRootStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
