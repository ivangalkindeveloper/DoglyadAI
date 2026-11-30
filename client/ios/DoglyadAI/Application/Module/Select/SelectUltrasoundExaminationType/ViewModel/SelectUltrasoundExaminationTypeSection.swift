import Foundation

struct SelectUltrasoundExaminationTypeSection: Identifiable {
    let id: String
    let title: LocalizedStringResource
    let items: [SelectUltrasoundExaminationTypeItem]

    init(
        id: String,
        title: LocalizedStringResource,
        types: [UltrasoundExaminationType],
    ) {
        self.id = id
        self.title = title
        items = types.map { type in
            SelectUltrasoundExaminationTypeItem(
                id: "\(id):\(type.id)",
                type: type,
            )
        }
    }
}
