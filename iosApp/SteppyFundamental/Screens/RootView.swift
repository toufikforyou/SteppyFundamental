import Shared
import SwiftUI

enum Route: Hashable {
    case algorithm(String)
}

struct RootView: View {
    @EnvironmentObject private var app: AppLive
    @State private var path: [Route] = []

    var body: some View {
        NavigationStack(path: $path) {
            HomeView(open: { path.append($0) })
                .navigationDestination(for: Route.self, destination: screen)
        }
    }

    @ViewBuilder
    private func screen(_ route: Route) -> some View {
        switch route {
        case .algorithm(let id):
            AlgorithmView(app: app.store, id: id, onBack: leave)
        }
    }

    private func leave() {
        if !path.isEmpty { path.removeLast() }
    }
}
