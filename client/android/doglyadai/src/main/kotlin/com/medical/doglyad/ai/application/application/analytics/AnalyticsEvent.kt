package com.medical.doglyad.ai.application.analytics

enum class AnalyticsEvent(
    val rawValue: String,
) {
    actionCompleted(
        "action_completed",
    ),
    applicationOpened(
        "application_opened",
    ),
    bottomSheetViewed(
        "bottom_sheet_viewed",
    ),
    buttonTapped(
        "button_tapped",
    ),
    screenViewed(
        "screen_view",
    ),
}
