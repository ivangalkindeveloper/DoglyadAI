import DoglyadAIDatabase
import Foundation

final class SharedRepository: SharedRepositoryProtocol {
    private let database: DDatabaseProtocol

    init(
        database: DDatabaseProtocol,
    ) {
        self.database = database
    }

    func isOnBoardingCompleted() async throws -> Bool {
        try database.getOnBoardingCompleted()
    }

    func setOnBoardingCompleted(
        isCompleted: Bool,
    ) async throws {
        database.setOnBoardingCompleted(
            isCompleted: isCompleted,
        )
    }

    func getAcceptedLegalDocumentDate() async throws -> Date? {
        try database.getAcceptedLegalDocumentDate()
    }

    func getLegalAcceptedAt() async throws -> Date? {
        try database.getLegalAcceptedAt()
    }

    func acceptLegal(
        documentDate: Date,
    ) async throws {
        database.setAcceptedLegal(
            documentDate: documentDate,
            acceptedAt: Date(),
        )
    }
}
