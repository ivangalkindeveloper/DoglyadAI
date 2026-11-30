protocol SettingsAIRepositoryProtocol: AnyObject {
    func getSettings() async throws -> SettingsAI?

    func saveSettings(
        settings: SettingsAI,
    ) async throws
}
