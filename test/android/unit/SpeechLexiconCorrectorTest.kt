package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class SpeechLexiconCorrectorTest constructor() {
    private val terms =
        listOf(
            "анэхогенное образование",
            "гиперэхогенное образование",
            "гипоэхогенное образование",
            "изоэхогенное образование",
            "дистальное усиление сигнала",
            "капсула не изменена",
            "капсула прослеживается",
            "кальцинаты визуализируются",
            "кальцинаты не определяются",
            "контуры ровные",
            "контуры неровные",
            "контуры четкие",
            "контуры нечеткие",
            "содержимое однородное",
            "содержимое неоднородное",
            "структура однородная",
            "структура неоднородная",
            "эхогенность повышена",
            "эхогенность снижена",
            "васкуляризация усилена",
            "васкуляризация снижена",
            "асцит не определяется",
        )

    @Test
    fun sameRussianAndEnglishCorrectionsAsIOSPreserveMeasurementsAndPunctuation() {
        val kidney =
            corrector(
                "ru",
                listOf(
                    "почечная лоханка",
                ),
            )
        assertEquals(
            "почечная лоханка 12 мм",
            kidney.correct(
                "почечная лаханка 12 мм",
            ),
        )
        val heart =
            corrector(
                "ru",
                listOf(
                    "митральный клапан",
                ),
            )
        assertEquals(
            "  Митральный\tклапан: сохранён.\n\nЖалоб нет.  ",
            heart.correct(
                "  Митральный\tклопан: сохранён.\n\nЖалоб нет.  ",
            ),
        )
        val english =
            corrector(
                "en",
                listOf(
                    "biparietal diameter",
                    "right ventricle",
                ),
            )
        assertEquals(
            "Biparietal diameter. 67 mm.",
            english.correct(
                "Biparital diameter. 67 mm.",
            ),
        )
        assertEquals(
            "Right ventricle: 49 mm.",
            english.correct(
                "Right ventricle: 49 mm.",
            ),
        )
        val russian =
            corrector(
                "ru",
                terms,
            )
        assertEquals(
            "Анэхогенное образование в левой доле",
            russian.correct(
                "Анехогенное образование в левой доле",
            ),
        )
        assertEquals(
            "дистальное усиление сигнала определяется",
            russian.correct(
                "дистальное усилие сигнала определяется",
            ),
        )
    }

    @Test
    fun correctionsPreserveInflectionSidesNegationAndFieldBoundaries() {
        val english =
            corrector(
                "en",
                listOf(
                    "no thyroid nodule",
                    "renal calculus",
                    "right kidney",
                    "left kidney",
                ),
            )
        for (text in
            listOf(
                "No thyroid nodules.",
                "No renal calculi.",
                "bright kidney 100 mm",
                "left kidney 100 mm",
            )) assertEquals(
            text,
            english.correct(
                text,
            ),
        )
        val russian =
            corrector(
                "ru",
                terms +
                    listOf(
                        "щитовидная железа",
                        "правая почка",
                        "левая почка",
                        "митральный клапан",
                    ),
            )
        for (text in
            terms +
                listOf(
                    "капсула изменена",
                    "Правая доля щитовидной железы объёмом 7,8 мл.",
                    "В правой почке изменений нет.",
                    "митральный. клопан",
                    "митральный: клопан",
                    "митральный; клопан",
                    "использован датчик 7,5 мегагерц линейный",
                )) assertEquals(
            text,
            russian.correct(
                text,
            ),
        )
    }

    @Test
    fun backendMedicalCorrectionsApplyOnlyToTheSelectedExaminationVocabulary() {
        val clinical =
            corrector(
                "ru",
                listOf(
                    "мочевого пузыря",
                    "анэхогенное содержимое",
                    "гиперэхогенной взвеси",
                    "эхопризнаки взвеси",
                ),
            )
        val raw =
            "Стенка 2,7 мм. Содержимое анофагенное с гиперэфагенной взвесью. Эфопризнаки взвеси. Объём мучего пузыря 180 мл. Камней нет."
        val expected =
            "Стенка 2,7 мм. Содержимое анэхогенное с гиперэхогенной взвесью. Эхопризнаки взвеси. Объём мочевого пузыря 180 мл. Камней нет."
        assertEquals(
            expected,
            clinical.correct(
                raw,
            ),
        )
        assertEquals(
            expected,
            clinical.correct(
                expected,
            ),
        )
        assertEquals(
            "Содержимое анофагенное",
            corrector(
                    "ru",
                    listOf(
                        "митральный клапан",
                    ),
                )
                .correct(
                    "Содержимое анофагенное",
                ),
        )
    }

    @Test
    fun nonClinicalSuffixRequiresCompleteEvidenceOfAbsentSpeech() {
        val corrector =
            corrector(
                "ru",
                terms,
            )
        val text = "Камней нет. Продолжение следует..."
        val start =
            text.indexOf(
                "Продолжение",
            )
        val absent =
            DSpeechDecodingSpan(
                start,
                text.length - start,
                -.1,
                0.0,
                1.0,
                "Продолжение следует",
                false,
            )
        assertEquals(
            text,
            corrector.correct(
                text,
            ),
        )
        assertEquals(
            "Камней нет.",
            corrector.correct(
                text,
                listOf(
                    absent,
                ),
            ),
        )
        assertEquals(
            text,
            corrector.correct(
                text,
                listOf(
                    absent.copy(
                        isSpeechDetected = true,
                    ),
                ),
            ),
        )
        assertEquals(
            text,
            corrector.correct(
                text,
                listOf(
                    absent.copy(
                        utf16Length = 1,
                    ),
                ),
            ),
        )
        val finding = "Камней нет."
        assertEquals(
            finding,
            corrector.correct(
                finding,
                listOf(
                    absent.copy(
                        utf16Start = 0,
                        utf16Length = finding.length,
                    ),
                ),
            ),
        )
    }

    @Test
    fun internalLetterCorruptionsMatchTheIOSClinicalTermCorpus() {
        val corrector =
            corrector(
                "ru",
                terms,
            )
        for (term in terms) {
            val variants = mutableListOf<String>()

            for (word in
                term
                    .split(
                        ' ',
                    )
                    .filter { it.length > 4 }) {
                for (index in 1 until word.length - 1) {
                    variants.add(
                        term.replace(
                            word,
                            word.removeRange(
                                index,
                                index + 1,
                            ),
                        ),
                    )
                    val swapped = word.toCharArray()
                    val old = swapped[index]
                    swapped[index] = swapped[index + 1]
                    swapped[index + 1] = old
                    variants.add(
                        term.replace(
                            word,
                            swapped.concatToString(),
                        ),
                    )
                    val replaced = word.toCharArray()
                    replaced[index] = 'о'
                    variants.add(
                        term.replace(
                            word,
                            replaced.concatToString(),
                        ),
                    )
                }
            }
            for (variant in variants) {
                val result =
                    corrector.correct(
                        variant,
                    )
                assertTrue(
                    "$variant became $result instead of $term",
                    result == term || result !in terms,
                )
            }
        }
    }

    private fun corrector(
        language: String,
        terms: List<String>,
    ): DSpeechLexiconCorrector {
        val localization =
            Json.decodeFromJsonElement<
                DSpeechLexiconLocalization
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
                        "speech",
                    ),
            )
        return DSpeechLexiconCorrector(
            terms,
            localization,
        )
    }
}
