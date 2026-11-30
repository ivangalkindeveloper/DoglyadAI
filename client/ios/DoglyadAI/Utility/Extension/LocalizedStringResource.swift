import Foundation

extension LocalizedStringResource {
    static func forExaminationTypeById(
        types: [String: UltrasoundExaminationType],
        id: String,
    ) -> LocalizedStringResource {
        types[
            id,
        ]?.localizedTitle ?? LocalizedStringResource(
            "",
        )
    }
}
