import Foundation
import SwiftData

@ModelActor
public actor DExaminationDraftStore {
    public func fetchDraft<T: Sendable>(
        transform: @Sendable (UltrasoundExaminationDraftDB?) -> T,
    ) throws -> T {
        try transform(
            fetchDraft(),
        )
    }

    public func upsertDraftForm(
        value: UltrasoundExaminationDraftDB,
    ) throws {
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
        values: [UltrasoundExaminationDraftPhotoDB],
        currentForm: UltrasoundExaminationDraftDB,
    ) throws {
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

    public func clearDraft() throws {
        do {
            let drafts = try modelContext.fetch(
                FetchDescriptor<UltrasoundExaminationDraftDB>(),
            )
            for draft in drafts {
                modelContext.delete(
                    draft,
                )
            }
            let photos = try modelContext.fetch(
                FetchDescriptor<UltrasoundExaminationDraftPhotoDB>(),
            )
            for photo in photos {
                modelContext.delete(
                    photo,
                )
            }
            try saveChanges()
        } catch {
            modelContext.rollback()
            throw error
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
