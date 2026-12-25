import Shared
import SwiftUI

enum Route: Hashable {
    case languages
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
    @State private var entry: LessonEntry?

    var body: some View {
        Group {
            if app.state.started {
                HomeView { entry = $0 }
            } else {
                OnboardingView()
            }
        }
        .tint(Tint.accent)
        .fullScreenCover(item: $entry) { entry in
            LessonView(app: app.store, entry: entry)
                .environment(\.speech, app.state.speech)
                .tint(Tint.accent)
        }
    }
}

struct Trail<Root: View>: View {
    @ViewBuilder let root: (@escaping (Route) -> Void) -> Root
    @State private var path: [Route] = []
    @EnvironmentObject private var app: AppLive

    var body: some View {
        NavigationStack(path: $path) {
            root { path.append($0) }.navigationDestination(for: Route.self, destination: screen)
        }
    }

    @ViewBuilder
    private func screen(_ route: Route) -> some View {
        switch route {
        case .languages:
            LanguageSettingView()
        case .algorithm(let id):
            AlgorithmView(app: app.store, id: id)
        case .problem(let id):
            let problem = app.store.problem(id: id)
            if problem.linked {
                LinkedView(problem: problem, handle: app.state.handle)
            } else {
                ProblemView(app: app.store, problem: problem) { path.append($0) }
            }
        case .watch(let id):
            WatchView(app: app.store, id: id) { path.append(.code(id)) }
        case .code(let id):
            CodeView(app: app.store, id: id) { path = [] }
        }
    }
}
