package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.ReportEmail
import com.medical.doglyad.ai.repository.UserSettingsRepositoryInterface

class ReportEmailRepositoryDouble
constructor(
    private val delegate: UserSettingsRepositoryInterface,
    private val send: suspend (ReportEmail) -> Unit,
) : UserSettingsRepositoryInterface by delegate {
    override suspend fun sendEmail(
        email: ReportEmail,
    ) =
        send(
            email,
        )
}
