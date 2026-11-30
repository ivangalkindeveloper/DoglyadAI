package com.medical.doglyad.ai.application.root

data class ApplicationRootErrorState
constructor(
    val error: Throwable,
) : ApplicationRootStateInterface {
    override val id = ApplicationRootViewType.error
}
