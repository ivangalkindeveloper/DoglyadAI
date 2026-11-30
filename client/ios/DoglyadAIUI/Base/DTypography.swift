import SwiftUI

public struct DTypography {
    private let displayHuge: Font
    private let displayLarge: Font
    private let displayMedium: Font
    private let displaySmall: Font
    private let displayHugeBold: Font
    public let displayLargeBold: Font
    public let displayMediumBold: Font
    public let displaySmallBold: Font
    private let textLarge: Font
    public let textMedium: Font
    public let textSmall: Font
    public let textXSmall: Font
    public let linkLarge: Font
    public let linkMedium: Font
    public let linkSmall: Font
    public let linkXSmall: Font

    init(
        displayHuge: Font,
        displayLarge: Font,
        displayMedium: Font,
        displaySmall: Font,
        displayHugeBold: Font,
        displayLargeBold: Font,
        displayMediumBold: Font,
        displaySmallBold: Font,
        textLarge: Font,
        textMedium: Font,
        textSmall: Font,
        textXSmall: Font,
        linkLarge: Font,
        linkMedium: Font,
        linkSmall: Font,
        linkXSmall: Font,
    ) {
        self.displayHuge = displayHuge
        self.displayLarge = displayLarge
        self.displayMedium = displayMedium
        self.displaySmall = displaySmall
        self.displayHugeBold = displayHugeBold
        self.displayLargeBold = displayLargeBold
        self.displayMediumBold = displayMediumBold
        self.displaySmallBold = displaySmallBold
        self.textLarge = textLarge
        self.textMedium = textMedium
        self.textSmall = textSmall
        self.textXSmall = textXSmall
        self.linkLarge = linkLarge
        self.linkMedium = linkMedium
        self.linkSmall = linkSmall
        self.linkXSmall = linkXSmall
    }
}

public extension DTypography {
    static let shared = DTypography(
        displayHuge: .custom(
            family: .MontserratRegular,
            size: 32,
        ),
        displayLarge: .custom(
            family: .MontserratRegular,
            size: 28,
        ),
        displayMedium: .custom(
            family: .MontserratRegular,
            size: 24,
        ),
        displaySmall: .custom(
            family: .MontserratRegular,
            size: 20,
        ),

        displayHugeBold: .custom(
            family: .MontserratBold,
            size: 32,
        ),
        displayLargeBold: .custom(
            family: .MontserratBold,
            size: 28,
        ),
        displayMediumBold: .custom(
            family: .MontserratBold,
            size: 24,
        ),
        displaySmallBold: .custom(
            family: .MontserratBold,
            size: 20,
        ),

        textLarge: .custom(
            family: .MontserratRegular,
            size: 20,
        ),
        textMedium: .custom(
            family: .MontserratRegular,
            size: 16,
        ),
        textSmall: .custom(
            family: .MontserratRegular,
            size: 14,
        ),
        textXSmall: .custom(
            family: .MontserratMedium,
            size: 12,
        ),

        linkLarge: .custom(
            family: .MontserratSemiBold,
            size: 20,
        ),
        linkMedium: .custom(
            family: .MontserratSemiBold,
            size: 16,
        ),
        linkSmall: .custom(
            family: .MontserratSemiBold,
            size: 14,
        ),
        linkXSmall: .custom(
            family: .MontserratSemiBold,
            size: 12,
        ),
    )
}
