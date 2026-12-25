import Shared
import SwiftUI

enum Route: Hashable {
    case level
    case languages(stage: Int)
    case algorithm(String)
}

enum LessonEntry: Identifiable {
    case lesson(String)

    var id: String {
        switch self {
        case .lesson(let id): id
        }
    }
}

struct RootView: View {
    @EnvironmentObject private var app: AppLive
    @State private var path: [Route] = []
    @State private var entry: LessonEntry?

    var body: some View {
        NavigationStack(path: $path) {
            Group {
                if app.state.started {
                    HomeView(open: { path.append($0) }, start: { entry = $0 })
                } else {
                    WelcomeView { speech in
                        app.store.speak(speech: speech)
                        path.append(.level)
                    }
                }
            }
            .navigationDestination(for: Route.self, destination: screen)
        }
        .fullScreenCover(item: $entry) { entry in
            LessonView(app: app.store, entry: entry).environment(\.speech, app.state.speech)
        }
    }

    @ViewBuilder
    private func screen(_ route: Route) -> some View {
        switch route {
        case .level:
            LevelView { path.append(.languages(stage: $0)) }
        case .languages(let stage):
            LanguagesView(first: stage > 0, chosen: app.state.language) {
                if stage > 0 {
                    app.store.begin(stage: Int32(stage))
                    path = []
                } else {
                    leave()
                }
            }
        case .algorithm(let id):
            AlgorithmView(app: app.store, id: id, onBack: leave)
        }
    }

    private func leave() {
        if !path.isEmpty { path.removeLast() }
    }
}
