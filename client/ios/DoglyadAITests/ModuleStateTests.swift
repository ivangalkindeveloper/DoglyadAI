import Combine
@testable import DoglyadAI
import DoglyadAINeuralModel
@testable import DoglyadAIUI
import Foundation
import Router
import Testing
import UIKit

@MainActor
struct ModuleStateTests {
    init() {}

    @Test
    func disappearanceCancelsTheOperationAndRestoresOneSubscriptionObservationOnReturn() {
        let container = DependencyContainer.previewable
        let statuses = CurrentValueSubject<SubscriptionStatus?, Never>(
            nil,
        )
        var observations = 0
        var cancellations = 0
        let model = DModuleViewModel<Int>(
            state: 0,
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            getSubscriptionStatus: {
                statuses.value
            },
            observeSubscriptionStatus: { observer in
                observations += 1
                let observation = statuses.sink(
                    receiveValue: observer,
                )
                return AnyCancellable {
                    cancellations += 1
                    observation.cancel()
                }
            },
            getSettingsAI: {
                container.initialSettingsAI
            },
            onRefreshSubscriptionStatus: {},
            onSubscriptionStatusUpdated: {
                statuses.send(
                    $0,
                )
            },
            analyticsDestination: .screen(
                .subscriptionPaywall,
            ),
        )
        model.onAppear()
        model.onAppear()
        #expect(
            observations == 1,
        )
        let task = Task<Void, Never> {
            try? await Task.sleep(
                for: .seconds(
                    1,
                ),
            )
        }
        model.operationTask = task
        model.onDisappear()
        #expect(
            task.isCancelled && model.operationTask == nil,
        )
        #expect(
            cancellations == 1,
        )
        let status = SubscriptionStatus(
            planId: "monthly",
            type: .pro,
            entitlement: .init(
                requestCountPerDay: 20,
                formCompletionViaMicrophone: .available,
                sendingReportByEmail: .available,
                settingsAI: .available,
            ),
            availableCountPerDay: 17,
        )
        statuses.send(
            status,
        )
        #expect(
            model.subscriptionStatus == nil,
        )
        model.onAppear()
        model.onAppear()
        #expect(
            observations == 2 && model.availableRequestCount == 17,
        )
        model.onDisappear()
        model.onDisappear()
        #expect(
            cancellations == 2 && model.operationTask == nil,
        )
    }

    @Test
    func subscriptionChangesReachModulesAndObservationIsReleased() async throws {
        let container = DependencyContainer.previewable
        let root = SubscriptionRootViewModel(
            container: container,
        )
        root.update(
            status: nil,
        )
        var observedRequestCounts: [Int?] = []
        let statusObservation = root.observeStatus { status in
            observedRequestCounts.append(
                status?.availableCountPerDay,
            )
        }
        var subscriptionRefreshCount = 0
        var isObservationCancelled = false
        var model: SubscriptionManageViewModel? = SubscriptionManageViewModel(
            messager: DMessager(),
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            getSubscriptionStatus: {
                root.status
            },
            observeSubscriptionStatus: { observer in
                let observation = root.observeStatus(
                    observer: observer,
                )
                return AnyCancellable {
                    isObservationCancelled = true
                    observation.cancel()
                }
            },
            onSubscriptionStatusUpdated: {
                root.update(
                    status: $0,
                )
            },
            getSettingsAI: {
                root.resolveSettingsAI()
            },
            onRefreshSubscriptionStatus: {
                subscriptionRefreshCount += 1
            },
            arguments: nil,
            fetchSubscriptionStatus: {
                root.status
            },
            fetchProducts: {
                BillingProductsResponse(
                    products: [],
                    tiers: [SubscriptionTier(
                        id: .pro,
                        title: "Test subscription",
                        features: ["Test feature"],
                    )],
                )
            },
            manageSubscription: {},
            restorePurchases: {
                .completed(
                    isOwnerChanged: false,
                )
            },
            requestRefund: {},
        )
        weak let weakModel = model
        #expect(
            model?.subscriptionStatus == nil,
        )
        #expect(
            model?.subscriptionAvailability(
                of: .settingsAI,
            ) == .unavailable,
        )
        model?.onAppear()
        model?.onAppear()
        await model?.lastTask?.value

        let status = SubscriptionStatus(
            planId: "monthly",
            type: .pro,
            entitlement: SubscriptionEntitlement(
                requestCountPerDay: 20,
                formCompletionViaMicrophone: .available,
                sendingReportByEmail: .available,
                settingsAI: .available,
            ),
            availableCountPerDay: 17,
        )
        root.update(
            status: status,
        )
        #expect(
            model?.subscriptionStatus != nil,
        )
        #expect(
            model?.availableRequestCount == 17,
        )
        #expect(
            model?.subscriptionAvailability(
                of: .settingsAI,
            ) == .available,
        )
        #expect(
            model?.subscriptionAvailability(
                of: .sendingReportByEmail,
            ) == .available,
        )

        await model?.refreshStatus()
        #expect(
            subscriptionRefreshCount == 1,
        )
        model?.updateSubscriptionStatus(
            status: nil,
        )
        #expect(
            root.status == nil,
        )
        #expect(
            model?.subscriptionAvailability(
                of: .settingsAI,
            ) == .unavailable,
        )
        model = nil
        #expect(
            weakModel == nil,
        )
        #expect(
            isObservationCancelled,
        )
        #expect(
            observedRequestCounts == [nil, 17, nil],
        )
        statusObservation.cancel()
    }

    @Test
    func examinationChangesReachScanAndObservationIsReleased() async {
        let container = DependencyContainer.previewable
        let initialModel = container.ultrasoundExaminationNeuralModelDefault
        var selectedModel = initialModel
        var selectedTemplate: UltrasoundExaminationTemplate?
        let changes = PassthroughSubject<Void, Never>()
        var isObservationCancelled = false
        var model: ScanViewModel? = ScanViewModel(
            container: container,
            messager: DMessager(),
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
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
            observeExaminationChanges: { observer in
                let observation = changes.sink { _ in
                    observer()
                }
                return AnyCancellable {
                    isObservationCancelled = true
                    observation.cancel()
                }
            },
            getSelectedTemplate: {
                selectedTemplate
            },
            onTemplateSelected: { _ in },
            onTemplateReset: {},
            getNeuralModel: {
                selectedModel
            },
            onNeuralModelSelected: { _ in },
            onStartReportGeneration: { _ in
                throw URLError(
                    .unsupportedURL,
                )
            },
        )
        model?.onAppear()
        await model?.draftRestorationTask?.value
        #expect(
            model?.state is ScanInitialState,
        )
        weak let weakModel = model
        selectedModel = UltrasoundExaminationNeuralModel(
            id: "updated-model",
            title: "Updated model",
            format: initialModel.format,
            entitlement: initialModel.entitlement,
            accessibility: initialModel.accessibility,
            contextLength: initialModel.contextLength,
            description: initialModel.description,
        )
        selectedTemplate = UltrasoundExaminationTemplate(
            ultrasoundExaminationType: container.ultrasoundExaminationTypeDefault,
            name: "Selected template",
            content: "Template content",
        )
        changes.send()
        #expect(
            model?.neuralModel == selectedModel,
        )
        #expect(
            model?.template == selectedTemplate,
        )
        model?.onDisappear()
        model = nil
        for _ in 0 ..< 100 {
            guard weakModel != nil else {
                break
            }
            await Task.yield()
        }
        #expect(
            weakModel == nil,
        )
        #expect(
            isObservationCancelled,
        )
    }

    @Test
    func photoViewerTracksSourceChangesAndDeletesThroughArguments() {
        let container = DependencyContainer.previewable
        let root = SubscriptionRootViewModel(
            container: container,
        )
        let first = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let second = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let third = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let source = CurrentValueSubject<[UltrasoundExaminationScanPhoto], Never>(
            [first, second],
        )
        let arguments = PhotoViewArguments(
            getPhotos: {
                source.value
            },
            observePhotoChanges: { observer in
                source.sink { photos in
                    observer(
                        photos,
                        [],
                    )
                }
            },
            initialPhotoID: first.id,
            onDelete: { photo in
                source.send(
                    source.value.filter {
                        $0.id != photo.id
                    },
                )
            },
        )
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .scan,
            ),
        )
        router.push(
            route: RouteScreen(
                type: .menu,
            ),
        )
        router.push(
            route: RouteScreen(
                type: .photoView,
                arguments: arguments,
            ),
        )
        let model = PhotoViewViewModel(
            container: container,
            router: router,
            getSubscriptionStatus: {
                root.status
            },
            observeSubscriptionStatus: {
                root.observeStatus(
                    observer: $0,
                )
            },
            onSubscriptionStatusUpdated: {
                root.update(
                    status: $0,
                )
            },
            getSettingsAI: {
                root.resolveSettingsAI()
            },
            onRefreshSubscriptionStatus: {},
            arguments: arguments,
        )
        model.onAppear()
        model.onTapDelete()
        #expect(
            source.value.map(
                \.id,
            ) == [second.id],
        )
        #expect(
            model.state.photos.map(
                \.id,
            ) == [second.id],
        )
        #expect(
            model.state.selectedPhotoID == second.id,
        )
        source.send(
            [second, third],
        )
        #expect(
            model.state.photos.map(
                \.id,
            ) == [second.id, third.id],
        )
        #expect(
            model.state.currentPage == 1,
        )
        model.onDisappear()
        source.send(
            [third],
        )
        #expect(
            model.state.photos.map(
                \.id,
            ) == [second.id, third.id],
        )
        model.onAppear()
        #expect(
            model.state.photos.map(
                \.id,
            ) == [third.id],
        )
        #expect(
            model.state.selectedPhotoID == third.id,
        )
        source.send(
            [second, third],
        )
        #expect(
            model.state.photos.map(
                \.id,
            ) == [second.id, third.id],
        )
        source.send(
            [],
        )
        #expect(
            model.state.photos.isEmpty,
        )
        #expect(
            router.path.count == 1,
        )
        model.synchronizePhotos(
            updated: [],
        )
        #expect(
            router.path.count == 1,
        )
        model.onDisappear()
    }

    @Test(
        arguments: [false, true],
    )
    func photoViewerRejectsLatePreferenceReadAfterEditingOrLeaving(
        isLeaving: Bool,
    ) async {
        let repository = PhotoViewSettingsRepository(
            wrapped: DependencyContainer.previewable.userSettingsRepository,
        )
        var response: CheckedContinuation<Bool, Never>?
        repository.onRead = {
            await withCheckedContinuation {
                response = $0
            }
        }
        let container = makeStateTestContainer(
            reportRepository: StateReportRepository(),
            draftRepository: StateDraftRepository(),
            userSettingsRepository: repository,
        )
        let photo = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let router = DRouter(
            initialRoute: RouteScreen(
                type: .scan,
            ),
        )
        router.push(
            route: RouteScreen(
                type: .photoView,
            ),
        )
        let model = PhotoViewViewModel(
            container: container,
            router: router,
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
            arguments: PhotoViewArguments(
                getPhotos: {
                    [photo]
                },
                initialPhotoID: photo.id,
            ),
        )
        model.onAppear()
        while response == nil {
            await Task.yield()
        }
        let read = model.lastTask
        let original = model.state
        if isLeaving {
            model.onTapBack()
            model.onDisappear()
        } else {
            model.setRemarksVisibility(
                isVisible: !original.isRemarksVisible,
            )
            await model.lastTask?.value
            #expect(
                model.state !== original,
            )
            #expect(
                model.state.isRemarksVisible == !original.isRemarksVisible,
            )
            #expect(
                model.state.photos == original.photos && model.state.selectedPhotoID == photo.id,
            )
        }
        let expected = model.state
        response?.resume(
            returning: isLeaving ? !original.isRemarksVisible : original.isRemarksVisible,
        )
        await read?.value
        #expect(
            model.state === expected,
        )
        if !isLeaving {
            model.onDisappear()
        }
    }

    @Test
    func dateSelectionPublishesChangesAndConfirmsLatestValue() {
        let container = DependencyContainer.previewable
        let initialDate = Date(
            timeIntervalSince1970: 631152000,
        )
        let updatedDate = Date(
            timeIntervalSince1970: 946684800,
        )
        var selectedDate: Date?
        let model = SelectDateOfBirthViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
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
            arguments: SelectDateOfBirthArguments(
                currentValue: initialDate,
                onSelected: {
                    selectedDate = $0
                },
            ),
        )
        let fromDate = model.fromDate
        let toDate = model.toDate
        var publishedDates: [Date] = []
        let observation = model.$state.sink {
            publishedDates.append(
                $0.date,
            )
        }

        model.onDateChanged(
            newDate: updatedDate,
        )
        model.onTapSelect()

        #expect(
            publishedDates == [initialDate, updatedDate],
        )
        #expect(
            selectedDate == updatedDate,
        )
        #expect(
            model.fromDate == fromDate && model.toDate == toDate,
        )
        observation.cancel()
    }

    @Test
    func legalAcceptanceEmitsImmutableSnapshotsAndKeepsConsentGate() {
        let container = DependencyContainer.previewable
        let model = OnBoardingViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .onBoarding,
                ),
            ),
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
        )
        let initial = OnBoardingLegalState()
        model.emit(
            newState: initial,
        )
        var snapshots: [OnBoardingLegalState] = []
        let observation = model.$state.dropFirst().sink { state in
            switch state {
            case let state as OnBoardingLegalState:
                snapshots.append(
                    state,
                )
            default: break
            }
        }
        model.onLegalAcceptedChanged(
            isAccepted: true,
        )
        model.onLegalAcceptedChanged(
            isAccepted: false,
        )
        #expect(
            snapshots.map(
                \.isLegalAccepted,
            ) == [true, false],
        )
        #expect(
            !initial.isLegalAccepted,
        )
        model.onPressedNext()
        #expect(
            snapshots.count == 2,
        )
        switch model.state {
        case _ as OnBoardingLegalState: break
        default:
            Issue.record(
                "Onboarding must require legal acceptance",
            )
        }
        model.onLegalAcceptedChanged(
            isAccepted: true,
        )
        model.onPressedNext()
        switch model.state {
        case _ as OnBoardingExaminationTypeState: break
        default:
            Issue.record(
                "Accepted terms must allow the next onboarding step",
            )
        }
        model.onLegalAcceptedChanged(
            isAccepted: false,
        )
        #expect(
            snapshots.map(
                \.isLegalAccepted,
            ) == [true, false, true],
        )
        observation.cancel()
    }

    @Test
    func proposalSelectionEmitsSnapshotsAndPreservesReviewData() {
        let container = DependencyContainer.previewable
        var appliedFieldIds: [DNeuralUltrasoundVoiceFieldId] = []
        let model = ScanSpeechViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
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
                onConfirm: { proposals in
                    appliedFieldIds = proposals.map(
                        \.id,
                    )
                    return true
                },
            ),
        )
        let reviewProposals = [
            DNeuralUltrasoundVoiceFieldProposal(
                id: .patientName,
                value: .text(
                    "Patient",
                ),
                sourceQuote: "Patient",
            ),
            DNeuralUltrasoundVoiceFieldProposal(
                id: .patientWeightKG,
                value: .number(
                    70,
                ),
                sourceQuote: "70 kg",
            ),
        ]
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .serverModel,
            proposals: reviewProposals,
        )
        let initial = ScanSpeechReviewProposalState(
            proposal: proposal,
            reviewProposals: reviewProposals,
        )
        model.emit(
            newState: initial,
        )
        var snapshots: [ScanSpeechReviewProposalState] = []
        let observation = model.$state.dropFirst().sink { state in
            switch state {
            case let state as ScanSpeechReviewProposalState:
                snapshots.append(
                    state,
                )
            default: break
            }
        }
        model.onTapProposal(
            id: .patientName,
        )
        model.onTapProposal(
            id: .patientWeightKG,
        )
        model.onTapProposal(
            id: .patientName,
        )
        #expect(
            initial.selectedFieldIds.isEmpty,
        )
        #expect(
            snapshots.map(
                \.selectedFieldIds,
            ) == [
                Set(
                    [DNeuralUltrasoundVoiceFieldId.patientName],
                ),
                Set(
                    [.patientName, .patientWeightKG],
                ),
                Set(
                    [.patientWeightKG],
                ),
            ],
        )
        #expect(
            snapshots.allSatisfy {
                $0.reviewProposals == reviewProposals
                    && $0.proposal.proposals == proposal.proposals
            },
        )
        model.onTapApplySelected()
        #expect(
            appliedFieldIds == [.patientWeightKG],
        )
        observation.cancel()
    }

    @Test
    func sharedControllersPublishWithoutReplacingStateAndSurvivePhaseTransition() {
        let container = DependencyContainer.previewable
        let model = TemplateAddViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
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
            onSaveTemplate: { _ in },
        )
        let inputTextController = model.nameTextController
        var transitions = 0
        var changes = 0
        let stateObservation = model.$state.dropFirst().sink { _ in
            transitions += 1
        }
        let changeObservation = model.objectWillChange.sink {
            changes += 1
        }
        inputTextController.setText(
            proposedValue: "Entered name",
        )
        #expect(
            changes > 0,
        )
        #expect(
            transitions == 0,
        )
        model.emit(
            newState: TemplateAddErrorState(
                error: CocoaError(
                    .fileWriteUnknown,
                ),
            ),
        )
        #expect(
            transitions == 1,
        )
        changes = 0
        inputTextController.setText(
            proposedValue: "Edited name",
        )
        #expect(
            changes > 0,
        )
        #expect(
            transitions == 1,
        )
        #expect(
            model.nameTextController === inputTextController,
        )
        #expect(
            model.nameTextController.text == "Edited name",
        )
        stateObservation.cancel()
        changeObservation.cancel()
    }

    @Test
    func photoRemarksFollowTheNewReportWhenPhotosHaveNotChanged() {
        let container = DependencyContainer.previewable
        let photo = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let originalPoint = UltrasoundExaminationPhotoRemarkPoint(
            x: 0.2,
            y: 0.3,
            title: "Original",
            description: "Original finding",
        )
        let updatedPoint = UltrasoundExaminationPhotoRemarkPoint(
            x: 0.6,
            y: 0.7,
            title: "Updated",
            description: "Updated finding",
        )
        let examination = UltrasoundExaminationData(
            ultrasoundExaminationTypeId: "test",
            photos: [photo],
            examinationNumber: "1",
            patientName: "Patient",
            patientGender: .male,
            patientDateOfBirth: Date(),
            patientHeight: nil,
            patientWeight: nil,
            patientComplaints: nil,
            examinationDescription: "Examination",
            isPatientPreparedForExamination: true,
            isPatientConsent: true,
        )
        let report = UltrasoundExaminationReport(
            date: Date(),
            settingsAI: container.initialSettingsAI,
            examinationData: examination,
            actualModelReport: UltrasoundExaminationModelReport(
                date: Date(),
                modelId: "test",
                description: "Description",
                conclusion: "Conclusion",
                recommendations: nil,
                photoRemarks: [UltrasoundExaminationPhotoRemarks(
                    photoId: photo.id,
                    points: [originalPoint],
                )],
            ),
            previousModelReports: [],
        )
        let source = ReportDetailViewModel(
            container: container,
            messager: DMessager(),
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            ),
            initialReport: report,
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
            getNeuralModel: {
                container.ultrasoundExaminationNeuralModelDefault
            },
            onNeuralModelSelected: { _ in },
            currentReport: {
                $0
            },
            observeReports: { _ in
                AnyCancellable {}
            },
            onStartReportGeneration: { _, _ in
                throw URLError(
                    .unsupportedURL,
                )
            },
        )
        let arguments = PhotoViewArguments(
            getPhotos: {
                source.report.examinationData.photos
            },
            getPhotoRemarks: {
                source.report.actualModelReport.photoRemarks
            },
            observePhotoChanges: { observer in
                source.$report.sink { report in
                    observer(
                        report.examinationData.photos,
                        report.actualModelReport.photoRemarks,
                    )
                }
            },
            initialPhotoID: photo.id,
        )
        let model = PhotoViewViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .photoView,
                    arguments: arguments,
                ),
            ),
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
            arguments: arguments,
        )
        model.onAppear()
        let previousState = model.state
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        source.report = UltrasoundExaminationReport(
            id: report.id,
            date: report.date,
            settingsAI: report.settingsAI,
            examinationData: examination,
            actualModelReport: UltrasoundExaminationModelReport(
                date: Date(),
                modelId: "test",
                description: "Updated description",
                conclusion: "Updated conclusion",
                recommendations: nil,
                photoRemarks: [UltrasoundExaminationPhotoRemarks(
                    photoId: photo.id,
                    points: [updatedPoint],
                )],
            ),
            previousModelReports: [report.actualModelReport],
        )

        #expect(
            model.remarkPoints(
                for: photo.id,
            ).map(
                \.id,
            ) == [updatedPoint.id],
        )
        #expect(
            publications == 1,
        )
        #expect(
            previousState.photoRemarks.first?.points == [originalPoint],
        )
        #expect(
            model.state !== previousState,
        )
        observation.cancel()
        model.onDisappear()
    }
}
