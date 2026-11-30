import Foundation

struct ReadyMadeTemplateListConfig: Codable, Equatable {
    let searchMaxLength: Int

    init(
        searchMaxLength: Int,
    ) {
        self.searchMaxLength = searchMaxLength
    }
}

extension ReadyMadeTemplateListConfig {
    static let `default` = ReadyMadeTemplateListConfig(
        searchMaxLength: .max,
    )
}
