import Combine
import DoglyadAINetwork
import DoglyadAISpeech
import DoglyadAIUI
import Foundation
import Handler
import Router
import SwiftUI

@MainActor
final class StorageViewModel: DModuleViewModel<any StorageStateProtocol> {
    @Published private(set) var isSpeechModelAvailable = false
    private let messager: DMessager
    private var speechModelObservation: AnyCancellable?
    private let presentationPath: NavigationPath
    private let onClinicalDataCleared: (Bool) async -> Void

    init(
        container: DependencyContainer,
        messager: DMessager,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        onClinicalDataCleared: @escaping (Bool) async -> Void,
    ) {
        self.messager = messager
        presentationPath = router.path
        self.onClinicalDataCleared = onClinicalDataCleared
        super.init(
            state: StorageInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .storage,
            ),
        )
    }

    override func onInit() {
        observeSpeechModel()
    }

    override func onReappear() {
        observeSpeechModel()
    }

    override func onDisappear() {
        super.onDisappear()
        speechModelObservation?.cancel()
        speechModelObservation = nil
    }

    #if DEBUG
        func configurePreviewSpeechModel(
            isAvailable: Bool,
        ) {
            isSpeechModelAvailable = isAvailable
        }
    #endif

    func onTapBack() {
        cancelOperationTask()
        analytics.buttonTapped(
            button: .storageBack,
        )
        coordinator.pop()
    }

    func onTapClearProtocols() {
        analytics.buttonTapped(
            button: .storageClearProtocols,
        )
        coordinator.sheet(
            sheet: .storageClearProtocols,
            arguments: StorageClearProtocolsArguments(
                onConfirm: { [weak self] in
                    guard let self, router.path == self.presentationPath else {
                        return
                    }
                    performLocalOperation {
                        try await self.clearClinicalData(
                            isAll: false,
                        )
                    } onSuccess: { _ in
                        self.emit(
                            newState: StorageInitialState(),
                        )
                        self.messager.show(
                            type: .success,
                            title: self.container.l10n[
                                .storageClearProtocolsSuccessMessageTitle,
                            ],
                            description: self.container.l10n[
                                .storageClearProtocolsSuccessMessageDescription,
                            ],
                        )
                        self.coordinator.pop()
                    } onFailure: { error in
                        self.emit(
                            newState: StorageErrorState(
                                error: error,
                            ),
                        )
                        self.messager.showUnknownError(
                            l10n: self.l10n,
                        )
                    }
                },
            ),
        )
    }

    func onTapDeleteSpeechModel() {
        guard isSpeechModelAvailable, router.path == presentationPath else {
            return
        }
        analytics.buttonTapped(
            button: .storageDeleteSpeechModel,
        )
        coordinator.sheet(
            sheet: .storageClearSpeechModel,
            arguments: StorageClearSpeechModelArguments(
                onConfirm: { [weak self] in
                    self?.deleteSpeechModel()
                },
            ),
        )
    }

    func onTapClearAll() {
        analytics.buttonTapped(
            button: .storageClearAll,
        )
        coordinator.sheet(
            sheet: .storageClearAll,
            arguments: StorageClearAllArguments(
                onConfirm: { [weak self] in
                    guard let self, router.path == self.presentationPath else {
                        return
                    }
                    performLocalOperation {
                        try await self.clearClinicalData(
                            isAll: true,
                        )
                    } onSuccess: { _ in
                        self.emit(
                            newState: StorageInitialState(),
                        )
                        self.messager.show(
                            type: .success,
                            title: self.container.l10n[
                                .storageClearAllSuccessMessageTitle,
                            ],
                            description: self.container.l10n[
                                .storageClearAllSuccessMessageDescription,
                            ],
                        )
                        self.coordinator.resetToOnBoarding()
                    } onFailure: { error in
                        self.emit(
                            newState: StorageErrorState(
                                error: error,
                            ),
                        )
                        self.messager.showUnknownError(
                            l10n: self.l10n,
                        )
                    }
                },
            ),
        )
    }

    private func clearClinicalData(
        isAll: Bool,
    ) async throws {
        try Task.checkCancellation()

        let deletion = Task { @MainActor in
            if isAll {
                try await self.container.ultrasoundReportRepository.clearAll()
            } else {
                try await self.container.ultrasoundReportRepository.clearAllReports()
            }
            await self.onClinicalDataCleared(
                isAll,
            )
        }
        try await deletion.value
    }

    private func deleteSpeechModel() {
        guard isSpeechModelAvailable, router.path == presentationPath else {
            return
        }
        performLocalOperation {
            try await DSpeechWhisperKitModel.shared.deleteDownloadedModel()
        } onSuccess: { _ in
            self.emit(
                newState: StorageInitialState(),
            )
            self.messager.show(
                type: .success,
                title: self.l10n[
                    .storageDeleteSpeechModelSuccessMessageTitle,
                ],
                description: self.l10n[
                    .storageDeleteSpeechModelSuccessMessageDescription,
                ],
            )
            self.coordinator.pop()
        } onFailure: { error in
            self.emit(
                newState: StorageErrorState(
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func observeSpeechModel() {
        speechModelObservation?.cancel()
        speechModelObservation = DSpeechWhisperKitModel.shared.$state.sink { [weak self] _ in
            self?.isSpeechModelAvailable = DSpeechWhisperKitModel.shared.isDownloaded
        }
    }
}
