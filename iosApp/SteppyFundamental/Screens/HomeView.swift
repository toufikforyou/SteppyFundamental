import Shared
import SwiftUI

private enum Place: Hashable {
    case path, algorithms, solve, review, me
}

struct HomeView: View {
    let start: (LessonEntry) -> Void
    @State private var place = Place.path
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        TabView(selection: $place) {
            Tab(words.path[speech], systemImage: "stairs", value: .path) { PathTab(start: start) }
            Tab(words.algorithms[speech], systemImage: "chart.bar.fill", value: .algorithms) { AlgorithmsTab() }
            Tab(words.solve[speech], systemImage: "puzzlepiece.fill", value: .solve) { SolveTab() }
            Tab(words.review[speech], systemImage: "clock.arrow.circlepath", value: .review) { ReviewTab(start: start) }
                .badge(app.state.due.count)
            Tab(words.me[speech], systemImage: "person.fill", value: .me) { MeTab() }
        }
    }
}

struct SpeechPicker: View {
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        Picker(words.appLanguage[speech], selection: Binding(get: { app.state.speech }, set: { app.store.speak(speech: $0) })) {
            Text("English").tag(Speech.english)
            Text("বাংলা").tag(Speech.bangla)
        }
    }
}
