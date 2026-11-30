import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import Router
import SwiftUI

@MainActor
final class HistoryViewModel: DModuleViewModel<any HistoryStateProtocol> {
    private let messager: DMessager
    @Published private(set) var sections: [HistoryDaySection] = []
    private(set) var nextOffset: Int?
    private var reportObservation: AnyCancellable?
    private let currentReport: (UltrasoundExaminationReport) -> UltrasoundExaminationReport
    private let observeReports: (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable
    private let sectionBuilder: HistoryDaySectionBuilder
    private let historyConfig: HistoryConfig
    private var offsetLoadingID: UUID?
    private var offsetLoadingTask: Task<Void, Never>?

    #if DEBUG
        private var isPreview = false
    #endif

    init(
        messager: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        currentReport: @escaping (UltrasoundExaminationReport) -> UltrasoundExaminationReport,
        observeReports: @escaping (@escaping (UltrasoundExaminationReport) -> Void) -> AnyCancellable,
        sectionBuilder: HistoryDaySectionBuilder? = nil,
    ) {
        self.messager = messager
        self.currentReport = currentReport
        self.observeReports = observeReports
        self.sectionBuilder = sectionBuilder ?? HistoryDaySectionBuilder(
            locale: container.language.currentLocale,
            todayTitle: container.l10n.text(
                key: .dateTodayLabel,
            ),
            yesterdayTitle: container.l10n.text(
                key: .dateYesterdayLabel,
            ),
        )
        historyConfig = container.applicationConfig.history
        super.init(
            state: HistoryInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .history,
            ),
        )
    }

    var pageSize: Int {
        historyConfig.pageSize
    }

    override func onInit() {
        observeReportUpdates()
        loadInitialPage()
    }

    override func onReappear() {
        observeReportUpdates()
        switch state {
        case is HistoryInitialState: loadInitialPage()
        default: break
        }
    }

    #if DEBUG
        func configurePreview(
            state: any HistoryStateProtocol,
            reports: [UltrasoundExaminationReport],
            nextOffset: Int? = nil,
        ) {
            isPreview = true
            sections = sectionBuilder.appending(
                reports: reports,
                to: [],
            )
            self.nextOffset = nextOffset
            emit(
                newState: state,
                animation: nil,
            )
        }
    #endif

    override func onDisappear() {
        super.onDisappear()
        reportObservation?.cancel()
        reportObservation = nil
        offsetLoadingTask?.cancel()
        offsetLoadingTask = nil
        offsetLoadingID = nil
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .historyBack,
        )
        cancelOperationTask()
        offsetLoadingTask?.cancel()
        offsetLoadingTask = nil
        offsetLoadingID = nil
        coordinator.pop()
    }

    func onTapReport(
        value: UltrasoundExaminationReport,
    ) {
        analytics.buttonTapped(
            button: .historyReport,
        )
        let value = currentReport(
            value,
        )
        switch value.actualModelReport.generation.status {
        case .generating:
            coordinator.sheet(
                sheet: .reportReceived,
                arguments: ReportReceivedArguments(
                    report: value,
                ),
            )
            return
        case .completed, .interrupted, .failed, .cancelled: break
        }
        coordinator.screen(
            screen: .reportDetail,
            arguments: ReportDetailArguments(
                report: value,
            ),
        )
    }

    func onTapRetry() {
        loadInitialPage()
    }

    func onOffsetAppear() {
        loadNextOffset()
    }

    private func observeReportUpdates() {
        guard reportObservation == nil else {
            return
        }
        reportObservation = observeReports { [weak self] report in
            guard let self else {
                return
            }
            var values = sections.flatMap(
                \.reports,
            )
            if let index = values.firstIndex(
                where: {
                    $0.id == report.id
                },
            ) {
                let previous = values[
                    index,
                ].actualModelReport
                guard previous.generation.status != report.actualModelReport.generation.status || previous.generation.id != report.actualModelReport.generation.id else {
                    return
                }
                values[
                    index,
                ] = report
            } else {
                values.append(
                    report,
                )
            }
            sections = sectionBuilder.appending(
                reports: values.sorted {
                    $0.date > $1.date
                },
                to: [],
            )
        }
    }

    private func loadInitialPage() {
        #if DEBUG
            guard !isPreview else {
                return
            }
        #endif

        cancelOperationTask()
        offsetLoadingTask?.cancel()
        offsetLoadingTask = nil
        offsetLoadingID = nil
        performLocalOperation {
            try await self.container.ultrasoundReportRepository.getReports(
                limit: self.pageSize,
                offset: 0,
            )
        } onSuccess: { reports in
            self.append(
                reports: reports.map(
                    self.currentReport,
                ),
                to: [],
                offset: 0,
            )
        } onFailure: { error in
            self.emit(
                newState: HistoryErrorState(
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func loadNextOffset() {
        #if DEBUG
            guard !isPreview else {
                return
            }
        #endif
        guard offsetLoadingTask == nil, let offset = nextOffset else {
            return
        }

        let id = UUID()
        offsetLoadingID = id
        offsetLoadingTask = handle {
            try await self.container.ultrasoundReportRepository.getReports(
                limit: self.pageSize,
                offset: offset,
            )
        } onDefer: {
            if self.offsetLoadingID == id {
                self.offsetLoadingTask = nil
            }
        }
        onMainSuccess: { reports in
            guard !Task.isCancelled, self.offsetLoadingID == id else {
                return
            }
            self.append(
                reports: reports.map(
                    self.currentReport,
                ),
                to: self.sections,
                offset: offset,
            )
        }
        onMainUnknownError: { error in
            guard !Task.isCancelled, self.offsetLoadingID == id else {
                return
            }
            self.emit(
                newState: HistoryErrorState(
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func append(
        reports: [UltrasoundExaminationReport],
        to sections: [HistoryDaySection],
        offset: Int,
    ) {
        var ids = Set(
            sections.flatMap {
                $0.reports.map(
                    \.id,
                )
            },
        )
        let uniqueReports = reports.filter {
            ids.insert(
                $0.id,
            ).inserted
        }
        let updated = sectionBuilder.appending(
            reports: uniqueReports,
            to: sections,
        )
        guard !updated.isEmpty else {
            emit(
                newState: HistoryEmptyState(),
            )
            return
        }
        self.sections = updated
        nextOffset = reports.count == pageSize ? offset + reports.count : nil
        emit(
            newState: HistoryContentState(),
        )
    }
}
