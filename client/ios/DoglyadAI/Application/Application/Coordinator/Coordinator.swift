import Router
import SwiftUI

@MainActor
final class Coordinator {
    private let router: DRouter
    private let subscriptionBackendRepository: SubscriptionBackendRepositoryProtocol
    private let applicationConfig: ApplicationConfig
    private let getSubscriptionStatus: () -> SubscriptionStatus?
    private let onSubscriptionStatusUpdated: (SubscriptionStatus?) -> Void

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
    ) {
        self.router = router
        subscriptionBackendRepository = container.subscriptionBackendRepository
        applicationConfig = container.applicationConfig
        self.getSubscriptionStatus = getSubscriptionStatus
        self.onSubscriptionStatusUpdated = onSubscriptionStatusUpdated
    }

    func screen(
        screen: ScreenType,
        arguments: RouteArgumentsProtocol? = nil,
    ) {
        router.push(
            route: RouteScreen(
                type: screen,
                arguments: arguments,
            ),
        )
    }

    func sheet(
        sheet: SheetType,
        arguments: RouteArgumentsProtocol? = nil,
    ) {
        router.push(
            route: RouteSheet(
                type: sheet,
                arguments: arguments,
            ),
        )
    }

    func root(
        screen: ScreenType,
        arguments: RouteArgumentsProtocol? = nil,
        isAnimated: Bool = false,
    ) {
        if isAnimated {
            withAnimation {
                router.root(
                    route: RouteScreen(
                        type: screen,
                        arguments: arguments,
                    ),
                )
            }
        } else {
            router.root(
                route: RouteScreen(
                    type: screen,
                    arguments: arguments,
                ),
            )
        }
    }

    func pop() {
        router.pop()
    }

    func popRoot() {
        router.popRoot()
    }

    func dismissSheet() {
        router.dismissSheet()
    }

    func navigateAfterOnBoarding() async throws {
        let status = try await refreshSubscriptionStatus()
        try Task.checkCancellation()
        switch status {
        case .some:
            root(
                screen: .scan,
                isAnimated: true,
            )
        case .none:
            root(
                screen: .subscriptionPaywall,
                isAnimated: true,
            )
        }
    }

    func resetToOnBoarding() {
        popRoot()
        root(
            screen: .onBoarding,
            isAnimated: true,
        )
    }

    func prepareReportGeneration() async throws -> NavigationResolution {
        let status = try await refreshSubscriptionStatus()
        guard let status else {
            screen(
                screen: .subscriptionPaywall,
            )
            return .routed
        }

        guard status.availableCountPerDay > 0 else {
            sheet(
                sheet: .requestLimitExceeded,
                arguments: RequestLimitExceededArguments(),
            )
            return .routed
        }

        return .proceed
    }

    func run(
        feature: SubscriptionPaidFeature,
        isSheetDismissedOnSubscriptionPaywall: Bool = false,
        onAvailable: () -> Void,
    ) {
        switch getSubscriptionStatus()?.availability(
            of: feature,
        ) ?? .unavailable {
        case .available:
            onAvailable()
        case .offered:
            showSubscriptionPaywall(
                isSheetDismissalRequired: isSheetDismissedOnSubscriptionPaywall,
            )
        case .unavailable:
            break
        }
    }

    func showSubscriptionPaywall(
        isSheetDismissalRequired: Bool = false,
    ) {
        if isSheetDismissalRequired {
            dismissSheet()
        }
        screen(
            screen: .subscriptionPaywall,
        )
    }

    func dismissSubscriptionPaywall() {
        if router.path.isEmpty {
            root(
                screen: .scan,
            )
        } else {
            pop()
        }
    }

    func refreshSubscriptionStatus() async throws -> SubscriptionStatus? {
        let status = try await subscriptionBackendRepository.fetchStatus(
            configEntitlements: applicationConfig.entitlements,
        )
        try Task.checkCancellation()
        onSubscriptionStatusUpdated(
            status,
        )
        return status
    }

    func selectNeuralModel(
        model: UltrasoundExaminationNeuralModel,
        onSelected: (UltrasoundExaminationNeuralModel) async throws -> Void,
    ) async throws {
        switch model.accessibility {
        case .available:
            break
        case .comingSoon, .unavailable:
            return
        }

        switch model.entitlement {
        case .base:
            try await onSelected(
                model,
            )
            try Task.checkCancellation()
            dismissSheet()
        case .pro:
            switch getSubscriptionStatus()?.type {
            case .some(
                .pro,
            ):
                try await onSelected(
                    model,
                )
                try Task.checkCancellation()
                dismissSheet()
            case .some(
                .base,
            ), .none:
                showSubscriptionPaywall(
                    isSheetDismissalRequired: true,
                )
            }
        }
    }

    static func initialRoute(
        for context: InitialNavigationContext,
    ) -> RouteScreen<ScreenType> {
        let applicationConfig = context.applicationConfig

        guard context.isOnBoardingCompleted,
              context.selectedUltrasoundExaminationTypeId != nil
        else {
            return RouteScreen(
                type: .onBoarding,
            )
        }

        let acceptedLegalDate = context.acceptedLegalDocumentDate ?? .distantPast
        if acceptedLegalDate != applicationConfig.legal.legalDate {
            return RouteScreen(
                type: .legalUpdate,
            )
        }

        if context.conclusionsCount == 0,
           context.subscriptionStatus == nil
        {
            return RouteScreen(
                type: .subscriptionPaywall,
            )
        }

        return RouteScreen(
            type: .scan,
        )
    }
}
