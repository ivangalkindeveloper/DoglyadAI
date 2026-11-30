import Foundation

public protocol DDatabaseUltrasoundExaminationTypeProtocol: AnyObject {
    func getSelectedUltrasoundExaminationTypeId() throws -> String?

    func setSelectedUltrasoundExaminationTypeId(
        value: String,
    )

    func getRecentUltrasoundExaminationTypeIds() throws -> [String]

    func setRecentUltrasoundExaminationTypeIds(
        values: [String],
    )
}
