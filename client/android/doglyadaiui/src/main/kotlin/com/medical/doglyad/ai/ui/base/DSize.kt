package com.medical.doglyad.ai.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

class DSize
constructor(
    val screenWidth: Dp,
    val screenHeight: Dp,
    private val screenCornerRadius: Dp = 0.dp,
) {
    val s1: Dp = 1.dp
    val s2: Dp = 2.dp
    val s4: Dp = 4.dp
    val s8: Dp = 8.dp
    val s10: Dp = 10.dp
    private val s11: Dp = 11.dp
    val s12: Dp = 12.dp
    private val s13: Dp = 13.dp
    val s14: Dp = 14.dp
    private val s15: Dp = 15.dp
    val s16: Dp = 16.dp
    val s18: Dp = 18.dp
    val s20: Dp = 20.dp
    val s24: Dp = 24.dp
    val s32: Dp = 32.dp
    private val s36: Dp = 36.dp
    val s40: Dp = 40.dp
    val s48: Dp = 48.dp
    val s56: Dp = 56.dp
    val s64: Dp = 64.dp
    private val s96: Dp = 96.dp
    private val s108: Dp = 108.dp
    private val s116: Dp = 116.dp
    private val s128: Dp = 128.dp
    val s136: Dp = 136.dp

    val cardCornerRadius: Dp
        get() = s20

    val adaptiveCornerRadius: Dp
        get() =
            maxOf(
                s16,
                screenCornerRadius,
            )
}
