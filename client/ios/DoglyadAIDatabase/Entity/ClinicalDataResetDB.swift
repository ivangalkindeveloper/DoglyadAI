import Foundation
import SwiftData

@Model
final class ClinicalDataResetDB {
    var id: UUID

    init(
        id: UUID,
    ) {
        self.id = id
    }
}
