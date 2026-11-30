import Combine
import DoglyadAIUI
import Foundation
import Router
import SwiftUI

@MainActor
final class OnBoardingViewModel: DModuleViewModel<any OnBoardingStateProtocol> {
    private let messager: DMessager?

    init(
        container: DependencyContainer,
        messager: DMessager? = nil,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        self.messager = messager
        super.init(
            state: OnBoardingInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .onBoarding,
            ),
        )
    }

    func onLegalAcceptedChanged(
        isAccepted: Bool,
    ) {
        analytics.buttonTapped(
            button: .onboardingLegalToggle,
            parameters: AnalyticsParameters(
                values: [
                    .result: .bool(
                        isAccepted,
                    ),
                ],
            ),
        )
        switch state {
        case let state as OnBoardingLegalState:
            emit(
                newState: state.copyWith(
                    isLegalAccepted: isAccepted,
                ),
            )
        default: break
        }
    }

    func legalAttributedText(
        theme: DTheme,
        locale: Locale,
    ) -> AttributedString {
        let typography: DTypography = theme.typography
        let color: DColor = theme.color

        var accept = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingLegalAcceptDescription,
                ],
                locale: locale,
            ),
        )
        accept.font = typography.textSmall
        accept.foregroundColor = color.grayscaleHeader

        var privacy = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingPrivacyPolicyLabel,
                ],
                locale: locale,
            ),
        )
        privacy.font = typography.textSmall
        privacy.foregroundColor = color.primaryDefault
        privacy.link = URL(
            string: AttributedLinks.privacy.rawValue,
        )

        var and = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingLegalAcceptAndDescription,
                ],
                locale: locale,
            ),
        )
        and.font = typography.textSmall
        and.foregroundColor = color.grayscaleHeader

        var terms = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingTermsAndConditionsLabel,
                ],
                locale: locale,
            ),
        )
        terms.font = typography.textSmall
        terms.foregroundColor = color.primaryDefault
        terms.link = URL(
            string: AttributedLinks.terms.rawValue,
        )

        return accept + privacy + and + terms
    }

    func onLegalAttributedEnvironment(
        url: URL,
    ) -> OpenURLAction.Result {
        switch AttributedLinks(
            rawValue: url.absoluteString,
        ) {
        case .privacy:
            onTapPrivacyPolicy()
            return .handled
        case .terms:
            onTapTermsAndConditions()
            return .handled
        case .none:
            return .systemAction
        }
    }

    func onTapPrivacyPolicy() {
        analytics.buttonTapped(
            button: .onboardingPrivacyPolicy,
        )
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.privacyPolicyUrl,
                title: container.l10n[
                    .privacyPolicyTitle,
                ],
            ),
        )
    }

    func onTapTermsAndConditions() {
        analytics.buttonTapped(
            button: .onboardingTermsAndConditions,
        )
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.termsAndConditionsUrl,
                title: container.l10n[
                    .termsAndConditionsTitle,
                ],
            ),
        )
    }

    func onPressedBack() {
        analytics.buttonTapped(
            button: .onboardingBack,
            parameters: .onboardingPage(
                index: state.index,
            ),
        )
        switch state {
        case _ as OnBoardingInitialState: break
        case _ as OnBoardingLoadingState:
            cancelOperationTask()
            emit(
                newState: OnBoardingExaminationTypeState(),
            )
        case _ as OnBoardingSecondState:
            emit(
                newState: OnBoardingInitialState(),
            )
        case _ as OnBoardingLegalState:
            emit(
                newState: OnBoardingSecondState(),
            )
        case _ as OnBoardingExaminationTypeState:
            emit(
                newState: OnBoardingLegalState(),
            )
        case _ as OnBoardingFinalState, _ as OnBoardingErrorState:
            emit(
                newState: OnBoardingExaminationTypeState(),
            )
        default:
            preconditionFailure(
                "Unexpected onboarding state",
            )
        }
    }

    enum AttributedLinks: String {
        case privacy, terms
    }

    func onPressedNext() {
        analytics.buttonTapped(
            button: .onboardingPrimary,
            parameters: .onboardingPage(
                index: state.index,
            ),
        )
        switch state {
        case _ as OnBoardingInitialState:
            emit(
                newState: OnBoardingSecondState(),
            )
        case _ as OnBoardingSecondState:
            emit(
                newState: OnBoardingLegalState(),
            )
        case let state as OnBoardingLegalState:
            guard state.isLegalAccepted else {
                return
            }
            emit(
                newState: OnBoardingExaminationTypeState(),
            )
        case let current as OnBoardingExaminationTypeState:
            coordinator.sheet(
                sheet: .selectUltrasoundExaminationType,
                arguments: SelectUltrasoundExaminationTypeArguments(
                    onSelected: { [weak self] type in
                        guard let self else {
                            return
                        }
                        try await container.ultrasoundReportRepository.setSelectedExaminationTypeId(
                            id: type.id,
                        )
                        guard !Task.isCancelled, state === current else {
                            return
                        }
                        emit(
                            newState: OnBoardingFinalState(),
                        )
                    },
                ),
            )
        case _ as OnBoardingFinalState, _ as OnBoardingErrorState:
            completeOnBoarding()
        case _ as OnBoardingLoadingState: break
        default:
            preconditionFailure(
                "Unexpected onboarding state",
            )
        }
    }

    fileprivate func completeOnBoarding() {
        let loading = OnBoardingLoadingState()
        emit(
            newState: loading,
        )
        operationTask = handle {
            try await self.container.sharedRepository.acceptLegal(
                documentDate: self.container.applicationConfig.legal.legalDate,
            )
            try Task.checkCancellation()
            try await self.container.sharedRepository.setOnBoardingCompleted(
                isCompleted: true,
            )
            try Task.checkCancellation()
            guard self.state === loading else {
                return
            }
            try await self.coordinator.navigateAfterOnBoarding()
        } onMainApiError: { error in
            self.onCompletionFailed(
                error: error,
                loading: loading,
            )
        } onMainConnectionError: { error in
            self.onCompletionFailed(
                error: error,
                loading: loading,
            )
        } onMainUnknownError: { error in
            self.onCompletionFailed(
                error: error,
                loading: loading,
            )
        }
    }

    private func onCompletionFailed(
        error: Error,
        loading: OnBoardingLoadingState,
    ) {
        guard !Task.isCancelled, state === loading else {
            return
        }
        emit(
            newState: OnBoardingErrorState(
                error: error,
            ),
        )
        messager?.showUnknownError(
            l10n: l10n,
        )
    }

    fileprivate func localizedResource(
        resource: LocalizedStringResource,
        locale: Locale,
    ) -> String {
        var resource = resource
        resource.locale = locale
        return String(
            localized: resource,
        )
    }
}
