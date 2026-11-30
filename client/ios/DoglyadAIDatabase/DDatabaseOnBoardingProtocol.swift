import Foundation

public protocol DDatabaseOnBoardingProtocol: AnyObject {
    func getOnBoardingCompleted() throws -> Bool

    func setOnBoardingCompleted(
        isCompleted: Bool,
    )
}
