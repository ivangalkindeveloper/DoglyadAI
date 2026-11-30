import DoglyadAIDatabase
import Foundation

@MainActor
final class LocalResetTestDatabase {
    private let suiteName: String
    let defaults: UserDefaults
    let database: DDatabase

    init() throws {
        let name = "doglyad.local-reset.tests.\(UUID())"
        let values = UserDefaults(
            suiteName: name,
        )!
        suiteName = name
        defaults = values
        database = try DDatabase(
            defaults: values,
            isStoredInMemoryOnly: true,
        )
        database.setOnBoardingCompleted(
            isCompleted: true,
        )
    }

    func removeDefaults() {
        defaults.removePersistentDomain(
            forName: suiteName,
        )
    }
}
