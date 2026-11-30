package com.medical.doglyad.ai.application.root

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.review.StoreReviewFactory

@Composable
fun MainRootView(
    dependencyContainer: DependencyContainer,
) {
    val navigation: DRouterViewModel = viewModel {
        DRouterViewModel(
            dependencyContainer.initialRoute,
        )
    }
    val messager = navigation.messager
    val ultrasound:
        com.medical.doglyad.ai.application.viewmodel.ultrasound.UltrasoundRootViewModel =
        viewModel {
            com.medical.doglyad.ai.application.viewmodel.ultrasound
                .UltrasoundRootViewModel(
                    dependencyContainer,
                )
        }
    val subscription:
        com.medical.doglyad.ai.application.viewmodel.subscription.SubscriptionRootViewModel =
        viewModel {
            com.medical.doglyad.ai.application.viewmodel.subscription
                .SubscriptionRootViewModel(
                    dependencyContainer,
                    getStoredSettingsAI = {
                        ultrasound.storedSettingsAI
                    },
                )
        }
    val main: MainRootViewModel = viewModel {
        MainRootViewModel(
            dependencyContainer,
        )
    }
    val container = dependencyContainer
    val router = navigation.router
    val moduleStores = navigation.moduleStores
    val activity = LocalActivity.current as? ComponentActivity
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val reviewFactory =
        remember(
            context,
        ) {
            StoreReviewFactory(
                context,
            )
        }
    val requestReview =
        rememberUpdatedState<suspend () -> Unit> {
            activity?.let {
                reviewFactory
                    .make()
                    ?.requestReview(
                        it,
                    )
            }
        }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(
        main,
        navigation,
        ultrasound,
        subscription,
    ) {
        navigation.onInit()
        ultrasound.onAppear()
        subscription.onInit()
        main.onAppear { requestReview.value() }
    }
    LaunchedEffect(
        ultrasound,
        subscription,
    ) {
        ultrasound.reportGenerations.terminalEvents.collect { subscription.refreshStatus() }
    }
    DisposableEffect(
        owner,
        ultrasound,
        subscription,
    ) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ultrasound.reportGenerations.setInBackground(
                    false,
                )
                subscription.onResume()
            }
            if (event == Lifecycle.Event.ON_STOP)
                ultrasound.reportGenerations.setInBackground(
                    true,
                )
        }
        owner.lifecycle.addObserver(
            observer,
        )
        onDispose {
            owner.lifecycle.removeObserver(
                observer,
            )
        }
    }
    val routes by router.state.collectAsStateWithLifecycle()
    CompositionLocalProvider(
        com.medical.doglyad.ai.core.LocalDependencyContainer provides
            container,
        com.medical.doglyad.ai.application.router.LocalDRouter provides
            router,
        com.medical.doglyad.ai.application.viewmodel.ultrasound
            .LocalUltrasoundRootViewModel provides
            ultrasound,
        com.medical.doglyad.ai.application.viewmodel.subscription
            .LocalSubscriptionRootViewModel provides
            subscription,
        LocalDMessager provides messager,
    ) {
        Box(
            Modifier.fillMaxSize(),
        ) {
            com.medical.doglyad.ai.application.router
                .DRouterView(
                    router,
                    RouterBuilder(
                        router,
                        moduleStores,
                    ),
                )
            if (routes.sheetEntry == null && routes.fullScreenCoverEntry == null)
                DMessageView(
                    messager,
                )
        }
    }
}
