@testable import DoglyadAI
import SwiftUI
import UIKit

struct StateAnimationProbeView: UIViewRepresentable {
    @ObservedObject private var viewModel: DStateViewModel<Int>
    private let onTransaction: (Int, Animation?) -> Void

    init(
        viewModel: DStateViewModel<Int>,
        onTransaction: @escaping (Int, Animation?) -> Void,
    ) {
        self.viewModel = viewModel
        self.onTransaction = onTransaction
    }

    func makeUIView(
        context _: Context,
    ) -> UIView {
        UIView()
    }

    func updateUIView(
        _: UIView,
        context: Context,
    ) {
        onTransaction(
            viewModel.state,
            context.transaction.animation,
        )
    }
}
