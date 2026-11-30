package com.medical.doglyad.ai.module.selectdateofbirth

import java.time.LocalDate

sealed interface SelectDateOfBirthStateInterface {
    val date: LocalDate
}
