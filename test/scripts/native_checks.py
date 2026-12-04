"""Validate the exact native UI tests; an empty or skipped XCTest run cannot pass."""

from pathlib import Path
import json
import re
import subprocess


def validate_preview_references(atlas: list[dict], source_root: Path) -> None:
    known = {case["id"] for case in atlas}
    for source in source_root.rglob("*.swift"):
        for identity in re.findall(r'"(atlas-[A-Za-z0-9_-]+)"', source.read_text()):
            if identity not in known:
                raise ValueError(
                    f"Native UI test {source.name} references an unknown Preview: {identity}"
                )


REQUIRED_TESTS = [
    "VoiceLocalizationTests/unicodeWhitespacePreservesSpokenNumbers()",
    "HttpContentTypeTests/redirectsDoNotForwardProtectedRequests()",
    "DatabasePreferenceTests/malformedStoredValuesPropagateInsteadOfBecomingDefaults()",
    "DatabasePreferenceTests/absentPreferencesUseDefaultsAndStoredValuesRoundTrip()",
    "LocalOperationTests/completionCanStartTheNextOperationWithoutLosingItsOwnership()",
    "ApplicationInitializationTests/releasingRootCancelsInitializationAndStopsItsConnection()",
    "ApplicationInitializationTests/retryRetainsFailureRejectsDuplicatesAndStopsFailedConnection()",
    "SubscriptionPaywallTests/hiddenSubscriptionPaywallIgnoresSubscriptionChangesAndReobservesOnReturn()",
    "SubscriptionManageTests/returningRestartsCancelledCatalogAndRejectsItsLateResult()",
    "HistoryLifecycleTests/inactiveGenerationOpensDetailsWithoutResuming(status:)",
    "HistoryLifecycleTests/reportObservationStopsAndRestartsWithoutDuplicateSubscriptions()",
    "CameraSessionTests/simulatorPublishesOneStatePerTransitionAndRejectsDuplicateCapture()",
    "CameraSessionTests/stoppedCaptureCannotCompleteIntoAReopenedSession()",
    "CameraSessionTests/failedCaptureReturnsToRunningAndAllowsRetry()",
    "CameraSessionTests/deviceControllerDoesNotConfigureOrRunBeforeStart()",
    "PendingPaymentRestorationTests/purchaseIsPersistedBeforeCallbackAndBrowserAndRestoredByANewRoot()",
    "PendingPaymentRestorationTests/recreatedKeychainAndRootRestoreExactPaymentWithoutPreparingAnOrder()",
    "PendingPaymentRestorationTests/storageFailureOrOwnerChangePreventsBrowserLaunch(isOwnerChanged:)",
    "PendingPaymentRestorationTests/existingAccessDoesNotCompleteRestoredUnconfirmedPayment(state:)",
    "PendingPaymentRestorationTests/confirmedPaymentRetainsRecordUntilAccessRefreshSucceedsWithoutRecheckingPayment()",
    "PendingPaymentRestorationTests/terminalRestoredPaymentClearsItsRecord(state:)",
    "PendingPaymentRestorationTests/anotherOwnersPaymentIsDiscardedWithoutVerification()",
    "PendingPaymentRestorationTests/restoredPaymentRejectsDifferentPaymentOrPlan(isDifferentPlan:)",
    "PendingPaymentRestorationTests/corruptDataOrReadFailureIsRetainedAndRetryable(isReadFailed:)",
    "PendingPaymentRestorationTests/cleanupFailurePreservesConfirmedContextForRetry()",
    "PendingPaymentRestorationTests/concurrentRestorationSharesOneReadAndOwnerLookup()",
    "PendingPaymentRestorationTests/replacementDuringForeignOwnerCleanupIsPreservedAndRestoredOnRetry()",
    "PendingPaymentRestorationTests/ownerRecoveryDuringVerificationCannotDeleteNewOwnersPaymentOrPublishOldAccess()",

    "TOneSpeechTests/retryUploadsTheSameRecordingWithoutStartingMicrophoneAgain()",
    "ScanSpeechAudioTests/audioUsesCombinedResponseAndOnlyEditedTextMakesAnotherRequest()",
    "HttpContentTypeTests/sessionDefaultsApplyToGetAndPostAndExplicitHeadersWin()",
    "TOneSpeechTests/cancellationDiscardsRecordingAndLateResponse()",
    "TOneSpeechTests/factoryRequiresRussianAndAnExplicitTransport()",
    "ScanSpeechConfidencePolicyTests/toneProposalsRequireReviewWithoutCalibratedAudioEvidence()",
    "ReportReceivedObservationTests/reportUpdatesReuseTheContentPhaseAndStopAfterLeaving()",
    "ScanSpeechObservationTests/closingCancelsPendingTranscriptionBeforeTheDisappearEvent()",
    "ScanSpeechObservationTests/dismissedPresentationIgnoresLateControllerChanges()",
    "SubscriptionRecoveryTests/restoringTrimsInputAndReturnsToManagement()",
    "SubscriptionFlowTests/recoveryReturnsThroughSubscriptionPaywallWithoutPoppingItsOrigin(origin:)",
    "SubscriptionFlowTests/inactiveRecoveryKeepsTheFormAndDoesNotCompleteSubscriptionPaywall()",
    "SubscriptionFlowTests/footerContainsBothDocumentLinksAndOpensTheMatchingSheet(code:)",
    "SubscriptionFlowTests/statusReadFailureCannotReuseAnOldActiveSubscriptionAsSuccess()",
    "SubscriptionFlowTests/successfulDisablingRefreshesStatusWithScreenLoadingAndHandlesReadFailure(isFailure:)",
    "SubscriptionPaywallTests/confirmedPurchaseReturnsToItsOrigin(origin:)",
    "SubscriptionConfirmationTests/changingPlanRequiresConfirmationAndUsesProviderText(source:)",
    "SubscriptionConfirmationTests/dismissingChangeConfirmationKeepsTheCurrentScreen()",
    "SubscriptionConfirmationTests/renewalDisablingWaitsForConfirmationAndSuccessfulServerResponse()",
    "SubscriptionConfirmationTests/failedDisablingKeepsTheSheetOpenAndAllowsRetry()",
    "SubscriptionConfirmationTests/dismissedDisablingIgnoresLateSuccessAndFailure(isFailure:)",
    "SubscriptionConfirmationTests/dismissingBeforeDisablingStartsDoesNotSendARequest()",
    "PatientReadinessTests/readinessRespectsSpeechConfidence(isReliable:)",
    "PatientReadinessTests/readinessSurvivesReportAndDraftStorage(isPrepared:)",
    "PatientReadinessTests/voiceReadinessRequiresOneExplicitStatement(scenario:)",
    "PatientReadinessTests/generatedReadinessCannotInvertNegation()",
    "ScanDraftRestorationTests/restoredReadinessRemainsFalseUntilFormClear()",
    "DatabaseClearTests/failedClinicalClearKeepsAllRecordsAndCanRetry()",
    "DatabaseClearTests/reopeningCompletesInterruptedPreferenceResetOnlyOnce()",
    "StorageConfirmationTests/speechModelDeletionRequiresConfirmationAndCancellationKeepsTheModel()",
    "StorageConfirmationTests/speechModelConfirmationDismissesBeforeCallingBack()",
    "StorageConfirmationTests/failedDeletionDoesNotClearSharedStateAndRetryNotifiesAfterCommit()",
    "StorageConfirmationTests/closingStorageDuringDeletionStillCleansSharedState()",
    "PatientConsentPersistenceTests/consentSurvivesDatabaseAndRequestRoundTrips(isPatientConsent:)",
    "PatientConsentTests/preferenceDefaultsToTrueAndSurvivesRepositoryReload()",
    "PatientConsentTests/confirmationPersistsChoiceBeforeDismissalAndCallsBackOnce(isDoNotAskAgain:)",
    "PatientConsentTests/failedPreferenceSaveRetainsChoiceAndAllowsRetry()",
    "PatientConsentTests/dismissalRejectsLateConfirmation()",
    "PatientConsentTests/sharedPreferenceUpdatesOnlyAfterSuccessfulPersistence()",
    "PatientConsentTests/settingsCanDisableAndReenableThePersistedPrompt()",
    "ScanPatientConsentTests/generationChecksPreferenceAndContinuesOnlyAfterConfirmation(isNeedPatientConsent:)",
    "ScanPatientConsentTests/failedPreferenceReadPreservesFormAndDoesNotGenerate()",
    "ScanPatientConsentTests/leavingScanDiscardsLatePreferenceRead()",
    "LocalOperationTests/leavingBeforeLocalWriteStartsDoesNotSendIt()",
    "ScanDraftRestorationTests/backgroundSaveWaitsForAnInteractiveLocalClear()",
    "LocalFormOperationTests/closingTemplateEditorRejectsLateReadResults(isFailure:)",
    "LocalFormOperationTests/settingsSaveRetainsEditsMadeDuringTheWrite()",
    "ScanDraftRestorationTests/localClearKeepsNewEditsAndClearsUntouchedFieldsWithoutLoading()",
    "RepositoryOperationTests/failedSelectionKeepsSheetOpenAndRetryDismissesOnlyAfterSaving()",
    "LocalOperationTests/localWriteKeepsPresentationAndRejectsDuplicateActions()",
    "LocalOperationTests/cancelledLocalWriteIgnoresLateResultAndCannotReplaceNewOperation(isFailure:)",
    "LocalOperationTests/failureIsReportedWithoutInventingALoadingPresentation()",
    "SelectUltrasoundExaminationTypeTests/dismissedSelectionIgnoresLateResults(isFailure:)",
    "ScanDraftRestorationTests/selectedTypeReadFailureKeepsTheStoredDraftIntactUntilRetry()",
    "ScanDraftRestorationTests/backgroundSaveWaitsForRestorationAndPersistsEarlyInput()",
    "ScanDraftRestorationTests/submissionDuringReadInvalidatesRestorationBeforePreparingGeneration()",
    "ScanDraftRestorationTests/delayedDraftMergesOnlyUntouchedValuesAndPersistsEarlyEdits()",
    "ScanDraftRestorationTests/clearDuringReadRejectsALateDraft()",
    "ScanDraftRestorationTests/missingDraftKeepsEarlyEditsAndRestoresUntouchedDefaults()",
    "SelectUltrasoundExaminationTypeTests/optionalRecentWriteCompletesAfterTheSheetCloses()",
    "ContentDesignTests/unavailableHistoryCountKeepsSettingsNavigationWithoutAnError()",
    "SelectUltrasoundExaminationTypeTests/requiredSelectionFailurePreservesValueAndReportsError()",
    "SelectUltrasoundExaminationTypeTests/recentWriteFailureDoesNotFailTheRequiredSelection()",
    "ContentDesignTests/failedSpeechPreviewConstructionHasNoErrorMessageOrStartupSideEffects()",
    "ContentDesignTests/photoImportPreservesAvailableImagesAndReportsOnlyFailures(isSomeImagesUnavailable:)",
    "ContentDesignTests/templateInitializationRetryMergesLoadedDataWithoutReplacingEdits()",
    "ContentDesignTests/scanInitializationRetryPreservesEditsAndRestoresUntouchedDraftFields()",
    "ContentDesignTests/historyPaginationFailureRetainsItemsAndRetriesTheSameOffset()",
    "WebDocumentTests/retryIgnoresCallbacksFromThePreviousDocumentLoad()",
    "HistoryTests/historyClearRemovesOwnedAndLegacyOrphanRecordsButKeepsTemplates()",
    "SubscriptionManageTests/catalogRetryLoadsTheSameActiveSubscription()",
    "SubscriptionManageTests/leavingDiscardsLateManagementSuccessAndFailure(isFailure:)",
    "SubscriptionManageTests/leavingDiscardsLateCatalogSuccessAndFailure(isFailure:isDisappearance:)",
    "SubscriptionPaywallTests/loadingRetriesAndRestorationUpdatesSharedState(isSubscriptionActive:)",
    "SubscriptionPaywallTests/cancelledCatalogDiscardsLateSuccessAndFailure(isFailure:)",
    "SubscriptionPaywallTests/closeIgnoresALateCatalogResponse()",
    "SubscriptionPaywallTests/closeIgnoresSubscriptionUpdatesBeforeTheDisappearEvent()",
    "RegressionFormTests/testRecoveryIgnoresLateResponseAfterLeavingAndRetainsFailedInput()",
    "SubscriptionRecoveryTests/enteredKeyIsRetainedWhenAnOperationFails()",
    "SubscriptionRecoveryTests/leavingDiscardsLateRecoverySuccessAndFailure(isFailure:isDisappearance:)",
    "SubscriptionManageTests/aCatalogFailureIsDistinctFromAnUnsubscribedOwner()",
    "SubscriptionManageTests/failedManagementRetainsTheCurrentSubscriptionSnapshot()",
    "SubscriptionManageTests/leavingBeforeManagementStartsDoesNotSendTheOperation()",
    "RegressionFormTests/testRobokassaRestorationOpensRecoveryWithoutStartingAppleOrPaymentOperations()",
    "SubscriptionPaywallTests/pendingPurchaseDoesNotCompleteFromUnrelatedBaseAccess()",
    "SubscriptionPaywallTests/pendingRobokassaPaymentClosesOnlyAfterItsExactConfirmation()",
    "SubscriptionPaywallTests/retryingTheSamePendingPaymentCannotPurchaseAnotherPeriod()",
    "SubscriptionPaywallTests/recoveryWaitsForTheCatalogAndUsesItsProvider(source:)",
    "SubscriptionPaywallTests/copyingSelectionPreservesItsConcretePhaseAndOriginalSnapshot(isPending:)",
    "SubscriptionPaywallTests/recoveryAvailabilityDuringPurchaseDependsOnTheProvider(source:)",
    "SubscriptionPaywallTests/catalogFailureDoesNotRouteRecoveryOrQueryStorefrontAgain()",
    "SubscriptionPaywallTests/autoRenewalDefaultsToEnabledAndPreservesTheChoiceThroughPurchaseCancellation()",
    "RobokassaPaymentTests/paymentIsCheckedOnlyAfterTheBrowserCloses(isReturned:)",
    "RobokassaPaymentTests/missingLegalAcceptanceCannotStartCheckout()",
    "SubscriptionPurchaseVerificationTests/verifiedRobokassaPurchaseFetchesAccessWithoutRepeatingPaymentVerification()",
    "SubscriptionPurchaseVerificationTests/pendingRobokassaPurchaseChecksOnlyThePaymentUntilItSucceeds()",
    "SubscriptionPurchaseVerificationTests/canceledPurchaseDoesNotFetchPaymentOrSubscriptionAgain()",
    "SubscriptionPurchaseVerificationTests/existingAccessCannotCompleteUnconfirmedRobokassaPayment(paymentState:)",
    "SubscriptionPurchaseVerificationTests/paymentIdentityAndPlanMustMatchThePreparedPurchase(isWrongPlan:)",
    "SubscriptionPurchaseVerificationTests/pendingApplePurchaseRequiresANewVerifiedTransactionForTheSelectedPlan()",
    "SubscriptionPurchaseVerificationTests/firstApplePurchaseAcceptsAVerifiedTransactionWithoutAPreviousSnapshot()",
    "SubscriptionPurchaseVerificationTests/latePaymentCheckCannotRestoreThePreviousOwnersPurchase(isCheckFailing:)",
    "SubscriptionPurchaseVerificationTests/appleUpdatesCannotConfirmAPendingRobokassaPayment()",
    "SubscriptionPurchaseVerificationTests/retryingAPendingPurchaseUsesItsContextsContinuationRule(source:)",
    "SubscriptionRepositoryFactoryTests/pendingExternalPaymentSurvivesSwitchToAppleStorefront()",
    "SubscriptionRepositoryFactoryTests/recoveryStopsCheckingThePreviousOwnersPendingPayment()",
    "RegressionFormTests/testModelAvailabilityAndSubscriptionGateEverySelection()",
    "RegressionFormTests/testTemplateEditBoundariesAndFocusKeepTheExistingIdentity()",
    "RegressionFormTests/testParserAvailabilityRefreshesOnForegroundAndBlocksUnavailableSelection()",
    "RegressionFormTests/testTranscriberAvailabilityRefreshesOnForegroundWithoutDuplicates()",
    "PhotoLibraryRegressionTests/testUnavailableImageDoesNotDropOtherSelectedImagesOrChangeTheirOrder()",
    "PhotoLibraryRegressionTests/testExportSevenSimulatorCameraImagesForTheSystemPhotoPicker()",
    "PhotoViewGestureTests/testDoubleTapAndPinch()",
    "PhotoViewGestureTests/testPortraitDoubleTapAndPinch()",
    "PhotoViewGestureTests/testSquareDoubleTapAndPinch()",
    "ScanCameraRegressionTests/testCaptureRejectsDuplicatesLateCallbacksAndLimitOverflow()",
    "ModuleStateTests/photoViewerTracksSourceChangesAndDeletesThroughArguments()",
    "ModuleStateTests/photoViewerRejectsLatePreferenceReadAfterEditingOrLeaving(isLeaving:)",
    "ModuleStateTests/photoRemarksFollowTheNewReportWhenPhotosHaveNotChanged()",
    "ScanSpeechRegressionTests/testRecordingRejectsDuplicateActionsAndLateTranscript()",
    "ScanSpeechRegressionTests/testEmptyAndOversizedTranscriptCannotStartParsing()",
    "RegressionFormTests/testScanRejectsInvalidRestoredFieldsAndPreservesFocusOrder()",
    "RegressionFormTests/testTemplateBoundariesRejectWritesAndKeepFullContent()",
    "RegressionFormTests/testSettingsAIEmptyFieldsAndKeyboardPreserveOptionalValues()",
    "RegressionFormTests/testSettingsAISubscriptionDowngradeDoesNotSaveRestrictedEdits()",
    "RegressionFormTests/testDateSelectionKeepsChangesUnconfirmedAndAllowsLeapDay()",
    "ModuleStateTests/dateSelectionPublishesChangesAndConfirmsLatestValue()",
    "ModuleStateTests/legalAcceptanceEmitsImmutableSnapshotsAndKeepsConsentGate()",
    "DSpeechWhisperKitModelTests/availabilityRequiresAllDownloadedModelComponents()",
    "DSpeechWhisperKitModelTests/deletionRemovesModelAndTokenizerButPreservesOtherData()",
    "DSpeechWhisperKitModelTests/failedDeletionPropagatesErrorAndKeepsModelAvailableForRetry()",
    "DSpeechWhisperKitModelTests/cancelledDeletionKeepsFilesAndStoredPath()",
    "StatePersistenceTests/failedHistoryUpdateRetainsResultAndRetriesWithoutNewGeneration()",
    "StatePersistenceTests/generationStartsOnlyAfterHistorySaveAndDoesNotDuplicateEntry()",
    "StatePersistenceTests/disconnectedStreamRecoversSameTaskAfterScreenObserverLeaves()",
    "StatePersistenceTests/backgroundSuspendsStreamWithoutInterruptionAndResumesSameTask(isImmediateReturn:)",
    "StatePersistenceTests/newProcessMarksPendingHistoryInterruptedWithoutNetwork()",
    "SettingsAITests/losingProRemovesFocusAndUpdatesControlAvailabilityWithoutLosingSpeechChoices()",
    "SettingsAITests/unavailableFoundationModelsCannotBeSelectedAndServerRemainsSelectable()",
    "DictationModelCompositionTests/capabilityChanges()",
    "DictationModelCompositionTests/cancellationAfterResponse()",
    "DictationModelCompositionTests/unavailableExplicitFoundationChoice()",
    "PhotoViewImageTransformTests/annotationCoordinatesFollowImageScaleAndOffset()",
    "PhotoViewImageTransformTests/zoomAroundAnnotationKeepsItAtTheTouchedPosition()",
    "PhotoViewImageTransformTests/centerZoomDoesNotDrift()",
    "PhotoViewImageTransformTests/offCenterZoomKeepsTheTouchedPixelInPlace()",
    "PhotoViewImageTransformTests/panningStopsAtImageEdges()",
    "PhotoViewImageTransformTests/minimumZoomReturnsToTheOriginalPosition()",
    "SettingsAITests/transcriberListOffersAvailableAppleEngineWhisperKitAndRussianTOne(appleTranscriber:)",
    "SettingsAITests/speechChoicesSurviveRepositoryReloadAndReportStorage(transcriber:parser:)",
    "SettingsAITests/reportSettingsRequireProWhileSpeechSettingsRemainEditable(type:availability:)",
]

