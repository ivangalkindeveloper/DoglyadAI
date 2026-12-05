public import Foundation

public struct DAppVersionInterceptor: DHttpInterceptorProtocol {
    private let version: String

    public init(
        version: String,
    ) {
        self.version = version
    }

    public func adapt(
        urlRequest: URLRequest,
    ) async throws -> URLRequest {
        var request = urlRequest
        request.setValue(
            "ios",
            forHTTPHeaderField: DHttpHeader.appPlatform,
        )
        request.setValue(
            version,
            forHTTPHeaderField: DHttpHeader.appVersion,
        )
        return request
    }
}
