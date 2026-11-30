package com.medical.doglyad.ai.tests

import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.os.Bundle
import android.util.Base64
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.database.DEncryptedStore
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LocalEvidenceInstrumentedTest constructor() {
    @Test
    fun readsPersistedGroupsWithoutExportingFieldValues() {
        val arguments = InstrumentationRegistry.getArguments()
        val run =
            arguments.getString(
                "regressionLocalEvidenceRun",
            )
        if (run == null) {
            val original =
                group(
                    mapOf(
                        "template.one" to "before",
                    ),
                )
            assertEquals(
                1,
                original.getInt(
                    "count",
                ),
            )
            assertEquals(
                64,
                original
                    .getString(
                        "sha256",
                    )
                    .length,
            )
            assertNotEquals(
                original.getString(
                    "sha256",
                ),
                group(
                        mapOf(
                            "template.one" to "after",
                        ),
                    )
                    .getString(
                        "sha256",
                    ),
            )
            return
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        require(
            context.packageName ==
                "com.medical.doglyad.ai.local",
        )
        val id =
            UUID.fromString(
                run,
            )
        check(
            File(
                    context.cacheDir,
                    "regression-local-$id.request",
                )
                .delete(),
        )
        val values = runBlocking {
            DEncryptedStore(
                    context,
                )
                .readAll(
                    "",
                )
        }
        val legalDate =
            arguments.getString(
                "regressionConsentDate",
            )
        if (legalDate != null) {
            val phase =
                arguments.getString(
                    "regressionConsentPhase",
                )
            require(
                phase == "before" || phase == "after",
            )
            check(
                values["isOnBoardingCompleted"] == "true",
            )
            val accepted =
                requireNotNull(
                    values["acceptedLegalDocumentDate"],
                )
            val expected =
                java.time.Instant.parse(
                    legalDate,
                )
            check(
                java.time.Instant.parse(
                    accepted,
                ) == expected,
            )
            val resulting =
                if (phase == "before")
                    expected
                        .minusSeconds(
                            86400,
                        )
                        .toString()
                else accepted
            if (phase == "before") {
                val store =
                    DEncryptedStore(
                        context,
                    )
                runBlocking {
                    store.write(
                        "acceptedLegalDocumentDate",
                        resulting,
                    )
                    check(
                        store.readAll(
                            "",
                        ) ==
                            values +
                                ("acceptedLegalDocumentDate" to
                                    resulting),
                    )
                }
            }
            InstrumentationRegistry.getInstrumentation()
                .sendStatus(
                    0,
                    Bundle().apply {
                        putString(
                            "regressionConsentEvidence",
                            "$phase|$accepted|$resulting",
                        )
                    },
                )
        }
        val preferenceKeys =
            setOf(
                "settingsAI",
                "userEmail",
                "isRecommendationsIncluded",
                "isPhotoRemarks",
                "isDescriptionRemarks",
                "isRemarksVisible",
                "isOnBoardingCompleted",
                "acceptedLegalDocumentDate",
                "selectedUltrasoundExaminationTemplateId",
            )
        val preferences = values.filterKeys { it in preferenceKeys }
        val snapshot =
            JSONObject()
                .put(
                    "reports",
                    group(
                        values.filterKeys {
                            it.startsWith(
                                "report.",
                            )
                        },
                    ),
                )
                .put(
                    "templates",
                    group(
                        values.filterKeys {
                            it.startsWith(
                                "template.",
                            )
                        },
                    ),
                )
                .put(
                    "draft",
                    group(
                        values.filterKeys { it == "draft" },
                    ),
                )
                .put(
                    "settings",
                    group(
                        preferences,
                    ),
                )
        snapshot.put(
            "presentPreferences",
            JSONArray(
                preferences.keys.sorted(),
            ),
        )
        val storedAI =
            preferences["settingsAI"]?.let(
                ::JSONObject,
            ) ?: JSONObject()
        val settings = JSONObject()
        for (key in
            listOf(
                "selectedNeuralModelId",
                "isMarkdown",
                "temperature",
                "maxTokens",
            )) {
            settings.put(
                key,
                storedAI.opt(
                    key,
                ) ?: JSONObject.NULL,
            )
        }
        snapshot.put(
            "settingsAIValues",
            settings,
        )
        val photos =
            values["draft"]?.let {
                JSONObject(
                        it,
                    )
                    .getJSONArray(
                        "photos",
                    )
            } ?: JSONArray()
        val aspects = JSONArray()
        for (i in 0 until photos.length()) {
            val photo =
                Base64.decode(
                    photos
                        .getJSONObject(
                            i,
                        )
                        .getString(
                            "data",
                        ),
                    Base64.DEFAULT,
                )
            val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(
                photo,
                0,
                photo.size,
                size,
            )
            check(
                size.outWidth > 0 && size.outHeight > 0,
            )
            val orientation =
                ByteArrayInputStream(
                        photo,
                    )
                    .use {
                        ExifInterface(
                                it,
                            )
                            .getAttributeInt(
                                ExifInterface
                                    .TAG_ORIENTATION,
                                ExifInterface
                                    .ORIENTATION_NORMAL,
                            )
                    }
            val isRotated =
                orientation in
                    setOf(
                        ExifInterface.ORIENTATION_TRANSPOSE,
                        ExifInterface.ORIENTATION_ROTATE_90,
                        ExifInterface.ORIENTATION_TRANSVERSE,
                        ExifInterface.ORIENTATION_ROTATE_270,
                    )
            aspects.put(
                when {
                    size.outWidth == size.outHeight -> "square"
                    (size.outWidth > size.outHeight) != isRotated -> "landscape"
                    else -> "portrait"
                },
            )
        }
        snapshot.put(
            "draftPhotoAspects",
            aspects,
        )
        val output =
            File(
                context.cacheDir,
                "regression-local-$id.json",
            )
        check(
            output.createNewFile(),
        )
        val bytes =
            snapshot
                .toString()
                .toByteArray(
                    Charsets.UTF_8,
                )
        output.writeBytes(
            bytes,
        )
        val checksum =
            MessageDigest.getInstance(
                    "SHA-256",
                )
                .digest(
                    bytes,
                )
                .joinToString(
                    "",
                ) {
                    "%02x"
                        .format(
                            it,
                        )
                }
        InstrumentationRegistry.getInstrumentation()
            .sendStatus(
                0,
                Bundle().apply {
                    putString(
                        "regressionSnapshotSha256",
                        checksum,
                    )
                },
            )
    }

    private fun group(
        values: Map<String, String>,
    ): JSONObject {
        val digest =
            MessageDigest.getInstance(
                "SHA-256",
            )
        for ((name, value) in values.toSortedMap()) {
            for (part in
                listOf(
                    name,
                    value,
                )) {
                val bytes =
                    part.toByteArray(
                        Charsets.UTF_8,
                    )
                digest.update(
                    ByteBuffer.allocate(
                            4,
                        )
                        .putInt(
                            bytes.size,
                        )
                        .array(),
                )
                digest.update(
                    bytes,
                )
            }
        }
        return JSONObject()
            .put(
                "count",
                values.size,
            )
            .put(
                "sha256",
                digest.digest().joinToString(
                    "",
                ) {
                    "%02x"
                        .format(
                            it,
                        )
                },
            )
    }
}
