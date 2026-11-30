package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.repository.UserSettingsRepositoryInterface

class PhotoUserSettingsRepositoryDouble
constructor(
    private val delegate: UserSettingsRepositoryInterface,
) : UserSettingsRepositoryInterface by delegate {
    var read: (suspend () -> Boolean)? = null
    var save: (suspend (Boolean) -> Unit)? = null

    override suspend fun getIsRemarksVisible(): Boolean =
        read?.invoke() ?: delegate.getIsRemarksVisible()

    override suspend fun setIsRemarksVisible(
        isVisible: Boolean,
    ) {
        val handler = save
        if (handler == null)
            delegate.setIsRemarksVisible(
                isVisible,
            )
        else
            handler(
                isVisible,
            )
    }
}
