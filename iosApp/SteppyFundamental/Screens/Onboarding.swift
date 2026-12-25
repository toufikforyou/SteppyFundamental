import Shared
import SwiftUI

struct WelcomeView: View {
    let onPick: (Speech) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: 18) {
                HStack(spacing: 12) {
                    LogoImage(width: 40)
                    Title("Steppy Fundamental", size: 20, color: Ink.dark)
                }
                Title(words.headline.en, size: 44, color: Ink.dark)
                Copy(words.headline.bn, size: 20, weight: .semibold, color: Ink.dark)
            }
            .padding(.horizontal, Space.edge)
            .padding(.top, 20)
            StageBars(low: 0.3, rise: 0.16, colors: Ink.stages, tik: .idle, on: 0)
                .padding(.top, 16)
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 2) {
                    Copy(words.askSpeech.en, size: 18, weight: .semibold, color: Ink.paper)
                    Copy(words.askSpeech.bn, size: 16, color: Ink.bannerQuiet)
                }
                HStack(spacing: 12) {
                    BigButton("বাংলা", look: .paper, height: 60) { onPick(.bangla) }
                    BigButton("English", look: .paper, height: 60) { onPick(.english) }
                }
            }
            .padding(Space.edge)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Ink.dark.ignoresSafeArea())
        }
        .background(Ink.action.ignoresSafeArea())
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
            HStack(alignment: .bottom, spacing: 0) {
                ForEach(0..<5, id: \.self) { index in
                    VStack(spacing: 0) {
                        if index == on { TikImage(tik: tik, width: 72) }
                        colors[index % colors.count]
                            .overlay(alignment: .top) { Color.white.opacity(0.45).frame(height: 10) }
                            .frame(height: area.size.height * (low + rise * CGFloat(index)))
                    }
                }
            }
            .frame(maxHeight: .infinity, alignment: .bottom)
        }
    }
}

struct LevelView: View {
    let onPick: (Int) -> Void
    @State private var chosen = 0
    @Environment(\.speech) private var speech

    var body: some View {
        Screen(spacing: 12) {
            VStack(alignment: .leading, spacing: 8) {
                Title(words.askLevel[speech], size: 34)
                Copy(words.levelNote[speech], color: Tint.quiet)
            }
            .padding(.horizontal, Space.edge)
            .padding(.top, 20)
            .padding(.bottom, 20)
        } content: {
            ForEach(Array(words.levels.enumerated()), id: \.offset) { index, level in
                row(level, index: index)
            }
        } footer: {
            Foot { BigButton(words.goOn[speech]) { onPick(Int(words.levels[chosen].stage)) } }
        }
    }

    private func row(_ level: Level, index: Int) -> some View {
        let on = index == chosen
        return Button { chosen = index } label: {
            HStack(spacing: 18) {
                Meter(filled: index + 1, count: 4, on: on ? Ink.action : Tint.text, off: on ? Tint.onSelected.opacity(0.3) : Tint.raised)
                VStack(alignment: .leading, spacing: 2) {
                    Copy(level.name[speech], size: 19, weight: .bold, color: on ? Tint.onSelected : Tint.text)
                    Copy(level.note[speech], size: 15, color: on ? Tint.onSelected : Tint.quiet)
                }
                Spacer(minLength: 0)
            }
            .multilineTextAlignment(.leading)
            .padding(.horizontal, 18)
            .padding(.vertical, 14)
            .frame(minHeight: 92)
        }
        .buttonStyle(SteppedStyle(color: on ? Tint.selected : Tint.surface))
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}

struct LanguagesView: View {
    let first: Bool
    let onDone: () -> Void
    @State private var query = ""
    @State private var chosen: String
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    init(first: Bool, chosen: String, onDone: @escaping () -> Void) {
        self.first = first
        self.onDone = onDone
        _chosen = State(initialValue: chosen)
    }

    var body: some View {
        let text = query.trimmingCharacters(in: .whitespaces)
        let found = app.store.languages.filter { text.isEmpty || $0.name.localizedCaseInsensitiveContains(text) }
        Screen(spacing: 8) {
            VStack(alignment: .leading, spacing: 0) {
                if first {
                    Title(words.askLanguage[speech], size: 34).padding(.horizontal, Space.edge).padding(.top, 20)
                } else {
                    TopBar(title: words.askLanguage[speech], onBack: onDone)
                }
                SearchBox(text: $query, hint: words.findLanguage[speech])
                    .padding(.horizontal, Space.edge)
                    .padding(.vertical, 14)
            }
        } content: {
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 8), GridItem(.flexible())], spacing: 8) {
                ForEach(found, id: \.name, content: tile)
            }
            if found.isEmpty { Copy(words.noLanguage[speech], color: Tint.quiet).padding(.vertical, 16) }
            VStack(alignment: .leading, spacing: 8) {
                legend(3, words.languageFull)
                legend(2, words.languageRead)
                legend(1, words.languageLater)
            }
            .padding(.top, 16)
        } footer: {
            Foot {
                Copy(words.pythonFirst[speech], size: 16, color: Tint.quiet)
                BigButton(words.goOn[speech]) {
                    app.store.useLanguage(name: chosen)
                    onDone()
                }
            }
        }
    }

    private func legend(_ bars: Int, _ text: Txt) -> some View {
        HStack(spacing: 12) {
            Meter(filled: bars, count: 3)
            Copy(text[speech], size: 16)
        }
    }

    private func tile(_ language: CodeLanguage) -> some View {
        let on = language.name == chosen
        let open = language.support != .later
        let front = on ? Tint.onSelected : open ? Tint.text : Tint.quiet
        return Button { chosen = language.name } label: {
            HStack(spacing: 8) {
                Copy(language.name, weight: .bold, color: front)
                Spacer(minLength: 0)
                if open {
                    Meter(filled: Int(language.support.ordinal) + 1, count: 3, on: front, off: on ? front.opacity(0.3) : Tint.border)
                } else {
                    Copy(words.later[speech], size: 14, color: Tint.quiet)
                }
            }
            .padding(.horizontal, 14)
            .frame(minHeight: 60)
            .background(on ? Tint.selected : Tint.surface)
        }
        .buttonStyle(PressStyle())
        .disabled(!open)
        .accessibilityAddTraits(on ? .isSelected : [])
    }
}
