package com.medical.doglyad.ai.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.CupertinoMaterials
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

@OptIn(
    ExperimentalHazeMaterialsApi::class,
)
@Composable
fun Modifier.dMaterial(
    material: DMaterial,
    shape: Shape,
    backgroundColor: Color =
        LocalDMaterialContainerColor.current
            ?: DTheme.current.color.grayscaleBackgroundWeak,
    isLayered: Boolean = false,
): Modifier {
    val state = LocalDMaterialState.current
    val preset =
        when (material) {
            DMaterial.ultraThinMaterial ->
                CupertinoMaterials.ultraThin(
                    backgroundColor,
                )
            DMaterial.thinMaterial ->
                CupertinoMaterials.thin(
                    backgroundColor,
                )
            DMaterial.regularMaterial ->
                CupertinoMaterials.regular(
                    backgroundColor,
                )
            DMaterial.thickMaterial ->
                CupertinoMaterials.thick(
                    backgroundColor,
                )
            DMaterial.ultraThickMaterial ->
                HazeMaterials.ultraThick(
                    backgroundColor,
                )
        }
    val style =
        if (material == DMaterial.ultraThinMaterial && backgroundColor.luminance() > .5f) {
            preset.copy(
                tints =
                    preset.tints.mapIndexed { index, tint ->
                        if (index == preset.tints.lastIndex)
                            HazeTint(
                                color =
                                    tint.color.copy(
                                        alpha = .22f,
                                    ),
                                blendMode = tint.blendMode,
                            )
                        else tint
                    },
            )
        } else if (material == DMaterial.ultraThinMaterial && isLayered) {
            preset.copy(
                tints =
                    listOf(
                        HazeTint(
                            Color(
                                    0xFF404040,
                                )
                                .copy(
                                    alpha = .5f,
                                ),
                        ),
                    ),
            )
        } else if (material == DMaterial.ultraThinMaterial) {
            preset.copy(
                tints =
                    listOf(
                        HazeTint(
                            Color(
                                    0xFF323233,
                                )
                                .copy(
                                    alpha = .9f,
                                ),
                        ),
                    ),
            )
        } else preset
    val fallback =
        style.tints
            .last()
            .color
            .compositeOver(
                backgroundColor.copy(
                    alpha = 1f,
                ),
            )
    return if (state == null || state.areas.isEmpty())
        background(
            fallback,
            shape,
        )
    else
        clip(
                shape,
            )
            .hazeEffect(
                state,
                style.copy(
                    backgroundColor = backgroundColor,
                    noiseFactor = 0f,
                    fallbackTint =
                        HazeTint(
                            fallback,
                        ),
                ),
            )
}
