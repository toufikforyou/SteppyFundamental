import Shared
import SwiftUI

typealias PlayerLive = Live<PlayerStore, PlayerState>

struct PlayerBody: View {
    @ObservedObject var player: PlayerLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = player.state
        let frame = state.frame
        VStack(alignment: .leading, spacing: 16) {
            Card {
                BoardView(frame: frame)
                Text(frame.note)
                    .font(.headline)
                    .frame(maxWidth: .infinity, minHeight: 46, alignment: .topLeading)
                    .announces(state.playing ? "" : frame.note)
                Variables(variables: frame.variables)
            }
            VStack(alignment: .leading, spacing: 4) {
                if state.languages.count > 1 {
                    HStack {
                        Text(words.codeLanguage[speech]).font(.headline)
                        Spacer()
                        Picker(words.codeLanguage[speech], selection: language) {
                            ForEach(state.languages, id: \.self) { Text($0).tag($0) }
                        }
                    }
                    .padding(.leading, 4)
                }
                CodePanel(lines: state.code, marked: { state.highlighted(row: Int32($0)) })
            }
            Inputs(player: player)
        }
        .task(id: state.playing) {
            while player.state.playing, !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(700))
                if !Task.isCancelled { player.store.tick() }
            }
        }
    }

    private var language: Binding<String> {
        Binding(get: { player.state.language }, set: { player.store.show(language: $0) })
    }
}

private struct Inputs: View {
    @ObservedObject var player: PlayerLive
    @Environment(\.speech) private var speech

    var body: some View {
        let inputs = player.state.inputs.filter(\.editable)
        if !inputs.isEmpty {
            VStack(alignment: .leading, spacing: 8) {
                Text(words.yourNumbers[speech]).font(.headline).padding(.leading, 4)
                Rows(items: inputs) { _, input in
                    HStack(spacing: 14) {
                        Text(input.name).foregroundStyle(.secondary)
                        TextField(input.name, text: Binding(get: { input.value }, set: { player.store.edit(name: input.name, value: $0) }))
                            .textInputAutocapitalization(.never)
                            .autocorrectionDisabled()
                            .submitLabel(.done)
                    }
                    .font(.code())
                    .padding(.horizontal, 16)
                    .frame(minHeight: 50)
                }
                if player.state.inputError {
                    Text(words.badInput[speech]).font(.subheadline).foregroundStyle(Tint.notYet).padding(.leading, 4)
                }
            }
        }
    }
}

struct PlayerControls: View {
    @ObservedObject var player: PlayerLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = player.state
        ControlPanel {
            Scrubber(index: Int(state.index), last: Int(state.last)) { player.store.seek(index: Int32($0)) }
            HStack(spacing: 12) {
                StepButton(symbol: "backward.frame.fill", label: words.stepBack[speech]) { player.store.back() }.disabled(state.index == 0)
                MainButton(
                    (state.playing ? words.pause : state.index == state.last ? words.playAgain : words.play)[speech],
                    symbol: state.playing ? "pause.fill" : "play.fill"
                ) { player.store.toggle() }
                StepButton(symbol: "forward.frame.fill", label: words.stepForward[speech]) { player.store.next() }.disabled(state.index == state.last)
            }
        }
    }
}

struct Scrubber: View {
    let index: Int
    let last: Int
    let onSeek: (Int) -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        let place = words.outOf(count: Int32(index + 1), total: Int32(last + 1), speech: speech)
        HStack(spacing: 14) {
            Slider(value: Binding(get: { Double(index) }, set: { onSeek(Int($0.rounded())) }), in: 0...Double(max(last, 1)))
                .disabled(last == 0)
                .accessibilityLabel(words.step[speech])
                .accessibilityValue(place)
            Text(place)
                .font(.footnote.monospacedDigit())
                .foregroundStyle(.secondary)
                .fixedSize()
                .accessibilityHidden(true)
        }
    }
}
