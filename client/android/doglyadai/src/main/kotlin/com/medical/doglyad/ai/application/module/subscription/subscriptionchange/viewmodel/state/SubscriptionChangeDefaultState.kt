package com.medical.doglyad.ai.module.subscriptionchange

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SubscriptionChangeDefaultState constructor() : SubscriptionChangeStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
