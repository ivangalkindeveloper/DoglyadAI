import DoglyadAIUI
import SwiftUI

struct ReadyMadeTemplateListItemCardView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let template: UltrasoundExaminationReadyMadeTemplate
    private let examinationTypeTitle: LocalizedStringResource
    private let action: () -> Void

    init(
        template: UltrasoundExaminationReadyMadeTemplate,
        examinationTypeTitle: LocalizedStringResource,
        action: @escaping () -> Void,
    ) {
        self.template = template
        self.examinationTypeTitle = examinationTypeTitle
        self.action = action
    }

    var body: some View {
        VStack(
            alignment: .leading,
            spacing: size.s8,
        ) {
            DTextButton(
                action: action,
            ) {
                VStack(
                    alignment: .leading,
                    spacing: size.s4,
                ) {
                    DText(
                        text: examinationTypeTitle,
                    )
                    .dStyle(
                        font: typography.linkSmall,
                    )

                    DText(
                        text: template.localizedTitle,
                    )
                    .dStyle(
                        font: typography.linkSmall,
                        color: color.grayscalePlacehold,
                    )
                }
                .frame(
                    maxWidth: .infinity,
                    alignment: .leading,
                )
                .contentShape(
                    Rectangle(),
                )
            }

            ReadyMadeTemplateListExpandableTextView(
                text: template.content,
                backgroundColor: color.grayscaleBackground,
                collapsedLineLimit: 8,
                onTapContent: action,
            )
        }
        .padding(
            size.s16,
        )
        .background(
            color.grayscaleBackground,
        )
        .cornerRadius(
            size.cardCornerRadius,
        )
    }
}
