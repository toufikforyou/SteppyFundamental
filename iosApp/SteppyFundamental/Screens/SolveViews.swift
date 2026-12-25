import Shared
import SwiftUI

struct SolveTab: View {
    @State private var source: Source?
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        Trail { open in
            List {
                Section { hero(open).padding(.vertical, 8) }
                ForEach(Source.entries.filter { source == nil || $0 == source }, id: \.self) { place in
                    Section(place.label) {
                        ForEach(app.store.problems.filter { $0.source == place }, id: \.id, content: row)
                    }
                }
            }
            .navigationTitle(words.solve[speech])
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    FilterMenu(items: Array(Source.entries), label: \.label, chosen: $source)
                }
            }
        }
    }

    private func hero(_ open: @escaping (Route) -> Void) -> some View {
        let own = app.store.problems.filter { !$0.linked }
        let solved = own.filter { app.state.solved.contains($0.id) }.count
        return VStack(alignment: .leading, spacing: 16) {
            HStack(alignment: .firstTextBaseline) {
                Text(words.ownProblems[speech]).font(.title3.bold())
                Spacer(minLength: 8)
                Text(words.outOf(count: Int32(solved), total: Int32(own.count), speech: speech)).font(.subheadline).foregroundStyle(.secondary)
            }
            ProgressView(value: Double(solved), total: Double(own.count)).accessibilityHidden(true)
            if let next = own.first(where: { !app.state.solved.contains($0.id) }) {
                MainButton(words.nextProblem(name: next.name[speech], speech: speech)) { open(.problem(next.id)) }
            } else {
                Label(words.allSolved[speech], systemImage: "checkmark.circle.fill").font(.headline).foregroundStyle(Tint.right)
            }
        }
    }

    private func row(_ problem: Problem) -> some View {
        NavigationLink(value: Route.problem(problem.id)) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(problem.name[speech]).font(.headline)
                    Text("\(problem.topic[speech]), \(problem.level[speech])").font(.subheadline).foregroundStyle(.secondary)
                }
                Spacer(minLength: 8)
                if app.state.solved.contains(problem.id) {
                    Image(systemName: "checkmark.circle.fill").font(.title3).foregroundStyle(Tint.right).accessibilityLabel(words.solved[speech])
                }
            }
        }
    }
}

struct ProblemView: View {
    let app: AppStore
    let problem: Problem
    let open: (Route) -> Void
    @State private var hint = false
    @Environment(\.speech) private var speech

    var body: some View {
        List {
            Section { Text(problem.statement[speech]) }
            if problem.window > 0 {
                Section { WindowTry(app: app, id: problem.id).padding(.vertical, 6) }
            } else {
                Section(words.example[speech]) { ForEach(Array(problem.cases.prefix(2).enumerated()), id: \.offset) { _, item in example(item) } }
            }
            Section {
                DisclosureGroup(words.hint[speech], isExpanded: $hint) { Text(problem.hint[speech]) }
            }
        }
        .bottomBar {
            HStack(spacing: 12) {
                SideButton(words.watchIdea[speech], floating: true) { open(.watch(problem.id)) }
                MainButton(words.writeCode[speech], floating: true) { open(.code(problem.id)) }
            }
        }
        .detailTitle(problem.name[speech], note: problem.level[speech])
    }

    private func example(_ item: Case) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(item.args).font(.code(.subheadline))
            HStack(alignment: .firstTextBaseline, spacing: 8) {
                Text(words.gives[speech]).font(.subheadline).foregroundStyle(.secondary)
                Text(item.answer).font(.code().weight(.semibold))
            }
        }
        .accessibilityElement(children: .combine)
    }
}

