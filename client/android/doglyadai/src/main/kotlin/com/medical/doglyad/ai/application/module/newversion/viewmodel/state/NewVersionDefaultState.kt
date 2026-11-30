package com.medical.doglyad.ai.module.newversion

import com.medical.doglyad.ai.utility.store.StoreType

data class NewVersionDefaultState
constructor(
    val store: StoreType?,
) : NewVersionStateInterface
