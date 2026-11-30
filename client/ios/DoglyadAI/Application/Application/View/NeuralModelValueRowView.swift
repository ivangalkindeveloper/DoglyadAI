import DoglyadAIUI
import SwiftUI

struct NeuralModelValueRowView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let title: LocalizedStringResource
    private let value: String

    init(
        title: LocalizedStringResource,
        value: String,
    ) {
        self.title = title
        self.value = value
    }

    var body: some View {
        HStack(
            alignment: .bottom,
            spacing: size.s4,
        ) {
            DText(
                text: title,
            )
            .dStyle(
                font: typography.textXSmall,
                color: color.grayscalePlacehold,
            )

            DText(
                text: value,
            )
            .dStyle(
                font: typography.linkSmall,
            )
            .lineLimit(
                2,
            )
        }
    }
}
