import Combine
@testable import DoglyadAI
import DoglyadAIDatabase
import DoglyadAIUI
import Foundation
import SwiftData
import Testing
import UIKit

struct DraftTests {
    init() {}

    @Test
    func databaseStoresDraftFieldsAndOrderedPhotos() async throws {
        let database = try DDatabase(
            defaults: UserDefaults(
                suiteName: UUID().uuidString,
            )!,
            isStoredInMemoryOnly: true,
        )
        let store = database.examinationDraft
        let date = Date(
            timeIntervalSince1970: 1000000000,
        )
        let form = UltrasoundExaminationDraftForm(
            examinationNumber: "Examination#7",
            patientName: "Patient#7",
            patientGender: .female,
            patientDateOfBirth: date,
            patientHeightCM: "170.5",
            patientWeightKG: "60.5",
            patientComplaints: "Complaints",
            examinationDescription: "Description",
            isPatientPreparedForExamination: true,
        )
        let firstPhotoId = UUID()
        let secondPhotoId = UUID()
        let image = UIGraphicsImageRenderer(
            size: CGSize(
                width: 2,
                height: 2,
            ),
        ).image { context in
            UIColor.red.setFill()
            context.fill(
                CGRect(
                    x: 0,
                    y: 0,
                    width: 2,
                    height: 2,
                ),
            )
        }
        let photos = [
            UltrasoundExaminationScanPhoto(
                id: firstPhotoId,
                image: image,
            ),
            UltrasoundExaminationScanPhoto(
                id: secondPhotoId,
                image: image,
            ),
        ]

        try await store.upsertDraftForm(
            generation: store.generation,
            value: form.toDB(),
        )
        try await store.replaceDraftPhotos(
            generation: store.generation,
            values: photos.toDraftDB(),
            currentForm: form.toDB(),
        )

        let snapshot = try await store.fetchDraft { draft in
            guard let draft else {
                return Snapshot.empty
            }
            let value = UltrasoundExaminationDraft.fromDB(
                db: draft,
            )
            return Snapshot(
                examinationNumber: value.form.examinationNumber,
                patientGender: value.form.patientGender,
                patientDateOfBirth: value.form.patientDateOfBirth,
                photoIds: value.photos.map(
                    \.id,
                ),
            )
        }

        #expect(
            snapshot.examinationNumber == form.examinationNumber,
        )
        #expect(
            snapshot.patientGender == form.patientGender,
        )
        #expect(
            snapshot.patientDateOfBirth == form.patientDateOfBirth,
        )
        #expect(
            snapshot.photoIds == [firstPhotoId, secondPhotoId],
        )

        let updatedForm = UltrasoundExaminationDraftForm(
            examinationNumber: "Examination#8",
            patientName: form.patientName,
            patientGender: form.patientGender,
            patientDateOfBirth: form.patientDateOfBirth,
            patientHeightCM: form.patientHeightCM,
            patientWeightKG: form.patientWeightKG,
            patientComplaints: form.patientComplaints,
            examinationDescription: form.examinationDescription,
            isPatientPreparedForExamination: true,
        )
        try await store.upsertDraftForm(
            generation: store.generation,
            value: updatedForm.toDB(),
        )
        let updatedSnapshot = try await store.fetchDraft { draft in
            guard let draft else {
                return Snapshot.empty
            }
            let value = UltrasoundExaminationDraft.fromDB(
                db: draft,
            )
            return Snapshot(
                examinationNumber: value.form.examinationNumber,
                patientGender: value.form.patientGender,
                patientDateOfBirth: value.form.patientDateOfBirth,
                photoIds: value.photos.map(
                    \.id,
                ),
            )
        }

        #expect(
            updatedSnapshot.examinationNumber == updatedForm.examinationNumber,
        )
        #expect(
            updatedSnapshot.photoIds == [firstPhotoId, secondPhotoId],
        )

        let previousGeneration = store.generation
        try await database.clearAll()
        await #expect(
            throws: CancellationError.self,
        ) {
            try await store.upsertDraftForm(
                generation: previousGeneration,
                value: form.toDB(),
            )
        }
        await #expect(
            throws: CancellationError.self,
        ) {
            try await store.replaceDraftPhotos(
                generation: previousGeneration,
                values: photos.toDraftDB(),
                currentForm: form.toDB(),
            )
        }
        let isEmpty = try await store.fetchDraft {
            $0 == nil
        }
        #expect(
            isEmpty,
        )
        try await store.upsertDraftForm(
            generation: store.generation,
            value: updatedForm.toDB(),
        )
        let restoredNumber = try await store.fetchDraft {
            $0?.examinationNumber
        }
        #expect(
            restoredNumber == updatedForm.examinationNumber,
        )
    }

    @Test
    func clearedDraftRemainsAbsentAfterReopeningStore() async throws {
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(
            UUID().uuidString,
        )
        try FileManager.default.createDirectory(
            at: directory,
            withIntermediateDirectories: true,
        )
        defer {
            try? FileManager.default.removeItem(
                at: directory,
            )
        }
        let schema = Schema(
            [UltrasoundExaminationDraftDB.self, UltrasoundExaminationDraftPhotoDB.self],
        )
        let configuration = ModelConfiguration(
            schema: schema,
            url: directory.appendingPathComponent(
                "draft.store",
            ),
        )
        let container = try ModelContainer(
            for: schema,
            configurations: configuration,
        )
        let store = DExaminationDraftStore(
            modelContainer: container,
        )
        let generation = store.generation
        let photo = UltrasoundExaminationDraftPhotoDB(
            id: UUID(),
            position: 0,
            data: Data(
                [1],
            ),
            thumbnailData: nil,
        )
        let form = UltrasoundExaminationDraftDB(
            examinationNumber: "007",
            patientName: "Fixture",
            patientGenderRawValue: "female",
            patientDateOfBirth: Date(),
            patientHeightCM: "",
            patientWeightKG: "",
            patientComplaints: "",
            examinationDescription: "",
            isPatientPreparedForExamination: true,
            photos: [],
        )
        try await store.replaceDraftPhotos(
            generation: generation,
            values: [photo],
            currentForm: form,
        )
        try await store.clearAll()
        await #expect(
            throws: CancellationError.self,
        ) {
            try await store.upsertDraftForm(
                generation: generation,
                value: form,
            )
        }
        let reopened = try ModelContainer(
            for: schema,
            configurations: configuration,
        )
        let context = ModelContext(
            reopened,
        )
        #expect(
            try context.fetchCount(
                FetchDescriptor<UltrasoundExaminationDraftDB>(),
            ) == 0,
        )
        #expect(
            try context.fetchCount(
                FetchDescriptor<UltrasoundExaminationDraftPhotoDB>(),
            ) == 0,
        )
    }

    @Test @MainActor
    func autosaverDebouncesChangesAndSavesLatestDraft() async throws {
        let autosaver = DraftAutosaver<Int>(
            delay: .milliseconds(
                20,
            ),
        )
        let changes = PassthroughSubject<Void, Never>()
        var currentDraft = 0
        var savedDrafts: [Int] = []

        autosaver.start(
            publishers: [changes.eraseToAnyPublisher()],
            makeDraft: {
                currentDraft
            },
            saveDraft: { draft in
                savedDrafts.append(
                    draft,
                )
            },
            onFailure: { _ in
                Issue.record(
                    "Unexpected autosave failure",
                )
            },
        )

        currentDraft = 1
        changes.send()
        currentDraft = 2
        changes.send()

        try await Task.sleep(
            nanoseconds: 60000000,
        )
        try await autosaver.waitForPendingSave()

        #expect(
            savedDrafts == [2],
        )
    }

    @Test @MainActor
    func autosaverFlushesOnlyChangedDraft() async throws {
        let autosaver = DraftAutosaver<Int>(
            delay: .milliseconds(
                20,
            ),
        )
        let changes = PassthroughSubject<Void, Never>()
        var currentDraft = 0
        var savedDrafts: [Int] = []

        autosaver.start(
            publishers: [changes.eraseToAnyPublisher()],
            makeDraft: {
                currentDraft
            },
            saveDraft: { draft in
                savedDrafts.append(
                    draft,
                )
            },
            onFailure: { _ in
                Issue.record(
                    "Unexpected autosave failure",
                )
            },
        )

        autosaver.flush()
        try await autosaver.waitForPendingSave()
        #expect(
            savedDrafts.isEmpty,
        )

        currentDraft = 1
        changes.send()
        autosaver.flush()
        try await autosaver.waitForPendingSave()
        try await Task.sleep(
            nanoseconds: 60000000,
        )
        try await autosaver.waitForPendingSave()
        #expect(
            savedDrafts == [1],
        )
    }

    @Test @MainActor
    func failedAutosaveRetainsDraftAndRetriesInOrder() async throws {
        let autosaver = DraftAutosaver<Int>()
        let changes = PassthroughSubject<Void, Never>()
        var draft = 1
        var isStorageAvailable = false
        var savedDrafts: [Int] = []
        var failures = 0
        autosaver.start(
            publishers: [changes.eraseToAnyPublisher()],
            makeDraft: {
                draft
            },
            saveDraft: { value in
                guard isStorageAvailable else {
                    throw CocoaError(
                        .fileWriteUnknown,
                    )
                }
                savedDrafts.append(
                    value,
                )
            },
            onFailure: { _ in
                failures += 1
            },
        )
        changes.send()
        autosaver.flush()
        do {
            try await autosaver.waitForPendingSave()
            Issue.record(
                "A failed write must propagate its error",
            )
        } catch {
            #expect(
                savedDrafts.isEmpty,
            )
            #expect(
                failures == 1,
            )
        }

        isStorageAvailable = true
        draft = 2
        changes.send()
        autosaver.stop()
        try await autosaver.waitForPendingSave()
        #expect(
            savedDrafts == [1, 2],
        )
    }

    @Test @MainActor
    func invalidatedWriteDoesNotBlockLaterDrafts() async throws {
        let autosaver = DraftAutosaver<Int>()
        var attempts = 0
        autosaver.enqueue {
            attempts += 1
            throw CancellationError()
        }
        await #expect(
            throws: CancellationError.self,
        ) {
            try await autosaver.waitForPendingSave()
        }
        autosaver.enqueue {
            attempts += 1
        }
        try await autosaver.waitForPendingSave()
        #expect(
            attempts == 2,
        )
    }

    @Test @MainActor
    func autosaverSerializesFormAndPhotoWrites() async throws {
        let autosaver = DraftAutosaver<Int>()
        var writes: [Int] = []
        autosaver.enqueue {
            await Task.yield()
            writes.append(
                1,
            )
        }
        autosaver.enqueue {
            writes.append(
                2,
            )
        }
        try await autosaver.waitForPendingSave()
        #expect(
            writes == [1, 2],
        )
    }

    @Test @MainActor
    func autosaverObservesFormattedTextFieldControllerChanges() async throws {
        let inputTextController = DTextFieldController(
            initialText: "170",
            formatters: [DTextFieldDecimalFormatter()],
        )
        let autosaver = DraftAutosaver<String>(
            delay: .milliseconds(
                20,
            ),
        )
        var savedDrafts: [String] = []

        autosaver.start(
            publishers: [
                inputTextController.$text
                    .dropFirst()
                    .map { _ in
                        ()
                    }
                    .eraseToAnyPublisher(),
            ],
            makeDraft: {
                inputTextController.text
            },
            saveDraft: { draft in
                savedDrafts.append(
                    draft,
                )
            },
            onFailure: { _ in
                Issue.record(
                    "Unexpected autosave failure",
                )
            },
        )

        inputTextController.setText(
            proposedValue: "185",
        )
        try await Task.sleep(
            nanoseconds: 60000000,
        )
        try await autosaver.waitForPendingSave()

        #expect(
            savedDrafts == ["185"],
        )
    }
}

private extension DraftTests {
    struct Snapshot: Sendable {
        static let empty = Snapshot(
            examinationNumber: "",
            patientGender: .male,
            patientDateOfBirth: .distantPast,
            photoIds: [],
        )
        let examinationNumber: String
        let patientGender: PatientGender
        let patientDateOfBirth: Date
        let photoIds: [UUID]

        init(
            examinationNumber: String,
            patientGender: PatientGender,
            patientDateOfBirth: Date,
            photoIds: [UUID],
        ) {
            self.examinationNumber = examinationNumber
            self.patientGender = patientGender
            self.patientDateOfBirth = patientDateOfBirth
            self.photoIds = photoIds
        }
    }
}
