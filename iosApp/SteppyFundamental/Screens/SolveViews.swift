import Shared
import SwiftUI

struct SolveTab: View {
    let open: (Route) -> Void
    @State private var source: Source?
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let own = app.store.problems.filter { !$0.linked }
        let solved = own.filter { app.state.solved.contains($0.id) }.count
        Screen(spacing: 0) {
            Title(words.solve[speech], size: 34).padding(.horizontal, Space.edge).padding(.top, 16).padding(.bottom, 12)
        } content: {
            ActionCard {
                HStack(alignment: .firstTextBaseline, spacing: 12) {
                    Title(words.ownProblems[speech], size: 24, color: Ink.dark)
                    Spacer(minLength: 0)
                    Copy(words.outOf(count: Int32(solved), total: Int32(own.count), speech: speech), size: 16, weight: .bold, color: Ink.dark)
                }
                .padding(.bottom, 16)
                if let next = own.first(where: { !app.state.solved.contains($0.id) }) {
                    BigButton(words.nextProblem(name: next.name[speech], speech: speech), look: .ink) { open(.problem(next.id)) }
                } else {
                    Copy(words.allSolved[speech], weight: .bold, color: Ink.dark)
                }
            }
            Chips(items: [nil] + Source.entries.map(Optional.some), chosen: source, edge: 0, label: { $0?.label ?? words.all[speech] }, onPick: { source = $0 })
                .padding(.top, 16)
                .padding(.bottom, 4)
            ForEach(app.store.problems.filter { source == nil || $0.source == source }, id: \.id, content: row)
        } footer: {
            EmptyView()
        }
    }

    @ViewBuilder
    private func row(_ problem: Problem) -> some View {
        let place = problem.linked ? "\(problem.source.label), " : ""
        Button { open(.problem(problem.id)) } label: {
            HStack(spacing: 12) {
                VStack(alignment: .leading, spacing: 0) {
                    Copy(problem.name[speech], size: 18, weight: .bold)
                    Copy("\(place)\(problem.topic[speech]), \(problem.level[speech])", size: 15, color: Tint.quiet)
                }
                Spacer(minLength: 0)
                if app.state.solved.contains(problem.id) { Copy(words.solved[speech], size: 15, weight: .bold, color: Tint.right) }
            }
            .padding(.vertical, 10)
            .frame(minHeight: 68)
        }
        .buttonStyle(PressStyle())
        Rule()
    }
}

struct ProblemView: View {
    let app: AppStore
    let problem: Problem
    let open: (Route) -> Void
    let onBack: () -> Void
    @State private var hint = false
    @Environment(\.speech) private var speech

    var body: some View {
        Screen {
            TopBar(title: problem.name[speech], note: problem.level[speech], onBack: onBack)
        } content: {
            Copy(problem.statement[speech], size: 18).padding(.top, 8)
            if problem.window > 0 { WindowTry(app: app, id: problem.id) } else { examples }
            if hint {
                Card(color: Tint.surface) { Copy(problem.hint[speech], weight: .semibold) }
            } else {
                LinkButton(words.hint[speech]) { hint = true }
            }
        } footer: {
            Foot {
                HStack(spacing: 12) {
                    BigButton(words.watchIdea[speech], look: .soft) { open(.watch(problem.id)) }
                    BigButton(words.writeCode[speech]) { open(.code(problem.id)) }
                }
            }
        }
    }

    private var examples: some View {
        VStack(alignment: .leading, spacing: 8) {
            Copy(words.example[speech], weight: .bold)
            ForEach(Array(problem.cases.prefix(2).enumerated()), id: \.offset) { _, item in
                VStack(alignment: .leading, spacing: 4) {
                    Mono(item.args)
                    HStack(spacing: 8) {
                        Copy(words.gives[speech], size: 15, color: Tint.quiet)
                        Mono(item.answer, size: 18)
                    }
                }
                .padding(14)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Tint.surface)
            }
        }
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
        Copy(words.tapWindow(size: state.size, speech: speech), weight: .bold)
        Bars(cells: state.cells, height: 200) { window.store.pick(index: Int32($0)) }
        VStack(alignment: .leading, spacing: 4) {
            Mono(state.sum, size: 26)
            Copy(state.note, color: Tint.quiet)
        }
        .announces(state.sum + ". " + state.note)
    }
}

struct WatchView: View {
    let problem: Problem
    let onCode: () -> Void
    let onBack: () -> Void
    @StateObject private var player: PlayerLive
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String, onCode: @escaping () -> Void, onBack: @escaping () -> Void) {
        problem = app.problem(id: id)
        self.onCode = onCode
        self.onBack = onBack
        _player = StateObject(wrappedValue: Live(app.problemPlayer(id: id)))
    }

    var body: some View {
        Screen {
            TopBar(title: problem.name[speech], onBack: onBack)
        } content: {
            PlayerBody(player: player).padding(.top, 8)
            BigButton(words.writeCode[speech], look: .soft, action: onCode)
        } footer: {
            Foot { PlayerControls(player: player) }
        }
    }
}

private struct Replay: Hashable {
    let store: ReplayStore
}

struct CodeView: View {
    let problem: Problem
    let onDone: () -> Void
    let onBack: () -> Void
    @StateObject private var code: Live<CodeStore, CodeState>
    @State private var replay: Replay?
    @Environment(\.speech) private var speech

    init(app: AppStore, id: String, onDone: @escaping () -> Void, onBack: @escaping () -> Void) {
        problem = app.problem(id: id)
        self.onDone = onDone
        self.onBack = onBack
        _code = StateObject(wrappedValue: Live(app.code(id: id)))
    }

