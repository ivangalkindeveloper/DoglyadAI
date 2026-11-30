package com.medical.doglyad.ai.utility.mock

import android.content.Context
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionpaywall.*
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlinx.serialization.json.*

class SubscriptionPaywallPreviewFactory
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
    private val plans =
        catalog.products.map { plan ->
            val format =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag(
                            "ru",
                        ),
                    )
                    .apply {
                        currency =
                            Currency.getInstance(
                                plan.price.currencyIso2Code,
                            )
                    }
            SubscriptionPlan(
                plan.id,
                SubscriptionSource.robokassa,
                plan.entitlement,
                plan.period,
                plan.title,
                plan.priceTemplate.replace(
                    "{price}",
                    format.format(
                        plan.price.amountMinor
                            .toBigDecimal()
                            .movePointLeft(
                                2,
                            ),
                    ),
                ),
                format.format(
                    plan.price.oldAmountMinor
                        .toBigDecimal()
                        .movePointLeft(
                            2,
                        ),
                ),
                plan.price,
            )
        }
    private val content =
        SubscriptionPaywallSuccessState(
            catalog.tiers,
            plans,
            SubscriptionType.pro,
            plans
                .first { it.type == SubscriptionType.pro }
                .id,
        )

    enum class Scenario {
        loading,
        failed,
        available,
        renewalOff,
        purchasing,
        operationFailed,
        pending,
        completed,
    }

    fun makeViewModel(
        scenario: Scenario,
    ): SubscriptionPaywallViewModel {
        val model =
            SubscriptionPaywallViewModel(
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
                purchase = factory.onPurchase,
                restorePurchases =
                    factory.onRestorePurchases,
                checkPurchase = factory.onCheckPurchase,
            )
        val state =
            when (scenario) {
                Scenario.loading -> SubscriptionPaywallCatalogLoadingState()
                Scenario.failed ->
                    SubscriptionPaywallCatalogErrorState(
                        factory.l10n[
                                L10NKey
                                    .errorUnknownDescription],
                    )
                Scenario.available,
                Scenario.completed -> content
                Scenario.renewalOff ->
                    content.copy(
                        isAutoRenewing = false,
                    )
                Scenario.purchasing ->
                    SubscriptionPaywallPurchaseLoadingState(
                        content,
                        content.selectedPlan!!,
                    )
                Scenario.operationFailed ->
                    SubscriptionPaywallOperationErrorState(
                        factory.l10n[
                                L10NKey
                                    .subscriptionPurchaseErrorDescription],
                        content,
                    )
                Scenario.pending ->
                    SubscriptionPaywallPaymentPendingState(
                        content,
                    )
            }
        model.preparePreview(
            state,
        )
        return model
    }
}
