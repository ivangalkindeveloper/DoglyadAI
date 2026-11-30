import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI
import UIKit

@MainActor
final class ReportDetailViewModel: DModuleViewModel<any ReportDetailStateProtocol> {
    @Published var report: UltrasoundExaminationReport
    @Published private var neuralModel: UltrasoundExaminationNeuralModel
    @Published private var template: UltrasoundExaminationTemplate?
    private var reportObservation: AnyCancellable?
    private let messager: DMessager
    private let observeExaminationChanges: (@escaping () -> Void) -> AnyCancellable
    private let getSelectedTemplate: () -> UltrasoundExaminationTemplate?
    private let getNeuralModel: () -> UltrasoundExaminationNeuralModel
    private let onNeuralModelSelected: (UltrasoundExaminationNeuralModel) async throws -> Void
    private let currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport
    private let observeReports: (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable
    private let onStartReportGeneration: (UltrasoundExaminationRequest, UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport
    private var examinationObservation: AnyCancellable?

    init(
        container: DependencyContainer,
        messager: DMessager,
        router: DRouter,
        initialReport: UltrasoundExaminationReport,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        observeExaminationChanges: @escaping (@escaping () -> Void) -> AnyCancellable,
        getSelectedTemplate: @escaping () -> UltrasoundExaminationTemplate?,
        getNeuralModel: @escaping () -> UltrasoundExaminationNeuralModel,
        onNeuralModelSelected: @escaping (UltrasoundExaminationNeuralModel) async throws -> Void,
        currentReport: @escaping (UltrasoundExaminationReport) -> UltrasoundExaminationReport,
        observeReports: @escaping (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable,
        onStartReportGeneration: @escaping (UltrasoundExaminationRequest, UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport,
    ) {
        report = currentReport(
            initialReport,
        )
        neuralModel = getNeuralModel()
        template = getSelectedTemplate()
        self.messager = messager
        self.observeExaminationChanges = observeExaminationChanges
        self.getSelectedTemplate = getSelectedTemplate
        self.getNeuralModel = getNeuralModel
        self.onNeuralModelSelected = onNeuralModelSelected
        self.currentReport = currentReport
        self.observeReports = observeReports
        self.onStartReportGeneration = onStartReportGeneration

        super.init(
            state: ReportDetailContentState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .reportDetail,
            ),
        )
    }

    var subTitle: String {
        "\(report.examinationData.patientName), \(report.date.localizedDateTime(locale: l10n.locale))"
    }

    var selectedNeuralModelTitle: String {
        neuralModel.title
    }

    private var selectedTemplate: UltrasoundExaminationTemplate? {
        template
    }

    override func onInit() {
        observeCurrentReport()
    }

    override func onReappear() {
        switch state {
        case _ as ReportDetailGenerationLoadingState where operationTask == nil:
            emit(
                newState: ReportDetailContentState(),
            )
        default: break
        }
        observeCurrentReport()
    }

    override func onDisappear() {
        super.onDisappear()
        cancelObservations()
    }

    func photoCardConfiguration(
        for photoId: UUID,
    ) -> DPhotoCardConfiguration {
        let isPhotoRemarksAvailable = report.actualModelReport.photoRemarks.contains {
            $0.photoId == photoId && !$0.points.isEmpty
        }
        return DPhotoCardConfiguration(
            badge: isPhotoRemarksAvailable ? .warning : nil,
        )
    }

    static func actualModelReportCardScrollId(
        toolbarInset: CGFloat,
    ) -> String {
        "actualModelReportCard-\(toolbarInset)"
    }

    func onTapBack() {
        cancelOperationTask()
        cancelObservations()
        analytics.buttonTapped(
            button: .reportDetailBack,
        )
        coordinator.pop()
    }

    func onTapShare() {
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        guard report.actualModelReport.generation.status.isCompleted else {
            return
        }
        analytics.buttonTapped(
            button: .reportDetailShare,
        )
        coordinator.sheet(
            sheet: .share,
            arguments: ShareArguments(
                report: report,
            ),
        )
    }

    func onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        let original = report
        let currentReport = currentReport
        let observeReports = observeReports
        coordinator.screen(
            screen: .photoView,
            arguments: PhotoViewArguments(
                getPhotos: {
                    currentReport(
                        original,
                    ).examinationData.photos
                },
                getPhotoRemarks: {
                    currentReport(
                        original,
                    ).actualModelReport.photoRemarks
                },
                observePhotoChanges: { observer in
                    observeReports { report in
                        guard report.id == original.id else {
                            return
                        }
                        observer(
                            report.examinationData.photos,
                            report.actualModelReport.photoRemarks,
                        )
                    }
                },
                initialPhotoID: photo.id,
                subTitle: subTitle,
            ),
        )
    }

    func onTapNeuralModelSelection() {
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        analytics.buttonTapped(
            button: .reportDetailNeuralModelSelection,
            parameters: AnalyticsParameters(
                values: [
                    .modelId: .string(
                        getNeuralModel().id,
                    ),
                ],
            ),
        )
        coordinator.sheet(
            sheet: .selectNeuralModel,
            arguments: SelectNeuralModelArguments(
                currentValue: getNeuralModel(),
                onSelected: { [weak self] model in
                    try await self?.onNeuralModelSelected(
                        model,
                    )
                },
            ),
        )
    }

    func onTapSettingsAI() {
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        analytics.buttonTapped(
            button: .reportDetailSettingsAI,
        )
        coordinator.screen(
            screen: .settingsAI,
        )
    }

    func onTapRepeatScan() {
        guard operationTask == nil else {
            return
        }
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        switch report.actualModelReport.generation.status {
        case .generating:
            openReceivedReport(
                candidate: report,
            )
            return
        case .completed, .interrupted, .failed, .cancelled: break
        }
        analytics.buttonTapped(
            button: .reportDetailRepeatScan,
            parameters: AnalyticsParameters(
                values: [.modelId: .string(
                    getNeuralModel().id,
                )],
            ),
        )
        performLocalOperation { () async throws -> UltrasoundExaminationReport? in
            switch try await self.coordinator.prepareReportGeneration() {
            case .proceed: return try await self.performRepeatScan()
            case .routed: return nil
            }
        } onSuccess: { candidate in
            guard let candidate else {
                return
            }
            self.report = candidate
            self.emit(
                newState: ReportDetailContentState(),
            )
            self.openReceivedReport(
                candidate: candidate,
            )
        } onFailure: { error in
            self.onGenerationFailed(
                error: error,
            )
        }
    }

    func onTapCopy(
        report: UltrasoundExaminationModelReport,
    ) {
        switch state {
        case _ as ReportDetailGenerationLoadingState: return
        default: break
        }
        guard report.generation.status.isCompleted else {
            return
        }
        analytics.buttonTapped(
            button: .reportDetailCopy,
        )
        UIApplication.pasteboard(
            string: report.plainText(
                l10n: container.l10n,
            ),
        )
        messager.show(
            type: .success,
            title: container.l10n[
                .reportDetailModelCopyMessageTitle,
            ],
            description: container.l10n[
                .reportDetailModelCopyMessageDescription,
            ],
        )
    }

    private func observeCurrentReport() {
        if reportObservation == nil {
            reportObservation = observeReports { [weak self] updated in
                guard let self, report.id == updated.id else {
                    return
                }
                report = updated
            }
        }
        if examinationObservation == nil {
            examinationObservation = observeExaminationChanges { [weak self] in
                guard let self else {
                    return
                }
                neuralModel = getNeuralModel()
                template = getSelectedTemplate()
            }
        }
        report = currentReport(
            report,
        )
        neuralModel = getNeuralModel()
        template = getSelectedTemplate()
    }

    private func performRepeatScan() async throws -> UltrasoundExaminationReport? {
        switch report.actualModelReport.generation.status {
        case .generating:
            openReceivedReport(
                candidate: report,
            )
            return nil
        case .completed, .interrupted, .failed, .cancelled: break
        }
        let original = report
        emit(
            newState: ReportDetailGenerationLoadingState(),
        )
        let request = try await UltrasoundExaminationRequest(
            settingsAI: settingsAI,
            examinationData: original.examinationData,
            template: getSelectedTemplate()?.content,
            isRecommendationsIncluded: container.userSettingsRepository.getIsRecommendationsIncluded(),
            isPhotoRemarks: container.userSettingsRepository.getIsPhotoRemarks(),
            isDescriptionRemarks: container.userSettingsRepository.getIsDescriptionRemarks(),
        )
        try Task.checkCancellation()
        return try await onStartReportGeneration(
            request,
            original,
        )
    }

    private func onGenerationFailed(
        error: Error,
    ) {
        emit(
            newState: ReportDetailErrorState(
                error: error,
            ),
        )
        messager.showUnknownError(
            l10n: l10n,
        )
    }

    private func openReceivedReport(
        candidate: UltrasoundExaminationReport,
    ) {
        coordinator.sheet(
            sheet: .reportReceived,
            arguments: ReportReceivedArguments(
                isReportNavigationAvailable: false,
                report: candidate,
            ),
        )
    }

    private func cancelObservations() {
        reportObservation?.cancel()
        reportObservation = nil
        examinationObservation?.cancel()
        examinationObservation = nil
    }
}
