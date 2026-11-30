package com.medical.doglyad.ai.application.root

import com.medical.doglyad.ai.core.DependencyContainer

data class ApplicationRootSuccessState
constructor(
    val container: DependencyContainer,
) : ApplicationRootStateInterface {
    override val id = ApplicationRootViewType.main
}
