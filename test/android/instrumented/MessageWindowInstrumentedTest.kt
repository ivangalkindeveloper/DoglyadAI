package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.medical.doglyad.ai.application.router.DRouterView
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import io.ivangalkindeveloper.router.compose.RouterBuilderProtocol
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MessageWindowInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun messageRemainsAboveTheActiveNativeWindowAndHasOnlyOneVisibleHost() {
        val messager = DMessager()
        val router =
            Router<String, String, String>(
                RouteScreen(
                    "screen",
                ),
            )
        val builder =
            object : RouterBuilderProtocol<String, String, String> {
                @Composable
                override fun build(
                    route: RouteScreen<String>,
                ) {
                    DText(
                        "Screen",
                    )
                }

                @Composable
                override fun build(
                    route: RouteSheet<String>,
                ) {
                    DBottomSheet(
                        title = "Sheet",
                        fraction = 0.5,
                        onDismiss = router::dismissSheet,
                        content = { _, _ ->
                            DText(
                                "Sheet content",
                            )
                        },
                    )
                }

                @Composable
                override fun build(
                    route: RouteFullScreenCover<String>,
                ) {
                    DText(
                        "Cover",
                    )
                }
            }
        compose.setContent {
            DThemeWrapperModifier {
                CompositionLocalProvider(
                    LocalDMessager provides messager,
                    LocalDMessagePersistence provides true,
                ) {
                    val state by router.state.collectAsState()
                    DRouterView(
                        router,
                        builder,
                    )
                    if (state.sheetEntry == null && state.fullScreenCoverEntry == null)
                        DMessageView(
                            messager,
                        )
                }
            }
        }
        compose.runOnIdle {
            messager.show(
                DMessageType.error,
                "Save failed",
                "Retained content",
            )
        }
        compose
            .onAllNodesWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertCountEquals(
                1,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            router.push(
                RouteSheet(
                    "sheet",
                ),
            )
        }
        compose
            .onAllNodesWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertCountEquals(
                1,
            )
        val message =
            compose
                .onNodeWithTag(
                    "message.error",
                    useUnmergedTree = true,
                )
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot
        val close =
            compose
                .onNodeWithTag(
                    "bottomSheet.close",
                )
                .fetchSemanticsNode()
                .boundsInWindow
        assertTrue(
            "The banner belongs at the window top, above the sheet",
            message.bottom < close.top,
        )
        compose.runOnIdle {
            router.push(
                RouteFullScreenCover(
                    "cover",
                ),
            )
        }
        compose
            .onAllNodesWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertCountEquals(
                1,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose.runOnIdle { router.dismissFullScreenCover() }
        compose
            .onAllNodesWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertCountEquals(
                1,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose.runOnIdle { router.dismissSheet() }
        compose
            .onAllNodesWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertCountEquals(
                1,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
            .performClick()
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        assertNull(
            messager.message.value,
        )
    }
}