private struct WindowTry: View {
    @StateObject private var window: Live<WindowStore, WindowState>
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String) {
        _window = StateObject(wrappedValue: Live(app.window(id: id)))
    }

    var body: some View {
        let state = window.state
        VStack(alignment: .leading, spacing: 14) {
            Text(words.tapWindow(size: state.size, speech: speech)).font(.headline)
            Bars(cells: state.cells, height: 180) { window.store.pick(index: Int32($0)) }
            VStack(alignment: .leading, spacing: 2) {
                Text(state.sum).font(.title2.bold().monospacedDigit())
                Text(state.note).foregroundStyle(.secondary)
            }
            .announces(state.sum + ". " + state.note)
        }
        .sensoryFeedback(.selection, trigger: state.start)
    }
}

struct WatchView: View {
    let problem: Problem
    let onCode: () -> Void
    @StateObject private var player: PlayerLive
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String, onCode: @escaping () -> Void) {
        problem = app.problem(id: id)
        self.onCode = onCode
        _player = StateObject(wrappedValue: Live(app.problemPlayer(id: id)))
    }

    var body: some View {
        Page { PlayerBody(player: player) }
            .bottomBar { PlayerControls(player: player) }
            .detailTitle(problem.name[speech])
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) { Button(words.writeCode[speech], action: onCode).tint(.primary) }
            }
    }
}

private struct Replay: Hashable {
    let store: ReplayStore
}

struct CodeView: View {
    let problem: Problem
    let onDone: () -> Void
    @StateObject private var code: Live<CodeStore, CodeState>
    @State private var replay: Replay?
    @State private var resetting = false
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String, onDone: @escaping () -> Void) {
        problem = app.problem(id: id)
        self.onDone = onDone
        _code = StateObject(wrappedValue: Live(app.code(id: id)))
    }

    var body: some View {
        let state = code.state
        Page {
            Text(problem.statement[speech]).padding(.horizontal, 4)
            CodeEditor(source: state.source) { code.store.edit(source: $0) }
            TikSays(tik: state.passed ? .happy : state.failed ? .oops : .idle, text: (state.passed ? words.allPass : state.failed ? words.someFail : words.changeAndRun)[speech])
                .padding(.horizontal, 4)
            Tests(tests: state.tests, issue: state.error)
        }
        .bottomBar {
            if state.passed {
                MainButton(words.goOn[speech], floating: true, action: onDone)
            } else if state.failed {
                HStack(spacing: 12) {
                    SideButton(words.runAgain[speech], floating: true, action: run)
                    MainButton(words.watchYours[speech], floating: true) {
                        hideKeyboard()
                        replay = code.store.replay().map(Replay.init)
                    }
                }
            } else {
                MainButton(words.run[speech], symbol: "play.fill", floating: true, action: run)
            }
        }
        .detailTitle(problem.name[speech], note: "Python")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button(words.startReset[speech], systemImage: "arrow.counterclockwise") { resetting = true }
                    .tint(.primary)
                    .confirmationDialog(words.startReset[speech], isPresented: $resetting) {
                        Button(words.startReset[speech], role: .destructive) { code.store.reset() }
                    }
            }
        }
        .navigationDestination(item: $replay) { ReplayView(store: $0.store) { replay = nil } }
        .sensoryFeedback(trigger: state.ran) { _, _ in state.passed ? .success : state.failed ? .error : nil }
    }

    private func run() {
        hideKeyboard()
        code.store.run()
    }
}

private struct ReplayView: View {
    let onFix: () -> Void
    @StateObject private var replay: Live<ReplayStore, ReplayState>
    @Environment(\.speech) private var speech

    init(store: ReplayStore, onFix: @escaping () -> Void) {
        self.onFix = onFix
        _replay = StateObject(wrappedValue: Live(store))
    }

