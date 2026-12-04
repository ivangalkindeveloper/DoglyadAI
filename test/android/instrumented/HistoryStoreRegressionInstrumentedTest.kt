package com.medical.doglyad.ai.tests

import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.database.DDatabase
import com.medical.doglyad.ai.database.DEncryptedStore
import com.medical.doglyad.ai.database.UltrasoundExaminationDraftDB
import com.medical.doglyad.ai.database.UltrasoundExaminationDraftPhotoDB
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryStoreRegressionInstrumentedTest constructor() {
    @Test
    fun clearedDraftRemainsAbsentAfterReopeningStore() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "regression-draft-clear"
        val db =
            DDatabase(
                DEncryptedStore(
                    context,
                    name,
                ),
            )
        val old = db.examinationDraft.generation
        val photo =
            UltrasoundExaminationDraftPhotoDB(
                "first",
                0,
                "data",
                null,
            )
        val form =
            UltrasoundExaminationDraftDB(
                "007",
                "Fixture",
                "female",
                "1990-01-01",
                "",
                "",
                "",
                "",
                true,
                emptyList(),
            )
        db.examinationDraft.replaceDraftPhotos(
            old,
            listOf(
                photo,
            ),
            form,
        )
        db.clearAll()
        assertTrue(
            runCatching {
                    db.examinationDraft.replaceDraftPhotos(
                        old,
                        listOf(
                            photo,
                        ),
                        form,
                    )
                }
                .exceptionOrNull()
                is kotlinx.coroutines.CancellationException,
        )
        val reopened =
            DDatabase(
                DEncryptedStore(
                    context,
                    name,
                ),
            )
        assertNull(
            reopened.examinationDraft.fetchDraft { it },
        )
    }

    @Test
    fun failedFileReplacementPreservesClinicalDataAndAllowsRetry() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val directory =
            Files.createTempDirectory(
                    target.noBackupFilesDir.toPath(),
                    "clinical-reset",
                )
                .toFile()
        val context =
            object :
                ContextWrapper(
                    target,
                ) {
                override fun getNoBackupFilesDir(): File = directory
            }
        val name = "regression-clinical-commit"
        val file =
            File(
                directory,
                "$name.db",
            )
        val database =
            DDatabase(
                DEncryptedStore(
                    context,
                    name,
                ),
            )
        try {
            database.setUserEmail(
                "fixture@example.invalid",
            )
            val original = file.readBytes()
            Files.move(
                file.toPath(),
                File(
                        directory,
                        "$name.db.bak",
                    )
                    .toPath(),
            )
            assertEquals(
                "fixture@example.invalid",
                database.getUserEmail(),
            )
            val generation = database.examinationDraft.generation
            assertTrue(
                File(
                        directory,
                        "$name.db.new",
                    )
                    .createNewFile(),
            )
            assertTrue(
                directory.setWritable(
                    false,
                ),
            )
            try {
                val error = runCatching { database.clearAll() }.exceptionOrNull()
                assertTrue(
                    error is IOException,
                )
            } finally {
                assertTrue(
                    directory.setWritable(
                        true,
                    ),
                )
            }
            assertArrayEquals(
                original,
                file.readBytes(),
            )
            assertEquals(
                generation,
                database.examinationDraft.generation,
            )
            val reopened =
                DDatabase(
                    DEncryptedStore(
                        context,
                        name,
                    ),
                )
            assertEquals(
                "fixture@example.invalid",
                reopened.getUserEmail(),
            )
            database.clearAll()
            assertNull(
                reopened.getUserEmail(),
            )
            assertNotEquals(
                generation,
                database.examinationDraft.generation,
            )
        } finally {
            directory.deleteRecursively()
        }
        Unit
    }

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
