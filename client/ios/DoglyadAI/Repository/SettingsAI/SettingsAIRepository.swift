import DoglyadAIDatabase
import Foundation

final class SettingsAIRepository: SettingsAIRepositoryProtocol {
    private let database: any DDatabaseSettingsAIProtocol

    init(
        database: any DDatabaseSettingsAIProtocol,
    ) {
        self.database = database
    }

    func getSettings() async throws -> SettingsAI? {
        guard let data = try database.getSettingsAIData() else {
            return nil
        }
        return try SettingsAI.fromDB(
            db: JSONDecoder().decode(
                SettingsAIDB.self,
                from: data,
            ),
        )
    }

    func saveSettings(
        settings: SettingsAI,
    ) async throws {
        let data = try JSONEncoder().encode(
            settings.toDB(),
        )
        database.setSettingsAIData(
            value: data,
        )
    }
}
