import Foundation
import os
import SwiftData

@ModelActor
public actor DExaminationDraftStore {
    private nonisolated let generationLock = OSAllocatedUnfairLock(
        initialState: 0,
    )

    public nonisolated var generation: Int {
        generationLock.withLock {
            $0
        }
    }

    public func fetchDraft<T: Sendable>(
        transform: @Sendable (UltrasoundExaminationDraftDB?) -> T,
    ) throws -> T {
        try transform(
            fetchDraft(),
        )
    }

    public func upsertDraftForm(
        generation: Int,
        value: UltrasoundExaminationDraftDB,
    ) throws {
        try checkGeneration(
            generation: generation,
        )
        if let draft = try fetchDraft() {
            draft.examinationNumber = value.examinationNumber
            draft.patientName = value.patientName
            draft.patientGenderRawValue = value.patientGenderRawValue
            draft.patientDateOfBirth = value.patientDateOfBirth
            draft.patientHeightCM = value.patientHeightCM
            draft.patientWeightKG = value.patientWeightKG
            draft.patientComplaints = value.patientComplaints
            draft.examinationDescription = value.examinationDescription
            draft.isPatientPreparedForExamination = value.isPatientPreparedForExamination
        } else {
            modelContext.insert(
                value,
            )
        }
        try saveChanges()
    }

    public func replaceDraftPhotos(
        generation: Int,
        values: [UltrasoundExaminationDraftPhotoDB],
        currentForm: UltrasoundExaminationDraftDB,
    ) throws {
        try checkGeneration(
            generation: generation,
        )
        if let draft = try fetchDraft() {
            let previousPhotos = draft.photos
            draft.photos = values
            for photo in previousPhotos {
                modelContext.delete(
                    photo,
                )
            }
        } else {
            currentForm.photos = values
            modelContext.insert(
                currentForm,
            )
        }
        try saveChanges()
    }

    public func clearAll() throws {
        try clearDraft(
            generation: generation,
        )
        advanceGeneration()
    }

    func advanceGeneration() {
        generationLock.withLock {
            $0 += 1
        }
    }

    public func clearDraft(
        generation: Int,
    ) throws {
        try checkGeneration(
            generation: generation,
        )
        try ModelContext.prepareDeletion(
            of: DDatabase.draftModels,
            in: modelContainer,
        ).save()
    }

    private func checkGeneration(
        generation: Int,
    ) throws {
        guard self.generation == generation else {
            throw CancellationError()
        }
    }

    private func fetchDraft() throws -> UltrasoundExaminationDraftDB? {
        let descriptor = FetchDescriptor<UltrasoundExaminationDraftDB>()
        return try modelContext.fetch(
            descriptor,
        ).first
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
