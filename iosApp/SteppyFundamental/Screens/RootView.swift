import Shared
import SwiftUI

enum Route: Hashable {
    case level
    case languages(stage: Int)
    case algorithm(String)
    case problem(String)
    case watch(String)
    case code(String)
}

enum LessonEntry: Identifiable {
    case lesson(String)
    case review

    var id: String {
        switch self {
        case .lesson(let id): id
        case .review: "review"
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
        case .problem(let id):
            let problem = app.store.problem(id: id)
            if problem.linked {
                LinkedView(problem: problem, handle: app.state.handle, onBack: leave)
            } else {
                ProblemView(app: app.store, problem: problem, open: { path.append($0) }, onBack: leave)
            }
        case .watch(let id):
            WatchView(app: app.store, id: id, onCode: { path.append(.code(id)) }, onBack: leave)
        case .code(let id):
            CodeView(app: app.store, id: id, onDone: { path = [] }, onBack: leave)
        }
    }

    private func leave() {
        if !path.isEmpty { path.removeLast() }
    }
}
