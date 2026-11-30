import Combine
import DoglyadAIUI
import Foundation
import Router
import SwiftUI

@MainActor
final class SubscriptionPaywallViewModel: DModuleViewModel<any SubscriptionPaywallStateProtocol> {
    private let messager: DMessager
    private let isInitiallySubscribed: Bool
    private let presentationPath: NavigationPath
    private let repositoryFactory: SubscriptionRepositoryFactoryProtocol
    private let purchase: (SubscriptionPlan, Bool) async throws -> SubscriptionPurchaseOutcome
    private let restorePurchases: () async throws -> SubscriptionRestoreStrategy
    private let checkPurchase: () async throws -> SubscriptionPurchaseOutcome
    private var paymentCheckID: UUID?
    private var paymentCheckTask: Task<Void, Never>?
    private let waitForPaymentCheck: () async throws -> Void

    init(
        messager: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments _: SubscriptionPaywallArguments?,
        purchase: @escaping (SubscriptionPlan, Bool) async throws -> SubscriptionPurchaseOutcome,
        restorePurchases: @escaping () async throws -> SubscriptionRestoreStrategy,
        checkPurchase: @escaping () async throws -> SubscriptionPurchaseOutcome,
        waitForPaymentCheck: @escaping () async throws -> Void = {
            try await Task.sleep(
                for: .seconds(
                    3,
                ),
            )
        },
    ) {
        self.messager = messager
        isInitiallySubscribed = getSubscriptionStatus() != nil
        presentationPath = router.path
        repositoryFactory = container.subscriptionRepositoryFactory
        self.purchase = purchase
        self.restorePurchases = restorePurchases
        self.checkPurchase = checkPurchase
        self.waitForPaymentCheck = waitForPaymentCheck
        super.init(
            state: SubscriptionPaywallCatalogLoadingState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .subscriptionPaywall,
            ),
        )
    }

    var isDismissible: Bool {
        !router.path.isEmpty
    }

    var isProcessing: Bool {
        switch state {
        case _ as SubscriptionPaywallCatalogLoadingState, _ as SubscriptionPaywallPurchaseLoadingState, _ as SubscriptionPaywallRestoreLoadingState: true
        default: false
        }
    }

    var isContinueEnabled: Bool {
        router.path == presentationPath && selectableContent?.selectedPlan != nil
    }

    var isRestoreDisabled: Bool {
        switch restoreSource {
        case .apple: isProcessing
        case .robokassa: false
        case .none: true
        }
    }

    private var restoreSource: SubscriptionSource? {
        switch state {
        case let content as SubscriptionPaywallContentState: content.selectedPlan?.source
        default: nil
        }
    }

    private var selectableContent: SubscriptionPaywallSuccessState? {
        switch state {
        case let content as SubscriptionPaywallSuccessState: content
        case let failed as SubscriptionPaywallOperationErrorState:
            switch failed.previousState {
            case let content as SubscriptionPaywallSuccessState: content
            default:
                SubscriptionPaywallSuccessState(
                    copying: failed,
                )
            }
        default: nil
        }
    }

    override func onInit() {
        requestCatalog()
    }

    override func onReappear() {
        switch state {
        case let loading as SubscriptionPaywallCatalogLoadingState:
            requestCatalog(
                previous: loading.previousState,
            )
        case is SubscriptionPaywallPaymentPendingState:
            observePendingPayment()
        default: break
        }
    }

    override func onSubscriptionChanged(
        status: SubscriptionStatus?,
    ) {
        guard router.path == presentationPath else {
            return
        }
        switch state {
        case _ as SubscriptionPaywallPaymentPendingState:
            observePendingPayment()
            return
        default:
            break
        }
        guard status != nil, !isInitiallySubscribed else {
            return
        }
        switch state {
        case _ as SubscriptionPaywallSuccessState, _ as SubscriptionPaywallCatalogErrorState, _ as SubscriptionPaywallCatalogLoadingState:
            dismissSubscriptionPaywall()
        default:
            break
        }
    }

    override func onDisappear() {
        super.onDisappear()
        lastTask?.cancel()
        paymentCheckTask?.cancel()
        paymentCheckTask = nil
        paymentCheckID = nil
        switch state {
        case let purchasing as SubscriptionPaywallPurchaseLoadingState:
            emit(
                newState: SubscriptionPaywallSuccessState(
                    copying: purchasing,
                ),
            )
        case let restoring as SubscriptionPaywallRestoreLoadingState:
            emit(
                newState: restoring.previousState,
            )
        default: break
        }
    }

    func onTapClose() {
        guard router.path == presentationPath else {
            return
        }
        analytics.buttonTapped(
            button: .subscriptionPaywallCancel,
        )
        dismissSubscriptionPaywall()
    }

    func onSelectType(
        type: SubscriptionType,
    ) {
        guard router.path == presentationPath, let content = selectableContent,
              content.tiers.contains(
                  where: {
                      $0.id == type
                  },
              )
        else {
            return
        }
        guard content.selectedType != type else {
            return
        }
        guard let selectedID = content.plans.first(
            where: {
                $0.type == type
            },
        )?.id else {
            return
        }
        emit(
            newState: content.copyWith(
                selectedType: type,
                selectedPlanID: selectedID,
            ),
        )
    }

    func onTapPlan(
        plan: SubscriptionPlan,
    ) {
        guard router.path == presentationPath, let content = selectableContent,
              content.displayedPlans.contains(
                  plan,
              )
        else {
            return
        }
        emit(
            newState: content.copyWith(
                selectedPlanID: plan.id,
            ),
        )
    }

    func onToggleAutoRenewal() {
        guard router.path == presentationPath, let content = selectableContent else {
            return
        }
        emit(
            newState: content.copyWith(
                isAutoRenewing: !content.isAutoRenewing,
            ),
        )
    }

    func onTapRetry() {
        guard router.path == presentationPath else {
            return
        }
        switch state {
        case let content as SubscriptionPaywallContentState:
            requestCatalog(
                previous: content,
            )
        case _ as SubscriptionPaywallCatalogErrorState: requestCatalog()
        default: break
        }
    }

    func onTapRestore() {
        guard router.path == presentationPath, let source = restoreSource else {
            return
        }
        analytics.buttonTapped(
            button: .subscriptionPaywallRestoreStarted,
        )
        switch source {
        case .robokassa: openRecovery()
        case .apple: restoreAccess()
        }
    }

    func legalAttributedText(
        theme: DTheme,
        locale: Locale,
    ) -> AttributedString {
        var resource = l10n[
            .subscriptionPaywallAutoRenewalDescription,
        ]
        resource.locale = locale
        var text = AttributedString(
            String(
                localized: resource,
            ),
        )
        text.font = theme.typography.textSmall
        text.foregroundColor = theme.color.grayscalePlacehold
        if let range = text.range(
            of: l10n.text(
                key: .subscriptionPaywallPrivacyPolicyLabel,
            ),
        ) {
            text[
                range,
            ].foregroundColor = theme.color.primaryDefault
            text[
                range,
            ].link = container.applicationConfig.legal.privacyPolicyUrl
        }
        if let range = text.range(
            of: l10n.text(
                key: .subscriptionPaywallTermsLabel,
            ),
        ) {
            text[
                range,
            ].foregroundColor = theme.color.primaryDefault
            text[
                range,
            ].link = container.applicationConfig.legal.termsAndConditionsUrl
        }
        return text
    }

    func onLegalAttributedEnvironment(
        url: URL,
    ) -> OpenURLAction.Result {
        if url == container.applicationConfig.legal.privacyPolicyUrl {
            onTapPrivacyPolicy()
            return .handled
        }
        if url == container.applicationConfig.legal.termsAndConditionsUrl {
            onTapTerms()
            return .handled
        }
        return .systemAction
    }

    func onTapTerms() {
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.termsAndConditionsUrl,
                title: l10n[
                    .termsAndConditionsTitle,
                ],
            ),
        )
    }

    func onTapPrivacyPolicy() {
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.privacyPolicyUrl,
                title: l10n[
                    .privacyPolicyTitle,
                ],
            ),
        )
    }

    func onTapContinue() {
        guard router.path == presentationPath, let content = selectableContent, let plan = content.selectedPlan else {
            return
        }
        analytics.buttonTapped(
            button: .subscriptionPaywallPurchaseStarted,
            parameters: AnalyticsParameters(
                values: [.productId: .string(
                    plan.id,
                )],
            ),
        )
        paymentCheckTask?.cancel()
        paymentCheckTask = nil
        paymentCheckID = nil
        let purchasing = SubscriptionPaywallPurchaseLoadingState(
            content: content,
            plan: plan,
        )
        emit(
            newState: purchasing,
        )
        operationTask = Task {
            do {
                let initial = try await purchase(
                    plan,
                    content.isAutoRenewing,
                )
                let outcome = initial
                guard !Task.isCancelled, router.path == presentationPath, state === purchasing else {
                    return
                }
                switch outcome {
                case .pending:
                    emit(
                        newState: SubscriptionPaywallPaymentPendingState(
                            copying: content,
                        ),
                    )
                    messager.show(
                        type: .success,
                        title: l10n[
                            .subscriptionPaymentPendingDescription,
                        ],
                    )
                    observePendingPayment()
                case .cancelled:
                    emit(
                        newState: SubscriptionPaywallSuccessState(
                            copying: content,
                        ),
                    )
                case let .completed(
                    status,
                ):
                    updateSubscriptionStatus(
                        status: status,
                    )
                    guard !Task.isCancelled, router.path == presentationPath else {
                        return
                    }
                    emit(
                        newState: SubscriptionPaywallSuccessState(
                            copying: content,
                        ),
                    )
                    completePurchase()
                }
            } catch {
                guard !Task.isCancelled, router.path == presentationPath, state === purchasing else {
                    return
                }
                fail(
                    previous: content,
                    isPurchaseFailure: true,
                )
            }
        }
    }

    private func completePurchase() {
        guard router.path == presentationPath else {
            return
        }
        analytics.actionCompleted(
            action: .subscriptionPurchaseCompleted,
        )
        messager.show(
            type: .success,
            title: l10n[
                .subscriptionPaywallPurchaseSuccessTitle,
            ],
            description: l10n[
                .subscriptionPaywallPurchaseSuccessDescription,
            ],
        )
        dismissSubscriptionPaywall()
    }

    private func openRecovery() {
        coordinator.screen(
            screen: .subscriptionRecovery,
            arguments: SubscriptionRecoveryArguments(
                onRecovered: { [weak self] in
                    self?.dismissSubscriptionPaywall()
                },
            ),
        )
    }

    private func restoreAccess() {
        guard router.path == presentationPath, !isProcessing, let previous = state as? SubscriptionPaywallContentState else {
            return
        }
        let restoring = SubscriptionPaywallRestoreLoadingState(
            previousState: previous,
        )
        emit(
            newState: restoring,
        )
        operationTask = Task {
            do {
                let strategy = try await restorePurchases()
                guard !Task.isCancelled, router.path == presentationPath, state === restoring else {
                    return
                }
                switch strategy {
                case .completed:
                    analytics.actionCompleted(
                        action: .subscriptionRestoreCompleted,
                    )
                    emit(
                        newState: previous,
                    )
                    if subscriptionStatus != nil {
                        dismissSubscriptionPaywall()
                    }
                case .recoveryKeyRequired:
                    emit(
                        newState: previous,
                    )
                    openRecovery()
                }
            } catch {
                guard !Task.isCancelled, router.path == presentationPath, state === restoring else {
                    return
                }
                fail(
                    previous: previous,
                )
            }
        }
    }

    private func observePendingPayment() {
        guard paymentCheckID == nil else {
            return
        }
        let id = UUID()
        paymentCheckID = id
        paymentCheckTask = Task { [weak self] in
            guard let self else {
                return
            }
            defer {
                if paymentCheckID == id {
                    paymentCheckID = nil
                    paymentCheckTask = nil
                }
            }
            for _ in 0 ..< 10 {
                do {
                    try await waitForPaymentCheck()
                    try Task.checkCancellation()
                    guard router.path == presentationPath else {
                        return
                    }
                    switch state {
                    case _ as SubscriptionPaywallPaymentPendingState: break
                    default: return
                    }
                    let outcome = try await checkPurchase()
                    guard !Task.isCancelled, router.path == presentationPath else {
                        return
                    }
                    switch state {
                    case let content as SubscriptionPaywallPaymentPendingState:
                        switch outcome {
                        case .pending: continue
                        case .cancelled:
                            emit(
                                newState: SubscriptionPaywallSuccessState(
                                    copying: content,
                                ),
                            )
                        case let .completed(
                            status,
                        ):
                            updateSubscriptionStatus(
                                status: status,
                            )
                            completePurchase()
                        }
                    default: break
                    }
                    return
                } catch is CancellationError {
                    return
                } catch {
                    return
                }
            }
        }
    }

    private func dismissSubscriptionPaywall() {
        guard router.path == presentationPath else {
            return
        }
        paymentCheckTask?.cancel()
        paymentCheckTask = nil
        paymentCheckID = nil
        cancelOperationTask()
        lastTask?.cancel()
        cancelSubscriptionObservation()
        coordinator.dismissSubscriptionPaywall()
    }

    private func fail(
        previous: (any SubscriptionPaywallStateProtocol)?,
        isPurchaseFailure: Bool = false,
    ) {
        let description = l10n.text(
            key: isPurchaseFailure ? .subscriptionPurchaseErrorDescription : .errorUnknownDescription,
        )
        if isPurchaseFailure {
            messager.show(
                type: .error,
                title: l10n[
                    .errorUnknownTitle,
                ],
                description: l10n[
                    .subscriptionPurchaseErrorDescription,
                ],
            )
        } else {
            messager.showUnknownError(
                l10n: l10n,
            )
        }
        switch previous {
        case let failed as SubscriptionPaywallOperationErrorState:
            emit(
                newState: SubscriptionPaywallOperationErrorState(
                    errorDescription: description,
                    previousState: failed.previousState,
                ),
            )
        case let content as SubscriptionPaywallContentState:
            emit(
                newState: SubscriptionPaywallOperationErrorState(
                    errorDescription: description,
                    previousState: content,
                ),
            )
        default:
            emit(
                newState: SubscriptionPaywallCatalogErrorState(
                    errorDescription: description,
                ),
            )
        }
    }

    private func requestCatalog(
        previous: SubscriptionPaywallContentState? = nil,
    ) {
        lastTask?.cancel()
        emit(
            newState: SubscriptionPaywallCatalogLoadingState(
                previousState: previous,
            ),
        )
        let loading = state
        handle {
            let repository = await self.repositoryFactory.make()
            try Task.checkCancellation()
            return try await repository.fetchCatalog()
        } onMainSuccess: { catalog in
            guard !Task.isCancelled, self.router.path == self.presentationPath, self.state === loading else {
                return
            }
            guard !catalog.plans.isEmpty, !catalog.tiers.isEmpty else {
                self.fail(
                    previous: nil,
                )
                return
            }
            let plans = catalog.plans.sorted {
                let first = self.periodOrder(
                    period: $0.period,
                )
                let second = self.periodOrder(
                    period: $1.period,
                )
                return first == second ? $0.id < $1.id : first < second
            }
            let preferredType = previous?.selectedType ?? .pro
            let selectedType = plans.contains {
                $0.type == preferredType
            } ? preferredType : plans[
                0,
            ].type
            let available = plans.filter {
                $0.type == selectedType
            }
            let selectedID = available.first {
                $0.id == previous?.selectedPlanID
            }?.id ?? available.first?.id
            self.emit(
                newState: SubscriptionPaywallSuccessState(
                    tiers: catalog.tiers,
                    plans: plans,
                    selectedType: selectedType,
                    selectedPlanID: selectedID,
                    isAutoRenewing: previous?.isAutoRenewing ?? true,
                ),
            )
        } onMainApiError: { _ in
            guard !Task.isCancelled, self.router.path == self.presentationPath, self.state === loading else {
                return
            }
            self.fail(
                previous: previous,
            )
        } onMainConnectionError: { _ in
            guard !Task.isCancelled, self.router.path == self.presentationPath, self.state === loading else {
                return
            }
            self.fail(
                previous: previous,
            )
        } onMainUnknownError: { _ in
            guard !Task.isCancelled, self.router.path == self.presentationPath, self.state === loading else {
                return
            }
            self.fail(
                previous: previous,
            )
        }
    }

    private func periodOrder(
        period: SubscriptionPeriod,
    ) -> Int {
        switch period {
        case .annual: 0
        case .sixMonth: 1
        case .monthly: 2
        case .weekly: 3
        }
    }
}
