#if DEBUG
    import Combine
    import DoglyadAINeuralModel
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct ScanSpeechPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        @EnvironmentObject private var messager: DMessager
        private let state: any ScanSpeechStateProtocol

        init(
            state: any ScanSpeechStateProtocol,
        ) {
            self.state = state
        }

        var body: some View {
            let (isErrorPresented, automaticFieldIds): (Bool, Set<DNeuralUltrasoundVoiceFieldId>) = switch state {
            case _ as ScanSpeechModelPreparationErrorState, _ as ScanSpeechTranscriptionErrorState: (true, [])
            case let proposal as ScanSpeechReviewProposalState:
                (false, Set(
                    proposal.proposal.proposals.map(
                        \.id,
                    ),
                ).subtracting(
                    proposal.reviewProposals.map(
                        \.id,
                    ),
                ))
            default: (false, [])
            }
            let model = ScanSpeechTranscriptPreviewFixture(
                scenario: .finished,
            ).makeViewModel(
                container: container,
                messager: messager,
                router: router,
            )

            model.automaticFieldIds = automaticFieldIds

            model.preparePreview(
                state: state,
            )
            return ModuleBottomSheetPreviewView {
                ScanSpeechBottomSheetView(
                    viewModel: model,
                )
            }
            .previewError(
                isPresented: isErrorPresented,
            )
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }

    struct ScanSpeechProposalPreviewLayoutView: DViewProtocol {
        @EnvironmentObject var theme: DTheme
        @EnvironmentObject private var l10n: L10N
        private let state: ScanSpeechReviewProposalState
        private let layout: ScanSpeechProposalPreviewLayout
        @Binding private var isPresented: Bool

        init(
            state: ScanSpeechReviewProposalState,
            layout: ScanSpeechProposalPreviewLayout,
            isPresented: Binding<Bool>,
        ) {
            self.state = state
            self.layout = layout
            _isPresented = isPresented
        }

        var body: some View {
            switch layout {
            case .review:
                DCardBackground(
                    cornerRadius: .zero,
                    color: color.grayscaleHeader,
                )
                .ignoresSafeArea()
                .sheet(
                    isPresented: $isPresented,
                ) {
                    DBottomSheet(
                        type: .blur,
                        title: l10n[
                            .scanSpeechTitle,
                        ],
                        fraction: 0.9,
                        content: { toolbarHeight, bottomHeight in
                            ScanSpeechReviewProposalView(
                                state: state,
                                toolbarHeight: toolbarHeight,
                                bottomHeight: bottomHeight,
                            )
                        },
                        bottom: {
                            ScanSpeechReviewProposalBottomView(
                                state: state,
                            )
                            .allowsHitTesting(
                                false,
                            )
                        },
                        accessibilityElement: .contain,
                        accessibilityIdentifier: "regression.\(UserDefaults.standard.string(forKey: "regressionPreview") ?? "unknown")",
                    )
                }
            case .card:
                if let proposal = state.reviewProposals.first {
                    ScanSpeechProposalCardView(
                        state: state,
                        proposal: proposal,
                    )
                    .padding(
                        size.s16,
                    )
                    .frame(
                        width: 390,
                    )
                    .background {
                        DCardBackground(
                            cornerRadius: .zero,
                            color: color.grayscaleInput,
                        )
                    }
                }
            }
        }
    }

    enum ScanSpeechProposalPreviewLayout: Hashable {
        case review
        case card
    }

    private struct ScanSpeechProposalPreviewID: Hashable {
        private let scenario: ScanSpeechProposalPreviewFixture.Scenario
        private let layout: ScanSpeechProposalPreviewLayout
        private let isSelected: Bool

        init(
            scenario: ScanSpeechProposalPreviewFixture.Scenario,
            layout: ScanSpeechProposalPreviewLayout,
            isSelected: Bool,
        ) {
            self.scenario = scenario
            self.layout = layout
            self.isSelected = isSelected
        }
    }

    struct ScanSpeechProposalPreviewView: DViewProtocol {
        @EnvironmentObject private var messager: DMessager
        @EnvironmentObject var theme: DTheme
        private let container: DependencyContainer
        private let router: DRouter
        private let fixture: ScanSpeechProposalPreviewFixture
        private let identity: ScanSpeechProposalPreviewID
        private let layout: ScanSpeechProposalPreviewLayout

        init(
            scenario: ScanSpeechProposalPreviewFixture.Scenario,
            layout: ScanSpeechProposalPreviewLayout,
            isSelected: Bool = false,
        ) {
            container = ScanSpeechPreviewFactory.makeContainer()
            router = DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            )
            fixture = ScanSpeechProposalPreviewFixture(
                scenario: scenario,
                isSelected: isSelected,
            )
            identity = ScanSpeechProposalPreviewID(
                scenario: scenario,
                layout: layout,
                isSelected: isSelected,
            )
            self.layout = layout
        }

        var body: some View {
            let viewModel = fixture.makeViewModel(
                container: container,
                messager: messager,
                router: router,
            )

            ScanSpeechProposalPreviewContentView(
                viewModel: viewModel,
                layout: layout,
            )

            .id(
                identity,
            )
            .localization(
                l10n: container.l10n,
            )
        }
    }

    private struct ScanSpeechProposalPreviewContentView: DViewProtocol {
        @EnvironmentObject private var l10n: L10N
        @EnvironmentObject var theme: DTheme
        @StateObject private var viewModel: ScanSpeechViewModel
        @State private var isPresented = true
        private let layout: ScanSpeechProposalPreviewLayout

        init(
            viewModel: @autoclosure @escaping () -> ScanSpeechViewModel,
            layout: ScanSpeechProposalPreviewLayout,
        ) {
            _viewModel = StateObject(
                wrappedValue: viewModel(),
            )
            self.layout = layout
        }

        var body: some View {
            Group {
                switch viewModel.state {
                case let state as ScanSpeechReviewProposalState:
                    ScanSpeechProposalPreviewLayoutView(
                        state: state,
                        layout: layout,
                        isPresented: $isPresented,
                    )
                default:
                    EmptyView()
                }
            }

            .environmentObject(
                viewModel,
            )
        }
    }

    struct ScanSpeechTranscriptPreviewView: DViewProtocol {
        @EnvironmentObject private var messager: DMessager
        @EnvironmentObject var theme: DTheme
        private let container: DependencyContainer
        private let router: DRouter
        private let fixture: ScanSpeechTranscriptPreviewFixture
        private let scenario: ScanSpeechTranscriptPreviewFixture.Scenario

        init(
            scenario: ScanSpeechTranscriptPreviewFixture.Scenario,
        ) {
            container = ScanSpeechPreviewFactory.makeContainer()
            router = DRouter(
                initialRoute: RouteScreen(
                    type: .scan,
                ),
            )
            fixture = ScanSpeechTranscriptPreviewFixture(
                scenario: scenario,
            )
            self.scenario = scenario
        }

        var body: some View {
            let viewModel = fixture.makeViewModel(
                container: container,
                messager: messager,
                router: router,
            )

            ScanSpeechTranscriptPreviewContentView(
                viewModel: viewModel,
            )
            .id(
                scenario,
            )
            .localization(
                l10n: container.l10n,
            )
            .previewError(
                isPresented: scenario == .failed,
            )
            .environmentObject(
                container,
            )
        }
    }

    private struct ScanSpeechTranscriptPreviewContentView: DViewProtocol {
        @FocusState private var isTranscriptFocused: Bool?
        @EnvironmentObject private var l10n: L10N
        @EnvironmentObject var theme: DTheme
        @StateObject private var viewModel: ScanSpeechViewModel
        @State private var isPresented = true

        init(
            viewModel: @autoclosure @escaping () -> ScanSpeechViewModel,
        ) {
            _viewModel = StateObject(
                wrappedValue: viewModel(),
            )
        }

        var body: some View {
            DCardBackground(
                cornerRadius: .zero,
                color: color.grayscaleHeader,
            )
            .ignoresSafeArea()
            .sheet(
                isPresented: $isPresented,
            ) {
                DBottomSheet(
                    type: .blur,
                    title: l10n[
                        .scanSpeechTitle,
                    ],
                    fraction: 0.9,
                    content: { toolbarHeight, bottomHeight in
                        ScanSpeechReviewTranscriptView(
                            isTranscriptFocused: $isTranscriptFocused,
                            toolbarHeight: toolbarHeight,
                            bottomHeight: bottomHeight,
                        )
                    },
                    bottom: {
                        ScanSpeechReviewTranscriptBottomView()
                            .allowsHitTesting(
                                false,
                            )
                    },
                    accessibilityElement: .contain,
                    accessibilityIdentifier: "regression.\(UserDefaults.standard.string(forKey: "regressionPreview") ?? "unknown")",
                )
            }
            .environmentObject(
                viewModel,
            )
        }
    }
#endif
