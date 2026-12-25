import Shared
import SwiftUI

struct LessonView: View {
    @StateObject private var lesson: Live<LessonStore, LessonState>
    @Environment(\.speech) private var speech
    @Environment(\.dismiss) private var dismiss

    init(app: AppStore, entry: LessonEntry) {
        _lesson = StateObject(wrappedValue: Live({
            switch entry {
            case .lesson(let id): app.lesson(id: id)
            case .review: app.review()
            }
        }()))
    }

    var body: some View {
        let state = lesson.state
        if state.finished {
            LessonOver(state: state) { dismiss() }
        } else {
            Screen {
                PartsBar(part: Int(state.part), parts: Int(state.parts)) { dismiss() }
            } content: {
                Title(state.prompt).padding(.top, 12)
                if state.part == 0, !state.review { Copy(state.idea, color: Tint.quiet) }
                exercise(state)
            } footer: {
                footer(state)
            }
        }
    }

    @ViewBuilder
    private func exercise(_ state: LessonState) -> some View {
        if state.kind == .hand {
            if let hand = state.hand { HandBody(turn: hand) }
        } else if state.kind == .arrange {
            Arranging(state: state, store: lesson.store)
        } else if state.kind == .write {
            CodeEditor(source: state.source) { lesson.store.edit(source: $0) }
            Tests(tests: state.tests, issue: state.error)
        } else {
            Questions(state: state) { lesson.store.choose(index: Int32($0)) }
        }
    }

    @ViewBuilder
    private func footer(_ state: LessonState) -> some View {
        if state.verdict == .right {
            Outcome(right: true, title: words.right[speech], why: state.why.isEmpty ? state.hand?.frame.note ?? "" : state.why) {
                BigButton(words.goOn[speech]) { lesson.store.next() }
            }
        } else if state.verdict == .wrong {
            Outcome(right: false, title: words.notYet[speech], why: state.why) {
                if state.review {
                    BigButton(words.goOn[speech], look: .strong) { lesson.store.next() }
                } else {
                    BigButton(words.tryAgain[speech], look: .strong) { lesson.store.retry() }
                }
            }
        } else if state.kind == .hand {
            if let hand = state.hand { HandButtons(turn: hand) { lesson.store.answerByHand(yes: $0) } }
        } else {
            Foot {
                BigButton(checkLabel(state)) {
                    hideKeyboard()
                    lesson.store.check()
                }
                .disabled(!state.canCheck)
            }
        }
    }

    private func checkLabel(_ state: LessonState) -> String {
        if state.kind == .write { return words.run[speech] }
        if state.canCheck { return words.check[speech] }
        if state.kind == .arrange { return words.linesToGo(count: state.slots - Int32(state.placed.count), speech: speech) }
        return words.pickAnswer[speech]
    }
}

func hideKeyboard() {
    UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
}

private struct Questions: View {
    let state: LessonState
    let onChoose: (Int) -> Void

    var body: some View {
        CodePanel(lines: state.code, marked: { $0 + 1 == Int(state.line) })
        if !state.question.isEmpty { Copy(state.question, size: 19, weight: .bold) }
        VStack(spacing: 10) {
            ForEach(Array(state.choices.enumerated()), id: \.offset) { index, choice in
                Button { onChoose(index) } label: {
                    Mono(choice.text, size: 17, color: choice.chosen ? Tint.onSelected : Tint.text)
                        .multilineTextAlignment(.leading)
                        .padding(.horizontal, 18)
                        .padding(.vertical, 14)
                        .frame(maxWidth: .infinity, minHeight: 58, alignment: .leading)
                }
                .buttonStyle(SteppedStyle(color: back(choice)))
                .allowsHitTesting(state.verdict == .none)
                .accessibilityAddTraits(choice.chosen ? .isSelected : [])
            }
        }
    }

    private func back(_ choice: Choice) -> Color {
        if !choice.chosen { return Tint.surface }
        if state.verdict == .right { return Tint.right }
        return state.verdict == .wrong ? Tint.notYet : Tint.selected
    }
}

private struct Arranging: View {
    let state: LessonState
    let store: LessonStore
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(spacing: 4) {
            ForEach(0..<Int(state.slots), id: \.self) { slot in
                let line = slot < state.placed.count ? state.placed[slot] : nil
                Button {
                    if let line { store.takeBack(id: line.id) }
                } label: {
                    SwiftUI.Text(colored(line?.text ?? " "))
                        .font(.mono(14, .regular))
                        .multilineTextAlignment(.leading)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 8)
                        .frame(maxWidth: .infinity, minHeight: 46, alignment: .leading)
                        .background(Ink.codeSlot.opacity(slot <= state.placed.count ? 1 : 0.4))
                }
                .buttonStyle(PressStyle())
                .disabled(line == nil)
            }
        }
        .padding(12)
        .background(Tint.code)
        .clipShape(SteppedShape())
        Copy(words.tapLines[speech], color: Tint.quiet)
        VStack(alignment: .leading, spacing: 10) {
            ForEach(state.bank, id: \.id) { line in
                Button { store.place(id: line.id) } label: {
                    Mono(line.text.trimmingCharacters(in: .whitespaces), size: 15)
                        .multilineTextAlignment(.leading)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 12)
                        .frame(minHeight: 50)
                }
                .buttonStyle(SteppedStyle(color: Tint.surface))
            }
        }
    }
}

private struct LessonOver: View {
    let state: LessonState
    let onLeave: () -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            StageBars(low: 0.16, rise: 0.13, colors: [Ink.stages[2]], tik: .happy, on: 4)
            VStack(alignment: .leading, spacing: 14) {
                if state.review {
                    Title(words.reviewOver[speech], size: 38, color: Ink.paper)
                    Copy(words.outOf(count: state.rightCount, total: state.parts, speech: speech), size: 20, weight: .bold, color: Ink.paper)
                    Copy(words.reviewGaps[speech], size: 18, color: Ink.bannerQuiet)
                } else {
                    Title(words.lessonOver(title: state.title, speech: speech), size: 38, color: Ink.paper)
                    Copy(state.idea, size: 18, color: Ink.bannerQuiet)
                    Copy(words.earned(count: Progress.companion.LESSON_STEPS, speech: speech) + " " + words.comesBack[speech], size: 18, weight: .bold, color: Ink.paper)
                }
            }
            .padding(.horizontal, Space.edge)
            .padding(.vertical, 28)
            BigButton(words.backToPath[speech], action: onLeave)
                .padding(.horizontal, Space.edge)
                .padding(.bottom, 16)
        }
        .background(Ink.dark.ignoresSafeArea())
        .environment(\.colorScheme, .dark)
        .statusBarHidden()
    }
}
