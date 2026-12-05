import Foundation

struct ApplicationConfig: Codable {
    let isServiceAvailable: Bool
    let serviceAvailability: ServiceAvailability
    let subscriptionMode: SubscriptionMode
    let contactEmail: String
    let locale: LocaleConfig
    let actualVersion: Version
    let update: UpdateConfig
    let legal: LegalConfig
    let network: NetworkConfig
    let entitlements: [SubscriptionType: SubscriptionEntitlement]
    let ultrasound: UltrasoundConfig
    let history: HistoryConfig
    let scan: ScanConfig
    let scanSpeech: ScanSpeechConfig
    let templateAdd: TemplateAddConfig
    let templateEdit: TemplateEditConfig
    let readyMadeTemplateList: ReadyMadeTemplateListConfig
    let workSettings: WorkSettingsConfig
    let settingsAI: SettingsAIConfig

    init(
        isServiceAvailable: Bool,
        serviceAvailability: ServiceAvailability,
        subscriptionMode: SubscriptionMode,
        contactEmail: String,
        locale: LocaleConfig,
        actualVersion: Version,
        update: UpdateConfig,
        legal: LegalConfig,
        network: NetworkConfig,
        entitlements: [SubscriptionType: SubscriptionEntitlement],
        ultrasound: UltrasoundConfig,
        history: HistoryConfig,
        scan: ScanConfig,
        scanSpeech: ScanSpeechConfig,
        templateAdd: TemplateAddConfig,
        templateEdit: TemplateEditConfig,
        readyMadeTemplateList: ReadyMadeTemplateListConfig,
        workSettings: WorkSettingsConfig,
        settingsAI: SettingsAIConfig,
    ) {
        self.isServiceAvailable = isServiceAvailable
        self.serviceAvailability = serviceAvailability
        self.subscriptionMode = subscriptionMode
        self.contactEmail = contactEmail
        self.locale = locale
        self.actualVersion = actualVersion
        self.update = update
        self.legal = legal
        self.network = network
        self.entitlements = entitlements
        self.ultrasound = ultrasound
        self.history = history
        self.scan = scan
        self.scanSpeech = scanSpeech
        self.templateAdd = templateAdd
        self.templateEdit = templateEdit
        self.readyMadeTemplateList = readyMadeTemplateList
        self.workSettings = workSettings
        self.settingsAI = settingsAI
    }
}

extension ApplicationConfig {
    static let `default` = ApplicationConfig(
        isServiceAvailable: false,
        serviceAvailability: .available,
        subscriptionMode: SubscriptionMode(),
        contactEmail: "support@doglyad.ru",
        locale: .default,
        actualVersion: .default,
        update: .default,
        legal: .default,
        network: .default,
        entitlements: [
            .base: SubscriptionEntitlement(
                requestCountPerDay: 10,
                formCompletionViaMicrophone: .unavailable,
                sendingReportByEmail: .unavailable,
                settingsAI: .unavailable,
            ),
        ],
        ultrasound: .default,
        history: .default,
        scan: .default,
        scanSpeech: .default,
        templateAdd: .default,
        templateEdit: .default,
        readyMadeTemplateList: .default,
        workSettings: .default,
        settingsAI: .default,
    )
}

