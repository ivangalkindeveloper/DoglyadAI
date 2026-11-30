package com.medical.doglyad.ai.application.root

data class ApplicationRootLoadingState
constructor(
    val previousFailure: ApplicationRootErrorState? = null,
) : ApplicationRootStateInterface {
    override val id = previousFailure?.id ?: ApplicationRootViewType.splash
}
