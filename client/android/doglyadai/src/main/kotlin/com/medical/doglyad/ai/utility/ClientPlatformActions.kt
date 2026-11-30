package com.medical.doglyad.ai.utility

import android.content.*
import android.net.Uri

class ClientPlatformActions
constructor(
    private val context: Context,
) {
    fun copy(
        text: String,
    ) {
        (context.getSystemService(
                Context.CLIPBOARD_SERVICE,
            ) as ClipboardManager)
            .setPrimaryClip(
                ClipData.newPlainText(
                    "DoglyadAI",
                    text,
                ),
            )
    }

    fun open(
        url: String,
    ) {
        val uri =
            Uri.parse(
                url,
            )
        require(
            uri.scheme in
                listOf(
                    "https",
                    "http",
                    "mailto",
                ),
        )
        context.startActivity(
            Intent(
                    Intent.ACTION_VIEW,
                    uri,
                )
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK,
                ),
        )
    }

    fun openMail(
        subject: String,
        body: String,
        recipient: String? = null,
    ) {
        val uri =
            Uri.parse(
                "mailto:" +
                    Uri.encode(
                        recipient.orEmpty(),
                        "@",
                    ) +
                    "?subject=" +
                    Uri.encode(
                        subject,
                    ) +
                    "&body=" +
                    Uri.encode(
                        body,
                    ),
            )
        try {
            context.startActivity(
                Intent(
                        Intent.ACTION_SENDTO,
                        uri,
                    )
                    .addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK,
                    ),
            )
        } catch (
        _: ActivityNotFoundException,
        ) {}
    }

    fun openSettings() {
        context.startActivity(
            Intent(
                    android.provider.Settings
                        .ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse(
                        "package:${context.packageName}",
                    ),
                )
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK,
                ),
        )
    }

    fun share(
        text: String,
    ) {
        context.startActivity(
            Intent.createChooser(
                    Intent(
                            Intent.ACTION_SEND,
                        )
                        .setType(
                            "text/plain",
                        )
                        .putExtra(
                            Intent.EXTRA_TEXT,
                            text,
                        ),
                    null,
                )
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK,
                ),
        )
    }
}