extension ApplicationConfig {
    init(
        from decoder: Decoder,
    ) throws {
        let container = try decoder.container(
            keyedBy: CodingKeys.self,
        )
        isServiceAvailable = try container.decodeIfPresent(
            Bool.self,
            forKey: .isServiceAvailable,
        ) ?? Self.default.isServiceAvailable
        serviceAvailability = try container.decode(
            ServiceAvailability.self,
            forKey: .serviceAvailability,
        )
        subscriptionMode = try container.decode(
            SubscriptionMode.self,
            forKey: .subscriptionMode,
        )
        contactEmail = try container.decode(
            String.self,
            forKey: .contactEmail,
        )
        locale = try container.decode(
            LocaleConfig.self,
            forKey: .locale,
        )
        actualVersion = try container.decodeIfPresent(
            Version.self,
            forKey: .actualVersion,
        ) ?? .default
        update = try container.decode(
            UpdateConfig.self,
            forKey: .update,
        )
        legal = try container.decode(
            LegalConfig.self,
            forKey: .legal,
        )
        network = try container.decodeIfPresent(
            NetworkConfig.self,
            forKey: .network,
        ) ?? .default
        let ultrasound = try container.decodeIfPresent(
            UltrasoundConfig.self,
            forKey: .ultrasound,
        ) ?? .default
        let rawEntitlements = try container.decode(
            [String: SubscriptionEntitlement].self,
            forKey: .entitlements,
        )
        entitlements = Dictionary(
            uniqueKeysWithValues: rawEntitlements.compactMap { rawType, entitlement in
                SubscriptionType(
                    rawValue: rawType,
                ).map {
                    ($0, entitlement)
                }
            },
        )
        self.ultrasound = ultrasound
        history = try container.decodeIfPresent(
            HistoryConfig.self,
            forKey: .history,
        ) ?? .default
        scan = try container.decode(
            ScanConfig.self,
            forKey: .scan,
        )
        scanSpeech = try container.decode(
            ScanSpeechConfig.self,
            forKey: .scanSpeech,
        )
        templateAdd = try container.decode(
            TemplateAddConfig.self,
            forKey: .templateAdd,
        )
        templateEdit = try container.decode(
            TemplateEditConfig.self,
            forKey: .templateEdit,
        )
        readyMadeTemplateList = try container.decode(
            ReadyMadeTemplateListConfig.self,
            forKey: .readyMadeTemplateList,
        )
        workSettings = try container.decode(
            WorkSettingsConfig.self,
            forKey: .workSettings,
        )
        settingsAI = try container.decode(
            SettingsAIConfig.self,
            forKey: .settingsAI,
        )
        guard [
            scan.examinationNumberMaxLength,
            scan.patientNameMaxLength,
            scan.patientHeightCMMaxLength,
            scan.patientWeightKGMaxLength,
            scan.patientComplaintsMaxLength,
            scan.examinationDescriptionMaxLength,
            scanSpeech.transcriptMaxLength,
            templateAdd.nameMaxLength,
            templateAdd.contentMaxLength,
            templateEdit.nameMaxLength,
            templateEdit.contentMaxLength,
            readyMadeTemplateList.searchMaxLength,
            workSettings.emailMaxLength,
            settingsAI.temperatureMaxLength,
            settingsAI.maxTokensMaxLength,
        ].allSatisfy(
            {
                $0 > 0
            },
        ) else {
            throw DecodingError.dataCorrupted(
                .init(
                    codingPath: decoder.codingPath,
                    debugDescription: "Module input limits must be positive",
                ),
            )
        }
    }

    private enum CodingKeys: String, CodingKey {
        case isServiceAvailable
        case serviceAvailability
        case subscriptionMode
        case contactEmail
        case locale
        case actualVersion
        case update
        case legal
        case network
        case entitlements
        case ultrasound
        case history
        case scan
        case scanSpeech
        case templateAdd
        case templateEdit
        case readyMadeTemplateList
        case workSettings
        case settingsAI
    }

    func encode(
        to encoder: Encoder,
    ) throws {
        var container = encoder.container(
            keyedBy: CodingKeys.self,
        )
        try container.encode(
            isServiceAvailable,
            forKey: .isServiceAvailable,
        )
        try container.encode(
            serviceAvailability,
            forKey: .serviceAvailability,
        )
        try container.encode(
            subscriptionMode,
            forKey: .subscriptionMode,
        )
        try container.encode(
            contactEmail,
            forKey: .contactEmail,
        )
        try container.encode(
            locale,
            forKey: .locale,
        )
        try container.encode(
            actualVersion,
            forKey: .actualVersion,
        )
        try container.encode(
            update,
            forKey: .update,
        )
        try container.encode(
            legal,
            forKey: .legal,
        )
        try container.encode(
            network,
            forKey: .network,
        )
        try container.encode(
            ultrasound,
            forKey: .ultrasound,
        )
        try container.encode(
            history,
            forKey: .history,
        )
        try container.encode(
            scan,
            forKey: .scan,
        )
        try container.encode(
            scanSpeech,
            forKey: .scanSpeech,
        )
        try container.encode(
            templateAdd,
            forKey: .templateAdd,
        )
        try container.encode(
            templateEdit,
            forKey: .templateEdit,
        )
        try container.encode(
            readyMadeTemplateList,
            forKey: .readyMadeTemplateList,
        )
        try container.encode(
            workSettings,
            forKey: .workSettings,
        )
        try container.encode(
            settingsAI,
            forKey: .settingsAI,
        )

        let rawEntitlements = Dictionary(
            uniqueKeysWithValues: entitlements.map { type, entitlement in
                (type.rawValue, entitlement)
            },
        )
        try container.encode(
            rawEntitlements,
            forKey: .entitlements,
        )
    }
}
