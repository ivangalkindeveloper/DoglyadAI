import SwiftUI

public extension Font {
    static func custom(
        family: DFontFamily,
        size: CGFloat,
    ) -> Font {
        Font.custom(
            family.rawValue,
            fixedSize: size,
        )
    }
}
