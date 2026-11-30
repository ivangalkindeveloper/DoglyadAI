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
final class ReportReceivedViewModel: DModuleViewModel<any ReportReceivedStateProtocol> {
    let isReportNavigationAvailable: Bool
    private var reportObservation: AnyCancellable?
    private var retryTask: Task<Void, Never>?
    let userEmail: String?
    private let messager: DMessager
    private let currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport
    private let observeReports: (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable
    private let retryGeneration: (UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport

    init(
        container: DependencyContainer,
        messager: DMessager,
        router: DRouter,
        arguments: ReportReceivedArguments,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        getUserEmail: @escaping () -> String?,
        currentReport: @escaping (UltrasoundExaminationReport) -> UltrasoundExaminationReport,
        observeReports: @escaping (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable,
        retryGeneration: @escaping (UltrasoundExaminationReport) async throws -> UltrasoundExaminationReport,
    ) {
        let report = currentReport(
            arguments.report,
        )
        isReportNavigationAvailable = arguments.isReportNavigationAvailable
        userEmail = getUserEmail()
        self.messager = messager
        self.currentReport = currentReport
        self.observeReports = observeReports
        self.retryGeneration = retryGeneration

        super.init(
            state: ReportReceivedContentState(
                report: report,
            ),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .reportReceived,
            ),
        )
    }

    var report: UltrasoundExaminationReport {
        state.report
    }

    var actualModelReport: UltrasoundExaminationModelReport {
        report.actualModelReport
    }

    var isCompleted: Bool {
        actualModelReport.generation.status.isCompleted
    }

    var isGenerating: Bool {
        actualModelReport.generation.status == .generating
    }

    var isWaitingForFirstToken: Bool {
        isGenerating && displayedMarkdownText.isEmpty
    }

    var generationFailureTitle: L10NKey? {
        switch actualModelReport.generation.status {
        case .generating, .completed: nil
        case .interrupted: .reportGenerationInterruptedLabel
        case .failed, .cancelled: .reportGenerationIncompleteLabel
        }
    }

    var isRetryAvailable: Bool {
        switch actualModelReport.generation.status {
        case .generating, .completed: false
        case .interrupted, .failed, .cancelled: true
        }
    }

    var displayedMarkdownText: String {
        actualModelReport.markdownText(
            l10n: l10n,
        )
    }

    private var response: String {
        actualModelReport.plainText(
            l10n: l10n,
        )
    }

    var userEmailButtonTitle: LocalizedStringResource {
        l10n[
            .buttonSendToEmail,
        ]
    }

    var userEmailButtonBadge: DButtonBadgeData? {
        switch subscriptionAvailability(
            of: .sendingReportByEmail,
        ) {
        case .offered:
            DButtonBadgeData(
                title: l10n[
                    .subscriptionProLabel,
                ],
                isShimmering: true,
            )
        case .available, .unavailable:
            nil
        }
    }

    override func onInit() {
        observeCurrentReport()
    }

    override func onReappear() {
        switch state {
        case let state as ReportReceivedLoadingState where operationTask == nil:
            emit(
                newState: ReportReceivedContentState(
                    report: state.report,
                ),
            )
        default: break
        }
        observeCurrentReport()
    }

    override func onDisappear() {
        super.onDisappear()
        retryTask?.cancel()
        retryTask = nil
        lastTask?.cancel()
        reportObservation?.cancel()
        reportObservation = nil
    }

    func onTapRetryGeneration() {
        guard isRetryAvailable, retryTask == nil else {
            return
        }
        retryTask = Task { [weak self] in
            guard let self else {
                return
            }
            defer {
                if !Task.isCancelled {
                    retryTask = nil
                }
            }
            do {
                let updated = try await retryGeneration(
                    report,
                )
                guard !Task.isCancelled else {
                    return
                }
                publishReport(
                    updated: updated,
                )
            } catch {
                guard !Task.isCancelled else {
                    return
                }
                messager.showUnknownError(
                    l10n: l10n,
                )
            }
        }
    }

    func onTapReport() {
        switch state {
        case _ as ReportReceivedLoadingState: return
        default: break
        }
        guard isCompleted, isReportNavigationAvailable else {
            return
        }
        analytics.buttonTapped(
            button: .reportReceivedOpen,
        )
        retryTask?.cancel()
        retryTask = nil
        reportObservation?.cancel()
        reportObservation = nil
        coordinator.dismissSheet()
        coordinator.screen(
            screen: .reportDetail,
            arguments: ReportDetailArguments(
                report: report,
            ),
        )
    }

    func onTapUserEmail() {
        switch state {
        case _ as ReportReceivedLoadingState: return
        default: break
        }
        guard isCompleted else {
            return
        }
        analytics.buttonTapped(
            button: .reportReceivedEmail,
            parameters: AnalyticsParameters(
                values: [
                    .hasCurrentValue: .bool(
                        self.userEmail != nil,
                    ),
                ],
            ),
        )
        guard let userEmail else {
            return
        }
        coordinator.run(
            feature: .sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall: true,
        ) {
            self.sendReportEmail(
                to: userEmail,
            )
        }
    }

    func onTapCopy() {
        switch state {
        case _ as ReportReceivedLoadingState: return
        default: break
        }
        guard isCompleted else {
            return
        }
        analytics.buttonTapped(
            button: .reportReceivedCopy,
        )
        UIApplication.pasteboard(
            string: response,
        )
        messager.show(
            type: .success,
            title: container.l10n[
                .reportReceivedCopyMessageTitle,
            ],
            description: container.l10n[
                .reportReceivedCopyMessageDescription,
            ],
        )
    }

    private func observeCurrentReport() {
        if reportObservation == nil {
            reportObservation = observeReports { [weak self] updated in
                guard let self, updated.id == self.report.id else {
                    return
                }
                let previousStatus = actualModelReport.generation.status
                if previousStatus != updated.actualModelReport.generation.status {
                    switch updated.actualModelReport.generation.status {
                    case .failed, .interrupted:
                        messager.showUnknownError(
                            l10n: l10n,
                        )
                    case .generating, .completed, .cancelled: break
                    }
                }
                publishReport(
                    updated: updated,
                )
            }
        }
        publishReport(
            updated: currentReport(
                report,
            ),
        )
    }

    private func publishReport(
        updated: UltrasoundExaminationReport,
    ) {
        switch state {
        case let state as ReportReceivedContentState:
            emit(
                newState: state.copyWith(
                    report: updated,
                ),
            )
        case let state as ReportReceivedLoadingState:
            emit(
                newState: state.copyWith(
                    report: updated,
                ),
            )
        default:
            emit(
                newState: ReportReceivedContentState(
                    report: updated,
                ),
            )
        }
    }

    private func sendReportEmail(
        to userEmail: String,
    ) {
        switch state {
        case _ as ReportReceivedLoadingState: return
        default: break
        }
        emit(
            newState: ReportReceivedLoadingState(
                report: report,
            ),
        )
        let report = report
        let ultrasoundConfig = container.applicationConfig.ultrasound
        performLocalOperation {
            try await self.container.userSettingsRepository.sendEmail(
                email: report.makeEmail(
                    recipientEmail: userEmail,
                    examinationTypesById: self.container.ultrasoundExaminationTypesById,
                    scanPhotoEncodingOptions: ScanPhotoEncodingOptions(
                        resizeMaxDimension: ultrasoundConfig.scanPhotoResizeMaxDimension,
                        compressionQuality: ultrasoundConfig.scanPhotoCompressionQuality,
                    ),
                    l10n: self.container.l10n,
                ),
            )
        } onSuccess: { _ in
            self.emit(
                newState: ReportReceivedContentState(
                    report: self.report,
                ),
            )
            self.messager.show(
                type: .success,
                title: self.container.l10n[
                    .shareUserEmailSuccessMessageTitle,
                ],
                description: self.container.l10n[
                    .shareUserEmailSuccessMessageDescription,
                ],
            )
        } onFailure: { error in
            self.emit(
                newState: ReportReceivedDeliveryErrorState(
                    report: self.report,
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }
}
