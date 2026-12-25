import Shared
import SwiftUI

private enum Tab: CaseIterable {
    case path, algorithms, solve, review, me

    var label: Txt {
        switch self {
        case .path: words.path
        case .algorithms: words.algorithms
        case .solve: words.solve
        case .review: words.review
        case .me: words.me
        }
    }

    var icon: Icon {
        switch self {
        case .path: .path
        case .algorithms: .algorithms
        case .solve: .solve
        case .review: .review
        case .me: .me
        }
    }
}

struct HomeView: View {
    let open: (Route) -> Void
    let start: (LessonEntry) -> Void
    @State private var tab = Tab.path
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(spacing: 0) {
            ZStack {
                page(.path) { PathTab(start: start) }
                page(.algorithms) { AlgorithmsTab(open: open) }
                page(.solve) { SolveTab(open: open) }
                page(.review) { ReviewTab(start: start) }
                page(.me) { MeTab(open: open) }
            }
            bar
        }
        .background(Tint.background.ignoresSafeArea())
        .toolbar(.hidden, for: .navigationBar)
    }

    private func page<Content: View>(_ item: Tab, @ViewBuilder content: () -> Content) -> some View {
        content()
            .opacity(tab == item ? 1 : 0)
            .allowsHitTesting(tab == item)
            .accessibilityHidden(tab != item)
    }

    private var bar: some View {
        VStack(spacing: 0) {
            Rule()
            HStack(spacing: 0) {
                ForEach(Tab.allCases, id: \.self) { item in
                    let on = item == tab
                    Button { tab = item } label: {
                        VStack(spacing: 3) {
                            Glyph(icon: item.icon, tint: on ? Tint.text : Tint.quiet, size: 25, fill: on ? Ink.action : nil, weight: 2)
                            SwiftUI.Text(item.label[speech])
                                .font(.anek(12, on ? .bold : .semibold))
                                .foregroundStyle(on ? Tint.text : Tint.quiet)
                                .lineLimit(1)
                                .minimumScaleFactor(0.7)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.top, 9)
                        .padding(.bottom, 4)
                    }
                    .buttonStyle(PressStyle())
                    .accessibilityAddTraits(on ? .isSelected : [])
                }
            }
            .frame(maxWidth: Space.reading)
            .padding(.horizontal, 4)
        }
        .background(Tint.surface.ignoresSafeArea())
    }
}
