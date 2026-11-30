@MainActor
public enum DCameraControllerFactory {
    #if targetEnvironment(
        simulator,
    )
    public typealias Controller = DSimulatorCameraController
    #else
    public typealias Controller = DDeviceCameraController
    #endif

    public static func make() -> Controller {
        Controller()
    }
}
