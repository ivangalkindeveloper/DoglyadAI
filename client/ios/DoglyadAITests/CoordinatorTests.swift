@testable import DoglyadAI
import Foundation
import Testing

@MainActor
struct CoordinatorTests {
    init() {}

    @Test
    func initialRouteUsesNavigationPriority() {
        let onBoardingRoute = Coordinator.initialRoute(
            for: context(
                isOnBoardingCompleted: false,
            ),
        )
        #expect(
            onBoardingRoute.type == .onBoarding,
        )

        let missingExaminationTypeRoute = Coordinator.initialRoute(
            for: context(
                selectedUltrasoundExaminationTypeId: nil,
            ),
        )
        #expect(
            missingExaminationTypeRoute.type == .onBoarding,
        )

        let legalUpdateRoute = Coordinator.initialRoute(
            for: context(
                legalDate: Date(
                    timeIntervalSince1970: 2,
                ),
                acceptedLegalDocumentDate: Date(
                    timeIntervalSince1970: 1,
                ),
            ),
        )
        #expect(
            legalUpdateRoute.type == .legalUpdate,
        )

        let subscriptionPaywallRoute = Coordinator.initialRoute(
            for: context(
                conclusionsCount: 0,
                subscriptionStatus: nil,
            ),
        )
        #expect(
            subscriptionPaywallRoute.type == .subscriptionPaywall,
        )

        let scanRoute = Coordinator.initialRoute(
            for: context(
                conclusionsCount: 1,
                subscriptionStatus: nil,
            ),
        )
        #expect(
            scanRoute.type == .scan,
        )
    }

    @Test
    func fullAccessOpensScanWithoutPurchase() throws {
        let mode = try JSONDecoder().decode(
            SubscriptionMode.self,
            from: Data(
                #"{"type":"fullAccess","tier":"pro"}"#.utf8,
            ),
        )
        let route = Coordinator.initialRoute(
            for: context(
                conclusionsCount: 0,
                subscriptionMode: mode,
            ),
        )
        #expect(
            route.type == .scan,
        )
        #expect(
            mode.availability(
                of: .sendingReportByEmail,
                status: nil,
            ) == .available,
        )
    }

    @Test(
        arguments: [0.0, 1.0, 2.0],
    )
    func legalAcceptanceMustMatchTheConfiguredInstant(
        acceptedTimestamp: TimeInterval,
    ) {
        let route = Coordinator.initialRoute(
            for: context(
                legalDate: Date(
                    timeIntervalSince1970: 1,
                ),
                acceptedLegalDocumentDate: Date(
                    timeIntervalSince1970: acceptedTimestamp,
                ),
            ),
        )
        #expect(
            route.type == (acceptedTimestamp == 1 ? .scan : .legalUpdate),
        )
    }

    private func context(
        isOnBoardingCompleted: Bool = true,
        selectedUltrasoundExaminationTypeId: String? = "type",
        legalDate: Date = .distantPast,
        acceptedLegalDocumentDate: Date? = .distantPast,
        conclusionsCount: Int = 1,
        subscriptionStatus: SubscriptionStatus? = nil,
        subscriptionMode: SubscriptionMode = SubscriptionMode(),
    ) -> InitialNavigationContext {
        InitialNavigationContext(
            applicationConfig: applicationConfig(
                legalDate: legalDate,
                subscriptionMode: subscriptionMode,
            ),
            isOnBoardingCompleted: isOnBoardingCompleted,
            selectedUltrasoundExaminationTypeId: selectedUltrasoundExaminationTypeId,
            acceptedLegalDocumentDate: acceptedLegalDocumentDate,
            conclusionsCount: conclusionsCount,
            subscriptionStatus: subscriptionStatus,
        )
    }

    private func applicationConfig(
        legalDate: Date = .distantPast,
        subscriptionMode: SubscriptionMode = SubscriptionMode(),
    ) -> ApplicationConfig {
        let defaultConfig = ApplicationConfig.default
        return ApplicationConfig(
            isServiceAvailable: true,
            serviceAvailability: .available,
            subscriptionMode: subscriptionMode,
            contactEmail: defaultConfig.contactEmail,
            locale: defaultConfig.locale,
            actualVersion: Version(
                major: 1,
                minor: 0,
                patch: 0,
            ),
            update: defaultConfig.update,
            legal: LegalConfig(
                legalDate: legalDate,
                privacyPolicyUrl: defaultConfig.legal.privacyPolicyUrl,
                termsAndConditionsUrl: defaultConfig.legal.termsAndConditionsUrl,
            ),
            network: defaultConfig.network,
            entitlements: defaultConfig.entitlements,
            ultrasound: defaultConfig.ultrasound,
            history: defaultConfig.history,
            scan: defaultConfig.scan,
            scanSpeech: defaultConfig.scanSpeech,
            templateAdd: defaultConfig.templateAdd,
            templateEdit: defaultConfig.templateEdit,
            readyMadeTemplateList: defaultConfig.readyMadeTemplateList,
            workSettings: defaultConfig.workSettings,
            settingsAI: defaultConfig.settingsAI,
        )
    }
}
