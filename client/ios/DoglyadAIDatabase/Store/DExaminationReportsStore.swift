import Foundation
import SwiftData

@ModelActor
public actor DExaminationReportsStore {
    public func fetchExaminationReports<T: Sendable>(
        limit: Int,
        offset: Int,
        transform: @Sendable ([UltrasoundExaminationReportDB]) -> T,
    ) throws -> T {
        guard limit > 0 else {
            return transform(
                [],
            )
        }

        var descriptor = FetchDescriptor<UltrasoundExaminationReportDB>(
            sortBy: [SortDescriptor(
                \.date,
                order: .reverse,
            )],
        )
        descriptor.fetchLimit = limit
        descriptor.fetchOffset = max(
            offset,
            0,
        )
        let models = try modelContext.fetch(
            descriptor,
        )
        return transform(
            models,
        )
    }

    public func updateGenerations(
        fromStatus: String,
        toStatus: String,
    ) throws {
        let descriptor = FetchDescriptor<UltrasoundReportGenerationDB>(
            predicate: #Predicate {
                $0.status == fromStatus
            },
        )
        for generation in try modelContext.fetch(
            descriptor,
        ) {
            generation.status = toStatus
        }
        try saveChanges()
    }

    public func fetchExaminationReportsCount() throws -> Int {
        let descriptor = FetchDescriptor<UltrasoundExaminationReportDB>()
        return try modelContext.fetchCount(
            descriptor,
        )
    }

    public func setExaminationReport(
        value: UltrasoundExaminationReportDB,
    ) throws {
        modelContext.insert(
            value,
        )
        try saveChanges()
    }

    public func updateExaminationReport(
        value: UltrasoundExaminationReportDB,
    ) throws {
        let id = value.id
        let descriptor = FetchDescriptor<UltrasoundExaminationReportDB>(
            predicate: #Predicate<UltrasoundExaminationReportDB> {
                $0.id == id
            },
        )
        guard let report = try modelContext.fetch(
            descriptor,
        ).first else {
            throw DDatabaseError.examinationReportNotFound
        }
        modelContext.delete(
            report,
        )
        modelContext.insert(
            value,
        )
        try saveChanges()
    }

    public func updateGeneratedReport(
        reportId: UUID,
        generationId: UUID,
        value: UltrasoundExaminationModelReportDB,
    ) throws {
        let descriptor = FetchDescriptor<UltrasoundExaminationReportDB>(
            predicate: #Predicate {
                $0.id == reportId
            },
        )
        guard let report = try modelContext.fetch(
            descriptor,
        ).first else {
            throw DDatabaseError.examinationReportNotFound
        }
        guard report.actualModelReport.generation?.id == generationId else {
            return
        }
        let previous = report.actualModelReport
        report.actualModelReport = value
        modelContext.delete(
            previous,
        )
        try saveChanges()
    }

    public func clearAllExaminationReports() throws {
        do {
            try deleteAll(
                type: UltrasoundExaminationReportDB.self,
            )

            try deleteAll(
                type: UltrasoundExaminationDataDB.self,
            )
            try deleteAll(
                type: SettingsAIDB.self,
            )
            try deleteAll(
                type: UltrasoundExaminationScanPhotoDB.self,
            )
            try deleteAll(
                type: UltrasoundExaminationModelReportDB.self,
            )
            try deleteAll(
                type: UltrasoundExaminationPhotoRemarksDB.self,
            )
            try deleteAll(
                type: UltrasoundExaminationPhotoRemarkPointDB.self,
            )
            try deleteAll(
                type: UltrasoundReportGenerationDB.self,
            )
            try saveChanges()
        } catch {
            modelContext.rollback()
            throw error
        }
    }

    private func deleteAll<T: PersistentModel>(
        type _: T.Type,
    ) throws {
        for value in try modelContext.fetch(
            FetchDescriptor<T>(),
        ) {
            modelContext.delete(
                value,
            )
        }
    }

    private func saveChanges() throws {
        do {
            try modelContext.save()
        } catch {
            modelContext.rollback()
            throw error
        }
    }
}
