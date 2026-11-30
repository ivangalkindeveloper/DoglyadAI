import DoglyadAISpeech
import Foundation
import Testing

struct DSpeechLexiconCorrectorTests {
    private static let terms = [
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
    ]
    private let corrector = DSpeechLexiconCorrector(
        terms: terms,
        localization: VoiceLocalizationTestSupport.speech(
            locale: Locale(
                identifier: "ru",
            ),
        ),
    )

    init() {}

    @Test(
        "Type-specific medical phrases repair spelling without touching measurements",
    )
    func correctsTypeSpecificTerms() {
        let kidney = DSpeechLexiconCorrector(
            terms: ["почечная лоханка"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        let heart = DSpeechLexiconCorrector(
            terms: ["митральный клапан"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )

        #expect(
            kidney.correct(
                text: "почечная лаханка 12 мм",
            ) == "почечная лоханка 12 мм",
        )
        #expect(
            heart.correct(
                text: "митральный клопан не изменен",
            ) == "митральный клапан не изменен",
        )
        #expect(
            heart.correct(
                text: "Митральный клопан: не изменен.",
            ) == "Митральный клапан: не изменен.",
        )
    }

    @Test(
        "Clinical phrase correction preserves dictated punctuation and field boundaries",
    )
    func preservesPunctuation() {
        let corrector = DSpeechLexiconCorrector(
            terms: ["biparietal diameter", "right ventricle"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "en",
                ),
            ),
        )
        #expect(
            corrector.correct(
                text: "Biparital diameter. 67 mm.",
            ) == "Biparietal diameter. 67 mm.",
        )
        #expect(
            corrector.correct(
                text: "Right ventricle: 49 mm.",
            ) == "Right ventricle: 49 mm.",
        )
    }

    @Test(
        "A canonical singular does not overwrite a correctly dictated plural",
    )
    func preservesEnglishInflection() {
        let corrector = DSpeechLexiconCorrector(
            terms: ["no thyroid nodule", "renal calculus"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "en",
                ),
            ),
        )
        #expect(
            corrector.correct(
                text: "No thyroid nodules.",
            ) == "No thyroid nodules.",
        )
        #expect(
            corrector.correct(
                text: "No renal calculi.",
            ) == "No renal calculi.",
        )
    }

    @Test(
        "Russian case endings are preserved instead of replaced with a dictionary form",
    )
    func preservesRussianInflection() {
        let corrector = DSpeechLexiconCorrector(
            terms: ["щитовидная железа", "правая почка"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        #expect(
            corrector.correct(
                text: "Правая доля щитовидной железы объёмом 7,8 мл.",
            )
                == "Правая доля щитовидной железы объёмом 7,8 мл.",
        )
        #expect(
            corrector.correct(
                text: "В правой почке изменений нет.",
            ) == "В правой почке изменений нет.",
        )
        #expect(
            DSpeechLexiconCorrector(
                terms: ["желчный пузырь"],
                localization: VoiceLocalizationTestSupport.speech(
                    locale: Locale(
                        identifier: "ru",
                    ),
                ),
            ).correct(
                text: "Жёлчный пузырь не изменён.",
            )
                == "Жёлчный пузырь не изменён.",
        )
    }

    @Test(
        "Correction retains original spaces, newlines, and punctuation",
    )
    func preservesWhitespace() {
        let corrector = DSpeechLexiconCorrector(
            terms: ["митральный клапан"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        #expect(
            corrector.correct(
                text: "  Митральный\tклопан: сохранён.\n\nЖалоб нет.  ",
            )
                == "  Митральный\tклапан: сохранён.\n\nЖалоб нет.  ",
        )
    }

    @Test(
        "A dictionary phrase cannot join words across sentence or field boundaries",
    )
    func respectsSentenceBoundaries() {
        let corrector = DSpeechLexiconCorrector(
            terms: ["митральный клапан"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        for text in ["митральный. клопан", "митральный: клопан", "митральный; клопан"] {
            #expect(
                corrector.correct(
                    text: text,
                ) == text,
            )
        }
    }

    @Test(
        "A phonetic vowel variant resolves to the canonical term",
    )
    func correctsPhoneticVariant() {
        #expect(
            corrector.correct(
                text: "анехогенное образование в правой доле",
            )
                == "анэхогенное образование в правой доле",
        )
    }

    @Test(
        "A missing syllable in the middle of a phrase is restored",
    )
    func correctsMissingSyllable() {
        #expect(
            corrector.correct(
                text: "дистальное усилие сигнала определяется",
            )
                == "дистальное усиление сигнала определяется",
        )
    }

    @Test(
        "A longer term wins over a nested shorter term",
    )
    func prefersLongerTerm() {
        #expect(
            corrector.correct(
                text: "дистальное усиление сигнала",
            )
                == "дистальное усиление сигнала",
        )
    }

    @Test(
        "Negation is not added to a phrase",
    )
    func neverAddsNegation() {
        #expect(
            corrector.correct(
                text: "капсула изменена",
            ) == "капсула изменена",
        )
    }

    @Test(
        "Existing negation is not removed",
    )
    func neverRemovesNegation() {
        #expect(
            corrector.correct(
                text: "капсула не изменена",
            ) == "капсула не изменена",
        )
    }

    @Test(
        "A similar sounding clinical phrase cannot add or change the side",
    )
    func neverChangesSide() {
        let english = DSpeechLexiconCorrector(
            terms: ["right kidney", "left kidney"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "en",
                ),
            ),
        )
        #expect(
            english.correct(
                text: "bright kidney 100 mm",
            ) == "bright kidney 100 mm",
        )
        #expect(
            english.correct(
                text: "left kidney 100 mm",
            ) == "left kidney 100 mm",
        )

        let russian = DSpeechLexiconCorrector(
            terms: ["правая почка", "левая почка"],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        #expect(
            russian.correct(
                text: "правая почка 100 мм",
            ) == "правая почка 100 мм",
        )
        #expect(
            russian.correct(
                text: "левая почка 100 мм",
            ) == "левая почка 100 мм",
        )
    }

    @Test(
        "Prefixed opposites are not substituted for one another",
        arguments: [
            "содержимое однородное",
            "содержимое неоднородное",
            "структура однородная",
            "структура неоднородная",
            "контуры ровные",
            "контуры неровные",
            "контуры четкие",
            "контуры нечеткие",
        ],
    )
    func keepsPrefixedOpposites(
        term: String,
    ) {
        #expect(
            corrector.correct(
                text: term,
            ) == term,
        )
    }

    @Test(
        "Other semantic opposites are not substituted for one another",
        arguments: [
            "эхогенность повышена",
            "эхогенность снижена",
            "васкуляризация усилена",
            "васкуляризация снижена",
        ],
    )
    func keepsOpposites(
        term: String,
    ) {
        #expect(
            corrector.correct(
                text: term,
            ) == term,
        )
    }

    @Test(
        "Similar lesion types are not substituted for one another",
    )
    func keepsEchogenicityFamily() {
        for term in [
            "анэхогенное образование",
            "гиперэхогенное образование",
            "гипоэхогенное образование",
            "изоэхогенное образование",
        ] {
            #expect(
                corrector.correct(
                    text: term,
                ) == term,
            )
        }
    }

    @Test(
        "Phrases containing numbers remain unchanged",
    )
    func keepsPhrasesWithNumbers() {
        let text = "использован датчик 7,5 мегагерц линейный"
        #expect(
            corrector.correct(
                text: text,
            ) == text,
        )
    }

    @Test(
        "Speech outside the lexicon remains unchanged",
        arguments: [
            "жалобы на боли в правом подреберье",
            "печень увеличена в размерах",
            "пациент иван мужчина рост метр семьдесят четыре",
            "сохранено двенадцать снимков и три видео",
        ],
    )
    func keepsUnrelatedSpeech(
        text: String,
    ) {
        #expect(
            corrector.correct(
                text: text,
            ) == text,
        )
    }

    @Test(
        "An empty lexicon makes the corrector an identity function",
    )
    func emptyLexiconIsIdentity() {
        let emptyCorrector = DSpeechLexiconCorrector(
            terms: [],
            localization: VoiceLocalizationTestSupport.speech(
                locale: Locale(
                    identifier: "ru",
                ),
            ),
        )
        #expect(
            emptyCorrector.correct(
                text: "анехогенное образование",
            ) == "анехогенное образование",
        )
    }

    @Test(
        "Empty text is handled safely",
    )
    func handlesEmptyText() {
        #expect(
            corrector.correct(
                text: "",
            ) == "",
        )
    }

    @Test(
        "Leading capitalization is preserved during substitution",
    )
    func preservesLeadingCase() {
        #expect(
            corrector.correct(
                text: "Анехогенное образование в левой доле",
            )
                == "Анэхогенное образование в левой доле",
        )
    }

    @Test(
        "Corrupting a term never turns it into another dictionary term",
    )
    func neverFlipsOneTermIntoAnother() {
        let vocabulary = Set(
            Self.terms,
        )

        for term in Self.terms {
            for corrupted in Self.corruptions(
                of: term,
            ) {
                let result = corrector.correct(
                    text: corrupted,
                )
                guard result != term else {
                    continue
                }

                #expect(
                    !vocabulary.contains(
                        result,
                    ),
                    "\(corrupted) became \(result) instead of \(term)",
                )
            }
        }
    }

    private static func corruptions(
        of term: String,
    ) -> [String] {
        var results: [String] = []

        for word in term.split(
            separator: " ",
        ) where word.count > 4 {
            let characters = Array(
                word,
            )
            for index in 1 ..< (characters.count - 1) {
                var dropped = characters
                dropped.remove(
                    at: index,
                )
                results.append(
                    term.replacingOccurrences(
                        of: String(
                            word,
                        ),
                        with: String(
                            dropped,
                        ),
                    ),
                )

                var swapped = characters
                swapped.swapAt(
                    index,
                    index + 1,
                )
                results.append(
                    term.replacingOccurrences(
                        of: String(
                            word,
                        ),
                        with: String(
                            swapped,
                        ),
                    ),
                )

                var replaced = characters
                replaced[
                    index,
                ] = "о"
                results.append(
                    term.replacingOccurrences(
                        of: String(
                            word,
                        ),
                        with: String(
                            replaced,
                        ),
                    ),
                )
            }
        }

        return results
    }
}
