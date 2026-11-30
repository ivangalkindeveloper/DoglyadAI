import Network

protocol ConnectionManagerProtocol: AnyObject {
    func start()

    var isConnected: Bool {
        get
    }

    func stop()
}
