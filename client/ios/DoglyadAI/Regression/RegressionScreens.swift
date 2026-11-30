#if DEBUG && DOGLYAD_REGRESSION
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI
    import UIKit

    struct RegressionCase1: View {
        init() {}

        var body: some View {
            ApplicationSplashView()
                .dThemeWrapper()
        }
    }

    struct RegressionCase2: View {
        init() {}

        var body: some View {
            ApplicationSplashPreviewView(
                error: InitializationError.noInternetConnection,
            )
        }
    }

    struct RegressionCase3: View {
        init() {}

        var body: some View {
            ApplicationSplashPreviewView(
                error: InitializationError.noInternetConnection,
                isRetrying: true,
            )
        }
    }

    struct RegressionCase4: View {
        init() {}

        var body: some View {
            ApplicationSplashPreviewView(
                error: InitializationError.serviceUnavailable(
                    email: "support@doglyad.ru",
                ),
            )
        }
    }

    struct RegressionCase5: View {
        init() {}

        var body: some View {
            ApplicationSplashPreviewView(
                error: InitializationError.ultrasoundExaminationTypesEmpty,
            )
        }
    }

    struct RegressionCase6: View {
        init() {}

        var body: some View {
            NewVersionPreviewView(
                state: NewVersionDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase7: View {
        init() {}

        var body: some View {
            LegalUpdatePreviewView(
                state: LegalUpdateAwaitingAcceptanceState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase8: View {
        init() {}

        var body: some View {
            LegalUpdatePreviewView(
                state: LegalUpdateAwaitingAcceptanceState(),
                isLegalAccepted: true,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase9: View {
        init() {}

        var body: some View {
            LegalUpdatePreviewView(
                state: LegalUpdateErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
                isLegalAccepted: true,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase10: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase11: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingSecondState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase12: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingLegalState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase13: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingLegalState(
                    isLegalAccepted: true,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase14: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingExaminationTypeState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase15: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingFinalState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase16: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase17: View {
        init() {}

        var body: some View {
            OnBoardingPreviewView(
                state: OnBoardingErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase18: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase19: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase20: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentSuccessState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase21: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentSuccessState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase22: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentSuccessState(),
                document: .termsAndConditions,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase23: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentSuccessState(),
                document: .termsAndConditions,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase24: View {
        init() {}

        var body: some View {
            WebDocumentPreviewView(
                state: WebDocumentErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase25: View {
        init() {}

        var body: some View {
            SelectUltrasoundExaminationTypePreviewView(
                state: SelectUltrasoundExaminationTypeContentState(),
                isRecentSectionVisible: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase26: View {
        init() {}

        var body: some View {
            SelectUltrasoundExaminationTypePreviewView(
                state: SelectUltrasoundExaminationTypeContentState(),
                isRecentSectionVisible: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase27: View {
        init() {}

        var body: some View {
            SelectUltrasoundExaminationTypePreviewView(
                state: SelectUltrasoundExaminationTypeContentState(),
                isRecentSectionVisible: true,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase28: View {
        init() {}

        var body: some View {
            SelectUltrasoundExaminationTypePreviewView(
                state: SelectUltrasoundExaminationTypeContentState(),
                isRecentSectionVisible: true,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase29: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallCatalogLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase30: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallCatalogLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase31: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallCatalogErrorState(
                    errorDescription: ModulePreviewFactory.makeContainer().l10n.text(
                        key: .errorUnknownDescription,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase32: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase33: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase34: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPreviewFactory.storeKitContent,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase35: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPreviewFactory.storeKitContent,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase36: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent.copyWith(
                    isAutoRenewing: false,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase37: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent.copyWith(
                    isAutoRenewing: false,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase38: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPurchaseLoadingState(
                    content: ModulePreviewFactory.subscriptionPaywallContent,
                    plan: ModulePreviewFactory.subscriptionPaywallPlan,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase39: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPurchaseLoadingState(
                    content: ModulePreviewFactory.subscriptionPaywallContent,
                    plan: ModulePreviewFactory.subscriptionPaywallPlan,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase40: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallOperationErrorState(
                    errorDescription: ModulePreviewFactory.makeContainer().l10n.text(
                        key: .subscriptionPurchaseErrorDescription,
                    ),
                    previousState: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase41: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallOperationErrorState(
                    errorDescription: ModulePreviewFactory.makeContainer().l10n.text(
                        key: .subscriptionPurchaseErrorDescription,
                    ),
                    previousState: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase42: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPaymentPendingState(
                    copying: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase43: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: SubscriptionPaywallPaymentPendingState(
                    copying: ModulePreviewFactory.subscriptionPaywallContent,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            ).previewScrollToEnd()
        }
    }

    struct RegressionCase44: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent,
                isPurchaseSuccessPresented: true,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase45: View {
        init() {}

        var body: some View {
            SubscriptionPaywallPreviewView(
                state: ModulePreviewFactory.subscriptionPaywallContent,
                isPurchaseSuccessPresented: true,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase46: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
                isDraftPresent: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase47: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
                isDraftPresent: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase48: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitializationErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase49: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitializationErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase50: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase51: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase52: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.examinationNumber,
            )
        }
    }

    struct RegressionCase53: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.patientName,
            )
        }
    }

    struct RegressionCase54: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.patientHeightCM,
            )
        }
    }

    struct RegressionCase55: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.patientWeightKG,
            )
        }
    }

    struct RegressionCase56: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.patientComplaints,
            )
        }
    }

    struct RegressionCase57: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ScanFocus.examinationDescription,
            )
        }
    }

    struct RegressionCase58: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
                isPatientPreparedForExamination: false,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase59: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanInitialState(),
                isPatientPreparedForExamination: false,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase60: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanGenerationLoadingState(
                    snapshot: ModulePreviewFactory.draft,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase61: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanGenerationLoadingState(
                    snapshot: ModulePreviewFactory.draft,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase62: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase63: View {
        init() {}

        var body: some View {
            ScanPreviewView(
                state: ScanErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase64: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase65: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase66: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
                reportsCount: nil,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase67: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
                reportsCount: nil,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase68: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
                reportsCount: 0,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase69: View {
        init() {}

        var body: some View {
            MenuPreviewView(
                state: MenuContentState(),
                reportsCount: 0,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase70: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .failed,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase71: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .empty,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase72: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .empty,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase73: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .singleReport,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase74: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .singleReport,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase75: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .groupedReports,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase76: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .groupedReports,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase77: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .nextPageFailed,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase78: View {
        init() {}

        var body: some View {
            HistoryPreviewView(
                scenario: .nextPageFailed,
            )
            .previewable(
                container: HistoryPreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase79: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailContentState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase80: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailContentState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase81: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailGenerationLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase82: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailGenerationLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase83: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase84: View {
        init() {}

        var body: some View {
            ReportDetailPreviewView(
                state: ReportDetailErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase85: View {
        init() {}

        var body: some View {
            TemplateListPreviewView(
                state: TemplateListErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase86: View {
        init() {}

        var body: some View {
            TemplateListPreviewView(
                state: TemplateListEmptyState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase87: View {
        init() {}

        var body: some View {
            TemplateListPreviewView(
                state: TemplateListEmptyState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase88: View {
        init() {}

        var body: some View {
            TemplateListPreviewView(
                state: TemplateListContentState(
                    templates: ModulePreviewFactory.templates,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase89: View {
        init() {}

        var body: some View {
            TemplateListPreviewView(
                state: TemplateListContentState(
                    templates: ModulePreviewFactory.templates,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase90: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase91: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase92: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: TemplateAddFocus.name,
            )
        }
    }

    struct RegressionCase93: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: TemplateAddFocus.content,
            )
        }
    }

    struct RegressionCase94: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase95: View {
        init() {}

        var body: some View {
            TemplateAddPreviewView(
                state: TemplateAddErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase96: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase97: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase98: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase99: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListSuccessState(
                    templates: [],
                ),
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase100: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListSuccessState(
                    templates: ModulePreviewFactory.readyMadeTemplates,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase101: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListSuccessState(
                    templates: ModulePreviewFactory.readyMadeTemplates,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase102: View {
        init() {}

        var body: some View {
            ReadyMadeTemplateListPreviewView(
                state: ReadyMadeTemplateListSuccessState(
                    templates: ModulePreviewFactory.readyMadeTemplates,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: ReadyMadeTemplateListFocus.search,
            )
        }
    }

    struct RegressionCase103: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitializationErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase104: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitializationErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase105: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase106: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase107: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: TemplateEditFocus.name,
            )
        }
    }

    struct RegressionCase108: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: TemplateEditFocus.content,
            )
        }
    }

    struct RegressionCase109: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase110: View {
        init() {}

        var body: some View {
            TemplateEditPreviewView(
                state: TemplateEditErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase111: View {
        init() {}

        var body: some View {
            TemplateDeletePreviewView(
                state: TemplateDeleteDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase112: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase113: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase114: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: WorkSettingsFocus.email,
            )
        }
    }

    struct RegressionCase115: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsInitialState(),
                isNeedPatientConsent: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase116: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsInitialState(),
                isNeedPatientConsent: false,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase117: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase118: View {
        init() {}

        var body: some View {
            WorkSettingsPreviewView(
                state: WorkSettingsErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase119: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase120: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase121: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: SettingsAIFocus.temperature,
            )
        }
    }

    struct RegressionCase122: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: SettingsAIFocus.length,
            )
        }
    }

    struct RegressionCase123: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
                transcriberType: .tOne,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase124: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIInitialState(),
                transcriberType: .tOne,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            ).previewScrollToEnd()
        }
    }

    struct RegressionCase125: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase126: View {
        init() {}

        var body: some View {
            SettingsAIPreviewView(
                state: SettingsAIErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase127: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase128: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase129: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                isLocalAvailable: false,
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase130: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                isLocalAvailable: false,
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase131: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                systemTranscriber: .sfSpeechRecognizer,
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase132: View {
        init() {}

        var body: some View {
            SelectTranscriberPreviewView(
                systemTranscriber: .sfSpeechRecognizer,
                state: SelectTranscriberInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase133: View {
        init() {}

        var body: some View {
            SelectTranscriptParserPreviewView(
                state: SelectTranscriptParserDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase134: View {
        init() {}

        var body: some View {
            SelectTranscriptParserPreviewView(
                state: SelectTranscriptParserDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase135: View {
        init() {}

        var body: some View {
            SelectTranscriptParserPreviewView(
                isLocalAvailable: false,
                state: SelectTranscriptParserDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase136: View {
        init() {}

        var body: some View {
            SelectTranscriptParserPreviewView(
                isLocalAvailable: false,
                state: SelectTranscriptParserDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase137: View {
        init() {}

        var body: some View {
            SelectNeuralModelPreviewView(
                state: SelectNeuralModelInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase138: View {
        init() {}

        var body: some View {
            SelectNeuralModelPreviewView(
                state: SelectNeuralModelInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase139: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .loading,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase140: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .loading,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase141: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .failed,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase142: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .inactive,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase143: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .inactive,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase144: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .appleBase,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase145: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .appleBase,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase146: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .robokassaBase,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase147: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .robokassaBase,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase148: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .applePro,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase149: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .applePro,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase150: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .robokassaPro,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase151: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .robokassaPro,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase152: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .appleRenewalOff,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase153: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .appleRenewalOff,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase154: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .renewalOff,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
        }
    }

    struct RegressionCase155: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .renewalOff,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(
                    code: "ru",
                ),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase156: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .autoRenewalDisabledSuccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase157: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .autoRenewalDisabledSuccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase158: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .recoveredAccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase159: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .recoveredAccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase160: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .purchaseCompletedSuccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase161: View {
        init() {}

        var body: some View {
            SubscriptionManagePreviewView(
                scenario: .purchaseCompletedSuccess,
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase162: View {
        init() {}

        var body: some View {
            SubscriptionAutoRenewalDisablingPreviewView(
                state: SubscriptionAutoRenewalDisablingInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase163: View {
        init() {}

        var body: some View {
            SubscriptionAutoRenewalDisablingPreviewView(
                state: SubscriptionAutoRenewalDisablingLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase164: View {
        init() {}

        var body: some View {
            SubscriptionChangePreviewView(
                state: SubscriptionChangeDefaultState(),
                source: .robokassa,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase165: View {
        init() {}

        var body: some View {
            SubscriptionChangePreviewView(
                state: SubscriptionChangeDefaultState(),
                source: .apple,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase166: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase167: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            ).previewScrollToEnd()
        }
    }

    struct RegressionCase168: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: SubscriptionRecoveryFocus.key,
            )
        }
    }

    struct RegressionCase169: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryRestoreLoadingState(),
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase170: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryRestoreLoadingState(),
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            ).previewScrollToEnd()
        }
    }

    struct RegressionCase171: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
                isErrorPresented: true,
                input: "DEMO-KEY",
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase172: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
                isErrorPresented: true,
                input: "DEMO-KEY",
            ).previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            ).previewScrollToEnd()
        }
    }

    struct RegressionCase173: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
                isNoActivePresented: true,
                input: "INACTIVE-DEMO-KEY",
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase174: View {
        init() {}

        var body: some View {
            SubscriptionRecoveryPreviewView(
                state: SubscriptionRecoveryInitialState(),
                isNoActivePresented: true,
                input: "INACTIVE-DEMO-KEY",
            )
            .previewable(
                container: SubscriptionManagePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase175: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase176: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase177: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageInitialState(),
                isSpeechModelAvailable: false,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase178: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageInitialState(),
                isSpeechModelAvailable: false,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase179: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase180: View {
        init() {}

        var body: some View {
            StoragePreviewView(
                state: StorageErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase181: View {
        init() {}

        var body: some View {
            StorageClearProtocolsPreviewView(
                state: StorageClearProtocolsDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase182: View {
        init() {}

        var body: some View {
            StorageClearSpeechModelPreviewView(
                state: StorageClearSpeechModelDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase183: View {
        init() {}

        var body: some View {
            StorageClearAllPreviewView(
                state: StorageClearAllDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase184: View {
        init() {}

        var body: some View {
            AboutPreviewView(
                state: AboutDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase185: View {
        init() {}

        var body: some View {
            SelectDateOfBirthPreviewView(
                state: SelectDateOfBirthDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase186: View {
        init() {}

        var body: some View {
            SelectTemplatePreviewView(
                state: SelectTemplateContentState(),
                templates: ModulePreviewFactory.templates,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase187: View {
        init() {}

        var body: some View {
            SelectTemplatePreviewView(
                state: SelectTemplateContentState(),
                templates: ModulePreviewFactory.templates,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase188: View {
        init() {}

        var body: some View {
            ImportMediaPreviewView(
                state: ImportMediaDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase189: View {
        init() {}

        var body: some View {
            PermissionPreviewView(
                state: PermissionDefaultState(),
                kind: .camera,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase190: View {
        init() {}

        var body: some View {
            PermissionPreviewView(
                state: PermissionDefaultState(),
                kind: .speech,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase191: View {
        init() {}

        var body: some View {
            PermissionPreviewView(
                state: PermissionDefaultState(),
                kind: .photoLibrary,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase192: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraPreparationLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase193: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraReadyState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase194: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraCaptureLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase195: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraStoppedState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase196: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraReadyState(),
                photos: Array(
                    ModulePreviewFactory.cameraPhotos.prefix(
                        3,
                    ),
                ),
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase197: View {
        init() {}

        var body: some View {
            ScanCameraPreviewView(
                state: ScanCameraReadyState(),
                photos: ModulePreviewFactory.cameraPhotos,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase198: View {
        init() {}

        var body: some View {
            PhotoLibraryPickerPreviewView(
                state: PhotoLibraryPickerDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase199: View {
        init() {}

        var body: some View {
            PhotoViewPreviewView(
                photos: ModulePreviewFactory.photos,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase200: View {
        init() {}

        var body: some View {
            PhotoViewPreviewView(
                photos: ModulePreviewFactory.photos,
                remarks: ModulePreviewFactory.photoRemarks,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase201: View {
        init() {}

        var body: some View {
            PhotoViewPreviewView(
                photos: ModulePreviewFactory.photos,
                remarks: ModulePreviewFactory.photoRemarks,
                isDeletionAvailable: false,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase202: View {
        init() {}

        var body: some View {
            PhotoViewPreviewView(
                photos: PhotoViewPreviewFactory.portraitPhotos,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase203: View {
        init() {}

        var body: some View {
            PhotoViewPreviewView(
                photos: PhotoViewPreviewFactory.squarePhotos,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase204: View {
        init() {}

        var body: some View {
            PhotoRemarkPreviewView(
                state: PhotoRemarkDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase205: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechModelLoadingState(
                    preparation: .checking,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase206: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechModelLoadingState(
                    preparation: .downloading(
                        progress: nil,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase207: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechModelLoadingState(
                    preparation: .downloading(
                        progress: 0.45,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase208: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechModelLoadingState(
                    preparation: .loading,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase209: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechModelPreparationErrorState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase210: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReadyState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase211: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechRecordingPreparationLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase212: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechRecordingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase213: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechTranscriptionLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase214: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechTranscriptionErrorState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase215: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReviewTranscriptState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase216: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReviewTranscriptState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase217: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReviewTranscriptState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewFocus(
                value: true,
            )
        }
    }

    struct RegressionCase218: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReviewParsingLoadingState(
                    parsedText: UltrasoundExaminationReportPreviewFactory.description,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase219: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechReviewParsingLoadingState(
                    parsedText: UltrasoundExaminationReportPreviewFactory.description,
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase220: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechProposalPreviewFixture(
                    scenario: .multipleFields,
                ).state,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase221: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechProposalPreviewFixture(
                    scenario: .multipleFields,
                ).state,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase222: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechProposalPreviewFixture(
                    scenario: .patientNotPrepared,
                ).state,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase223: View {
        init() {}

        var body: some View {
            ScanSpeechPreviewView(
                state: ScanSpeechProposalPreviewFixture(
                    scenario: .patientNotPrepared,
                ).state,
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
            .previewScrollToEnd()
        }
    }

    struct RegressionCase224: View {
        init() {}

        var body: some View {
            PatientConsentPreviewView(
                state: PatientConsentInitialState(),
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase225: View {
        init() {}

        var body: some View {
            PatientConsentPreviewView(
                state: PatientConsentInitialState(
                    isDoNotAskAgain: true,
                ),
            )
            .previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase226: View {
        init() {}

        var body: some View {
            PatientConsentPreviewView(
                state: PatientConsentInitialState(
                    isDoNotAskAgain: true,
                ),
                isErrorPresented: true,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase227: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .waitingForFirstToken,
            )
            .previewable()
        }
    }

    struct RegressionCase228: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .waitingForFirstToken,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase229: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .firstToken,
            )
            .previewable()
        }
    }

    struct RegressionCase230: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .firstToken,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase231: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .streamingDescription,
            )
            .previewable()
        }
    }

    struct RegressionCase232: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .streamingDescription,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase233: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .streamingConclusion,
            )
            .previewable()
        }
    }

    struct RegressionCase234: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .streamingConclusion,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase235: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .completed,
            )
            .previewable()
        }
    }

    struct RegressionCase236: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .completed,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase237: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .completedWithRemarks,
            )
            .previewable()
        }
    }

    struct RegressionCase238: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .completedWithRemarks,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase239: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .fromReportDetail,
            )
            .previewable()
        }
    }

    struct RegressionCase240: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .fromReportDetail,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase241: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .withoutEmail,
            )
            .previewable()
        }
    }

    struct RegressionCase242: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .withoutEmail,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase243: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .emailOffered,
            )
            .previewable()
        }
    }

    struct RegressionCase244: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .emailOffered,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase245: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .emailUnavailable,
            )
            .previewable()
        }
    }

    struct RegressionCase246: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .emailUnavailable,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase247: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .sendingEmail,
            )
            .previewable()
        }
    }

    struct RegressionCase248: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .sendingEmail,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase249: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .deliveryFailed,
            )
            .previewable()
        }
    }

    struct RegressionCase250: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .deliveryFailed,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase251: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .interruptedWithoutText,
            )
            .previewable()
        }
    }

    struct RegressionCase252: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .interruptedWithoutText,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase253: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .interrupted,
            )
            .previewable()
        }
    }

    struct RegressionCase254: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .interrupted,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase255: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .failedWithoutText,
            )
            .previewable()
        }
    }

    struct RegressionCase256: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .failedWithoutText,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase257: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .failed,
            )
            .previewable()
        }
    }

    struct RegressionCase258: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .failed,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase259: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .cancelled,
            )
            .previewable()
        }
    }

    struct RegressionCase260: View {
        init() {}

        var body: some View {
            ReportReceivedPreviewView(
                scenario: .cancelled,
            )
            .previewable()
            .previewScrollToEnd()
        }
    }

    struct RegressionCase261: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareInitialState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase262: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareLoadingState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase263: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareErrorState(
                    error: URLError(
                        .notConnectedToInternet,
                    ),
                ),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase264: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareInitialState(),
                userEmail: nil,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase265: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareInitialState(),
                availability: .offered,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase266: View {
        init() {}

        var body: some View {
            SharePreviewView(
                state: ShareInitialState(),
                availability: .unavailable,
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionCase267: View {
        init() {}

        var body: some View {
            RequestLimitExceededPreviewView(
                state: RequestLimitExceededDefaultState(),
            ).previewable(
                container: ModulePreviewFactory.makeContainer(),
            )
        }
    }

    struct RegressionScreens: View {
        private let identity: String

        init(
            identity: String,
        ) {
            self.identity = identity
        }

        var body: some View {
            switch identity {
            case "atlas-applicationsplash-0eb7f8db6f":
                RegressionCase1()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-applicationsplash-0eb7f8db6f",
                    )
            case "atlas-applicationsplash-38718e5fbd":
                RegressionCase2()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-applicationsplash-38718e5fbd",
                    )
            case "atlas-applicationsplash-0ca6a5fe47":
                RegressionCase3()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-applicationsplash-0ca6a5fe47",
                    )
            case "atlas-applicationsplash-1e6d7a2807":
                RegressionCase4()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-applicationsplash-1e6d7a2807",
                    )
            case "atlas-applicationsplash-7db4e56f75":
                RegressionCase5()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-applicationsplash-7db4e56f75",
                    )
            case "atlas-newversion-b0db3d70bb":
                RegressionCase6()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-newversion-b0db3d70bb",
                    )
            case "atlas-legalupdate-cb7d1da5b1":
                RegressionCase7()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-legalupdate-cb7d1da5b1",
                    )
            case "atlas-legalupdate-590379a493":
                RegressionCase8()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-legalupdate-590379a493",
                    )
            case "atlas-legalupdate-3452d0e956":
                RegressionCase9()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-legalupdate-3452d0e956",
                    )
            case "atlas-onboarding-19535a4434":
                RegressionCase10()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-19535a4434",
                    )
            case "atlas-onboarding-fe3c1cdc93":
                RegressionCase11()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-fe3c1cdc93",
                    )
            case "atlas-onboarding-491becba21":
                RegressionCase12()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-491becba21",
                    )
            case "atlas-onboarding-6ecb6a6c5d":
                RegressionCase13()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-6ecb6a6c5d",
                    )
            case "atlas-onboarding-59c97e15d6":
                RegressionCase14()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-59c97e15d6",
                    )
            case "atlas-onboarding-1497b1a855":
                RegressionCase15()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-1497b1a855",
                    )
            case "atlas-onboarding-eb0f86e294":
                RegressionCase16()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-eb0f86e294",
                    )
            case "atlas-onboarding-0648054afd":
                RegressionCase17()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-onboarding-0648054afd",
                    )
            case "atlas-webdocument-8c7dd0d9f5":
                RegressionCase18()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-8c7dd0d9f5",
                    )
            case "atlas-webdocument-d973c83316":
                RegressionCase19()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-d973c83316",
                    )
            case "atlas-webdocument-886db8ec5f":
                RegressionCase20()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-886db8ec5f",
                    )
            case "atlas-webdocument-a34e739ffd":
                RegressionCase21()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-a34e739ffd",
                    )
            case "atlas-webdocument-56a59f920a":
                RegressionCase22()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-56a59f920a",
                    )
            case "atlas-webdocument-00d5d4b4f8":
                RegressionCase23()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-00d5d4b4f8",
                    )
            case "atlas-webdocument-715cffe822":
                RegressionCase24()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-webdocument-715cffe822",
                    )
            case "atlas-selectultrasoundexaminationtype-6e2ab30658":
                RegressionCase25()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectultrasoundexaminationtype-6e2ab30658",
                    )
            case "atlas-selectultrasoundexaminationtype-790cd55237":
                RegressionCase26()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectultrasoundexaminationtype-790cd55237",
                    )
            case "atlas-selectultrasoundexaminationtype-b9d9ca0d94":
                RegressionCase27()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectultrasoundexaminationtype-b9d9ca0d94",
                    )
            case "atlas-selectultrasoundexaminationtype-ea51932f04":
                RegressionCase28()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectultrasoundexaminationtype-ea51932f04",
                    )
            case "atlas-subscriptionpaywall-835279012c":
                RegressionCase29()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-835279012c",
                    )
            case "atlas-subscriptionpaywall-d66557f3cf":
                RegressionCase30()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-d66557f3cf",
                    )
            case "atlas-subscriptionpaywall-ced5da4a10":
                RegressionCase31()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-ced5da4a10",
                    )
            case "atlas-subscriptionpaywall-3a228b41ec":
                RegressionCase32()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-3a228b41ec",
                    )
            case "atlas-subscriptionpaywall-1f49d1ba19":
                RegressionCase33()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-1f49d1ba19",
                    )
            case "atlas-subscriptionpaywall-94508fb973":
                RegressionCase34()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-94508fb973",
                    )
            case "atlas-subscriptionpaywall-26515891ff":
                RegressionCase35()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-26515891ff",
                    )
            case "atlas-subscriptionpaywall-04d9d85ad2":
                RegressionCase36()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-04d9d85ad2",
                    )
            case "atlas-subscriptionpaywall-a33d3ecf51":
                RegressionCase37()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-a33d3ecf51",
                    )
            case "atlas-subscriptionpaywall-444fe9167c":
                RegressionCase38()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-444fe9167c",
                    )
            case "atlas-subscriptionpaywall-478b058875":
                RegressionCase39()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-478b058875",
                    )
            case "atlas-subscriptionpaywall-ec74ab6413":
                RegressionCase40()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-ec74ab6413",
                    )
            case "atlas-subscriptionpaywall-a423dd280c":
                RegressionCase41()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-a423dd280c",
                    )
            case "atlas-subscriptionpaywall-995eb968da":
                RegressionCase42()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-995eb968da",
                    )
            case "atlas-subscriptionpaywall-cdd24c14c1":
                RegressionCase43()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-cdd24c14c1",
                    )
            case "atlas-subscriptionpaywall-87d45e5d81":
                RegressionCase44()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-87d45e5d81",
                    )
            case "atlas-subscriptionpaywall-1cebc51502":
                RegressionCase45()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionpaywall-1cebc51502",
                    )
            case "atlas-scan-74dd88ee5a":
                RegressionCase46()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-74dd88ee5a",
                    )
            case "atlas-scan-b4d5307ca8":
                RegressionCase47()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-b4d5307ca8",
                    )
            case "atlas-scan-6d3b1d4aa3":
                RegressionCase48()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-6d3b1d4aa3",
                    )
            case "atlas-scan-844d87fb52":
                RegressionCase49()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-844d87fb52",
                    )
            case "atlas-scan-0551015f9a":
                RegressionCase50()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-0551015f9a",
                    )
            case "atlas-scan-c5b63118ec":
                RegressionCase51()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-c5b63118ec",
                    )
            case "atlas-scan-1e7e4ffbed":
                RegressionCase52()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-1e7e4ffbed",
                    )
            case "atlas-scan-eb1a8a1c86":
                RegressionCase53()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-eb1a8a1c86",
                    )
            case "atlas-scan-b88431798b":
                RegressionCase54()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-b88431798b",
                    )
            case "atlas-scan-02904d12ec":
                RegressionCase55()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-02904d12ec",
                    )
            case "atlas-scan-6439ab28d5":
                RegressionCase56()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-6439ab28d5",
                    )
            case "atlas-scan-9e73868220":
                RegressionCase57()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-9e73868220",
                    )
            case "atlas-scan-dab9356608":
                RegressionCase58()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-dab9356608",
                    )
            case "atlas-scan-a21e6963ef":
                RegressionCase59()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-a21e6963ef",
                    )
            case "atlas-scan-53ce7b6acb":
                RegressionCase60()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-53ce7b6acb",
                    )
            case "atlas-scan-2b52f6f794":
                RegressionCase61()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-2b52f6f794",
                    )
            case "atlas-scan-dd462aebe9":
                RegressionCase62()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-dd462aebe9",
                    )
            case "atlas-scan-a1ffa711d4":
                RegressionCase63()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scan-a1ffa711d4",
                    )
            case "atlas-menu-76d8e41335":
                RegressionCase64()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-76d8e41335",
                    )
            case "atlas-menu-2c9b354081":
                RegressionCase65()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-2c9b354081",
                    )
            case "atlas-menu-2858e3b34a":
                RegressionCase66()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-2858e3b34a",
                    )
            case "atlas-menu-fbd534a5f9":
                RegressionCase67()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-fbd534a5f9",
                    )
            case "atlas-menu-6f4c5438d5":
                RegressionCase68()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-6f4c5438d5",
                    )
            case "atlas-menu-741bfb004e":
                RegressionCase69()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-menu-741bfb004e",
                    )
            case "atlas-history-d97e668a24":
                RegressionCase70()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-d97e668a24",
                    )
            case "atlas-history-31d73cce69":
                RegressionCase71()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-31d73cce69",
                    )
            case "atlas-history-667e9a82a6":
                RegressionCase72()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-667e9a82a6",
                    )
            case "atlas-history-fcc89a0cd2":
                RegressionCase73()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-fcc89a0cd2",
                    )
            case "atlas-history-df0782e5e6":
                RegressionCase74()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-df0782e5e6",
                    )
            case "atlas-history-6abb98e1c9":
                RegressionCase75()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-6abb98e1c9",
                    )
            case "atlas-history-2ca79bb37a":
                RegressionCase76()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-2ca79bb37a",
                    )
            case "atlas-history-ceeb102ae3":
                RegressionCase77()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-ceeb102ae3",
                    )
            case "atlas-history-a83c9e9fd5":
                RegressionCase78()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-history-a83c9e9fd5",
                    )
            case "atlas-reportdetail-c61333b022":
                RegressionCase79()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-c61333b022",
                    )
            case "atlas-reportdetail-0f23a41ca5":
                RegressionCase80()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-0f23a41ca5",
                    )
            case "atlas-reportdetail-6e9bcf94e6":
                RegressionCase81()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-6e9bcf94e6",
                    )
            case "atlas-reportdetail-98ab0b5831":
                RegressionCase82()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-98ab0b5831",
                    )
            case "atlas-reportdetail-09507c01ab":
                RegressionCase83()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-09507c01ab",
                    )
            case "atlas-reportdetail-14bbea80c1":
                RegressionCase84()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportdetail-14bbea80c1",
                    )
            case "atlas-templatelist-4e05be7a19":
                RegressionCase85()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatelist-4e05be7a19",
                    )
            case "atlas-templatelist-f5817c91c8":
                RegressionCase86()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatelist-f5817c91c8",
                    )
            case "atlas-templatelist-0805a2f77f":
                RegressionCase87()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatelist-0805a2f77f",
                    )
            case "atlas-templatelist-9696e4aa4a":
                RegressionCase88()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatelist-9696e4aa4a",
                    )
            case "atlas-templatelist-177c42e6ae":
                RegressionCase89()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatelist-177c42e6ae",
                    )
            case "atlas-templateadd-a47a1b0e22":
                RegressionCase90()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-a47a1b0e22",
                    )
            case "atlas-templateadd-01de1cd06c":
                RegressionCase91()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-01de1cd06c",
                    )
            case "atlas-templateadd-e029cf64bd":
                RegressionCase92()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-e029cf64bd",
                    )
            case "atlas-templateadd-3de6d6f69a":
                RegressionCase93()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-3de6d6f69a",
                    )
            case "atlas-templateadd-35a1bb21d0":
                RegressionCase94()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-35a1bb21d0",
                    )
            case "atlas-templateadd-63a1380977":
                RegressionCase95()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateadd-63a1380977",
                    )
            case "atlas-readymadetemplatelist-e3f98c4ed3":
                RegressionCase96()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-e3f98c4ed3",
                    )
            case "atlas-readymadetemplatelist-ee8bbca2a5":
                RegressionCase97()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-ee8bbca2a5",
                    )
            case "atlas-readymadetemplatelist-0470db9ae8":
                RegressionCase98()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-0470db9ae8",
                    )
            case "atlas-readymadetemplatelist-be8e44484b":
                RegressionCase99()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-be8e44484b",
                    )
            case "atlas-readymadetemplatelist-0bc4b7e67d":
                RegressionCase100()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-0bc4b7e67d",
                    )
            case "atlas-readymadetemplatelist-cc4be80179":
                RegressionCase101()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-cc4be80179",
                    )
            case "atlas-readymadetemplatelist-806fd39315":
                RegressionCase102()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-readymadetemplatelist-806fd39315",
                    )
            case "atlas-templateedit-b84805e747":
                RegressionCase103()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-b84805e747",
                    )
            case "atlas-templateedit-ca3b4007e6":
                RegressionCase104()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-ca3b4007e6",
                    )
            case "atlas-templateedit-ed265d6473":
                RegressionCase105()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-ed265d6473",
                    )
            case "atlas-templateedit-6f0325c227":
                RegressionCase106()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-6f0325c227",
                    )
            case "atlas-templateedit-8f3e87840f":
                RegressionCase107()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-8f3e87840f",
                    )
            case "atlas-templateedit-75bf0f142f":
                RegressionCase108()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-75bf0f142f",
                    )
            case "atlas-templateedit-01a51ac046":
                RegressionCase109()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-01a51ac046",
                    )
            case "atlas-templateedit-db36b1960e":
                RegressionCase110()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templateedit-db36b1960e",
                    )
            case "atlas-templatedelete-15c7b1ef45":
                RegressionCase111()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-templatedelete-15c7b1ef45",
                    )
            case "atlas-worksettings-c6fac5aeb8":
                RegressionCase112()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-c6fac5aeb8",
                    )
            case "atlas-worksettings-e718ace8f4":
                RegressionCase113()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-e718ace8f4",
                    )
            case "atlas-worksettings-6ffb701a7e":
                RegressionCase114()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-6ffb701a7e",
                    )
            case "atlas-worksettings-b6ae9979bc":
                RegressionCase115()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-b6ae9979bc",
                    )
            case "atlas-worksettings-a27c17f5ce":
                RegressionCase116()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-a27c17f5ce",
                    )
            case "atlas-worksettings-17a6512eb4":
                RegressionCase117()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-17a6512eb4",
                    )
            case "atlas-worksettings-ebdef23f53":
                RegressionCase118()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-worksettings-ebdef23f53",
                    )
            case "atlas-settingsai-f46a59b1b3":
                RegressionCase119()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-f46a59b1b3",
                    )
            case "atlas-settingsai-b7209852fc":
                RegressionCase120()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-b7209852fc",
                    )
            case "atlas-settingsai-b9c13acf7f":
                RegressionCase121()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-b9c13acf7f",
                    )
            case "atlas-settingsai-d333ee2d75":
                RegressionCase122()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-d333ee2d75",
                    )
            case "atlas-settingsai-aa8b7e93cd":
                RegressionCase123()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-aa8b7e93cd",
                    )
            case "atlas-settingsai-5d2ba624c2":
                RegressionCase124()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-5d2ba624c2",
                    )
            case "atlas-settingsai-e993ef39f9":
                RegressionCase125()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-e993ef39f9",
                    )
            case "atlas-settingsai-9e6402ea61":
                RegressionCase126()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-settingsai-9e6402ea61",
                    )
            case "atlas-selecttranscriber-af860819bc":
                RegressionCase127()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-af860819bc",
                    )
            case "atlas-selecttranscriber-f305449c4b":
                RegressionCase128()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-f305449c4b",
                    )
            case "atlas-selecttranscriber-e4665363e0":
                RegressionCase129()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-e4665363e0",
                    )
            case "atlas-selecttranscriber-fe4a42a96d":
                RegressionCase130()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-fe4a42a96d",
                    )
            case "atlas-selecttranscriber-59546b5f19":
                RegressionCase131()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-59546b5f19",
                    )
            case "atlas-selecttranscriber-59c5bf4772":
                RegressionCase132()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriber-59c5bf4772",
                    )
            case "atlas-selecttranscriptparser-6a2d3a4672":
                RegressionCase133()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriptparser-6a2d3a4672",
                    )
            case "atlas-selecttranscriptparser-712d83f904":
                RegressionCase134()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriptparser-712d83f904",
                    )
            case "atlas-selecttranscriptparser-33ce7c4982":
                RegressionCase135()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriptparser-33ce7c4982",
                    )
            case "atlas-selecttranscriptparser-70909b15c2":
                RegressionCase136()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttranscriptparser-70909b15c2",
                    )
            case "atlas-selectneuralmodel-5727c268ce":
                RegressionCase137()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectneuralmodel-5727c268ce",
                    )
            case "atlas-selectneuralmodel-ffb53d6122":
                RegressionCase138()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectneuralmodel-ffb53d6122",
                    )
            case "atlas-subscriptionmanage-9049fe8e38":
                RegressionCase139()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-9049fe8e38",
                    )
            case "atlas-subscriptionmanage-43b2a282d8":
                RegressionCase140()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-43b2a282d8",
                    )
            case "atlas-subscriptionmanage-bc6530db70":
                RegressionCase141()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-bc6530db70",
                    )
            case "atlas-subscriptionmanage-041fed85c6":
                RegressionCase142()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-041fed85c6",
                    )
            case "atlas-subscriptionmanage-3a43cfef5b":
                RegressionCase143()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-3a43cfef5b",
                    )
            case "atlas-subscriptionmanage-6789dbc428":
                RegressionCase144()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-6789dbc428",
                    )
            case "atlas-subscriptionmanage-b7c252b085":
                RegressionCase145()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-b7c252b085",
                    )
            case "atlas-subscriptionmanage-d8bd97d393":
                RegressionCase146()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-d8bd97d393",
                    )
            case "atlas-subscriptionmanage-b9d0f95732":
                RegressionCase147()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-b9d0f95732",
                    )
            case "atlas-subscriptionmanage-01fbd59585":
                RegressionCase148()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-01fbd59585",
                    )
            case "atlas-subscriptionmanage-a4b9ed3dfc":
                RegressionCase149()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-a4b9ed3dfc",
                    )
            case "atlas-subscriptionmanage-8938124c4b":
                RegressionCase150()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-8938124c4b",
                    )
            case "atlas-subscriptionmanage-8da4a70efd":
                RegressionCase151()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-8da4a70efd",
                    )
            case "atlas-subscriptionmanage-b3e12ca633":
                RegressionCase152()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-b3e12ca633",
                    )
            case "atlas-subscriptionmanage-a7f428cd82":
                RegressionCase153()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-a7f428cd82",
                    )
            case "atlas-subscriptionmanage-d85e709f6c":
                RegressionCase154()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-d85e709f6c",
                    )
            case "atlas-subscriptionmanage-dbc492001c":
                RegressionCase155()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-dbc492001c",
                    )
            case "atlas-subscriptionmanage-46edfdafef":
                RegressionCase156()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-46edfdafef",
                    )
            case "atlas-subscriptionmanage-68832f852b":
                RegressionCase157()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-68832f852b",
                    )
            case "atlas-subscriptionmanage-7b928f7cb9":
                RegressionCase158()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-7b928f7cb9",
                    )
            case "atlas-subscriptionmanage-b32ff53007":
                RegressionCase159()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-b32ff53007",
                    )
            case "atlas-subscriptionmanage-3c2d8a8235":
                RegressionCase160()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-3c2d8a8235",
                    )
            case "atlas-subscriptionmanage-2f7e0e824d":
                RegressionCase161()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionmanage-2f7e0e824d",
                    )
            case "atlas-subscriptionautorenewaldisabling-3cc00c77aa":
                RegressionCase162()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionautorenewaldisabling-3cc00c77aa",
                    )
            case "atlas-subscriptionautorenewaldisabling-55c81b225f":
                RegressionCase163()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionautorenewaldisabling-55c81b225f",
                    )
            case "atlas-subscriptionchange-adfd2c383a":
                RegressionCase164()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionchange-adfd2c383a",
                    )
            case "atlas-subscriptionchange-ce53452b56":
                RegressionCase165()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionchange-ce53452b56",
                    )
            case "atlas-subscriptionrecovery-d296e28623":
                RegressionCase166()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-d296e28623",
                    )
            case "atlas-subscriptionrecovery-68de3fccba":
                RegressionCase167()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-68de3fccba",
                    )
            case "atlas-subscriptionrecovery-dc32cf79f7":
                RegressionCase168()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-dc32cf79f7",
                    )
            case "atlas-subscriptionrecovery-8ad400f52a":
                RegressionCase169()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-8ad400f52a",
                    )
            case "atlas-subscriptionrecovery-0a68e8fd86":
                RegressionCase170()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-0a68e8fd86",
                    )
            case "atlas-subscriptionrecovery-494524057f":
                RegressionCase171()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-494524057f",
                    )
            case "atlas-subscriptionrecovery-c3ceced7aa":
                RegressionCase172()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-c3ceced7aa",
                    )
            case "atlas-subscriptionrecovery-082c891458":
                RegressionCase173()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-082c891458",
                    )
            case "atlas-subscriptionrecovery-57fbcf01c8":
                RegressionCase174()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-subscriptionrecovery-57fbcf01c8",
                    )
            case "atlas-storage-769a608ea9":
                RegressionCase175()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-769a608ea9",
                    )
            case "atlas-storage-41ea620f8e":
                RegressionCase176()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-41ea620f8e",
                    )
            case "atlas-storage-ce39a4e477":
                RegressionCase177()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-ce39a4e477",
                    )
            case "atlas-storage-9ba8134a25":
                RegressionCase178()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-9ba8134a25",
                    )
            case "atlas-storage-bdca658ce0":
                RegressionCase179()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-bdca658ce0",
                    )
            case "atlas-storage-cd219b651c":
                RegressionCase180()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storage-cd219b651c",
                    )
            case "atlas-storageclearprotocols-bb85780d0a":
                RegressionCase181()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storageclearprotocols-bb85780d0a",
                    )
            case "atlas-storageclearspeechmodel-09b7f0db3a":
                RegressionCase182()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storageclearspeechmodel-09b7f0db3a",
                    )
            case "atlas-storageclearall-95d9776313":
                RegressionCase183()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-storageclearall-95d9776313",
                    )
            case "atlas-about-34aa3c32a4":
                RegressionCase184()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-about-34aa3c32a4",
                    )
            case "atlas-selectdateofbirth-da060cd631":
                RegressionCase185()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selectdateofbirth-da060cd631",
                    )
            case "atlas-selecttemplate-165e391871":
                RegressionCase186()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttemplate-165e391871",
                    )
            case "atlas-selecttemplate-edd39786e4":
                RegressionCase187()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-selecttemplate-edd39786e4",
                    )
            case "atlas-importmedia-47b155b637":
                RegressionCase188()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-importmedia-47b155b637",
                    )
            case "atlas-permission-e183ab458d":
                RegressionCase189()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-permission-e183ab458d",
                    )
            case "atlas-permission-d792958d46":
                RegressionCase190()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-permission-d792958d46",
                    )
            case "atlas-permission-411c377fa4":
                RegressionCase191()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-permission-411c377fa4",
                    )
            case "atlas-scancamera-c90f175fbd":
                RegressionCase192()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-c90f175fbd",
                    )
            case "atlas-scancamera-2683f90c0e":
                RegressionCase193()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-2683f90c0e",
                    )
            case "atlas-scancamera-7e31b17514":
                RegressionCase194()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-7e31b17514",
                    )
            case "atlas-scancamera-e4acb2c422":
                RegressionCase195()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-e4acb2c422",
                    )
            case "atlas-scancamera-249de3119f":
                RegressionCase196()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-249de3119f",
                    )
            case "atlas-scancamera-c247afc03d":
                RegressionCase197()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scancamera-c247afc03d",
                    )
            case "atlas-photolibrarypicker-f2f3f1c67e":
                RegressionCase198()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photolibrarypicker-f2f3f1c67e",
                    )
            case "atlas-photoview-cb83f9199a":
                RegressionCase199()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoview-cb83f9199a",
                    )
            case "atlas-photoview-9579119a99":
                RegressionCase200()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoview-9579119a99",
                    )
            case "atlas-photoview-1d5c0d1e99":
                RegressionCase201()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoview-1d5c0d1e99",
                    )
            case "atlas-photoview-dbe28d404c":
                RegressionCase202()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoview-dbe28d404c",
                    )
            case "atlas-photoview-93d5132ed4":
                RegressionCase203()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoview-93d5132ed4",
                    )
            case "atlas-photoremark-4943bdd959":
                RegressionCase204()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-photoremark-4943bdd959",
                    )
            case "atlas-scanspeech-eea0584217":
                RegressionCase205()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-eea0584217",
                    )
            case "atlas-scanspeech-c057cb4edf":
                RegressionCase206()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-c057cb4edf",
                    )
            case "atlas-scanspeech-fad7886b0f":
                RegressionCase207()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-fad7886b0f",
                    )
            case "atlas-scanspeech-9b5a7f0cd6":
                RegressionCase208()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-9b5a7f0cd6",
                    )
            case "atlas-scanspeech-ba10d2531c":
                RegressionCase209()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-ba10d2531c",
                    )
            case "atlas-scanspeech-92fb22e583":
                RegressionCase210()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-92fb22e583",
                    )
            case "atlas-scanspeech-afd5c37eab":
                RegressionCase211()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-afd5c37eab",
                    )
            case "atlas-scanspeech-3a8fdfca87":
                RegressionCase212()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-3a8fdfca87",
                    )
            case "atlas-scanspeech-ab81375794":
                RegressionCase213()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-ab81375794",
                    )
            case "atlas-scanspeech-e77f12779d":
                RegressionCase214()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-e77f12779d",
                    )
            case "atlas-scanspeech-e014a6519e":
                RegressionCase215()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-e014a6519e",
                    )
            case "atlas-scanspeech-9bedcb0d75":
                RegressionCase216()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-9bedcb0d75",
                    )
            case "atlas-scanspeech-4cebff2e58":
                RegressionCase217()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-4cebff2e58",
                    )
            case "atlas-scanspeech-d10bd1f816":
                RegressionCase218()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-d10bd1f816",
                    )
            case "atlas-scanspeech-9e9a530152":
                RegressionCase219()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-9e9a530152",
                    )
            case "atlas-scanspeech-0b84d79e8e":
                RegressionCase220()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-0b84d79e8e",
                    )
            case "atlas-scanspeech-65a5940d07":
                RegressionCase221()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-65a5940d07",
                    )
            case "atlas-scanspeech-44c2bb22b0":
                RegressionCase222()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-44c2bb22b0",
                    )
            case "atlas-scanspeech-7a299652b1":
                RegressionCase223()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-scanspeech-7a299652b1",
                    )
            case "atlas-patientconsent-65ab0d7fc4":
                RegressionCase224()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-patientconsent-65ab0d7fc4",
                    )
            case "atlas-patientconsent-1e3a9361b8":
                RegressionCase225()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-patientconsent-1e3a9361b8",
                    )
            case "atlas-patientconsent-578517b21f":
                RegressionCase226()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-patientconsent-578517b21f",
                    )
            case "atlas-reportreceived-b3cfe90b8d":
                RegressionCase227()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-b3cfe90b8d",
                    )
            case "atlas-reportreceived-6341165098":
                RegressionCase228()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-6341165098",
                    )
            case "atlas-reportreceived-dc2bbae3d7":
                RegressionCase229()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-dc2bbae3d7",
                    )
            case "atlas-reportreceived-6ae420661f":
                RegressionCase230()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-6ae420661f",
                    )
            case "atlas-reportreceived-8b4b8be0ce":
                RegressionCase231()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-8b4b8be0ce",
                    )
            case "atlas-reportreceived-7eaca60f66":
                RegressionCase232()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-7eaca60f66",
                    )
            case "atlas-reportreceived-4754d3b315":
                RegressionCase233()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-4754d3b315",
                    )
            case "atlas-reportreceived-0796d42cf6":
                RegressionCase234()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-0796d42cf6",
                    )
            case "atlas-reportreceived-cdcf1b6cc4":
                RegressionCase235()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-cdcf1b6cc4",
                    )
            case "atlas-reportreceived-54c562ac9e":
                RegressionCase236()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-54c562ac9e",
                    )
            case "atlas-reportreceived-dd656c6ec4":
                RegressionCase237()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-dd656c6ec4",
                    )
            case "atlas-reportreceived-6df7685139":
                RegressionCase238()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-6df7685139",
                    )
            case "atlas-reportreceived-268fc0b805":
                RegressionCase239()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-268fc0b805",
                    )
            case "atlas-reportreceived-96519e7311":
                RegressionCase240()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-96519e7311",
                    )
            case "atlas-reportreceived-f4e6fa0577":
                RegressionCase241()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-f4e6fa0577",
                    )
            case "atlas-reportreceived-d14639a3b9":
                RegressionCase242()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-d14639a3b9",
                    )
            case "atlas-reportreceived-9f6fa5a70f":
                RegressionCase243()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-9f6fa5a70f",
                    )
            case "atlas-reportreceived-a7a541e623":
                RegressionCase244()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-a7a541e623",
                    )
            case "atlas-reportreceived-3d3273a809":
                RegressionCase245()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-3d3273a809",
                    )
            case "atlas-reportreceived-78014bec35":
                RegressionCase246()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-78014bec35",
                    )
            case "atlas-reportreceived-73e6563b25":
                RegressionCase247()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-73e6563b25",
                    )
            case "atlas-reportreceived-b38ac3a6f3":
                RegressionCase248()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-b38ac3a6f3",
                    )
            case "atlas-reportreceived-a93c9f4a3c":
                RegressionCase249()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-a93c9f4a3c",
                    )
            case "atlas-reportreceived-4e457c9abf":
                RegressionCase250()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-4e457c9abf",
                    )
            case "atlas-reportreceived-ea06f3e1fa":
                RegressionCase251()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-ea06f3e1fa",
                    )
            case "atlas-reportreceived-e1655f8b80":
                RegressionCase252()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-e1655f8b80",
                    )
            case "atlas-reportreceived-f5b346407b":
                RegressionCase253()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-f5b346407b",
                    )
            case "atlas-reportreceived-3815e3e3db":
                RegressionCase254()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-3815e3e3db",
                    )
            case "atlas-reportreceived-358a7b5f62":
                RegressionCase255()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-358a7b5f62",
                    )
            case "atlas-reportreceived-e324c8204e":
                RegressionCase256()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-e324c8204e",
                    )
            case "atlas-reportreceived-4665d336b0":
                RegressionCase257()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-4665d336b0",
                    )
            case "atlas-reportreceived-99ed31c48b":
                RegressionCase258()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-99ed31c48b",
                    )
            case "atlas-reportreceived-98d23f5ffc":
                RegressionCase259()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-98d23f5ffc",
                    )
            case "atlas-reportreceived-a02f6564e6":
                RegressionCase260()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-reportreceived-a02f6564e6",
                    )
            case "atlas-share-09ff44c3bb":
                RegressionCase261()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-09ff44c3bb",
                    )
            case "atlas-share-bb9f8b8182":
                RegressionCase262()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-bb9f8b8182",
                    )
            case "atlas-share-17db79c860":
                RegressionCase263()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-17db79c860",
                    )
            case "atlas-share-c2851e60ae":
                RegressionCase264()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-c2851e60ae",
                    )
            case "atlas-share-066ff71958":
                RegressionCase265()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-066ff71958",
                    )
            case "atlas-share-6fe872f907":
                RegressionCase266()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-share-6fe872f907",
                    )
            case "atlas-requestlimitexceeded-741f51e813":
                RegressionCase267()
                    .accessibilityElement(
                        children: .contain,
                    )
                    .accessibilityIdentifier(
                        "regression.atlas-requestlimitexceeded-741f51e813",
                    )
            default:
                DText(
                    text: "Unknown regression preview",
                )
            }
        }
    }
#endif
