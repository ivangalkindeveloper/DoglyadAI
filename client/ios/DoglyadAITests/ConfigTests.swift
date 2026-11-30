@testable import DoglyadAI
import Foundation
import Testing

struct ConfigTests {
    init() {}

    @Test
    func nullConfigSectionsUseDefaults() throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        for key in ["isServiceAvailable", "actualVersion", "network", "ultrasound", "history"] {
            document[
                key,
            ] = NSNull()
        }
        let config = try JSONDecoder().decode(
            ApplicationConfig.self,
            from: JSONSerialization.data(
                withJSONObject: document,
            ),
        )
        #expect(
            config.isServiceAvailable == false,
        )
        #expect(
            config.actualVersion.major == Version.default.major,
        )
        #expect(
            config.network.timeoutIntervalForRequest == NetworkConfig.default.timeoutIntervalForRequest,
        )
        #expect(
            config.ultrasound.scanPhotoMaxNumber == UltrasoundConfig.default.scanPhotoMaxNumber,
        )
        #expect(
            config.history.pageSize == HistoryConfig.default.pageSize,
        )
    }

    @Test
    func unknownEntitlementsAreIgnoredOnlyAfterTheirValuesAreValidated() throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        var entitlements = try #require(
            document[
                "entitlements",
            ] as? [String: Any],
        )
        entitlements[
            "future",
        ] = entitlements[
            "base",
        ]
        document[
            "entitlements",
        ] = entitlements
        let config = try JSONDecoder().decode(
            ApplicationConfig.self,
            from: JSONSerialization.data(
                withJSONObject: document,
            ),
        )
        #expect(
            Set(
                config.entitlements.keys,
            ) == Set(
                ApplicationConfig.default.entitlements.keys,
            ),
        )
        entitlements[
            "future",
        ] = "invalid"
        document[
            "entitlements",
        ] = entitlements
        let data = try JSONSerialization.data(
            withJSONObject: document,
        )
        #expect(
            throws: DecodingError.self,
        ) {
            try JSONDecoder().decode(
                ApplicationConfig.self,
                from: data,
            )
        }
    }

    @Test
    func defaultApplicationConfigRoundTrips() throws {
        let data = try JSONEncoder().encode(
            ApplicationConfig.default,
        )
        let config = try JSONDecoder().decode(
            ApplicationConfig.self,
            from: data,
        )

        #expect(
            config.actualVersion.major == Version.default.major,
        )
        #expect(
            config.locale.defaultCode == ApplicationConfig.default.locale.defaultCode,
        )
        #expect(
            config.locale.codes == ApplicationConfig.default.locale.codes,
        )
        #expect(
            config.network.timeoutIntervalForRequest == NetworkConfig.default.timeoutIntervalForRequest,
        )
        #expect(
            config.history.pageSize == HistoryConfig.default.pageSize,
        )
        #expect(
            config.ultrasound.neuralModel.maxTokens == UltrasoundNeuralModelConfig.default.maxTokens,
        )
        #expect(
            config.ultrasound.examinationNeuralModel.maxContextTokens ==
                UltrasoundExaminationNeuralModelConfig.default.maxContextTokens,
        )
    }

    @Test
    func missingConfigSectionsUseDefaults() throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        for key in ["isServiceAvailable", "actualVersion", "network", "ultrasound", "history"] {
            document.removeValue(
                forKey: key,
            )
        }
        document[
            "locale",
        ] = ["defaultCode": "en", "codes": ["en", "ru"]]
        let data = try JSONSerialization.data(
            withJSONObject: document,
        )

        let config = try JSONDecoder().decode(
            ApplicationConfig.self,
            from: data,
        )

        #expect(
            config.isServiceAvailable == ApplicationConfig.default.isServiceAvailable,
        )
        #expect(
            config.locale.defaultCode == "en",
        )
        #expect(
            config.locale.codes == ["en", "ru"],
        )
        #expect(
            config.actualVersion.major == Version.default.major,
        )
        #expect(
            config.legal.legalDate == ApplicationConfig.default.legal.legalDate,
        )
        #expect(
            config.network.timeoutIntervalForResource == NetworkConfig.default.timeoutIntervalForResource,
        )
        #expect(
            config.history.pageSize == HistoryConfig.default.pageSize,
        )
        #expect(
            config.ultrasound.scanPhotoMaxNumber == UltrasoundConfig.default.scanPhotoMaxNumber,
        )
    }

    @Test(
        arguments: ["locale", "update", "legal"],
    )
    func applicationConfigRequiresSection(
        key: String,
    ) throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        document.removeValue(
            forKey: key,
        )
        let data = try JSONSerialization.data(
            withJSONObject: document,
        )
        #expect(
            throws: DecodingError.self,
        ) {
            try JSONDecoder().decode(
                ApplicationConfig.self,
                from: data,
            )
        }
    }

    @Test
    func updateConfigPreservesFullStoreURLs() throws {
        let update = UpdateConfig(
            appleUpdateUrl: URL(
                string: "https://example.invalid/apple/id123?campaign=test",
            )!,
        )
        let encoded = try JSONEncoder().encode(
            update,
        )
        #expect(
            try JSONDecoder().decode(
                UpdateConfig.self,
                from: encoded,
            ) == update,
        )
        let error = InitializationError.newVersion(
            update: update,
        )
        #expect(
            error == .newVersion(
                update: update,
            ),
        )
    }

    @Test(
        arguments: ["appleUpdateUrl"],
    )
    func updateConfigRequiresEveryStoreURL(
        key: String,
    ) throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        var update = try #require(
            document[
                "update",
            ] as? [String: Any],
        )
        update.removeValue(
            forKey: key,
        )
        document[
            "update",
        ] = update
        let data = try JSONSerialization.data(
            withJSONObject: document,
        )
        #expect(
            throws: DecodingError.self,
        ) {
            try JSONDecoder().decode(
                ApplicationConfig.self,
                from: data,
            )
        }
    }

    @Test
    func updateConfigIgnoresAndroidFieldsAndEncodesOnlyAppleDestination() throws {
        let data = Data(
            """
            {"appleUpdateUrl":"https://example.invalid/apple?id=123","ruStoreUpdateUrl":null,"googlePlayUpdateUrl":42}
            """.utf8,
        )
        let update = try JSONDecoder().decode(
            UpdateConfig.self,
            from: data,
        )
        #expect(
            update.appleUpdateUrl.absoluteString == "https://example.invalid/apple?id=123",
        )
        let encoded = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    update,
                ),
            ) as? [String: Any],
        )
        #expect(
            Set(
                encoded.keys,
            ) == ["appleUpdateUrl"],
        )
    }

    @Test(
        arguments: ["legalDate", "privacyPolicyUrl", "termsAndConditionsUrl"],
    )
    func legalConfigRequiresEveryField(
        key: String,
    ) throws {
        var document = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        var legal = try #require(
            document[
                "legal",
            ] as? [String: Any],
        )
        legal.removeValue(
            forKey: key,
        )
        document[
            "legal",
        ] = legal
        let data = try JSONSerialization.data(
            withJSONObject: document,
        )
        #expect(
            throws: DecodingError.self,
        ) {
            try JSONDecoder().decode(
                ApplicationConfig.self,
                from: data,
            )
        }
    }

    @Test
    func legalConfigPreservesServerDateAndDocumentDestinations() throws {
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        let data = Data(
            """
            {"legalDate":"2026-11-17T05:23:00Z","privacyPolicyUrl":"https://example.invalid/privacy?revision=2","termsAndConditionsUrl":"https://example.invalid/terms?revision=2"}
            """.utf8,
        )
        let legal = try decoder.decode(
            LegalConfig.self,
            from: data,
        )
        #expect(
            legal.legalDate == ISO8601DateFormatter().date(
                from: "2026-11-17T08:23:00+03:00",
            ),
        )
        #expect(
            legal.privacyPolicyUrl.absoluteString == "https://example.invalid/privacy?revision=2",
        )
        #expect(
            legal.termsAndConditionsUrl.absoluteString == "https://example.invalid/terms?revision=2",
        )
        let encoded = try #require(
            JSONSerialization.jsonObject(
                with: JSONEncoder().encode(
                    ApplicationConfig.default,
                ),
            ) as? [String: Any],
        )
        #expect(
            encoded[
                "legal",
            ] != nil,
        )
        #expect(
            encoded[
                "legalDate",
            ] == nil && encoded[
                "privacyPolicyUrl",
            ] == nil && encoded[
                "termsAndConditionsUrl",
            ] == nil,
        )
    }

    @Test
    func languageUsesConfigAndPreferredLanguageOrder() {
        let locale = LocaleConfig(
            defaultCode: "en",
            codes: ["ru", "en"],
        )
        let language = Language(
            localeConfig: locale,
            preferredLanguageIdentifiers: ["fr-FR", "ru-RU", "en-US"],
        )
        let fallback = Language(
            localeConfig: locale,
            preferredLanguageIdentifiers: ["fr-FR", "de-DE"],
        )

        #expect(
            language.currentCode == "ru",
        )
        #expect(
            language.currentLocale.language.languageCode?.identifier == "ru",
        )
        #expect(
            fallback.currentCode == "en",
        )
    }

    @Test
    func examinationTypesDecodeLocalizedSpeechTerms() throws {
        let data = Data(
            """
            [{"id":"abdominalAndUrinarySystem","title":"Брюшная полость","examinationTypes":[
              {"id":"bladder","title":"Мочевой пузырь","contextualStrings":["остаточная моча"]},
              {"id":"abdominalCavity","title":"Брюшная полость","contextualStrings":["печень"]}
            ]}]
            """.utf8,
        )
        let groups = try JSONDecoder().decode(
            [UltrasoundExaminationTypeGroup].self,
            from: data,
        )

        #expect(
            groups[
                0,
            ].title == "Брюшная полость",
        )
        #expect(
            groups[
                0,
            ].examinationTypes[
                0,
            ].contextualStrings == ["остаточная моча"],
        )
        #expect(
            groups[
                0,
            ].examinationTypes[
                1,
            ].contextualStrings == ["печень"],
        )
    }

    @Test
    func oldMultilingualResponseDoesNotSilentlyDecode() {
        let old = Data(
            """
            [{"id":"abdominalAndUrinarySystem","title":{"ru":"Брюшная полость"},
              "examinationTypes":[{"id":"bladder","title":{"ru":"Мочевой пузырь"}}]}]
            """.utf8,
        )

        #expect(
            (try? JSONDecoder().decode(
                [UltrasoundExaminationTypeGroup].self,
                from: old,
            )) == nil,
        )
    }

    @Test
    func localizedModelTemplateAndPromptDecodeAsStrings() throws {
        let model = try JSONDecoder().decode(
            UltrasoundExaminationNeuralModel.self,
            from: Data(
                """
                {"id":"model","title":"Model","entitlement":"base","accessibility":"available",
                 "format":"NVFP4","contextLength":128000,"description":"Описание модели"}
                """.utf8,
            ),
        )
        let template = try JSONDecoder().decode(
            UltrasoundExaminationReadyMadeTemplate.self,
            from: Data(
                """
                {"id":"template","examinationType":"bladder","title":"Шаблон","content":"Описание"}
                """.utf8,
            ),
        )
        let config = try JSONDecoder().decode(
            UltrasoundExaminationNeuralModelConfig.self,
            from: Data(
                """
                {"temperature":0,"maxTokens":100,"maxContextTokens":200,"prompt":"Системный промпт"}
                """.utf8,
            ),
        )

        #expect(
            model.format == "NVFP4",
        )
        #expect(
            model.description == "Описание модели",
        )
        #expect(
            template.title == "Шаблон",
        )
        #expect(
            template.content == "Описание",
        )
        #expect(
            config.prompt == "Системный промпт",
        )
        #expect(
            config.proposalPrompt.isEmpty,
        )
    }
}