XCTEST_SUITES = {
    "PhotoViewGestureTests",
    "ScanCameraRegressionTests",
    "ScanSpeechRegressionTests",
    "RegressionFormTests",
    "PhotoLibraryRegressionTests",
}
TEST_FILTERS = [
    (
        "DoglyadAIUITests/"
        if name.startswith("PhotoViewGestureTests/")
        else "DoglyadAITests/"
    )
    + (name.removesuffix("()") if name.split("/")[0] in XCTEST_SUITES else name)
    for name in REQUIRED_TESTS
]

ARGUMENT_COUNTS = {
    "HistoryLifecycleTests/inactiveGenerationOpensDetailsWithoutResuming(status:)": 4,
    "PendingPaymentRestorationTests/existingAccessDoesNotCompleteRestoredUnconfirmedPayment(state:)": 3,
    "PendingPaymentRestorationTests/terminalRestoredPaymentClearsItsRecord(state:)": 2,
    "PendingPaymentRestorationTests/restoredPaymentRejectsDifferentPaymentOrPlan(isDifferentPlan:)": 2,
    "PendingPaymentRestorationTests/corruptDataOrReadFailureIsRetainedAndRetryable(isReadFailed:)": 2,
    "PendingPaymentRestorationTests/storageFailureOrOwnerChangePreventsBrowserLaunch(isOwnerChanged:)": 2,
    "RobokassaPaymentTests/paymentIsCheckedOnlyAfterTheBrowserCloses(isReturned:)": 2,
    "ModuleStateTests/photoViewerRejectsLatePreferenceReadAfterEditingOrLeaving(isLeaving:)": 2,
    "SubscriptionManageTests/leavingDiscardsLateCatalogSuccessAndFailure(isFailure:isDisappearance:)": 4,
    "SubscriptionRecoveryTests/leavingDiscardsLateRecoverySuccessAndFailure(isFailure:isDisappearance:)": 4,
    "SubscriptionPurchaseVerificationTests/retryingAPendingPurchaseUsesItsContextsContinuationRule(source:)": 2,
    "SubscriptionPurchaseVerificationTests/existingAccessCannotCompleteUnconfirmedRobokassaPayment(paymentState:)": 3,
    "SubscriptionPurchaseVerificationTests/paymentIdentityAndPlanMustMatchThePreparedPurchase(isWrongPlan:)": 2,
    "SubscriptionPurchaseVerificationTests/latePaymentCheckCannotRestoreThePreviousOwnersPurchase(isCheckFailing:)": 2,
    "SubscriptionFlowTests/recoveryReturnsThroughSubscriptionPaywallWithoutPoppingItsOrigin(origin:)": 4,
    "SubscriptionFlowTests/footerContainsBothDocumentLinksAndOpensTheMatchingSheet(code:)": 2,
    "SubscriptionFlowTests/successfulDisablingRefreshesStatusWithScreenLoadingAndHandlesReadFailure(isFailure:)": 2,
    "SubscriptionPaywallTests/confirmedPurchaseReturnsToItsOrigin(origin:)": 4,
    "SubscriptionConfirmationTests/changingPlanRequiresConfirmationAndUsesProviderText(source:)": 2,
    "SubscriptionConfirmationTests/dismissedDisablingIgnoresLateSuccessAndFailure(isFailure:)": 2,
    "PatientReadinessTests/readinessRespectsSpeechConfidence(isReliable:)": 2,
    "PatientReadinessTests/readinessSurvivesReportAndDraftStorage(isPrepared:)": 2,
    "PatientReadinessTests/voiceReadinessRequiresOneExplicitStatement(scenario:)": 15,
    "PatientConsentPersistenceTests/consentSurvivesDatabaseAndRequestRoundTrips(isPatientConsent:)": 2,
    "PatientConsentTests/confirmationPersistsChoiceBeforeDismissalAndCallsBackOnce(isDoNotAskAgain:)": 2,
    "ScanPatientConsentTests/generationChecksPreferenceAndContinuesOnlyAfterConfirmation(isNeedPatientConsent:)": 2,
    "LocalFormOperationTests/closingTemplateEditorRejectsLateReadResults(isFailure:)": 2,
    "LocalOperationTests/cancelledLocalWriteIgnoresLateResultAndCannotReplaceNewOperation(isFailure:)": 2,
    "SelectUltrasoundExaminationTypeTests/dismissedSelectionIgnoresLateResults(isFailure:)": 2,
    "ContentDesignTests/photoImportPreservesAvailableImagesAndReportsOnlyFailures(isSomeImagesUnavailable:)": 2,
    "SubscriptionManageTests/leavingDiscardsLateManagementSuccessAndFailure(isFailure:)": 2,
    "SubscriptionPaywallTests/loadingRetriesAndRestorationUpdatesSharedState(isSubscriptionActive:)": 2,
    "SubscriptionPaywallTests/recoveryAvailabilityDuringPurchaseDependsOnTheProvider(source:)": 2,
    "SubscriptionPaywallTests/recoveryWaitsForTheCatalogAndUsesItsProvider(source:)": 2,
    "SubscriptionPaywallTests/copyingSelectionPreservesItsConcretePhaseAndOriginalSnapshot(isPending:)": 2,
    "SubscriptionPaywallTests/cancelledCatalogDiscardsLateSuccessAndFailure(isFailure:)": 2,
    "StatePersistenceTests/backgroundSuspendsStreamWithoutInterruptionAndResumesSameTask(isImmediateReturn:)": 2,
    "SettingsAITests/transcriberListOffersAvailableAppleEngineWhisperKitAndRussianTOne(appleTranscriber:)": 3,
    "SettingsAITests/speechChoicesSurviveRepositoryReloadAndReportStorage(transcriber:parser:)": 8,
    "SettingsAITests/reportSettingsRequireProWhileSpeechSettingsRemainEditable(type:availability:)": 9,
}


