package com.medical.doglyad.ai.utility.store

import com.medical.doglyad.ai.domain.UpdateConfig

enum class StoreType {
    ruStore,
    googlePlay;

    fun updateUrl(
        update: UpdateConfig,
    ): String =
        when (this) {
            ruStore -> update.ruStoreUpdateUrl
            googlePlay -> update.googlePlayUpdateUrl
        }
}
