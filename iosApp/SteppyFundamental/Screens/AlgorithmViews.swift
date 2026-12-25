import Shared
import SwiftUI

struct AlgorithmsTab: View {
    let open: (Route) -> Void
    @State private var query = ""
    @State private var family: Family?
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let text = query.trimmingCharacters(in: .whitespaces)
        let found = app.store.algorithms.filter { item in
            (family == nil || item.family == family) && (text.isEmpty || item.name.en.localizedCaseInsensitiveContains(text) || item.name.bn.contains(text))
        }
        Screen(spacing: 0) {
            VStack(alignment: .leading, spacing: 12) {
                Title(words.algorithms[speech], size: 34).padding(.horizontal, Space.edge).padding(.top, 16)
                SearchBox(text: $query, hint: words.findAlgorithm[speech]).padding(.horizontal, Space.edge)
                Chips(items: [nil] + Family.entries.map(Optional.some), chosen: family, label: { ($0?.label ?? words.all)[speech] }, onPick: { family = $0 })
                    .padding(.bottom, 8)
            }
        } content: {
            ForEach(found, id: \.id, content: row)
            if found.isEmpty { Copy(words.noMatch[speech], color: Tint.quiet).padding(.vertical, 24) }
        } footer: {
            EmptyView()
        }
    }

    @ViewBuilder
    private func row(_ algorithm: Algorithm) -> some View {
        Button { open(.algorithm(algorithm.id)) } label: {
            HStack(spacing: 14) {
                Glyph(icon: Icon.companion.of(family: algorithm.family), tint: Ink.dark)
                    .frame(width: 44, height: 44)
                    .background(Ink.stages[algorithm.family == .structure ? 1 : 2])
                VStack(alignment: .leading, spacing: 0) {
                    Copy(algorithm.name[speech], size: 18, weight: .bold)
                    Copy(algorithm.summary[speech], size: 15, color: Tint.quiet)
                }
                .multilineTextAlignment(.leading)
                Spacer(minLength: 0)
                Mono(algorithm.cost, size: 13).fixedSize()
            }
            .padding(.vertical, 10)
            .frame(minHeight: 72)
        }
        .buttonStyle(PressStyle())
        Rule()
    }
}

struct AlgorithmView: View {
    let algorithm: Algorithm
    let onBack: () -> Void
    @StateObject private var player: PlayerLive
    @StateObject private var hand: Live<HandStore, HandState>
    @State private var byHand = false
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String, onBack: @escaping () -> Void) {
        algorithm = app.algorithm(id: id)
        self.onBack = onBack
        _player = StateObject(wrappedValue: Live(app.algorithmPlayer(id: id)))
        _hand = StateObject(wrappedValue: Live(app.hand(id: id)))
    }

    var body: some View {
        if byHand {
            Screen {
                header
            } content: {
                HandBody(turn: hand.state).padding(.top, 16)
            } footer: {
                if hand.state.done {
                    Outcome(right: true, title: words.byHandDone[speech], why: hand.state.frame.note) {
                        BigButton(words.again[speech]) { hand.store.restart() }
                    }
                } else {
                    HandButtons(turn: hand.state) { hand.store.choose(yes: $0) }
                }
            }
        } else {
            Screen {
                header
            } content: {
                PlayerBody(player: player).padding(.top, 16)
            } footer: {
                Foot { PlayerControls(player: player) }
            }
        }
    }

    private var header: some View {
        VStack(spacing: 0) {
            TopBar(title: algorithm.name[speech], note: algorithm.cost, onBack: onBack)
            if !algorithm.decisions.isEmpty {
                HStack(spacing: 0) {
                    mode(words.watch, value: false)
                    mode(words.doIt, value: true)
                }
                .clipShape(SteppedShape())
                .padding(.horizontal, Space.edge)
            }
        }
    }

    private func mode(_ label: Txt, value: Bool) -> some View {
        let on = byHand == value
        return Button {
            player.store.seek(index: player.state.index)
            byHand = value
        } label: {
            Copy(label[speech], weight: .bold, color: on ? Tint.onSelected : Tint.text)
                .frame(maxWidth: .infinity, minHeight: 48)
                .background(on ? Tint.selected : Tint.surface)
        }
        .buttonStyle(PressStyle())
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

struct HandBody: View {
    let turn: HandState

    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            BoardView(frame: turn.frame, height: 240)
            if !turn.done { TikSays(tik: turn.missed ? .oops : .idle, text: turn.missed ? turn.hint : turn.question) }
        }
    }
}

struct HandButtons: View {
    let turn: HandState
    let onChoose: (Bool) -> Void

    var body: some View {
        Foot {
            if turn.missed { Copy(turn.question, weight: .semibold) }
            HStack(spacing: 12) {
                BigButton(turn.no, look: .strong, height: 64) { onChoose(false) }
                BigButton(turn.yes, look: .strong, height: 64) { onChoose(true) }
            }
        }
    }
}
