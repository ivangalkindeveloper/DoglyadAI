import DoglyadAIUI
import SwiftUI

struct HistoryCardView: DViewProtocol {
    @EnvironmentObject private var container: DependencyContainer
    @EnvironmentObject var theme: DTheme
    private let report: UltrasoundExaminationReport
    private let onTap: () -> Void

    init(
        report: UltrasoundExaminationReport,
        onTap: @escaping () -> Void,
    ) {
        self.report = report
        self.onTap = onTap
    }

    private var examinationData: UltrasoundExaminationData {
        report.examinationData
    }

    var body: some View {
        DCard(
            action: onTap,
        ) {
            HStack(
                alignment: .top,
                spacing: .zero,
            ) {
                if !examinationData.photos.isEmpty {
                    ZStack {
                        ForEach(
                            Array(
                                examinationData.photos.enumerated(),
                            ),
                            id: \.element.id,
                        ) { index, photo in
                            DPhotoCard(
                                image: photo.thumbnail,
                            )
                            .overlay {
                                DCardBackground(
                                    cornerRadius: size.cardCornerRadius,
                                    borderColor: color.grayscaleBackground,
                                    lineWidth: 0.5,
                                )
                            }
                            .offset(
                                x: Double.random(
                                    in: -4 ... 4,
                                ),
                                y: Double.random(
                                    in: -4 ... 4,
                                ),
                            )
                            .rotationEffect(
                                .degrees(
                                    Double.random(
                                        in: -8 ... 8,
                                    ),
                                ),
                            )
                            .zIndex(
                                Double(
                                    index,
                                ),
                            )
                        }
                    }
                    .padding(
                        .trailing,
                        size.s20,
                    )
                }

                VStack(
                    alignment: .leading,
                    spacing: .zero,
                ) {
                    HStack(
                        alignment: .top,
                        spacing: .zero,
                    ) {
                        DText(
                            text: examinationData.patientName,
                        )
                        .dStyle(
                            font: typography.linkSmall,
                        )
                        .padding(
                            .trailing,
                            size.s8,
                        )

                        Spacer(
                            minLength: .zero,
                        )

                        DText(
                            text: report.date.localizedTime(),
                        )
                        .dStyle(
                            font: typography.textSmall,
                            color: color.grayscaleLabel,
                        )
                        .fixedSize()
                    }

                    DText(
                        text: LocalizedStringResource.forExaminationTypeById(
                            types: container.ultrasoundExaminationTypesById,
                            id: examinationData.ultrasoundExaminationTypeId,
                        ),
                    )
                    .dStyle(
                        font: typography.linkSmall,
                        color: color.grayscalePlacehold,
                    )

                    DText(
                        text: examinationData.examinationDescription,
                    )
                    .dStyle(
                        font: typography.textSmall,
                        color: color.grayscaleLabel,
                    )
                    .lineLimit(
                        2,
                    )
                }
                .frame(
                    maxWidth: .infinity,
                    alignment: .leading,
                )
            }
        }
    }
}
