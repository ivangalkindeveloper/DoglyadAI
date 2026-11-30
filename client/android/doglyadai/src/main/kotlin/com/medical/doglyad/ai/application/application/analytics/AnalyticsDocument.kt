package com.medical.doglyad.ai.application.analytics

import java.net.URI

enum class AnalyticsDocument(
    val rawValue: String,
) {
    privacyPolicy(
        "privacy_policy",
    ),
    termsAndConditions(
        "terms_and_conditions",
    ),
    other(
        "other",
    );

    companion object {
        fun from(
            url: String,
        ): AnalyticsDocument {
            val path =
                URI(
                        url,
                    )
                    .path
                    .orEmpty()
            return when {
                path.contains(
                    "privacy-policy",
                ) -> privacyPolicy
                path.contains(
                    "terms-and-conditions",
                ) -> termsAndConditions
                else -> other
            }
        }
    }
}
