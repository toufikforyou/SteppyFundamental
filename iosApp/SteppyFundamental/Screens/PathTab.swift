import Shared
import SwiftUI

private let slabWidth: CGFloat = 208

struct PathTab: View {
    let start: (LessonEntry) -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        VStack(spacing: 0) {
            VStack(spacing: 0) {
                HStack(spacing: 20) {
                    Copy(words.days(count: state.streak, speech: speech), weight: .bold)
                    Copy(words.steps(count: state.steps, speech: speech), weight: .bold, color: Tint.quiet)
                    Spacer()
                    LinkButton(speech == .bangla ? "English" : "বাংলা") {
                        app.store.speak(speech: speech == .bangla ? .english : .bangla)
                    }
                }
                banner
            }
            .padding(.horizontal, Space.edge)
            .frame(maxWidth: Space.reading)
            ScrollViewReader { reader in
                ScrollView {
                    VStack(alignment: .leading, spacing: 12) {
                        if state.path.isEmpty {
                            note(words.beingWritten, .idle)
                        } else if state.path.allSatisfy({ $0.status == .done }) {
                            note(words.stageDone, .happy)
                            if Int(state.stage.number) < state.stages.count {
                                BigButton(words.nextStage[speech]) { app.store.showStage(number: state.stage.number + 1) }
                            }
                        }
                        Stairs(path: state.path, start: start)
                    }
                    .padding(.horizontal, Space.edge)
                    .padding(.vertical, 16)
                    .frame(maxWidth: Space.reading)
                    .frame(maxWidth: .infinity)
                }
                .onAppear { show(reader) }
                .onChange(of: state.stage.number) { show(reader) }
                .onChange(of: state.stageDone) { show(reader) }
            }
        }
    }

    private func show(_ reader: ScrollViewProxy) {
        guard let current = app.state.path.first(where: { $0.status == .current }) else { return }
        reader.scrollTo(current.lesson.id, anchor: .bottom)
    }

    private func note(_ text: Txt, _ tik: Tik) -> some View {
        HStack(spacing: 16) {
            TikImage(tik: tik, width: 96)
            Copy(text[speech], size: 19, weight: .semibold)
        }
        .padding(.vertical, 16)
    }

    private var banner: some View {
        let state = app.state
        let number = Int(state.stage.number)
        let total = state.path.count
        return VStack(spacing: 0) {
            HStack(spacing: 0) {
                IconButton(icon: .previous, label: words.previousStage[speech], tint: number > 1 ? Ink.paper : Ink.codeSlot) {
                    app.store.showStage(number: Int32(number - 1))
                }
                .disabled(number == 1)
                VStack(alignment: .leading, spacing: 2) {
                    Title(state.stage.name[speech], size: 21, color: Ink.paper)
                    if total > 0 {
                        Copy(words.outOf(count: state.stageDone, total: Int32(total), speech: speech), size: 15, weight: .semibold, color: Ink.bannerQuiet)
                    }
                }
                Spacer(minLength: 0)
                IconButton(icon: .next, label: words.nextStage[speech], tint: number < state.stages.count ? Ink.paper : Ink.codeSlot) {
                    app.store.showStage(number: Int32(number + 1))
                }
                .disabled(number == state.stages.count)
            }
            HStack(spacing: 3) {
                ForEach(0..<max(total, 1), id: \.self) { index in
                    Rectangle().fill(index < Int(state.stageDone) ? Ink.stages[number - 1] : Ink.codeLine).frame(height: 10)
                }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 4)
            .accessibilityHidden(true)
        }
        .padding(.horizontal, 6)
        .padding(.vertical, 8)
        .background(Tint.banner)
        .clipShape(SteppedShape())
    }
}

private struct Stairs: View {
    let path: [PathStep]
    let start: (LessonEntry) -> Void
    @State private var room: CGFloat = 342
    @Environment(\.speech) private var speech

    var body: some View {
        let rise = path.count > 1 ? (room - slabWidth) / CGFloat(path.count - 1) : 0
        let current = path.firstIndex { $0.status == .current }
        VStack(alignment: .leading, spacing: 12) {
            ForEach(Array(path.enumerated().reversed()), id: \.element.lesson.id) { index, step in
                let left = rise * CGFloat(index)
                if index == current {
                    if index == path.count - 1 { tik(onRight: true).frame(height: 46) }
                    card(step).id(step.lesson.id)
                } else {
                    slab(step)
                        .padding(.leading, left)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .overlay(alignment: .bottom) {
                            if let current, index == current + 1 { tik(onRight: left <= (room - slabWidth) / 2 + 1) }
                        }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .onGeometryChange(for: CGFloat.self) { $0.size.width } action: { room = $0 }
    }

    private func tik(onRight: Bool) -> some View {
        TikImage(tik: .idle, width: 72)
            .frame(maxWidth: .infinity, alignment: onRight ? .trailing : .leading)
            .offset(y: 12)
            .allowsHitTesting(false)
    }

    private func slab(_ step: PathStep) -> some View {
        let done = step.status == .done
        let front = done ? Tint.doneText : Tint.aheadText
        return Button { start(.lesson(step.lesson.id)) } label: {
            HStack {
                Copy(step.lesson.title[speech], weight: .bold, color: front)
                Spacer(minLength: 0)
                if done { Glyph(icon: .tick, tint: front, weight: 3.4) }
            }
            .padding(.horizontal, 16)
            .padding(.top, 14)
            .padding(.bottom, 6)
            .frame(width: slabWidth)
            .frame(minHeight: 58)
            .background(alignment: .top) { (done ? Tint.doneTop : Tint.aheadTop).frame(height: 8) }
        }
        .buttonStyle(SteppedStyle(color: done ? Tint.done : Tint.ahead))
    }

    private func card(_ step: PathStep) -> some View {
        ActionCard {
            Title(step.lesson.title[speech], size: 30, color: Ink.dark)
            Copy(step.lesson.summary[speech], color: Ink.dark).padding(.top, 4).padding(.bottom, 18)
            BigButton(words.startParts(count: Int32(step.lesson.exercises.count), speech: speech), look: .ink) { start(.lesson(step.lesson.id)) }
        }
    }
}
