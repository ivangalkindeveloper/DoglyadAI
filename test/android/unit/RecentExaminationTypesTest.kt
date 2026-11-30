package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.UltrasoundExaminationRecentTypes
import org.junit.Assert.*
import org.junit.Test

class RecentExaminationTypesTest constructor() {
    @Test
    fun latestSelectionMovesToFrontWithoutDuplicates() =
        assertEquals(
            listOf(
                "b",
                "a",
                "c",
            ),
            UltrasoundExaminationRecentTypes.recording(
                "b",
                listOf(
                    "a",
                    "b",
                    "c",
                ),
            ),
        )

    @Test
    fun recentTypesAreLimitedToThree() =
        assertEquals(
            listOf(
                "d",
                "a",
                "b",
            ),
            UltrasoundExaminationRecentTypes.recording(
                "d",
                listOf(
                    "a",
                    "b",
                    "c",
                ),
            ),
        )

    @Test
    fun removedTypesAreNotRestored() =
        assertEquals(
            listOf(
                "b",
            ),
            UltrasoundExaminationRecentTypes.available(
                listOf(
                    "a",
                    "b",
                    "b",
                ),
                setOf(
                    "b",
                ),
            ),
        )
}
