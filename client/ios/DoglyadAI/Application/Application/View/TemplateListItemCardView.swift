import DoglyadAIUI
import SwiftUI

struct TemplateListItemCardView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let template: UltrasoundExaminationTemplate
    private let action: () -> Void
    private let isSelected: Bool

    init(
        template: UltrasoundExaminationTemplate,
        action: @escaping () -> Void,
        isSelected: Bool = false,
    ) {
        self.template = template
        self.action = action
        self.isSelected = isSelected
    }

    var body: some View {
        DCard(
            action: action,
        ) {
            VStack(
                alignment: .leading,
                spacing: size.s4,
            ) {
                HStack(
                    alignment: .top,
                    spacing: .zero,
                ) {
                    DText(
                        text: template.ultrasoundExaminationType.localizedTitle,
                    )
                    .dStyle(
                        font: typography.linkSmall,
                    )

                    Spacer()

                    if isSelected {
                        DIcon(
                            resource: .check,
                            color: color.successDefault,
                        )
                        .padding(
                            .leading,
                            size.s16,
                        )
                    }
                }

                DText(
                    text: template.name,
                )
                .dStyle(
                    font: typography.textSmall,
                    color: color.grayscalePlacehold,
                )

                DText(
                    text: template.content,
                )
                .dStyle(
                    font: typography.textXSmall,
                    color: color.grayscalePlacehold,
                )
                .frame(
                    maxWidth: .infinity,
                    alignment: .leading,
                )
                .lineLimit(
                    4,
                )
            }
            .frame(
                maxWidth: .infinity,
                alignment: .leading,
            )
        }
    }
}
