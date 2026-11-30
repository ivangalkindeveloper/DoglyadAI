package com.medical.doglyad.ai.tests

import android.content.Context
import com.medical.doglyad.ai.database.DEncryptedStore
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

internal object ReportVersionEvidence {
    fun save(
        context: Context,
        nonce: UUID,
    ): String {
        require(
            context.packageName ==
                "com.medical.doglyad.ai.local",
        )
        val matches =
            runBlocking {
                    DEncryptedStore(
                            context,
                        )
                        .readAll(
                            "report.",
                        )
                }
                .values
                .map(
                    ::JSONObject,
                )
                .filter {
                    val data =
                        it.getJSONObject(
                            "examinationData",
                        )
                    data.getString(
                        "patientName",
                    ) == "Regression REG-DETAIL" &&
                        data.getString(
                            "examinationNumber",
                        ) == "REG-DETAIL"
                }
        require(
            matches.size <= 1,
        )
        val result =
            JSONObject()
                .put(
                    "report",
                    matches
                        .singleOrNull()
                        ?.let(
                            ::snapshot,
                        ) ?: JSONObject.NULL,
                )
        val bytes =
            result
                .toString()
                .toByteArray(
                    Charsets.UTF_8,
                )
        val file =
            File(
                context.cacheDir,
                "regression-report-$nonce.json",
            )
        check(
            file.createNewFile(),
        )
        file.writeBytes(
            bytes,
        )
        return checksum(
            bytes,
        )
    }

    private fun snapshot(
        report: JSONObject,
    ): JSONObject {
        val data =
            report.getJSONObject(
                "examinationData",
            )
        val versions =
            JSONArray()
                .put(
                    version(
                        report.getJSONObject(
                            "actualModelReport",
                        ),
                        true,
                    ),
                )
        val previous =
            report.getJSONArray(
                "previousModelReports",
            )
        for (index in 0 until previous.length()) versions
            .put(
                version(
                    previous.getJSONObject(
                        index,
                    ),
                    false,
                ),
            )
        return JSONObject()
            .put(
                "id",
                UUID.fromString(
                        report.getString(
                            "id",
                        ),
                    )
                    .toString(),
            )
            .put(
                "examinationSha256",
                checksum(
                    data
                        .toString()
                        .toByteArray(
                            Charsets.UTF_8,
                        ),
                ),
            )
            .put(
                "photoCount",
                data
                    .optJSONArray(
                        "photos",
                    )
                    ?.length() ?: 0,
            )
            .put(
                "versions",
                versions,
            )
    }

    private fun version(
        value: JSONObject,
        isActual: Boolean,
    ): JSONObject =
        JSONObject()
            .put(
                "id",
                UUID.fromString(
                        value.getString(
                            "id",
                        ),
                    )
                    .toString(),
            )
            .put(
                "actual",
                isActual,
            )
            .put(
                "modelId",
                value.getString(
                    "modelId",
                ),
            )
            .put(
                "status",
                value
                    .getJSONObject(
                        "generation",
                    )
                    .getString(
                        "status",
                    ),
            )
            .put(
                "description",
                value.getString(
                    "reportDescription",
                ),
            )
            .put(
                "conclusion",
                value.getString(
                    "conclusion",
                ),
            )
            .put(
                "recommendations",
                value.opt(
                    "recommendations",
                ) ?: JSONObject.NULL,
            )
            .put(
                "descriptionRemarks",
                value.opt(
                    "descriptionRemarks",
                ) ?: JSONObject.NULL,
            )

    private fun checksum(
        bytes: ByteArray,
    ): String =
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
}
