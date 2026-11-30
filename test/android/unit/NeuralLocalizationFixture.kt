package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*
import java.util.Locale
import kotlinx.serialization.json.*

class NeuralLocalizationFixture
constructor(
    private val language: String,
) {
    val locale =
        Locale.forLanguageTag(
            language,
        )
    val localization =
        Json.decodeFromJsonElement<
            DNeuralUltrasoundDictationLocalization
        >(
            Json.parseToJsonElement(
                    checkNotNull(
                            javaClass.getResource(
                                "/voice-$language.json",
                            ),
                        )
                        .readText(),
                )
                .jsonObject
                .getValue(
                    "dictation",
                ),
        )

    fun request(
        text: String,
    ): DNeuralUltrasoundDictationParseRequest =
        DNeuralUltrasoundDictationParseRequest(
            text = text,
            examinationTypeId = "kidneys",
            examinationTypeTitle = "",
            locale = locale,
            allowedFields =
                DNeuralUltrasoundVoiceFieldId.entries,
            localization = localization,
        )
}