    var body: some View {
        let state = code.state
        Screen {
            TopBar(title: problem.name[speech], note: "Python", onBack: onBack)
        } content: {
            Copy(problem.statement[speech]).padding(.top, 8)
            CodeEditor(source: state.source) { code.store.edit(source: $0) }
            TikSays(tik: state.passed ? .happy : state.failed ? .oops : .idle, text: (state.passed ? words.allPass : state.failed ? words.someFail : words.changeAndRun)[speech])
            Tests(tests: state.tests, issue: state.error)
            LinkButton(words.startReset[speech]) { code.store.reset() }
        } footer: {
            Foot {
                if state.passed {
                    BigButton(words.goOn[speech], action: onDone)
                } else if state.failed {
                    HStack(spacing: 12) {
                        BigButton(words.runAgain[speech], look: .soft, action: run)
                        BigButton(words.watchYours[speech]) {
                            hideKeyboard()
                            replay = code.store.replay().map(Replay.init)
                        }
                    }
                } else {
                    BigButton(words.run[speech], action: run)
                }
            }
        }
        .navigationDestination(item: $replay) { ReplayView(store: $0.store) { replay = nil } }
    }

    private func run() {
        hideKeyboard()
        code.store.run()
    }
}

private struct ReplayView: View {
    let onBack: () -> Void
    @StateObject private var replay: Live<ReplayStore, ReplayState>
    @Environment(\.speech) private var speech

    init(store: ReplayStore, onBack: @escaping () -> Void) {
        self.onBack = onBack
        _replay = StateObject(wrappedValue: Live(store))
    }

    var body: some View {
        let state = replay.state
        let wrong = state.atMistake
        Screen(spacing: 14) {
            TopBar(title: words.watchYours[speech], note: "Python", onBack: onBack)
        } content: {
            Mono(state.test, color: Tint.quiet).padding(.top, 8)
            BoardView(frame: state.frame, height: 180)
            if wrong { ForEach(state.expected, id: \.name, content: compare) }
            Copy(note, size: 18, weight: .semibold).announces(note)
            Variables(variables: state.frame.variables)
            CodePanel(lines: state.code, mark: wrong ? Ink.codeMistake : Ink.codeLine, marked: { $0 + 1 == Int(state.line) })
        } footer: {
            Foot {
                Scrubber(index: Int(state.index), last: Int(state.last)) { replay.store.seek(index: Int32($0)) }
                HStack(spacing: 10) {
                    StepButton(icon: .stepBack, label: words.stepBack[speech]) { replay.store.back() }.disabled(state.index == 0)
                    StepButton(icon: .stepForward, label: words.stepForward[speech]) { replay.store.next() }.disabled(state.index == state.last)
                    BigButton(words.fixIt[speech], action: onBack)
                }
            }
        }
    }

    private var note: String {
        if replay.state.atMistake { return words.firstWrongNote[speech] }
        return replay.state.firstWrong < 0 ? words.sameSteps[speech] : replay.state.frame.note
    }

    private func compare(_ right: Variable) -> some View {
        let mine = replay.state.frame.variables.first { $0.name == right.name }?.value ?? ""
        return HStack(spacing: 10) {
            value(words.yours, name: right.name, value: mine, wrong: true)
            value(words.shouldBe, name: right.name, value: right.value, wrong: false)
        }
    }

    private func value(_ label: Txt, name: String, value: String, wrong: Bool) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Copy("\(label[speech]) (\(name))", size: 15, weight: .semibold, color: wrong ? Tint.notYet : Tint.quiet)
            Mono(value, size: 24, color: wrong ? Tint.notYet : Tint.text)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(wrong ? Tint.notYetSoft : Tint.surface)
    }
}

struct LinkedView: View {
    let problem: Problem
    let onBack: () -> Void
    @State private var handle: String
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech
    @Environment(\.openURL) private var openURL

    init(problem: Problem, handle: String, onBack: @escaping () -> Void) {
        self.problem = problem
        self.onBack = onBack
        _handle = State(initialValue: handle)
    }

    var body: some View {
        let site = problem.source.label
        let solved = app.state.solved.contains(problem.id)
        Screen(spacing: 18) {
            TopBar(title: problem.name[speech], note: problem.level[speech], onBack: onBack)
        } content: {
            Card(color: Tint.banner) {
                Title(words.livesOn(site: site, speech: speech), size: 21, color: Ink.paper)
                Copy(words.readThere[speech], color: Ink.bannerQuiet)
            }
            .padding(.top, 8)
            Title(words.ideaFirst[speech], size: 22)
            Copy(problem.hint[speech], size: 18)
            if solved {
                TikSays(tik: .happy, text: words.solved[speech])
            } else if problem.source == .codeforces {
                sync
            }
        } footer: {
            Foot {
                if problem.source == .leetcode, !solved {
                    BigButton(words.markSolved[speech], look: .soft) { app.store.solve(id: problem.id) }
                }
                BigButton(words.openOn(site: site, speech: speech)) {
                    if let url = URL(string: problem.url) { openURL(url) }
                }
            }
        }
        .onAppear { app.store.clearSync() }
    }

    private var sync: some View {
        let checking = app.state.sync == .checking
        return VStack(alignment: .leading, spacing: 10) {
            SearchBox(text: $handle, hint: words.handle[speech], code: true)
            BigButton((checking ? words.checking : words.checkResult)[speech], look: .soft) {
                hideKeyboard()
                app.store.useHandle(handle: handle)
                app.store.checkCodeforces(problem: problem)
            }
            .disabled(checking || handle.trimmingCharacters(in: .whitespaces).isEmpty)
            if app.state.sync == .notFound { Copy(words.notFound[speech], weight: .semibold, color: Tint.notYet) }
            if app.state.sync == .offline { Copy(words.offline[speech], weight: .semibold, color: Tint.notYet) }
        }
    }
}
