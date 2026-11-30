import Combine
import DoglyadAINetwork
import Foundation
import OSLog

@MainActor
final class ReportGenerationController: ObservableObject {
    private static let logger = Logger(
        subsystem: "DoglyadAI",
        category: "ReportGeneration",
    )
    private let repository: UltrasoundReportRepositoryProtocol
    private let photoOptions: ScanPhotoEncodingOptions
    let terminalEvents = PassthroughSubject<Void, Never>()
    private let changes = PassthroughSubject<UltrasoundExaminationReport, Never>()
    private var savedModels: [UUID: UltrasoundExaminationModelReport] = [:]
    private var reports: [UUID: UltrasoundExaminationReport] = [:]
    private var tasks: [UUID: Task<Void, Never>] = [:]
    private var savingTasks: [UUID: Task<Void, Never>] = [:]
    private var isInBackground = false
    private var suspendedReportIDs: Set<UUID> = []
    private var replacingReportIDs: Set<UUID> = []

    init(
        repository: UltrasoundReportRepositoryProtocol,
        photoOptions: ScanPhotoEncodingOptions,
    ) {
        self.repository = repository
        self.photoOptions = photoOptions
    }

    func observe(
        observer: @escaping (UltrasoundExaminationReport) -> Void,
    ) -> AnyCancellable {
        changes.sink(
            receiveValue: observer,
        )
    }

    func current(
        report: UltrasoundExaminationReport,
    ) -> UltrasoundExaminationReport {
        if let active = reports[
            report.id,
        ] {
            return active
        }
        guard var model = savedModels[
            report.id,
        ],
            model.generation.id == report.actualModelReport.generation.id,
            model.generation.sequence >= report.actualModelReport.generation.sequence
        else {
            return report
        }
        model.generation.requestData = report.actualModelReport.generation.requestData
        return report.replacingModelReport(
            model: model,
        )
    }

    func start(
        request: UltrasoundExaminationRequest,
        replacing original: UltrasoundExaminationReport?,
    ) async throws -> UltrasoundExaminationReport {
        let original = original.map(
            current,
        )
        let generationId = UUID()
        let data = try await repository.prepareGeneration(
            request: UltrasoundReportGenerationRequest(
                requestId: generationId,
                examination: request,
                replacesGenerationId: original?.actualModelReport.generation.id,
            ),
            photoOptions: photoOptions,
        )
        let model = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: request.settingsAI.selectedNeuralModelId ?? "",
            description: "",
            conclusion: "",
            recommendations: nil,
            generation: UltrasoundReportGeneration(
                status: .generating,
                id: generationId,
                requestData: data,
            ),
        )
        let report = original?.replacingModelReport(
            model: model,
            isNewAttempt: true,
            settings: request.settingsAI,
        ) ?? UltrasoundExaminationReport(
            date: Date(),
            settingsAI: request.settingsAI,
            examinationData: request.examinationData,
            actualModelReport: model,
            previousModelReports: [],
        )

        replacingReportIDs.insert(
            report.id,
        )
        defer {
            replacingReportIDs.remove(
                report.id,
            )
        }
        suspendedReportIDs.remove(
            report.id,
        )
        tasks[
            report.id,
        ]?.cancel()
        await tasks[
            report.id,
        ]?.value
        tasks[
            report.id,
        ] = nil
        savingTasks[
            report.id,
        ]?.cancel()
        await savingTasks[
            report.id,
        ]?.value
        savingTasks[
            report.id,
        ] = nil

