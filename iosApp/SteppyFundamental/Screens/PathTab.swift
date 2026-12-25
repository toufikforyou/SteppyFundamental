import Shared
import SwiftUI

struct PathTab: View {
    let start: (LessonEntry) -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        Trail { _ in
            List {
                first
                if !state.path.isEmpty {
                    Section { ForEach(state.path, id: \.lesson.id, content: row) } header: { stage }
                }
            }
            .navigationTitle(words.path[speech])
            .modifier(GainsUnderTitle(state: state))
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Menu {
                        SpeechPicker()
                    } label: {
                        Label(words.appLanguage[speech], systemImage: "globe")
                    }
                    .tint(.primary)
                }
            }
        }
    }

    @ViewBuilder
    private var first: some View {
        if #available(iOS 26, *) {
            Section { hero.padding(.vertical, 8) }
        } else {
            Section { hero.padding(.vertical, 8) } header: { Gains(state: app.state).textCase(nil).padding(.bottom, 4) }
        }
    }

    @ViewBuilder
    private var hero: some View {
        let state = app.state
        if let step = state.path.first(where: { $0.status == .current }) {
            VStack(alignment: .leading, spacing: 18) {
                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(state.stage.name[speech]).font(.subheadline.weight(.medium)).foregroundStyle(.secondary)
                        Text(step.lesson.title[speech]).font(.title.bold())
                        Text(step.lesson.summary[speech]).foregroundStyle(.secondary)
                    }
                    Spacer(minLength: 0)
                    TikImage(tik: .idle, width: 76)
                }
                MainButton(words.startParts(count: Int32(step.lesson.exercises.count), speech: speech)) { start(.lesson(step.lesson.id)) }
            }
        } else {
            VStack(alignment: .leading, spacing: 18) {
                TikSays(tik: state.path.isEmpty ? .idle : .happy, text: (state.path.isEmpty ? words.beingWritten : words.stageDone)[speech])
                if state.path.isEmpty {
                    stagePicker
                } else if Int(state.stage.number) < state.stages.count {
                    MainButton(words.nextStage[speech]) { app.store.showStage(number: state.stage.number + 1) }
                }
            }
        }
    }

    private var stage: some View {
        let state = app.state
        let total = state.path.count
        return VStack(alignment: .leading, spacing: 10) {
            HStack {
                stagePicker
                Spacer()
                Text(words.outOf(count: state.stageDone, total: Int32(total), speech: speech)).font(.subheadline).foregroundStyle(Color.secondary)
            }
            ProgressView(value: Double(state.stageDone), total: Double(total))
                .tint(Ink.stages[Int(state.stage.number) - 1])
                .accessibilityHidden(true)
        }
        .textCase(nil)
        .padding(.bottom, 8)
    }

    private var stagePicker: some View {
        Menu {
            Picker(words.stage[speech], selection: Binding(get: { app.state.stage.number }, set: { app.store.showStage(number: $0) })) {
                ForEach(app.state.stages, id: \.stage.number) { Text($0.stage.name[speech]).tag($0.stage.number) }
            }
        } label: {
            HStack(spacing: 6) {
                Text(app.state.stage.name[speech]).font(.title3.bold()).foregroundStyle(Color.primary)
                Image(systemName: "chevron.up.chevron.down").font(.footnote.weight(.semibold))
            }
        }
    }

    private func row(_ step: PathStep) -> some View {
        Button { start(.lesson(step.lesson.id)) } label: {
            HStack(spacing: 14) {
                Image(systemName: symbol(step.status)).font(.title2).foregroundStyle(color(step.status)).accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    Text(step.lesson.title[speech]).font(.headline).foregroundStyle(Color.primary)
                    Text(step.lesson.summary[speech]).font(.subheadline).foregroundStyle(Color.secondary)
                }
            }
        }
        .accessibilityValue(step.status == .done ? words.done[speech] : "")
    }

    private func symbol(_ status: StepStatus) -> String {
        if status == .done { return "checkmark.circle.fill" }
        return status == .current ? "play.circle.fill" : "circle"
    }

    private func color(_ status: StepStatus) -> Color {
        if status == .done { return Tint.right }
        return status == .current ? Tint.accent : Color(.systemGray3)
    }
}

private struct Gains: View {
    let state: AppState
    @Environment(\.speech) private var speech

    var body: some View {
        HStack(spacing: 16) {
            gain(words.days(count: state.streak, speech: speech), symbol: "flame.fill", color: .orange)
            gain(words.steps(count: state.steps, speech: speech), symbol: "stairs", color: Tint.accent)
        }
        .font(.subheadline.weight(.medium))
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func gain(_ text: String, symbol: String, color: Color) -> some View {
        HStack(spacing: 5) {
            Image(systemName: symbol).foregroundStyle(color).accessibilityHidden(true)
            Text(text).foregroundStyle(Color.secondary)
        }
    }
}

private struct GainsUnderTitle: ViewModifier {
    let state: AppState
    @Environment(\.speech) private var speech

    func body(content: Content) -> some View {
        if #available(iOS 26, *) {
            content
                .navigationSubtitle(words.days(count: state.streak, speech: speech) + ", " + words.steps(count: state.steps, speech: speech))
                .toolbar { ToolbarItem(placement: .largeSubtitle) { Gains(state: state).padding(.top, 2) } }
        } else {
            content
        }
    }
}
