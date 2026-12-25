import Shared
import SwiftUI

struct AlgorithmsTab: View {
    @State private var query = ""
    @State private var family: Family?
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let groups = Family.entries
            .filter { family == nil || $0 == family }
            .map { item in (family: item, algorithms: app.store.algorithms.filter { $0.family == item && matches($0) }) }
            .filter { !$0.algorithms.isEmpty }
        Trail { _ in
            List {
                ForEach(groups, id: \.family) { group in
                    Section(group.family.label[speech]) { ForEach(group.algorithms, id: \.id, content: row) }
                }
            }
            .overlay {
                if groups.isEmpty { ContentUnavailableView(words.noMatch[speech], systemImage: "magnifyingglass") }
            }
            .navigationTitle(words.algorithms[speech])
            .searchable(text: $query, placement: .navigationBarDrawer(displayMode: .always), prompt: words.findAlgorithm[speech])
            .autocorrectionDisabled()
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    FilterMenu(items: Array(Family.entries), label: { $0.label[speech] }, chosen: $family)
                }
            }
        }
    }

    private func matches(_ item: Algorithm) -> Bool {
        let text = query.trimmingCharacters(in: .whitespaces)
        return text.isEmpty || item.name.en.localizedCaseInsensitiveContains(text) || item.name.bn.contains(text)
    }

    private func row(_ algorithm: Algorithm) -> some View {
        NavigationLink(value: Route.algorithm(algorithm.id)) {
            HStack(spacing: 14) {
                Tile(symbol: algorithm.family.symbol, color: algorithm.family.color)
                VStack(alignment: .leading, spacing: 2) {
                    Text(algorithm.name[speech]).font(.headline)
                    Text(algorithm.summary[speech]).font(.subheadline).foregroundStyle(.secondary)
                }
                Spacer(minLength: 0)
                Text(algorithm.cost).font(.code(.footnote)).foregroundStyle(.secondary).fixedSize()
            }
        }
    }
}

struct AlgorithmView: View {
    let algorithm: Algorithm
    @StateObject private var player: PlayerLive
    @StateObject private var hand: Live<HandStore, HandState>
    @State private var byHand = false
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String) {
        algorithm = app.algorithm(id: id)
        _player = StateObject(wrappedValue: Live(app.algorithmPlayer(id: id)))
        _hand = StateObject(wrappedValue: Live(app.hand(id: id)))
    }

    var body: some View {
        Page {
            if !algorithm.decisions.isEmpty {
                Picker(algorithm.name[speech], selection: $byHand) {
                    Text(words.watch[speech]).tag(false)
                    Text(words.doIt[speech]).tag(true)
                }
                .pickerStyle(.segmented)
                .controlSize(.large)
            }
            if byHand { HandBody(turn: hand.state) } else { PlayerBody(player: player) }
        }
        .bottomBar {
            if !byHand {
                PlayerControls(player: player)
            } else if hand.state.done {
                Outcome(right: true, title: words.byHandDone[speech], why: hand.state.frame.note) {
                    MainButton(words.again[speech]) { hand.store.restart() }
                }
            } else {
                HandButtons(turn: hand.state) { hand.store.choose(yes: $0) }
            }
        }
        .detailTitle(algorithm.name[speech], note: algorithm.cost)
        .onChange(of: byHand) { player.store.seek(index: player.state.index) }
        .sensoryFeedback(trigger: hand.state.answered) { _, _ in .success }
        .sensoryFeedback(trigger: hand.state.missed) { _, missed in missed ? .error : nil }
    }
}

struct HandBody: View {
    let turn: HandState

    var body: some View {
        Card {
            BoardView(frame: turn.frame, height: 240)
            if !turn.done {
                TikSays(tik: turn.missed ? .oops : .idle, text: turn.missed ? turn.hint : turn.question)
                if turn.missed { Text(turn.question).foregroundStyle(.secondary) }
            }
        }
    }
}

struct HandButtons: View {
    let turn: HandState
    let onChoose: (Bool) -> Void

    var body: some View {
        HStack(spacing: 12) {
            SideButton(turn.no, floating: true) { onChoose(false) }
            SideButton(turn.yes, floating: true) { onChoose(true) }
        }
    }
}
