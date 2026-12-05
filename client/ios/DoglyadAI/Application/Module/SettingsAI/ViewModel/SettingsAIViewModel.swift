import Combine
import DoglyadAIUI
import Foundation
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class SettingsAIViewModel: DModuleViewModel<any SettingsAIStateProtocol>, DTextFieldFocusValidatingProtocol {
    @Published var focus: SettingsAIFocus?
    @Published var transcriberType: TranscriberType
    @Published var transcriptParserType: TranscriptParserType
    @Published var neuralModel: UltrasoundExaminationNeuralModel
    @Published var isMarkdown: Bool = false
    @NestedObservableObject var temperatureTextController: DTextFieldController
    @NestedObservableObject var maxTokensTextController: DTextFieldController
    private let getInitialIsMarkdown: () -> Bool
    private let getInitialTemperature: () -> Double
    private let getInitialMaxTokens: () -> Int
    private let messager: DMessager
    private let onNeuralModelSelected: (UltrasoundExaminationNeuralModel) async throws -> Void
    private let onSettingsSaved: (TranscriberType, TranscriptParserType, Bool, Double?, Int?) async throws -> Void

    init(
        container: DependencyContainer,
        getInitialNeuralModel: @escaping () -> UltrasoundExaminationNeuralModel,
        getInitialIsMarkdown: @escaping () -> Bool,
        getInitialTemperature: @escaping () -> Double,
        getInitialMaxTokens: @escaping () -> Int,
        messager: DMessager,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        onNeuralModelSelected: @escaping (UltrasoundExaminationNeuralModel) async throws -> Void,
        onSettingsSaved: @escaping (TranscriberType, TranscriptParserType, Bool, Double?, Int?) async throws -> Void,
    ) {
        transcriberType = getSettingsAI().transcriberType
        transcriptParserType = getSettingsAI().transcriptParserType
        neuralModel = getInitialNeuralModel()
        isMarkdown = getInitialIsMarkdown()

        _temperatureTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.settingsAI.temperatureMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldDoubleRangeValidator(
                        validRange: 0 ... 2,
                        invalidValueErrorText: String(
                            localized: container.l10n[
                                .errorInvalidSettingsAITemperatureDescription,
                            ],
                        ),
                    ),
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.settingsAI.temperatureMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.settingsAI.temperatureMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _maxTokensTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldIntegerFormatter(),
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.settingsAI.maxTokensMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldIntRangeValidator(
                        validRange: 1 ... 4096,
                        invalidValueErrorText: String(
                            localized: container.l10n[
                                .errorInvalidSettingsAIMaxTokensDescription,
                            ],
                        ),
                    ),
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.settingsAI.maxTokensMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.settingsAI.maxTokensMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        self.getInitialIsMarkdown = getInitialIsMarkdown
        self.getInitialTemperature = getInitialTemperature
        self.getInitialMaxTokens = getInitialMaxTokens
        self.messager = messager
        self.onNeuralModelSelected = onNeuralModelSelected
        self.onSettingsSaved = onSettingsSaved

        super.init(
            state: SettingsAIInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .settingsAI,
            ),
        )
        _ = temperatureTextController
        _ = maxTokensTextController
        temperatureTextController.restoreText(
            storedValue: String(
                getInitialTemperature(),
            ),
        )
        maxTokensTextController.restoreText(
            storedValue: String(
                getInitialMaxTokens(),
            ),
        )
    }

    var isReportGenerationSettingsEnabled: Bool {
        isFullAccess || subscriptionStatus?.isReportGenerationSettingsAvailable == true
    }

    var isTranscriptParserSelectionEnabled: Bool {
        transcriberType != .tOne
    }

    var effectiveTranscriptParserType: TranscriptParserType {
        isTranscriptParserSelectionEnabled ? transcriptParserType : .server
    }

    var reportGenerationSettingsAvailability: SubscriptionFeatureAvailability {
        isReportGenerationSettingsEnabled ? .available : .offered
    }

    var focusList: [DTextFieldFocusValidationItem<SettingsAIFocus>] {
        guard isReportGenerationSettingsEnabled else {
            return []
        }
        return [
            DTextFieldFocusValidationItem(
                focus: .temperature,
                inputTextController: temperatureTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .length,
                inputTextController: maxTokensTextController,
            ),
        ]
    }

    var isPreviousFieldFocusable: Bool {
        switch focus {
        case .temperature, .none:
            false
        case .length:
            true
        }
    }

    var isNextFieldFocusable: Bool {
        switch focus {
        case .temperature:
            true
        case .length, .none:
            false
        }
    }

    override func onSubscriptionChanged(
        status _: SubscriptionStatus?,
    ) {
        if !isReportGenerationSettingsEnabled {
            unfocus()
        }
    }

    func onTapTranscriber() {
        unfocus()
        coordinator.sheet(
            sheet: .selectTranscriber,
            arguments: SelectTranscriberArguments(
                currentValue: transcriberType,
                onSelected: { [weak self] type in
                    self?.transcriberType = type
                },
            ),
        )
    }

    func onTapTranscriptParser() {
        guard isTranscriptParserSelectionEnabled else {
            return
        }
        unfocus()
        coordinator.sheet(
            sheet: .selectTranscriptParser,
            arguments: SelectTranscriptParserArguments(
                currentValue: transcriptParserType,
                onSelected: { [weak self] type in
                    self?.transcriptParserType = type
                },
            ),
        )
    }

    func onTapNeuralModelSelection() {
        unfocus()
        analytics.buttonTapped(
            button: .settingsAINeuralModelSelection,
            parameters: AnalyticsParameters(
                values: [
                    .modelId: .string(
                        neuralModel.id,
                    ),
                ],
            ),
        )
        coordinator.sheet(
            sheet: .selectNeuralModel,
            arguments: SelectNeuralModelArguments(
                currentValue: neuralModel,
                onSelected: { [weak self] model in
                    guard let self else {
                        return
                    }
                    guard neuralModel != model else {
                        return
                    }

                    try await onNeuralModelSelected(
                        model,
                    )
                    guard !Task.isCancelled else {
                        return
                    }
                    animate {
                        self.neuralModel = model
                    }
                },
            ),
        )
    }

    func onFocusChanged(
        newFocus: SettingsAIFocus?,
    ) {
        focus = isReportGenerationSettingsEnabled ? newFocus : nil
    }

    func unfocus() {
        focus = nil
    }

    func onTapToolbarUp() {
        switch focus {
        case .temperature, .none:
            break
        case .length:
            focus = .temperature
        }
    }

    func onTapToolbarDown() {
        switch focus {
        case .temperature:
            focus = .length
        case .length, .none:
            break
        }
    }

    func toggleIsMarkdown() {
        guard isReportGenerationSettingsEnabled else {
            return
        }
        analytics.buttonTapped(
            button: .settingsAIMarkdown,
            parameters: AnalyticsParameters(
                values: [
                    .result: .bool(
                        !isMarkdown,
                    ),
                ],
            ),
        )
        isMarkdown.toggle()
    }

    func onSubmit() {
        analytics.buttonTapped(
            button: .settingsAISubmit,
        )
        switch focus {
        case .temperature:
            focus = .length
        case .length, .none:
            focus = nil
        }
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .settingsAIBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    func onTapSave() {
        analytics.buttonTapped(
            button: .settingsAISave,
            parameters: AnalyticsParameters(
                values: [
                    .result: .bool(
                        isMarkdown,
                    ),
                ],
            ),
        )

        switch effectiveTranscriptParserType {
        case .foundationModels:
            guard container.examinationNeuralModelFactory.isFoundationModelsAvailable else {
                onTapTranscriptParser()
                return
            }
        case .server:
            break
        }

        if let invalidFocus = firstInvalidFocus() {
            focus = invalidFocus
            return
        }

        unfocus()

        let isMarkdown = isReportGenerationSettingsEnabled ? isMarkdown : getInitialIsMarkdown()
        let temperature = isReportGenerationSettingsEnabled
            ? temperatureTextController.value.flatMap {
                Double(
                    $0,
                )
            } : getInitialTemperature()
        let maxTokens = isReportGenerationSettingsEnabled
            ? maxTokensTextController.value.flatMap {
                Int(
                    $0,
                )
            } : getInitialMaxTokens()
        let transcriberType = transcriberType
        let transcriptParserType = transcriptParserType
        performLocalOperation {
            try await self.onSettingsSaved(
                transcriberType,
                transcriptParserType,
                isMarkdown,
                temperature,
                maxTokens,
            )
        } onSuccess: { _ in
            self.messager.show(
                type: .success,
                title: self.container.l10n[
                    .settingsAISavedSuccessMessageTitle,
                ],
                description: self.container.l10n[
                    .settingsAISavedSuccessMessageDescription,
                ],
            )
            if self.transcriberType == transcriberType, self.transcriptParserType == transcriptParserType,
               !self.isReportGenerationSettingsEnabled || (self.isMarkdown == isMarkdown && self.temperatureTextController.value.flatMap(
                   Double.init,
               ) == temperature && self.maxTokensTextController.value.flatMap(
                   Int.init,
               ) == maxTokens)
            {
                self.coordinator.pop()
            }
        } onFailure: { error in
            self.emit(
                newState: SettingsAIErrorState(
                    error: error,
                ),
            )

            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }
}
