import Shared
import SwiftUI

private enum Ask: Hashable {
    case level
    case languages(stage: Int)
}

struct OnboardingView: View {
    @State private var path: [Ask] = []
    @EnvironmentObject private var app: AppLive

    var body: some View {
        NavigationStack(path: $path) {
            WelcomeView { speech in
                app.store.speak(speech: speech)
                path.append(.level)
            }
            .navigationDestination(for: Ask.self) { ask in
                switch ask {
                case .level:
                    LevelView { path.append(.languages(stage: $0)) }
                case .languages(let stage):
                    FirstLanguageView(chosen: app.state.language) { app.store.begin(stage: Int32(stage)) }
                }
            }
        }
    }
}

private struct WelcomeView: View {
    let onPick: (Speech) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                LogoImage(width: 30)
                Text("Steppy Fundamental").font(.headline)
            }
            Text(words.headline.en).font(.largeTitle.bold()).padding(.top, 12)
            Text(words.headline.bn).font(.title3).foregroundStyle(.secondary)
            StageBars(low: 0.3, rise: 0.16, colors: Ink.stages, tik: .idle, on: 0).padding(.top, 12)
        }
        .frame(maxWidth: Space.reading, alignment: .leading)
        .padding(.horizontal, 28)
        .padding(.vertical, 20)
        .frame(maxWidth: .infinity)
        .background(Tint.background)
        .bottomBar {
            VStack(spacing: 2) {
                Text(words.askSpeech.en).font(.headline)
                Text(words.askSpeech.bn).font(.subheadline).foregroundStyle(.secondary)
            }
            .multilineTextAlignment(.center)
            HStack(spacing: 12) {
                MainButton("বাংলা", floating: true) { onPick(.bangla) }
                MainButton("English", floating: true) { onPick(.english) }
            }
        }
        .toolbar(.hidden, for: .navigationBar)
    }
}

struct StageBars: View {
    let low: CGFloat
    let rise: CGFloat
    let colors: [Color]
    let tik: Tik
    let on: Int

    var body: some View {
        GeometryReader { area in
            HStack(alignment: .bottom, spacing: 8) {
                ForEach(0..<5, id: \.self) { index in
                    VStack(spacing: 0) {
                        if index == on { TikImage(tik: tik, width: 64).fixedSize() }
                        colors[index % colors.count]
                            .clipShape(.rect(cornerRadius: 14))
                            .frame(height: area.size.height * (low + rise * CGFloat(index)))
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            .frame(maxHeight: .infinity, alignment: .bottom)
        }
    }
}

private struct LevelView: View {
    let onPick: (Int) -> Void
    @State private var chosen = 0
    @Environment(\.speech) private var speech

    var body: some View {
        List {
            Section {
                ForEach(Array(words.levels.enumerated()), id: \.offset) { index, level in row(level, index: index) }
            } header: {
                Text(words.askLevel[speech]).font(.largeTitle.bold()).foregroundStyle(Color.primary).textCase(nil).padding(.bottom, 8)
            } footer: {
                Text(words.levelNote[speech])
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .bottomBar { MainButton(words.goOn[speech], floating: true) { onPick(Int(words.levels[chosen].stage)) } }
    }

    private func row(_ level: Level, index: Int) -> some View {
        Button { chosen = index } label: {
            HStack(spacing: 14) {
                Strength(filled: index + 1, count: 4).font(.title2)
                VStack(alignment: .leading, spacing: 2) {
                    Text(level.name[speech]).font(.headline).foregroundStyle(Color.primary)
                    Text(level.note[speech]).font(.subheadline).foregroundStyle(Color.secondary)
                }
                Spacer(minLength: 0)
                if index == chosen { Image(systemName: "checkmark").fontWeight(.semibold).accessibilityHidden(true) }
            }
            .padding(.vertical, 4)
        }
        .accessibilityAddTraits(index == chosen ? .isSelected : [])
    }
}

private struct FirstLanguageView: View {
    @State var chosen: String
    let onDone: () -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        LanguageList(chosen: $chosen)
            .navigationTitle(words.askLanguage[speech])
            .navigationBarTitleDisplayMode(.large)
            .bottomBar {
                MainButton(words.goOn[speech], floating: true) {
                    app.store.useLanguage(name: chosen)
                    onDone()
                }
            }
    }
}

struct LanguageSettingView: View {
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        LanguageList(chosen: Binding(get: { app.state.language }, set: { app.store.useLanguage(name: $0) }))
            .detailTitle(words.codeLanguage[speech])
    }
}

private struct LanguageList: View {
    @Binding var chosen: String
    @State private var query = ""
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let text = query.trimmingCharacters(in: .whitespaces)
        let found = app.store.languages.filter { text.isEmpty || $0.name.localizedCaseInsensitiveContains(text) }
        List {
            group(found, .full, words.languageFull, note: words.pythonFirst)
            group(found, .read, words.languageRead)
            group(found, .later, words.languageLater)
        }
        .overlay {
            if found.isEmpty { ContentUnavailableView(words.noLanguage[speech], systemImage: "magnifyingglass") }
        }
        .searchable(text: $query, placement: .navigationBarDrawer(displayMode: .always), prompt: words.findLanguage[speech])
        .autocorrectionDisabled()
    }

    @ViewBuilder
    private func group(_ found: [CodeLanguage], _ support: Support, _ title: Txt, note: Txt? = nil) -> some View {
        let languages = found.filter { $0.support == support }
        if !languages.isEmpty {
            Section {
                ForEach(languages, id: \.name, content: row)
            } header: {
                Text(title[speech]).textCase(nil)
            } footer: {
                if let note { Text(note[speech]) }
            }
        }
    }

    private func row(_ language: CodeLanguage) -> some View {
        let open = language.support != .later
        return Button { chosen = language.name } label: {
            HStack {
                Text(language.name).foregroundStyle(open ? Color.primary : Color.secondary)
                Spacer(minLength: 0)
                if language.name == chosen { Image(systemName: "checkmark").fontWeight(.semibold).accessibilityHidden(true) }
            }
        }
        .disabled(!open)
        .accessibilityAddTraits(language.name == chosen ? .isSelected : [])
    }
}
