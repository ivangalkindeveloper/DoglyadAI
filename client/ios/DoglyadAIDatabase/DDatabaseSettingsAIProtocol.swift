import Foundation

public protocol DDatabaseSettingsAIProtocol: AnyObject {
    func getSettingsAIData() throws -> Data?

    func setSettingsAIData(
        value: Data,
    )
}
