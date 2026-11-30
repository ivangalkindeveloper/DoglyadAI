import SwiftUI

struct DButtonLabelView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let image: ImageResource?
    private let title: LocalizedStringResource?
    private let truncatingTitleSuffix: String?

    init(
        image: ImageResource?,
        title: LocalizedStringResource?,
        truncatingTitleSuffix: String?,
    ) {
        self.image = image
        self.title = title
        self.truncatingTitleSuffix = truncatingTitleSuffix
    }

    var body: some View {
        HStack(
            spacing: .zero,
        ) {
            if let image {
                Image(
                    image,
                )
                .renderingMode(
                    .template,
                )
                .resizable()
                .frame(
                    width: size.s20,
                    height: size.s20,
                )
                .if(
                    title != nil || truncatingTitleSuffix != nil,
                ) { view in
                    view.padding(
                        .trailing,
                        size.s10,
                    )
                }
            }
            if let title {
                Text(
                    verbatim: String(
                        localized: title,
                    ),
                )
                .font(
                    typography.linkSmall,
                )
                .multilineTextAlignment(
                    .center,
                )
                .lineLimit(
                    truncatingTitleSuffix == nil ? 2 : 1,
                )
                .fixedSize(
                    horizontal: truncatingTitleSuffix != nil,
                    vertical: false,
                )
            }
            if let truncatingTitleSuffix {
                Text(
                    verbatim: truncatingTitleSuffix,
                )
                .font(
                    typography.linkSmall,
                )
                .lineLimit(
                    1,
                )
                .truncationMode(
                    .middle,
                )
                .padding(
                    .leading,
                    title == nil ? .zero : size.s4,
                )
            }
        }
    }
}
