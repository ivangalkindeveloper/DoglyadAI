import Foundation
import SwiftData

@ModelActor
public actor DExaminationTemplatesStore {
    public func fetchExaminationTemplates<T: Sendable>(
        transform: @Sendable ([UltrasoundExaminationTemplateDB]) -> T,
    ) throws -> T {
        let descriptor = FetchDescriptor<UltrasoundExaminationTemplateDB>(
            sortBy: [SortDescriptor(
                \.ultrasoundExaminationTypeId,
                order: .forward,
            )],
        )
        let models = try modelContext.fetch(
            descriptor,
        )
        return transform(
            models,
        )
    }

    public func upsertExaminationTemplate(
        value: UltrasoundExaminationTemplateDB,
    ) throws {
        let id = value.id
        let descriptor = FetchDescriptor<UltrasoundExaminationTemplateDB>(
            predicate: #Predicate<UltrasoundExaminationTemplateDB> {
                $0.id == id
            },
        )
        if let existing = try modelContext.fetch(
            descriptor,
        ).first {
            existing.ultrasoundExaminationTypeId = value.ultrasoundExaminationTypeId
            existing.name = value.name
            existing.content = value.content
        } else {
            modelContext.insert(
                value,
            )
        }
        try saveChanges()
    }

    public func deleteExaminationTemplate(
        id: UUID,
    ) throws {
        let descriptor = FetchDescriptor<UltrasoundExaminationTemplateDB>(
            predicate: #Predicate<UltrasoundExaminationTemplateDB> {
                $0.id == id
            },
        )
        guard let item = try modelContext.fetch(
            descriptor,
        ).first else {
            return
        }
        modelContext.delete(
            item,
        )
        try saveChanges()
    }

    public func clearAllExaminationTemplates() throws {
        let descriptor = FetchDescriptor<UltrasoundExaminationTemplateDB>(
            sortBy: [SortDescriptor(
                \.ultrasoundExaminationTypeId,
                order: .forward,
            )],
        )
        let items = try modelContext.fetch(
            descriptor,
        )
        for item in items {
            modelContext.delete(
                item,
            )
        }
        try saveChanges()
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
