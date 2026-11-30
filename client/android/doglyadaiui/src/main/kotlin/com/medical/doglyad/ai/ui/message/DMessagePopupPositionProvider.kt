package com.medical.doglyad.ai.ui

import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider

class DMessagePopupPositionProvider constructor() : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset =
        IntOffset(
            (windowSize.width - popupContentSize.width) / 2,
            0,
        )
}
