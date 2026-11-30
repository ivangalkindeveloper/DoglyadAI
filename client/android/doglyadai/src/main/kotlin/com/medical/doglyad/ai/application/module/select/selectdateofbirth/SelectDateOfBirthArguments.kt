package com.medical.doglyad.ai.module.selectdateofbirth

import io.ivangalkindeveloper.router.RouteArgumentsProtocol
import java.time.LocalDate

data class SelectDateOfBirthArguments
constructor(
    val currentValue: LocalDate? = null,
    val onSelected: (LocalDate) -> Unit,
) : RouteArgumentsProtocol