def validate_results(summary: dict, tree: dict) -> dict:
    results = []

    def walk(nodes):
        for node in nodes:
            if node.get("nodeType") == "Test Case":
                arguments = [
                    child
                    for child in node.get("children", [])
                    if child.get("nodeType") == "Arguments"
                ]
                if len(arguments) != ARGUMENT_COUNTS.get(
                    node["nodeIdentifier"], 0
                ) or any(child.get("result") != "Passed" for child in arguments):
                    raise ValueError(
                        f"Required native test variants did not all pass: {node['nodeIdentifier']}"
                    )
                results.append({"id": node["nodeIdentifier"], "result": node["result"]})
            walk(node.get("children", []))

    walk(tree.get("testNodes", []))
    if (
        summary.get("result") != "Passed"
        or summary.get("totalTestCount") != len(REQUIRED_TESTS)
        or summary.get("passedTests") != len(REQUIRED_TESTS)
        or summary.get("failedTests") != 0
        or summary.get("skippedTests") != 0
        or summary.get("expectedFailures", 0) != 0
        or sorted(item["id"] for item in results) != sorted(REQUIRED_TESTS)
        or any(item["result"] != "Passed" for item in results)
    ):
        raise ValueError("Required native UI tests did not all pass")
    by_id = {item["id"]: item for item in results}
    return {
        "requiredTests": REQUIRED_TESTS,
        "results": [by_id[name] for name in REQUIRED_TESTS],
    }


def collect(bundle: Path, destination: Path) -> None:
    def read(kind):
        return json.loads(
            subprocess.check_output(
                [
                    "xcrun",
                    "xcresulttool",
                    "get",
                    "test-results",
                    kind,
                    "--path",
                    str(bundle),
                    "--format",
                    "json",
                ],
                text=True,
            )
        )

    evidence = validate_results(read("summary"), read("tests"))
    destination.write_text(json.dumps(evidence, indent=2) + "\n")