        do {
            if original == nil {
                try await repository.setReport(
                    report: report,
                )
            } else {
                try await repository.updateReport(
                    report: report,
                )
            }
        } catch {
            replacingReportIDs.remove(
                report.id,
            )
            if let original, original.actualModelReport.generation.status.isRecoverable {
                launch(
                    report: original,
                )
            }
            throw error
        }
        replacingReportIDs.remove(
            report.id,
        )
        publish(
            report: report,
        )
        launch(
            report: report,
        )
        return report
    }

    func retry(
        original: UltrasoundExaminationReport,
    ) async throws -> UltrasoundExaminationReport {
        let report = current(
            report: original,
        )
        if reports[
            report.id,
        ] == nil {
            publish(
                report: report,
            )
        }
        guard let id = report.actualModelReport.generation.id,
              let data = report.actualModelReport.generation.requestData
        else {
            throw URLError(
                .cannotDecodeContentData,
            )
        }
        do {
            let result = try await repository.generation(
                id: id,
            )
            switch result.status {
            case .completed:
                try await apply(
                    result: result,
                    to: report.id,
                )
                return current(
                    report: report,
                )
            case .queued, .generating:
                launch(
                    report: report,
                )
                return current(
                    report: report,
                )
            case .failed, .cancelled: break
            }
        } catch {
            guard DHttpFailure.statusCode(
                for: error,
            ) == 404 else {
                throw error
            }
        }
        if report.actualModelReport.generation.sequence < 0 {
            launch(
                report: report,
            )
            return current(
                report: report,
            )
        }
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        let request = try decoder.decode(
            UltrasoundReportGenerationRequest.self,
            from: data,
        )
        return try await start(
            request: request.examination,
            replacing: report,
        )
    }

    func setInBackground(
        isInBackground: Bool,
    ) {
        self.isInBackground = isInBackground
        if isInBackground {
            suspendedReportIDs.formUnion(
                tasks.keys,
            )
            for task in tasks.values {
                task.cancel()
            }
        } else {
            for report in Array(
                reports.values,
            ) where report.actualModelReport.generation.status == .generating {
                launch(
                    report: report,
                )
            }
        }
    }

    func stopAll() async {
        replacingReportIDs.formUnion(
            tasks.keys,
        )
        let pendingTasks = Array(
            tasks.values,
        ) + Array(
            savingTasks.values,
        )
        for task in pendingTasks {
            task.cancel()
        }
        for task in pendingTasks {
            await task.value
        }
        tasks.removeAll()
        savingTasks.removeAll()
        suspendedReportIDs.removeAll()
        replacingReportIDs.removeAll()
    }

    func clearMemory() {
        savedModels.removeAll()
        reports.removeAll()
    }

    private func launch(
        report: UltrasoundExaminationReport,
    ) {
        guard !isInBackground, !replacingReportIDs.contains(
            report.id,
        ), tasks[
            report.id,
        ] == nil else {
            return
        }
        suspendedReportIDs.remove(
            report.id,
        )
        reports[
            report.id,
        ] = report
        tasks[
            report.id,
        ] = Task { [weak self] in
            guard let self else {
                return
            }
            await receive(
                reportId: report.id,
            )
            tasks[
                report.id,
            ] = nil

            if Task.isCancelled, !isInBackground, suspendedReportIDs.contains(
                report.id,
            ),
                let pending = reports[
                    report.id,
                ], pending.actualModelReport.generation.status == .generating
            {
                launch(
                    report: pending,
                )
            }
        }
    }

    private func receive(
        reportId: UUID,
    ) async {
        guard let initial = reports[
            reportId,
        ], let id = initial.actualModelReport.generation.id else {
            return
        }
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        for attempt in 0 ..< 5 {
            do {
                try Task.checkCancellation()
                let snapshot: UltrasoundReportGenerationResponse
                do {
                    snapshot = try await repository.generation(
                        id: id,
                    )
                } catch {
                    guard DHttpFailure.statusCode(
                        for: error,
                    ) == 404,
                        initial.actualModelReport.generation.sequence < 0,
                        let data = initial.actualModelReport.generation.requestData
                    else {
                        throw error
                    }
                    snapshot = try await repository.startGeneration(
                        data: data,
                    )
                }
                try await apply(
                    result: snapshot,
                    to: reportId,
                )
                if isTerminal(
                    status: snapshot.status,
                ) {
                    return
                }
                let stream = try await repository.generationEvents(
                    id: id,
                )
                for try await event in stream {
                    try Task.checkCancellation()
                    if event.event == "heartbeat" {
                        continue
                    }
                    let update = try decoder.decode(
                        UltrasoundReportGenerationResponse.self,
                        from: event.data,
                    )
                    try await apply(
                        result: update,
                        to: reportId,
                    )
                    if isTerminal(
                        status: update.status,
                    ) {
                        return
                    }
                }
                throw URLError(
                    .networkConnectionLost,
                )
            } catch is CancellationError {
                return
            } catch {
                guard !Task.isCancelled else {
                    return
                }
                if let status = DHttpFailure.statusCode(
                    for: error,
                ), (400 ..< 500).contains(
                    status,
                ), status != 408, status != 429 {
                    break
                }
                if attempt < 4 {
                    do {
                        try await Task.sleep(
                            for: .seconds(
                                min(
                                    1 << attempt,
                                    8,
                                ),
                            ),
                        )
                    } catch {
                        return
                    }
                }
            }
        }
        guard let report = reports[
            reportId,
        ], report.actualModelReport.generation.id == id else {
            return
        }
        var model = report.actualModelReport
        model.generation.status = .interrupted
        publish(
            report: report.replacingModelReport(
                model: model,
            ),
        )
        scheduleSave(
            reportId: reportId,
        )
    }

    private func isTerminal(
        status: UltrasoundReportGenerationServerStatus,
    ) -> Bool {
        switch status {
        case .queued, .generating: false
        case .completed, .failed, .cancelled: true
        }
    }

    private func apply(
        result: UltrasoundReportGenerationResponse,
        to reportId: UUID,
    ) async throws {
        try Task.checkCancellation()
        guard let report = reports[
            reportId,
        ], report.actualModelReport.generation.id == result.generationId else {
            return
        }
        guard report.actualModelReport.modelId.isEmpty || report.actualModelReport.modelId == result.modelId else {
            throw URLError(
                .cannotParseResponse,
            )
        }
        guard result.sequence >= report.actualModelReport.generation.sequence else {
            return
        }
        var model: UltrasoundExaminationModelReport
        switch result.status {
        case .completed:
            guard let complete = result.report, complete.modelId == result.modelId else {
                throw URLError(
                    .cannotParseResponse,
                )
            }
            model = complete
            model.generation.status = .completed
        case .queued, .generating, .failed, .cancelled:
            let partial = result.partialReport
            model = UltrasoundExaminationModelReport(
                id: report.actualModelReport.id,
                date: report.actualModelReport.date,
                modelId: result.modelId,
                description: partial.description ?? "",
                conclusion: partial.conclusion ?? "",
                recommendations: partial.recommendations,
                descriptionRemarks: partial.descriptionRemarks,
            )
            switch result.status {
            case .queued, .generating: model.generation.status = .generating
            case .failed: model.generation.status = .failed
            case .cancelled: model.generation.status = .cancelled
            case .completed: break
            }
        }
        model.id = report.actualModelReport.id
        model.generation.id = result.generationId
        model.generation.sequence = result.sequence
        model.generation.requestData = report.actualModelReport.generation.requestData
        publish(
            report: report.replacingModelReport(
                model: model,
            ),
        )
        scheduleSave(
            reportId: reportId,
        )
    }

    private func publish(
        report: UltrasoundExaminationReport,
    ) {
        let previous = reports[
            report.id,
        ]?.actualModelReport
        reports[
            report.id,
        ] = report
        changes.send(
            report,
        )
        if previous?.generation.status != report.actualModelReport.generation.status {
            switch report.actualModelReport.generation.status {
            case .completed, .failed, .cancelled: terminalEvents.send()
            case .generating, .interrupted: break
            }
        }
    }

    private func releaseSavedReport(
        report: UltrasoundExaminationReport,
    ) {
        switch report.actualModelReport.generation.status {
        case .generating: return
        case .completed, .interrupted, .failed, .cancelled: break
        }
        var model = report.actualModelReport

        model.generation.requestData = nil
        savedModels[
            report.id,
        ] = model
        reports[
            report.id,
        ] = nil
        if savedModels.count > 32, let oldest = savedModels.min(
            by: {
                $0.value.date < $1.value.date
            },
        )?.key {
            savedModels[
                oldest,
            ] = nil
        }
    }

    private func scheduleSave(
        reportId: UUID,
    ) {
        guard savingTasks[
            reportId,
        ] == nil else {
            return
        }
        savingTasks[
            reportId,
        ] = Task { [weak self] in
            guard let self else {
                return
            }
            defer {
                savingTasks[
                    reportId,
                ] = nil
            }
            var failures = 0
            while !Task.isCancelled, let report = reports[
                reportId,
            ] {
                do {
                    try await repository.updateGeneratedReport(
                        report: report,
                    )
                    failures = 0
                    if reports[
                        reportId,
                    ] == report {
                        releaseSavedReport(
                            report: report,
                        )
                        return
                    }
                } catch {
                    guard !Task.isCancelled else {
                        return
                    }
                    failures += 1
                    if failures == 1 || failures == 5 {
                        Self.logger.error(
                            "Report history update failed; automatic retry pending. Error type: \(String(describing: type(of: error)), privacy: .public)",
                        )
                    }
                    if failures >= 5 {
                        do {
                            try await Task.sleep(
                                for: .seconds(
                                    15,
                                ),
                            )
                        } catch {
                            return
                        }
                    }
                    do {
                        try await Task.sleep(
                            for: .seconds(
                                2,
                            ),
                        )
                    } catch {
                        return
                    }
                }
            }
        }
    }
}
