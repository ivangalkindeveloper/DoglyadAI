package com.medical.doglyad.ai.application.router

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.ui.DMessageView
import com.medical.doglyad.ai.ui.LocalDMessager
import io.ivangalkindeveloper.router.*
import io.ivangalkindeveloper.router.compose.LocalRouter
import io.ivangalkindeveloper.router.compose.RouterBuilderProtocol

@Composable
fun <S : Any, H : Any, F : Any> DRouterView(
    router: RouterProtocol<S, H, F>,
    builder: RouterBuilderProtocol<S, H, F>,
    modifier: Modifier = Modifier,
) {
    val state by router.state.collectAsStateWithLifecycle()
    val messager = LocalDMessager.current
    val holder = rememberSaveableStateHolder()
    val activeKeys = buildSet {
        add(
            state.rootEntry.key,
        )
        addAll(
            state.screenEntries.map { it.key },
        )
        state.sheetEntry?.let {
            add(
                it.key,
            )
        }
        state.fullScreenCoverEntry?.let {
            add(
                it.key,
            )
        }
    }
    var previousKeys by remember {
        mutableStateOf(
            emptySet<String>(),
        )
    }

    LaunchedEffect(
        activeKeys,
    ) {
        (previousKeys - activeKeys).forEach(
            holder::removeState,
        )
        previousKeys = activeKeys
    }

    CompositionLocalProvider(
        LocalRouter provides router,
    ) {
        BackHandler(
            enabled =
                state.screenEntries.isNotEmpty() &&
                    state.sheet == null &&
                    state.fullScreenCover == null,
        ) {
            router.pop()
        }
        Box(
            modifier = modifier.fillMaxSize(),
        ) {
            val screen = state.currentScreenEntry
            holder.SaveableStateProvider(
                screen.key,
            ) {
                builder.build(
                    screen.route,
                )
            }
        }

        state.sheetEntry?.let { entry ->
            key(
                entry.key,
            ) {
                CompositionLocalProvider(
                    LocalDMessager provides
                        messager.takeIf {
                            state.fullScreenCoverEntry == null
                        },
                ) {
                    holder.SaveableStateProvider(
                        entry.key,
                    ) {
                        builder.build(
                            entry.route,
                        )
                    }
                }
            }
        }
        state.fullScreenCoverEntry?.let { entry ->
            key(
                entry.key,
            ) {
                Dialog(
                    onDismissRequest =
                        router::dismissFullScreenCover,
                    properties =
                        DialogProperties(
                            usePlatformDefaultWidth = false,
                            dismissOnClickOutside = false,
                            decorFitsSystemWindows = false,
                        ),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        holder.SaveableStateProvider(
                            entry.key,
                        ) {
                            builder.build(
                                entry.route,
                            )
                        }
                        if (messager != null)
                            DMessageView(
                                messager,
                            )
                    }
                }
            }
        }
    }
}
