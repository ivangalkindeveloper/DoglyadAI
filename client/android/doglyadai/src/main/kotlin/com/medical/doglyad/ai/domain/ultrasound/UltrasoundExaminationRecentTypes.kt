package com.medical.doglyad.ai.domain
object UltrasoundExaminationRecentTypes {
    const val maximumCount = 3

    fun recording(
        id: String,
        existingIds: List<String>,
    ): List<String> =
        (listOf(
                id,
            ) + existingIds.filter { it != id })
            .take(
                maximumCount,
            )

    fun available(
        existingIds: List<String>,
        availableIds: Set<String>,
    ): List<String> =
        existingIds
            .filter { it in availableIds }
            .distinct()
            .take(
                maximumCount,
            )
}
