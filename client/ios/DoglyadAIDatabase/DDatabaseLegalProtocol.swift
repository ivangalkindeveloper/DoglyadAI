import Foundation

public protocol DDatabaseLegalProtocol: AnyObject {
    func getAcceptedLegalDocumentDate() throws -> Date?

    func getLegalAcceptedAt() throws -> Date?

    func setAcceptedLegal(
        documentDate: Date,
        acceptedAt: Date,
    )
}
