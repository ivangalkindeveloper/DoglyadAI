package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.error.ErrorRootViewModel
import com.medical.doglyad.ai.core.initialization.InitializationError
import com.medical.doglyad.ai.domain.UpdateConfig
import com.medical.doglyad.ai.utility.store.*
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class UpdateConfigTest constructor() {
    private val update =
        UpdateConfig(
            "https://fixture.invalid/ru/package",
            "https://fixture.invalid/play?id=app",
        )

    @Test
    fun allFullStoreURLsRoundTripAndEveryFieldIsRequired() {
        val encoded =
            Json.encodeToString(
                update,
            )
        assertEquals(
            update,
            Json.decodeFromString<UpdateConfig>(
                encoded,
            ),
        )
        val document =
            Json.parseToJsonElement(
                    encoded,
                )
                .jsonObject
        for (key in document.keys) {
            val incomplete =
                JsonObject(
                        document.filterKeys { it != key },
                    )
                    .toString()
            assertThrows(
                SerializationException::class.java,
            ) {
                Json.decodeFromString<UpdateConfig>(
                    incomplete,
                )
            }
        }
    }

    @Test
    fun appleFieldsAreIgnoredAndAreNotEncoded() {
        val json = Json { ignoreUnknownKeys = true }
        val source =
            Json.parseToJsonElement(
                    Json.encodeToString(
                        update,
                    ),
                )
                .jsonObject
        val wire =
            JsonObject(
                    source + ("appleUpdateUrl" to JsonNull),
                )
                .toString()
        val decoded =
            json.decodeFromString<UpdateConfig>(
                wire,
            )
        assertEquals(
            update,
            decoded,
        )
        assertEquals(
            setOf(
                "ruStoreUpdateUrl",
                "googlePlayUpdateUrl",
            ),
            json
                .parseToJsonElement(
                    json.encodeToString(
                        decoded,
                    ),
                )
                .jsonObject
                .keys,
        )
    }

    @Test
    fun installSourceIsReadAgainAndUnknownOrUnreadableSourcesHaveNoDefaultStore() {
        var installer: String? = "ru.vk.store"
        val factory = StoreFactory { installer }
        assertEquals(
            StoreType.ruStore,
            factory.make(),
        )
        installer = "com.android.vending"
        assertEquals(
            StoreType.googlePlay,
            factory.make(),
        )
        for (unknown in
            listOf(
                null,
                "",
                "com.android.shell",
                "unknown.store",
            )) {
            installer = unknown
            assertNull(
                factory.make(),
            )
        }
        assertNull(
            StoreFactory { throw SecurityException() }.make(),
        )
    }

    @Test
    fun updateReadsCurrentInstallerForEachActionAndFallsBackToTheExplicitChoice() {
        var installer: String? = "ru.vk.store"
        val opened = mutableListOf<String>()
        val model =
            ErrorRootViewModel(
                InitializationError.newVersion(
                    update,
                ),
                null,
                opened::add,
                StoreFactory { installer },
            )
        model.onTapNewVersionUpdate()
        installer = "com.android.vending"
        model.onTapNewVersionUpdate()
        installer = null
        model.onTapNewVersionUpdate()
        assertNull(
            (model.state.value as com.medical.doglyad.ai.application.error.ErrorRootNewVersionState)
                .store,
        )
        assertEquals(
            2,
            opened.size,
        )
        model.onTapNewVersionUpdate(
            StoreType.ruStore,
        )
        installer = "ru.vk.store"
        model.onTapNewVersionUpdate(
            StoreType.googlePlay,
        )
        assertEquals(
            listOf(
                update.ruStoreUpdateUrl,
                update.googlePlayUpdateUrl,
                update.ruStoreUpdateUrl,
                update.googlePlayUpdateUrl,
            ),
            opened,
        )
    }
}
