package com.medical.doglyad.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DStreamingMarkdown(
    streamID: String,
    content: String,
    isStreaming: Boolean,
    textColor: Color? = null,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val controller = remember {
        DStreamingMarkdownController(
            streamID,
            content,
            isStreaming,
        )
    }
    SideEffect {
        controller.update(
            streamID,
            content,
            isStreaming,
        )
    }
    var date by remember {
        mutableDoubleStateOf(
            System.nanoTime() / 1e9,
        )
    }
    LaunchedEffect(
        controller.animationEnd,
    ) {
        val end = controller.animationEnd
        if (end != null) {
            do {
                withFrameNanos { date = System.nanoTime() / 1e9 }
            } while (date < end)
            controller.finishAnimation()
        }
    }
    Column(
        Modifier.fillMaxWidth()
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
    ) {
        controller.blocks.forEachIndexed { index, block ->
            key(
                block.id,
            ) {
                if (index > 0)
                    Spacer(
                        Modifier.height(
                            maxOf(
                                    controller.blocks[index - 1]
                                        .content
                                        .bottomMargin,
                                    block.content.topMargin,
                                )
                                .dp,
                        ),
                    )
                DStreamingMarkdownBlockView(
                    block,
                    if (controller.animationEnd == null) Double.POSITIVE_INFINITY
                    else date,
                    textColor,
                )
            }
        }
    }
}
