package com.medical.doglyad.ai.module.webdocument

import android.content.Context
import android.util.Base64
import com.medical.doglyad.ai.application.l10n.L10NKey

enum class WebDocumentPreviewDocument {
    privacyPolicy,
    termsAndConditions;

    fun html(
        context: Context,
    ): String {
        val folder =
            when (this) {
                privacyPolicy -> "privacy-policy"
                termsAndConditions -> "terms-and-conditions"
            }
        val css =
            context.assets
                .open(
                    "styles.css",
                )
                .bufferedReader()
                .use { it.readText() }
                .replace(
                    Regex(
                        "url\\('([^']+)'\\)",
                    ),
                ) { match ->
                    val path = match.groupValues[1]
                    require(
                        path.startsWith(
                            "fonts/",
                        ) &&
                            path.endsWith(
                                ".woff2",
                            ),
                    )
                    val data =
                        context.assets
                            .open(
                                path,
                            )
                            .use { it.readBytes() }
                    "url('data:font/woff2;base64,${Base64.encodeToString(data, Base64.NO_WRAP)}')"
                }
        val js =
            context.assets
                .open(
                    "document.js",
                )
                .bufferedReader()
                .use { it.readText() }
        return context.assets
            .open(
                "$folder/index.html",
            )
            .bufferedReader()
            .use { it.readText() }
            .replace(
                "<link rel=\"stylesheet\" href=\"../styles.css\">",
                "<style>$css</style>",
            )
            .replace(
                "<script src=\"../document.js\"></script>",
                "<script>$js</script>",
            )
    }

    fun arguments(
        container:
            com.medical.doglyad.ai.core.DependencyContainer,
    ): WebDocumentArguments =
        when (this) {
            privacyPolicy ->
                WebDocumentArguments(
                    container.applicationConfig.legal
                        .privacyPolicyUrl,
                    container.l10n[
                            L10NKey.privacyPolicyTitle],
                )
            termsAndConditions ->
                WebDocumentArguments(
                    container.applicationConfig.legal
                        .termsAndConditionsUrl,
                    container.l10n[
                            L10NKey.termsAndConditionsTitle],
                )
        }
}
