package com.medical.doglyad.ai.speech

import java.util.UUID

class DSpeechSessionGate constructor() {
    var activeID: UUID? = null
        private set

    var isFinalizing = false
        private set

    fun start(): UUID? {
        if (activeID != null) return null
        val id = UUID.randomUUID()
        activeID = id
        return id
    }

    fun acceptsResult(
        id: UUID,
    ): Boolean = activeID == id

    fun beginFinalization(
        id: UUID,
    ): Boolean {
        if (activeID != id || isFinalizing) return false
        isFinalizing = true
        return true
    }

    fun finish(
        id: UUID,
    ): Boolean {
        if (activeID != id || !isFinalizing) return false
        activeID = null
        isFinalizing = false
        return true
    }

    fun cancel(): UUID? {
        val id = activeID
        activeID = null
        isFinalizing = false
        return id
    }
}
