package com.medical.doglyad.ai.module.menu

sealed interface MenuStateInterface {
    val reportsCount: Int?

    fun copy(
        reportsCount: Int? = this.reportsCount,
    ): MenuContentState
}
