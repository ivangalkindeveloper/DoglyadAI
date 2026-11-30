import Combine
import DoglyadAINetwork
import Handler
import SwiftUI

@MainActor
class DStateViewModel<State>: Handler<DHttpApiError, DHttpConnectionError>, ObservableObject {
    @Published private(set) var state: State

    init(
        state: State,
    ) {
        self.state = state
        super.init()
    }

    final func emit(
        newState: State,
        animation: Animation? = .easeInOut(
            duration: 0.35,
        ),
    ) {
        if let currentState = state as? any Equatable,
           currentState.isEqual(
               to: newState,
           )
        {
            return
        }

        animate(
            animation: animation,
        ) {
            state = newState

            objectWillChange.send()
        }
    }

    final func animate(
        animation: Animation? = .easeInOut(
            duration: 0.35,
        ),
        updates: () -> Void,
    ) {
        withAnimation(
            animation,
            updates,
        )
    }
}
