package com.medical.doglyad.ai.ui

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class DColor
constructor(
    val primaryDefault: Color,
    val primaryDefaultStrong: Color,
    val primaryDefaultWeak: Color,
    val primaryBackgroundStrong: Color,
    val grayscaleHeader: Color,
    private val grayscaleHeaderWeak: Color,
    val grayscaleBody: Color,
    val grayscaleLabel: Color,
    val grayscalePlacehold: Color,
    val grayscaleLine: Color,
    val grayscaleInput: Color,
    val grayscaleBackgroundWeak: Color,
    val grayscaleBackground: Color,
    private val secondaryDefault: Color,
    private val secondaryDefaultStrong: Color,
    private val secondaryDefaultWeak: Color,
    private val secondaryBackgroundStrong: Color,
    private val secondaryBackground: Color,
    val successDefault: Color,
    val successDefaultStrong: Color,
    private val successDefaultWeak: Color,
    val successBackgroundStrong: Color,
    private val successBackground: Color,
    val warningDefault: Color,
    val warningDefaultStrong: Color,
    private val warningDefaultWeak: Color,
    private val warningBackgroundStrong: Color,
    private val warningBackground: Color,
    val dangerDefault: Color,
    private val dangerDefaultStrong: Color,
    val dangerDefaultWeak: Color,
    private val dangerBackgroundStrong: Color,
    val dangerBackground: Color,
    val gradientPrimary: Brush,
    val gradientPrimaryWeak: Brush,
    val gradientSuccess: Brush,
    val gradientDanger: Brush,
) {
    companion object {
        val light =
            DColor(
                primaryDefault =
                    Color(
                        0xFF610BEF,
                    ),
                primaryDefaultStrong =
                    Color(
                        0xFF4700AB,
                    ),
                primaryDefaultWeak =
                    Color(
                        0xFFA996FF,
                    ),
                primaryBackgroundStrong =
                    Color(
                        0xFFBFBEFC,
                    ),
                grayscaleHeader =
                    Color(
                        0xFF14142B,
                    ),
                grayscaleHeaderWeak =
                    Color(
                        0xFF262338,
                    ),
                grayscaleBody =
                    Color(
                        0xFF4E4B66,
                    ),
                grayscaleLabel =
                    Color(
                        0xFF6E7191,
                    ),
                grayscalePlacehold =
                    Color(
                        0xFFA0A3BD,
                    ),
                grayscaleLine =
                    Color(
                        0xFFD9DBE9,
                    ),
                grayscaleInput =
                    Color(
                        0xFFEFF0F6,
                    ),
                grayscaleBackgroundWeak =
                    Color(
                        0xFFF7F7FC,
                    ),
                grayscaleBackground =
                    Color(
                        0xFFFCFCFC,
                    ),
                secondaryDefault =
                    Color(
                        0xFF005BD4,
                    ),
                secondaryDefaultStrong =
                    Color(
                        0xFF0041AC,
                    ),
                secondaryDefaultWeak =
                    Color(
                        0xFF50C8FC,
                    ),
                secondaryBackgroundStrong =
                    Color(
                        0xFF8DE9FF,
                    ),
                secondaryBackground =
                    Color(
                        0xFFE3FEFF,
                    ),
                successDefault =
                    Color(
                        0xFF008A00,
                    ),
                successDefaultStrong =
                    Color(
                        0xFF067306,
                    ),
                successDefaultWeak =
                    Color(
                        0xFFA6F787,
                    ),
                successBackgroundStrong =
                    Color(
                        0xFFCBFFAE,
                    ),
                successBackground =
                    Color(
                        0xFFEAF9DE,
                    ),
                warningDefault =
                    Color(
                        0xFFEAAC30,
                    ),
                warningDefaultStrong =
                    Color(
                        0xFF946300,
                    ),
                warningDefaultWeak =
                    Color(
                        0xFFFFDF9A,
                    ),
                warningBackgroundStrong =
                    Color(
                        0xFFFFE6B0,
                    ),
                warningBackground =
                    Color(
                        0xFFFFF8E9,
                    ),
                dangerDefault =
                    Color(
                        0xFFCA024F,
                    ),
                dangerDefaultStrong =
                    Color(
                        0xFF9E0038,
                    ),
                dangerDefaultWeak =
                    Color(
                        0xFFFF75CB,
                    ),
                dangerBackgroundStrong =
                    Color(
                        0xFFFFABE8,
                    ),
                dangerBackground =
                    Color(
                        0xFFFFECFC,
                    ),
                gradientPrimary =
                    Brush.linearGradient(
                        listOf(
                            Color(
                                0xFF7433FF,
                            ),
                            Color(
                                0xFFFFA3FD,
                            ),
                        ),
                    ),
                gradientPrimaryWeak =
                    Brush.linearGradient(
                        listOf(
                            Color(
                                0xFF7433FF,
                            ),
                            Color(
                                0xFFDE5EFC,
                            ),
                        ),
                    ),
                gradientSuccess =
                    Brush.linearGradient(
                        listOf(
                            Color(
                                0xFF008A00,
                            ),
                            Color(
                                0xFFA6F787,
                            ),
                        ),
                    ),
                gradientDanger =
                    Brush.linearGradient(
                        listOf(
                            Color(
                                0xFFEB0055,
                            ),
                            Color(
                                0xFFFF8D28,
                            ),
                        ),
                    ),
            )
    }
}
