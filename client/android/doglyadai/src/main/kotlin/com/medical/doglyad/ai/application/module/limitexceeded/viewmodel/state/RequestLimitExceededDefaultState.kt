package com.medical.doglyad.ai.module.requestlimitexceeded

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class RequestLimitExceededDefaultState constructor() : RequestLimitExceededStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
