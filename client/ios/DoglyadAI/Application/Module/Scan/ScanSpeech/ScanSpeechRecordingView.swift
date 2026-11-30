import DoglyadAIUI
import SwiftUI

struct ScanSpeechRecordingView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var viewModel: ScanSpeechViewModel
    @EnvironmentObject var theme: DTheme
    private let toolbarHeight: CGFloat
    private let bottomHeight: CGFloat

    init(
        toolbarHeight: CGFloat,
        bottomHeight: CGFloat,
    ) {
        self.toolbarHeight = toolbarHeight
        self.bottomHeight = bottomHeight
    }

    var body: some View {
        let (description, isInstructionVisible): (LocalizedStringResource?, Bool) = switch viewModel.state {
        case _ as ScanSpeechRecordingPreparationLoadingState:
            (l10n[
                .scanSpeechProcessPreparingDescription,
            ], false)
        case _ as ScanSpeechTranscriptionLoadingState:
            (l10n[
                .scanSpeechProcessTranscribingDescription,
            ], false)
        case _ as ScanSpeechRecordingState: (nil, false)
        default: (nil, true)
        }

        VStack(
            spacing: .zero,
        ) {
            Spacer()

            ScanSpeechRecordingMeterView()

            if let description {
                DText(
                    text: description,
                ).dStyle(
                    font: typography.textSmall,
                    color: color.grayscaleBackgroundWeak,
                    alignment: .center,
                )
                .padding(
                    .horizontal,
                    size.s16,
                ).padding(
                    .bottom,
                    size.s8,
                ).transition(
                    .opacity,
                )

            } else {
                Group {
                    if isInstructionVisible {
                        DText(
                            text: l10n[
                                .scanSpeechProcessDescription,
                            ],
                        ).dStyle(
                            font: typography.textSmall,
                            color: color.grayscaleBackgroundWeak,
                            alignment: .center,
                        )
                        .padding(
                            .horizontal,
                            size.s16,
                        ).padding(
                            .bottom,
                            size.s8,
                        )
                    }

                    DText(
                        text: l10n[
                            .scanSpeechProcessSpeechDescription,
                        ],
                    ).dStyle(
                        font: typography.textSmall,
                        color: color.grayscaleBackgroundWeak,
                        alignment: .center,
                    )
                    .padding(
                        .horizontal,
                        size.s16,
                    )
                }.transition(
                    .opacity,
                )
            }

            Spacer()
        }.padding(
            size.s16,
        )
        .padding(
            .top,
            toolbarHeight,
        )
        .padding(
            .bottom,
            bottomHeight,
        )
    }
}
