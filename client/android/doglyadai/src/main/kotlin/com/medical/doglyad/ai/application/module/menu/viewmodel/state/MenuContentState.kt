package com.medical.doglyad.ai.module.menu

class MenuContentState
constructor(
    override val reportsCount: Int? = null,
) : MenuStateInterface {
    override fun copy(
        reportsCount: Int?,
    ): MenuContentState =
        MenuContentState(
            reportsCount,
        )

    override fun equals(
        other: Any?,
    ): Boolean = other is MenuContentState && reportsCount == other.reportsCount

    override fun hashCode(): Int = reportsCount?.hashCode() ?: 0
}
