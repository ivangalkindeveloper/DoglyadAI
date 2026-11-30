package com.medical.doglyad.ai.application.manager

interface ConnectionManagerInterface {
    val isConnected: Boolean

    fun start()

    fun stop()
}
