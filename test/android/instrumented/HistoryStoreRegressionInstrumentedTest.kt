package com.medical.doglyad.ai.tests

import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.database.DDatabase
import com.medical.doglyad.ai.database.DEncryptedStore
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryStoreRegressionInstrumentedTest constructor() {
    @Test
    fun aFreshStoreReadsAllSeededHistoryPages() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val run =
            InstrumentationRegistry.getArguments()
                .getString(
                    "regressionHistoryRun",
                )
        val databaseName =
            if (run == null) "regression-history"
            else {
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
                            "regression-history-$id",
                        )
                        .delete(),
                )
                "clinical"
            }
        val database =
            DDatabase(
                DEncryptedStore(
                    context,
                    databaseName,
                ),
            )
        runBlocking {
            if (run == null) database.clearAll()
            try {
                assertEquals(
                    0,
                    database.examinationReports
                        .fetchExaminationReportsCount(),
                )
                HistoryRegressionFixture.seed {
                    database.examinationReports
                        .setExaminationReport(
                            it.toDB(),
                        )
                }
                val reopened =
                    DDatabase(
                            DEncryptedStore(
                                context,
                                databaseName,
                            ),
                        )
                        .examinationReports
                assertEquals(
                    41,
                    reopened.fetchExaminationReportsCount(),
                )
                val names =
                    (0..2).flatMap { page ->
                        reopened.fetchExaminationReports(
                            20,
                            page * 20,
                        ) { rows ->
                            rows.map { it.examinationData.patientName }
                        }
                    }
                assertEquals(
                    (41 downTo 1).map {
                        "History " +
                            it.toString()
                                .padStart(
                                    3,
                                    '0',
                                )
                    },
                    names,
                )
            } finally {
                if (run == null) database.clearAll()
            }
        }
    }
}
