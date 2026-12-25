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
            NavigationStack {
                Page {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(state.prompt).font(.title2.bold()).accessibilityAddTraits(.isHeader)
                        if state.part == 0, !state.review { Text(state.idea).foregroundStyle(.secondary) }
                    }
                    .padding(.horizontal, 4)
                    exercise(state)
                }
                .id(state.part)
                .bottomBar { footer(state) }
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) {
                        Button(words.leave[speech], systemImage: "xmark") { dismiss() }.tint(.primary)
                    }
                    ToolbarItem(placement: .principal) {
                        ProgressView(value: Double(state.part + 1), total: Double(state.parts))
                            .frame(width: 200)
                            .accessibilityLabel(words.part(count: state.part + 1, total: state.parts, speech: speech))
                    }
                }
            }
            .sensoryFeedback(trigger: state.verdict) { _, now in
                now == .right ? .success : now == .wrong ? .error : nil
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
                MainButton(words.goOn[speech]) { lesson.store.next() }
            }
        } else if state.verdict == .wrong {
            Outcome(right: false, title: words.notYet[speech], why: state.why) {
                if state.review {
                    MainButton(words.goOn[speech]) { lesson.store.next() }
                } else {
                    MainButton(words.tryAgain[speech]) { lesson.store.retry() }
                }
            }
        } else if state.kind == .hand {
            if let hand = state.hand { HandButtons(turn: hand) { lesson.store.answerByHand(yes: $0) } }
        } else {
            MainButton(checkLabel(state), symbol: state.kind == .write ? "play.fill" : nil, floating: true) {
                hideKeyboard()
                lesson.store.check()
            }
            .disabled(!state.canCheck)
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
        if !state.question.isEmpty { Text(state.question).font(.headline).padding(.horizontal, 4) }
        Rows(items: state.choices) { index, choice in
            Button { onChoose(index) } label: {
                HStack(spacing: 12) {
                    Text(choice.text).font(.code()).multilineTextAlignment(.leading)
                    Spacer(minLength: 0)
                    Image(systemName: symbol(choice)).font(.title2).foregroundStyle(color(choice)).accessibilityHidden(true)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
                .frame(minHeight: 56)
                .background(choice.chosen ? color(choice).opacity(0.12) : .clear)
            }
            .buttonStyle(RowStyle())
            .allowsHitTesting(state.verdict == .none)
            .accessibilityAddTraits(choice.chosen ? .isSelected : [])
        }
        .sensoryFeedback(.selection, trigger: state.choices.firstIndex(where: \.chosen))
    }

    private func symbol(_ choice: Choice) -> String {
        if !choice.chosen { return "circle" }
        return state.verdict == .wrong ? "xmark.circle.fill" : "checkmark.circle.fill"
    }

    private func color(_ choice: Choice) -> Color {
        if !choice.chosen { return Color(.systemGray3) }
        if state.verdict == .right { return Tint.right }
        return state.verdict == .wrong ? Tint.notYet : Tint.accent
    }
}

private struct Arranging: View {
    let state: LessonState
    let store: LessonStore
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(spacing: 6) {
            ForEach(0..<Int(state.slots), id: \.self) { slot in
                let line = slot < state.placed.count ? state.placed[slot] : nil
                Button {
                    if let line { withAnimation(.snappy) { store.takeBack(id: line.id) } }
                } label: {
                    Text(colored(line?.text ?? " "))
                        .font(.code(.subheadline))
                        .multilineTextAlignment(.leading)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
                        .background(Ink.codeSlot.opacity(slot <= state.placed.count ? 1 : 0.4), in: .rect(cornerRadius: 12))
                }
                .buttonStyle(.plain)
                .disabled(line == nil)
            }
        }
        .padding(12)
        .background(Tint.code, in: .rect(cornerRadius: Space.corner))
        Text(words.tapLines[speech]).foregroundStyle(.secondary).padding(.horizontal, 4)
        VStack(alignment: .leading, spacing: 10) {
            ForEach(state.bank, id: \.id) { line in
                Button { withAnimation(.snappy) { store.place(id: line.id) } } label: {
                    Text(line.text.trimmingCharacters(in: .whitespaces))
                        .font(.code(.callout))
                        .foregroundStyle(Color.primary)
                        .multilineTextAlignment(.leading)
                        .padding(.vertical, 4)
                }
                .buttonStyle(.bordered)
                .buttonBorderShape(.roundedRectangle(radius: 12))
                .controlSize(.large)
            }
        }
        .sensoryFeedback(.impact(weight: .light), trigger: state.placed.count)
    }
}

private struct LessonOver: View {
    let state: LessonState
    let onLeave: () -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(spacing: 28) {
            StageBars(low: 0.16, rise: 0.13, colors: [Ink.stages[2]], tik: .happy, on: 4)
            VStack(spacing: 12) {
                if state.review {
                    Text(words.reviewOver[speech]).font(.largeTitle.bold())
                    Text(words.outOf(count: state.rightCount, total: state.parts, speech: speech)).font(.title3.weight(.semibold))
                    Text(words.reviewGaps[speech]).foregroundStyle(.secondary)
                } else {
                    Text(words.lessonOver(title: state.title, speech: speech)).font(.largeTitle.bold())
                    Text(state.idea).font(.title3)
                    Text(words.earned(count: Progress.companion.LESSON_STEPS, speech: speech) + " " + words.comesBack[speech]).foregroundStyle(.secondary)
                }
            }
            .multilineTextAlignment(.center)
        }
        .frame(maxWidth: Space.reading)
        .padding(.horizontal, 28)
        .padding(.vertical, 20)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Tint.background)
        .bottomBar { MainButton(words.backToPath[speech], floating: true, action: onLeave) }
        .sensoryFeedback(.success, trigger: state.finished, condition: { _, _ in true })
    }
}
