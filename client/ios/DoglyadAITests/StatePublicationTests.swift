import Combine
@testable import DoglyadAI
import DoglyadAINeuralModel
import DoglyadAISpeech
import Foundation
import Testing

@MainActor
struct StatePublicationTests {
    init() {}

    @Test
    func synchronousRenderingDoesNotRetainThePreviousPhase() {
        let model = DStateViewModel<any ScanStateProtocol>(
            state: ScanInitializationErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        )
        var rendered: (any ScanStateProtocol)?
        var publications = 0
        let viewObservation = model.objectWillChange.sink {
            rendered = model.state
        }
        let stateObservation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            viewObservation.cancel()
            stateObservation.cancel()
        }

        let ready = ScanInitialState()
        model.emit(
            newState: ready,
        )
        #expect(
            rendered === ready,
        )
        #expect(
            publications == 1,
        )
    }

    @Test
    func equalStatelessStatesDoNotPublishOrReplaceTheCurrentInstance() {
        let initial = ScanSpeechReadyState()
        let model = DStateViewModel<any ScanSpeechStateProtocol>(
            state: initial,
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: ScanSpeechReadyState(),
        )
        #expect(
            publications == 0,
        )
        #expect(
            model.state === initial,
        )

        let recording = ScanSpeechRecordingState()
        model.emit(
            newState: recording,
        )
        model.emit(
            newState: ScanSpeechRecordingState(),
        )
        #expect(
            publications == 1,
        )
        #expect(
            model.state === recording,
        )
    }

    @Test
    func differentPhasesPublishEvenWhenTheirPayloadMatches() {
        let model = DStateViewModel<any ScanSpeechStateProtocol>(
            state: ScanSpeechTranscriptionLoadingState(
                parsedText: "Weight 70 kg",
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        let next = ScanSpeechReviewParsingLoadingState(
            parsedText: "Weight 70 kg",
        )
        model.emit(
            newState: next,
        )
        #expect(
            publications == 1,
        )
        #expect(
            model.state === next,
        )
    }

    @Test
    func progressChangesPublishWithinTheSamePhase() {
        let model = DStateViewModel<any ScanSpeechStateProtocol>(
            state: ScanSpeechModelLoadingState(
                preparation: .downloading(
                    progress: nil,
                ),
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: ScanSpeechModelLoadingState(
                preparation: .downloading(
                    progress: nil,
                ),
            ),
        )
        model.emit(
            newState: ScanSpeechModelLoadingState(
                preparation: .downloading(
                    progress: 0.2,
                ),
            ),
        )
        model.emit(
            newState: ScanSpeechModelLoadingState(
                preparation: .downloading(
                    progress: 0.2,
                ),
            ),
        )
        model.emit(
            newState: ScanSpeechModelLoadingState(
                preparation: .downloading(
                    progress: 0.3,
                ),
            ),
        )
        model.emit(
            newState: ScanSpeechModelLoadingState(
                preparation: .loading,
            ),
        )
        #expect(
            publications == 3,
        )
    }

    @Test
    func legalAcceptanceChangesPublishWithinTheSamePhase() {
        let model = DStateViewModel<any OnBoardingStateProtocol>(
            state: OnBoardingLegalState(
                isLegalAccepted: false,
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: OnBoardingLegalState(
                isLegalAccepted: false,
            ),
        )
        model.emit(
            newState: OnBoardingLegalState(
                isLegalAccepted: true,
            ),
        )
        model.emit(
            newState: OnBoardingLegalState(
                isLegalAccepted: true,
            ),
        )
        #expect(
            publications == 1,
        )
    }

    @Test
    func proposalSelectionAndProposalContentsBothPublishChanges() {
        let field = DNeuralUltrasoundVoiceFieldProposal(
            id: .patientWeightKG,
            value: .number(
                70,
            ),
            sourceQuote: "Weight 70 kg",
        )
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .serverModel,
            proposals: [field],
        )
        let model = DStateViewModel<any ScanSpeechStateProtocol>(
            state: ScanSpeechReviewProposalState(
                proposal: proposal,
                reviewProposals: [field],
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: ScanSpeechReviewProposalState(
                proposal: proposal,
                reviewProposals: [field],
            ),
        )
        model.emit(
            newState: ScanSpeechReviewProposalState(
                proposal: proposal,
                reviewProposals: [field],
                selectedFieldIds: [.patientWeightKG],
            ),
        )
        let updated = DNeuralUltrasoundDictationProposal(
            source: proposal.source,
            proposals: proposal.proposals,
            fieldSources: [.patientWeightKG: .explicitFacts],
        )
        model.emit(
            newState: ScanSpeechReviewProposalState(
                proposal: updated,
                reviewProposals: [field],
                selectedFieldIds: [.patientWeightKG],
            ),
        )
        #expect(
            publications == 2,
        )
    }

    @Test
    func preservedStatesCompareTheirContentsThroughTheFeatureProtocol() {
        let model = DStateViewModel<any SubscriptionPaywallStateProtocol>(
            state: SubscriptionPaywallRestoreLoadingState(
                previousState: SubscriptionPaywallOperationErrorState(
                    errorDescription: "First failure",
                    previousState: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: SubscriptionPaywallRestoreLoadingState(
                previousState: SubscriptionPaywallOperationErrorState(
                    errorDescription: "First failure",
                    previousState: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ),
        )
        model.emit(
            newState: SubscriptionPaywallRestoreLoadingState(
                previousState: SubscriptionPaywallOperationErrorState(
                    errorDescription: "Second failure",
                    previousState: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ),
        )
        #expect(
            publications == 1,
        )
    }

    @Test
    func subscriptionPaywallPublishesSelectionPhaseAndFailureDataThroughItsBaseState() {
        let tier = SubscriptionTier(
            id: .pro,
            title: "Server title",
            features: ["Server benefit"],
        )
        let first = SubscriptionPlan(
            id: "monthly",
            source: .apple,
            type: .pro,
            period: .monthly,
            title: "Month",
            price: "$9",
        )
        let second = SubscriptionPlan(
            id: "annual",
            source: .apple,
            type: .pro,
            period: .annual,
            title: "Year",
            price: "$99",
        )
        let content = SubscriptionPaywallSuccessState(
            tiers: [tier],
            plans: [first, second],
            selectedType: .pro,
            selectedPlanID: first.id,
        )
        let model = DStateViewModel<any SubscriptionPaywallStateProtocol>(
            state: content,
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }
        model.emit(
            newState: SubscriptionPaywallSuccessState(
                copying: content,
            ),
        )
        #expect(
            publications == 0,
        )
        let selected = SubscriptionPaywallSuccessState(
            tiers: [tier],
            plans: [first, second],
            selectedType: .pro,
            selectedPlanID: second.id,
        )
        model.emit(
            newState: selected,
        )
        model.emit(
            newState: SubscriptionPaywallPurchaseLoadingState(
                content: selected,
                plan: second,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallPurchaseLoadingState(
                content: selected,
                plan: second,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallPurchaseLoadingState(
                content: selected,
                plan: second,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallPurchaseLoadingState(
                content: selected,
                plan: first,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallOperationErrorState(
                errorDescription: "First",
                previousState: selected,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallOperationErrorState(
                errorDescription: "First",
                previousState: selected,
            ),
        )
        model.emit(
            newState: SubscriptionPaywallOperationErrorState(
                errorDescription: "Second",
                previousState: selected,
            ),
        )
        #expect(
            publications == 5,
        )
        #expect(
            content.selectedPlan == first && selected.selectedPlan == second,
        )
    }

    @Test
    func errorsWithDifferentAssociatedValuesPublishTheirChanges() {
        let model = DStateViewModel<any ErrorRootStateProtocol>(
            state: ErrorRootViewModel(
                error: InitializationError.serviceUnavailable(
                    email: "first@example.com",
                ),
                analytics: nil,
            ).state,
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: ErrorRootViewModel(
                error: InitializationError.serviceUnavailable(
                    email: "first@example.com",
                ),
                analytics: nil,
            ).state,
        )
        let next = ErrorRootViewModel(
            error: InitializationError.serviceUnavailable(
                email: "second@example.com",
            ),
            analytics: nil,
        ).state
        model.emit(
            newState: next,
        )
        #expect(
            publications == 1,
        )
        #expect(
            model.state === next,
        )
    }

    @Test
    func opaqueSwiftErrorsDoNotCollapseToTheirBridgedErrorCode() {
        let initial = WebDocumentErrorState(
            error: DecodingError.dataCorrupted(
                .init(
                    codingPath: [],
                    debugDescription: "First failure",
                ),
            ),
        )
        let model = DStateViewModel<any WebDocumentStateProtocol>(
            state: initial,
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: initial,
        )
        #expect(
            publications == 0,
        )

        let next = WebDocumentErrorState(
            error: DecodingError.dataCorrupted(
                .init(
                    codingPath: [],
                    debugDescription: "Second failure",
                ),
            ),
        )
        model.emit(
            newState: next,
        )
        #expect(
            publications == 1,
        )
        #expect(
            model.state === next,
        )
    }

    @Test
    func nativeErrorsCompareTheirDomainCodeAndUserInfo() {
        let model = DStateViewModel<any WebDocumentStateProtocol>(
            state: WebDocumentErrorState(
                error: NSError(
                    domain: "StatePublicationTests",
                    code: 1,
                    userInfo: [NSLocalizedDescriptionKey: "First failure"],
                ),
            ),
        )
        var publications = 0
        let observation = model.$state.dropFirst().sink { _ in
            publications += 1
        }
        defer {
            observation.cancel()
        }

        model.emit(
            newState: WebDocumentErrorState(
                error: NSError(
                    domain: "StatePublicationTests",
                    code: 1,
                    userInfo: [NSLocalizedDescriptionKey: "First failure"],
                ),
            ),
        )
        model.emit(
            newState: WebDocumentErrorState(
                error: NSError(
                    domain: "StatePublicationTests",
                    code: 1,
                    userInfo: [NSLocalizedDescriptionKey: "Second failure"],
                ),
            ),
        )
        #expect(
            publications == 1,
        )
    }
}