    var body: some View {
        let state = replay.state
        let wrong = state.atMistake
        Page {
            Card {
                Text(state.test).font(.code(.subheadline)).foregroundStyle(.secondary)
                BoardView(frame: state.frame, height: 180)
                Text(note).font(.headline).announces(note)
                if !wrong { Variables(variables: state.frame.variables) }
            }
            if wrong { ForEach(state.expected, id: \.name, content: compare) }
            CodePanel(lines: state.code, mark: wrong ? Ink.codeMistake : Ink.codeLine, marked: { $0 + 1 == Int(state.line) })
        }
        .bottomBar {
            ControlPanel {
                Scrubber(index: Int(state.index), last: Int(state.last)) { replay.store.seek(index: Int32($0)) }
                HStack(spacing: 12) {
                    StepButton(symbol: "backward.frame.fill", label: words.stepBack[speech]) { replay.store.back() }.disabled(state.index == 0)
                    MainButton(words.fixIt[speech], action: onFix)
                    StepButton(symbol: "forward.frame.fill", label: words.stepForward[speech]) { replay.store.next() }.disabled(state.index == state.last)
                }
            }
        }
        .detailTitle(words.watchYours[speech], note: "Python")
    }

    private var note: String {
        if replay.state.atMistake { return words.firstWrongNote[speech] }
        return replay.state.firstWrong < 0 ? words.sameSteps[speech] : replay.state.frame.note
    }

    private func compare(_ right: Variable) -> some View {
        let mine = replay.state.frame.variables.first { $0.name == right.name }?.value ?? ""
        return HStack(spacing: 12) {
            value(words.yours, name: right.name, value: mine, wrong: true)
            value(words.shouldBe, name: right.name, value: right.value, wrong: false)
        }
    }

    private func value(_ label: Txt, name: String, value: String, wrong: Bool) -> some View {
        Card(color: wrong ? Tint.notYetSoft : Tint.rightSoft) {
            VStack(alignment: .leading, spacing: 2) {
                Text("\(label[speech]) (\(name))").font(.subheadline)
                Text(value).font(.code(.title2).weight(.semibold))
            }
            .foregroundStyle(wrong ? Tint.notYet : Tint.right)
        }
    }
}

struct LinkedView: View {
    let problem: Problem
    @State private var handle: String
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech
    @Environment(\.openURL) private var openURL

    init(problem: Problem, handle: String) {
        self.problem = problem
        _handle = State(initialValue: handle)
    }

    var body: some View {
        let site = problem.source.label
        let solved = app.state.solved.contains(problem.id)
        List {
            Section {
                VStack(alignment: .leading, spacing: 4) {
                    Text(words.livesOn(site: site, speech: speech)).font(.headline)
                    Text(words.readThere[speech]).foregroundStyle(.secondary)
                }
            }
            Section(words.ideaFirst[speech]) { Text(problem.hint[speech]) }
            if solved {
                Section { TikSays(tik: .happy, text: words.solved[speech]) }
            } else if problem.source == .codeforces {
                sync
            }
        }
        .bottomBar {
            if problem.source == .leetcode, !solved {
                SideButton(words.markSolved[speech], floating: true) { app.store.solve(id: problem.id) }
            }
            MainButton(words.openOn(site: site, speech: speech), symbol: "safari", floating: true) {
                if let url = URL(string: problem.url) { openURL(url) }
            }
        }
        .detailTitle(problem.name[speech], note: problem.level[speech])
        .onAppear { app.store.clearSync() }
    }

    private var sync: some View {
        let checking = app.state.sync == .checking
        return Section {
            TextField(words.handle[speech], text: $handle)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .submitLabel(.done)
            Button {
                hideKeyboard()
                app.store.useHandle(handle: handle)
                app.store.checkCodeforces(problem: problem)
            } label: {
                HStack {
                    Text((checking ? words.checking : words.checkResult)[speech])
                    Spacer()
                    if checking { ProgressView() }
                }
            }
            .disabled(checking || handle.trimmingCharacters(in: .whitespaces).isEmpty)
        } footer: {
            if app.state.sync == .notFound { Text(words.notFound[speech]).foregroundStyle(Tint.notYet) }
            if app.state.sync == .offline { Text(words.offline[speech]).foregroundStyle(Tint.notYet) }
        }
    }
}
