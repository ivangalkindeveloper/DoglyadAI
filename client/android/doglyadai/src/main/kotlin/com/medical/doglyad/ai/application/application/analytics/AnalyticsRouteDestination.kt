package com.medical.doglyad.ai.application.analytics

sealed class AnalyticsRouteDestination private constructor() {
    data class BottomSheet
    constructor(
        val bottomSheet: AnalyticsBottomSheet,
    ) : AnalyticsRouteDestination()

    data class Screen
    constructor(
        val screen: AnalyticsScreen,
    ) : AnalyticsRouteDestination()
}
