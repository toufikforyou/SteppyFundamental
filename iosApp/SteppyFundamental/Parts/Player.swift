import Shared
import SwiftUI

typealias PlayerLive = Live<PlayerStore, PlayerState>

struct PlayerBody: View {
    @ObservedObject var player: PlayerLive

    var body: some View {
        let state = player.state
        let frame = state.frame
        VStack(alignment: .leading, spacing: 12) {
            BoardView(frame: frame)
            Copy(frame.note, size: 18, weight: .semibold)
                .frame(maxWidth: .infinity, minHeight: 48, alignment: .topLeading)
                .announces(state.playing ? "" : frame.note)
            Variables(variables: frame.variables)
            if state.languages.count > 1 {
                Chips(items: state.languages, chosen: state.language, edge: 0, label: { $0 }, onPick: { player.store.show(language: $0) })
            }
            CodePanel(lines: state.code, marked: { state.highlighted(row: Int32($0)) })
            Inputs(player: player)
        }
        .task(id: state.playing) {
            while player.state.playing, !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(700))
                if !Task.isCancelled { player.store.tick() }
            }
        }
    }
}

private struct Inputs: View {
    @ObservedObject var player: PlayerLive
    @Environment(\.speech) private var speech

    var body: some View {
        let inputs = player.state.inputs.filter(\.editable)
        if !inputs.isEmpty {
            VStack(alignment: .leading, spacing: 8) {
                Copy(words.yourNumbers[speech], weight: .bold)
                ForEach(inputs, id: \.name) { input in
                    HStack(spacing: 12) {
                        Mono(input.name, color: Tint.quiet)
                        SearchBox(text: Binding(get: { input.value }, set: { player.store.edit(name: input.name, value: $0) }), hint: input.name, code: true)
                    }
                }
                if player.state.inputError {
                    Copy(words.badInput[speech], size: 16, weight: .semibold, color: Tint.notYet)
                }
            }
            .padding(.top, 8)
        }
    }
}

struct PlayerControls: View {
    @ObservedObject var player: PlayerLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = player.state
        Scrubber(index: Int(state.index), last: Int(state.last)) { player.store.seek(index: Int32($0)) }
        HStack(spacing: 10) {
            StepButton(icon: .stepBack, label: words.stepBack[speech]) { player.store.back() }.disabled(state.index == 0)
            BigButton((state.playing ? words.pause : state.index == state.last ? words.playAgain : words.play)[speech]) { player.store.toggle() }
            StepButton(icon: .stepForward, label: words.stepForward[speech]) { player.store.next() }.disabled(state.index == state.last)
        }
    }
}

struct Scrubber: View {
    let index: Int
    let last: Int
    let onSeek: (Int) -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        HStack(spacing: 12) {
            GeometryReader { area in
                let thumb: CGFloat = 20
                let at = (area.size.width - thumb) * (last == 0 ? 0 : CGFloat(index) / CGFloat(last))
                ZStack(alignment: .leading) {
                    Tint.raised.frame(height: 8)
                    Tint.selected.frame(width: at + thumb / 2, height: 8)
                    Tint.selected.frame(width: thumb, height: 26).offset(x: at)
                }
                .frame(maxHeight: .infinity)
                .contentShape(Rectangle())
                .gesture(DragGesture(minimumDistance: 0).onChanged { onSeek(Int((($0.location.x / area.size.width) * CGFloat(last)).rounded())) })
            }
            .frame(height: 44)
            Copy(words.outOf(count: Int32(index + 1), total: Int32(last + 1), speech: speech), size: 15, weight: .semibold, color: Tint.quiet)
                .fixedSize()
        }
        .accessibilityElement()
        .accessibilityLabel(words.step[speech])
        .accessibilityValue(words.outOf(count: Int32(index + 1), total: Int32(last + 1), speech: speech))
        .accessibilityAdjustableAction { direction in
            onSeek(direction == .increment ? index + 1 : index - 1)
        }
    }
}
