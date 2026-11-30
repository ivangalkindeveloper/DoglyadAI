package com.medical.doglyad.ai.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

data class DTypography
constructor(
    val displayHuge: TextStyle,
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val displaySmall: TextStyle,
    private val displayHugeBold: TextStyle,
    val displayLargeBold: TextStyle,
    val displayMediumBold: TextStyle,
    val displaySmallBold: TextStyle,
    private val textLarge: TextStyle,
    val textMedium: TextStyle,
    val textSmall: TextStyle,
    val textXSmall: TextStyle,
    val linkLarge: TextStyle,
    val linkMedium: TextStyle,
    val linkSmall: TextStyle,
    val linkXSmall: TextStyle,
) {
    companion object {
        val shared =
            DTypography(
                displayHuge =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 32.sp,
                    ),
                displayLarge =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 28.sp,
                    ),
                displayMedium =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 24.sp,
                    ),
                displaySmall =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 20.sp,
                    ),
                displayHugeBold =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratBold
                                .fontFamily,
                        fontSize = 32.sp,
                    ),
                displayLargeBold =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratBold
                                .fontFamily,
                        fontSize = 28.sp,
                    ),
                displayMediumBold =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratBold
                                .fontFamily,
                        fontSize = 24.sp,
                    ),
                displaySmallBold =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratBold
                                .fontFamily,
                        fontSize = 20.sp,
                    ),
                textLarge =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 20.sp,
                    ),
                textMedium =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 16.sp,
                    ),
                textSmall =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratRegular
                                .fontFamily,
                        fontSize = 14.sp,
                    ),
                textXSmall =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratMedium
                                .fontFamily,
                        fontSize = 12.sp,
                    ),
                linkLarge =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratSemiBold
                                .fontFamily,
                        fontSize = 20.sp,
                    ),
                linkMedium =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratSemiBold
                                .fontFamily,
                        fontSize = 16.sp,
                    ),
                linkSmall =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratSemiBold
                                .fontFamily,
                        fontSize = 14.sp,
                    ),
                linkXSmall =
                    TextStyle(
                        fontFamily =
                            DFontFamily.MontserratSemiBold
                                .fontFamily,
                        fontSize = 12.sp,
                    ),
            )
    }
}
