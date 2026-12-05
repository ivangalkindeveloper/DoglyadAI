import Combine
import DoglyadAIUI
import Foundation
import NestedObservableObject
import Router

@MainActor
final class SelectNeuralModelViewModel: DModuleViewModel<any SelectNeuralModelStateProtocol> {
    let models: [UltrasoundExaminationNeuralModel]
    private let messager: DMessager?
    private let arguments: SelectNeuralModelArguments?

    init(
        container: DependencyContainer,
        messager: DMessager? = nil,
        router: DRouter,
        arguments: SelectNeuralModelArguments?,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        models = (container.ultrasoundExaminationNeuralModels)
        self.messager = messager
        self.arguments = arguments

        super.init(
            state: SelectNeuralModelInitialState(
                currentValue: arguments?.currentValue,
            ),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .selectNeuralModel,
            ),
            analyticsParameters: .neuralModelSelection(
                currentModelId: arguments?.currentValue?.id,
            ),
        )
    }

    func isSelected(
        model: UltrasoundExaminationNeuralModel,
    ) -> Bool {
        state.currentValue == model
    }

    func isProBadgeVisible(
        for model: UltrasoundExaminationNeuralModel,
    ) -> Bool {
        switch model.entitlement {
        case .base:
            false
        case .pro:
            switch container.applicationConfig.subscriptionMode.tier ?? subscriptionStatus?.type {
            case .some(
                .pro,
            ):
                false
            case .some(
                .base,
            ), .none:
                true
            }
        }
    }

    func isComingSoonBadgeVisible(
        for model: UltrasoundExaminationNeuralModel,
    ) -> Bool {
        switch model.accessibility {
        case .available, .unavailable:
            false
        case .comingSoon:
            true
        }
    }

    func isSelectionEnabled(
        for model: UltrasoundExaminationNeuralModel,
    ) -> Bool {
        switch model.accessibility {
        case .available:
            true
        case .comingSoon, .unavailable:
            false
        }
    }

    func onModelTap(
        model: UltrasoundExaminationNeuralModel,
    ) {
        analytics.buttonTapped(
            button: .selectNeuralModel,
            parameters: AnalyticsParameters(
                values: [
                    .modelId: .string(
                        model.id,
                    ),
                ],
            ),
        )
        performLocalOperation {
            try await self.coordinator.selectNeuralModel(
                model: model,
            ) { [weak self] model in
                try await self?.arguments?.onSelected(
                    model,
                )
                guard let self, !Task.isCancelled else {
                    return
                }
                emit(
                    newState: state.copyWith(
                        currentValue: .some(
                            model,
                        ),
                    ),
                )
            }
        } onSuccess: { _ in
        } onFailure: { _ in
            self.messager?.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }
}
