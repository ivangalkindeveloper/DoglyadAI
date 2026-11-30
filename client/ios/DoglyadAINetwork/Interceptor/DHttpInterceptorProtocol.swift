public import Foundation

public protocol DHttpInterceptorProtocol: Sendable {
    func adapt(
        urlRequest: URLRequest,
    ) async throws -> URLRequest
}
