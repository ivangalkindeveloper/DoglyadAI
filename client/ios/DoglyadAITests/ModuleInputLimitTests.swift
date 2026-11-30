import Combine
@testable import DoglyadAI
import DoglyadAISpeech
@testable import DoglyadAIUI
import Foundation
import Router
import Testing

@MainActor
struct ModuleInputLimitTests {
    init() {}

    @Test(
        arguments: [false, true],
    )
    func developmentFillChangesTheTypeAndTextOnlyAfterSelectionIsSaved(
        isSelectionSaveFailed: Bool,
    ) async throws {
        let repository = StateReportRepository()
        repository.isSelectionSaveFailed = isSelectionSaveFailed
        let thyroid = UltrasoundExaminationType(
            id: "thyroidGland",
            title: "Thyroid",
            contextualStrings: [],
        )
        let echo = UltrasoundExaminationType(
            id: "echocardiography",
            title: "Echocardiography",
            contextualStrings: [],
        )
        let container = makeStateTestContainer(
            reportRepository: repository,
            draftRepository: StateDraftRepository(),
            ultrasoundExaminationTypesById: [thyroid.id: thyroid, echo.id: echo],
        )
        let model = makeScanModel(
            container: container,
        )
        model.emit(
            newState: ScanInitialState(),
        )
        model.ultrasoundExaminationType = echo
        model.patientComplaintsTextController.setText(
            proposedValue: "Original complaints",
        )
        model.examinationDescriptionTextController.setText(
            proposedValue: "Original description",
        )
        model.onTapFillDevelopment()
        for _ in 0 ..< 100 {
            await Task.yield()
        }
        #expect(
            repository.selectionSaveCount == 1,
        )
        if isSelectionSaveFailed {
            #expect(
                repository.selectedExaminationTypeId == nil,
            )
            #expect(
                model.ultrasoundExaminationType == echo,
            )
            #expect(
                model.patientComplaintsTextController.text == "Original complaints",
            )
            #expect(
                model.examinationDescriptionTextController.text == "Original description",
            )
        } else {
            #expect(
                repository.selectedExaminationTypeId == thyroid.id,
            )
            #expect(
                model.ultrasoundExaminationType == thyroid,
            )
            #expect(
                model.patientComplaintsTextController.text == container.mockFactory.fillPatientComplaints(
                    l10n: container.l10n,
                ),
            )
            #expect(
                model.examinationDescriptionTextController.text == container.mockFactory.fillExaminationDescription(
                    l10n: container.l10n,
                ),
            )
        }
    }

    @Test
    func scanUsesConfiguredLimitsForEveryTextController() throws {
        let container = try makeContainer()
        let model = makeScanModel(
            container: container,
        )
        for inputTextController in [
            model.examinationNumberTextController,
            model.patientNameTextController,
            model.patientHeightCMTextController,
            model.patientWeightKGTextController,
            model.patientComplaintsTextController,
            model.examinationDescriptionTextController,
        ] {
            inputTextController.setText(
                proposedValue: "123456",
            )
            #expect(
                inputTextController.text == "1234",
            )
        }
    }

    @Test
    func loadingLongDraftRetainsEveryFieldInAutosaveSnapshots() throws {
        let container = try makeContainer()
        let model = makeScanModel(
            container: container,
        )
        let form = UltrasoundExaminationDraftForm(
            examinationNumber: "123456",
            patientName: "Original patient name",
            patientGender: .female,
            patientDateOfBirth: Date(
                timeIntervalSince1970: 0,
            ),
            patientHeightCM: "180.25",
            patientWeightKG: "80.125",
            patientComplaints: "Original complaints",
            examinationDescription: "Original examination description",
            isPatientPreparedForExamination: true,
        )
        model.applyDraft(
            draft: UltrasoundExaminationDraft(
                form: form,
                photos: [],
            ),
        )
        #expect(
            model.makeDraftSnapshot() == form,
        )
        #expect(
            model.patientNameTextController.isError,
        )
        #expect(
            model.patientComplaintsTextController.isError,
        )
        #expect(
            model.examinationDescriptionTextController.isError,
        )
        #expect(
            model.focusList.contains {
                $0.focus == .patientComplaints
            },
        )
    }

    @Test
    func longDictationRetainsTheSourceAndRequiresEditingBeforeParsing() throws {
        let container = try makeContainer()
        let locale = Locale(
            identifier: "en",
        )
        let speechController = ScanSpeechTestController(
            locale: locale,
            contextualStrings: [],
            lexiconLocalization: VoiceLocalizationTestSupport.speech(
                locale: locale,
            ),
        )
        let source = "Weight 70 kg"
        speechController.lastTranscript = DSpeechTranscript(
            rawText: source,
            correctedText: source,
            locale: locale,
            engine: .whisperKit,
            completion: .finished,
        )
        let model = ScanSpeechViewModel(
            container: container,
            speechController: speechController,
            router: makeRouter(),
            getSubscriptionStatus: {
                nil
            },
            observeSubscriptionStatus: { _ in
                AnyCancellable {}
            },
            onSubscriptionStatusUpdated: { _ in },
            getSettingsAI: {
                container.initialSettingsAI
            },
            onRefreshSubscriptionStatus: {},
            messager: DMessager(),
            arguments: ScanSpeechArguments(
                examinationType: container.ultrasoundExaminationTypeDefault,
                onConfirm: { _ in
                    true
                },
            ),
        )
        model.onInit()
        #expect(
            model.state is ScanSpeechReviewTranscriptState,
        )
        #expect(
            model.transcriptTextController.text == source,
        )
        #expect(
            model.transcriptTextController.isError,
        )
        model.onTapContinue()
        #expect(
            model.state is ScanSpeechReviewTranscriptState,
        )
        #expect(
            model.originalTranscript?.correctedText == source,
        )
    }

    private func makeContainer() throws -> DependencyContainer {
        let data = try JSONEncoder().encode(
            ApplicationConfig.default,
        )
        var document = try #require(
            JSONSerialization.jsonObject(
                with: data,
            ) as? [String: Any],
        )
        var scan = try #require(
            document[
                "scan",
            ] as? [String: Any],
        )
        for key in scan.keys {
            scan[
                key,
            ] = 4
        }
        document[
            "scan",
        ] = scan
        document[
            "scanSpeech",
        ] = ["transcriptMaxLength": 4]
        let configuration = try JSONDecoder().decode(
            ApplicationConfig.self,
            from: JSONSerialization.data(
                withJSONObject: document,
            ),
        )
        return makeStateTestContainer(
            reportRepository: StateReportRepository(),
            draftRepository: StateDraftRepository(),
            applicationConfig: configuration,
        )
    }

    private func makeScanModel(
        container: DependencyContainer,
    ) -> ScanViewModel {
        ScanViewModel(
            container: container,
            messager: DMessager(),
            router: makeRouter(),
            getSubscriptionStatus: {
                nil
            },
            observeSubscriptionStatus: { _ in
                AnyCancellable {}
            },
            onSubscriptionStatusUpdated: { _ in },
            getSettingsAI: {
                container.initialSettingsAI
            },
            onRefreshSubscriptionStatus: {},
            observeExaminationChanges: { _ in
                AnyCancellable {}
            },
            getSelectedTemplate: {
                nil
            },
            onTemplateSelected: { _ in },
            onTemplateReset: {},
            getNeuralModel: {
                container.ultrasoundExaminationNeuralModelDefault
            },
            onNeuralModelSelected: { _ in },
            onStartReportGeneration: { _ in
                throw URLError(
                    .unsupportedURL,
                )
            },
        )
    }

    private func makeRouter() -> DRouter {
        DRouter(
            initialRoute: RouteScreen(
                type: .scan,
            ),
        )
    }
}
