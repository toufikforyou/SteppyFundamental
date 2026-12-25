import Shared
import SwiftUI

@main
struct SteppyFundamentalApp: App {
    @StateObject private var app = Live<AppStore, AppState>(AppStore(platform: IosPlatform()))
    @Environment(\.scenePhase) private var phase

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(app)
                .environment(\.speech, app.state.speech)
                .onChange(of: phase) { _, now in
                    if now == .active { app.store.refresh() }
                }
        }
    }
}
