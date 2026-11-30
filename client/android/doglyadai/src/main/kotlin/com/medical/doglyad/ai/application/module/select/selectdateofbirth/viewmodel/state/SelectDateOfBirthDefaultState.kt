package com.medical.doglyad.ai.module.selectdateofbirth

import java.time.LocalDate

data class SelectDateOfBirthDefaultState
constructor(
    override val date: LocalDate = LocalDate.now(),
) : SelectDateOfBirthStateInterface
