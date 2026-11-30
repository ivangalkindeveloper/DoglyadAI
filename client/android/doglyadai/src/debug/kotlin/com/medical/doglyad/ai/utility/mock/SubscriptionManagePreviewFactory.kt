package com.medical.doglyad.ai.utility.mock

import android.content.Context
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionmanage.*
import kotlinx.serialization.json.*

class SubscriptionManagePreviewFactory
constructor(
    context: Context,
) {
    private val factory =
        ModulePreviewFactory(
            context,
        )
    private val json = Json { ignoreUnknownKeys = true }
    private val catalog =
        json.decodeFromJsonElement<BillingProductsResponse>(
            json
                .parseToJsonElement(
                    context.assets
                        .open(
                            "ru.json",
                        )
                        .bufferedReader()
                        .use { it.readText() },
                )
                .jsonObject
                .getValue(
                    "products",
                ),
        )

    enum class Scenario {
        loading,
        failed,
        inactive,
        appleBase,
        robokassaBase,
        applePro,
        robokassaPro,
        appleRenewalOff,
        renewalOff,
        autoRenewalDisabledSuccess,
        recoveredAccess,
        purchaseCompletedSuccess,
    }

    fun makeViewModel(
        scenario: Scenario,
    ): SubscriptionManageViewModel {
        val model =
            SubscriptionManageViewModel(
                copyRecoveryKey = {
                    error(
                        "No clipboard writes in previews",
                    )
                },
                openMail = { _, _, _ ->
                    error(
                        "No mail in previews",
                    )
                },
                container = factory.container,
                router = factory.router,
                messager = factory.messager,
                getSettingsAI = factory.getSettingsAI,
                getSubscriptionStatus =
                    factory.getSubscriptionStatus,
                observeSubscriptionStatus =
                    factory.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    factory.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    factory.onRefreshSubscriptionStatus,
                restorePurchases = factory.onRestorePurchases,
            )
        val state =
            when (scenario) {
                Scenario.loading -> SubscriptionManageCatalogLoadingState()
                Scenario.failed ->
                    SubscriptionManageErrorState(
                        errorDescription =
                            factory.l10n[
                                    L10NKey
                                        .errorUnknownDescription],
                    )
                Scenario.inactive ->
                    SubscriptionManageInactiveState(
                        catalog,
                    )
                else -> {
                    val type =
                        if (
                            scenario in
                                listOf(
                                    Scenario.appleBase,
                                    Scenario.robokassaBase,
                                )
                        )
                            SubscriptionType.base
                        else SubscriptionType.pro
                    val source =
                        if (
                            scenario in
                                listOf(
                                    Scenario.appleBase,
                                    Scenario.applePro,
                                    Scenario.appleRenewalOff,
                                )
                        )
                            SubscriptionSource.apple
                        else SubscriptionSource.robokassa
                    val status =
                        factory.subscription.copy(
                            planId = "${type.name}_monthly",
                            type = type,
                            source = source,
                            entitlement =
                                factory.application.entitlements
                                    .getValue(
                                        type,
                                    ),
                            isAutoRenewing =
                                scenario !in
                                    listOf(
                                        Scenario
                                            .appleRenewalOff,
                                        Scenario.renewalOff,
                                        Scenario
                                            .autoRenewalDisabledSuccess,
                                    ),
                        )
                    SubscriptionManageActiveState(
                        catalog,
                        status,
                        catalog.tiers.first { it.id == type },
                    )
                }
            }
        model.preparePreview(
            state,
        )
        return model
    }
}
