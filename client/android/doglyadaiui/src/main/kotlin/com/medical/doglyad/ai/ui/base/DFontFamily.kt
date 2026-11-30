package com.medical.doglyad.ai.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

enum class DFontFamily
constructor(
    val fontFamily: FontFamily,
) {
    MontserratRegular(
        FontFamily(
            Font(
                R.font.montserrat_regular,
                FontWeight.Normal,
            ),
        ),
    ),
    MontserratMedium(
        FontFamily(
            Font(
                R.font.montserrat_medium,
                FontWeight.Medium,
            ),
        ),
    ),
    MontserratSemiBold(
        FontFamily(
            Font(
                R.font.montserrat_semibold,
                FontWeight.SemiBold,
            ),
        ),
    ),
    MontserratBold(
        FontFamily(
            Font(
                R.font.montserrat_bold,
                FontWeight.Bold,
            ),
        ),
    ),
}
