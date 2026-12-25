import Shared
import SwiftUI

final class Live<Model: Store<S>, S: AnyObject>: ObservableObject {
    let store: Model
    @Published private(set) var state: S
    private var subscription: Shared.Subscription?

    init(_ store: Model) {
        self.store = store
        state = store.state
        subscription = store.watch { [weak self] next in
            guard let self, self.state !== next else { return }
            self.state = next
        }
    }

    deinit {
        subscription?.cancel()
    }
}

typealias AppLive = Live<AppStore, AppState>

private struct SpeechKey: EnvironmentKey {
    static let defaultValue = Speech.english
}

extension EnvironmentValues {
    var speech: Speech {
        get { self[SpeechKey.self] }
        set { self[SpeechKey.self] = newValue }
    }
}

extension Txt {
    subscript(speech: Speech) -> String { of(speech: speech) }
}

let words = Words.shared
