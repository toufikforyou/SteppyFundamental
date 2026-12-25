import Shared
import SwiftUI

struct Page<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) { content }
                .frame(maxWidth: Space.reading, alignment: .leading)
                .padding(.horizontal, Space.edge)
                .padding(.vertical, 12)
                .frame(maxWidth: .infinity)
        }
        .scrollDismissesKeyboard(.interactively)
        .background(Tint.background)
    }
}

struct Card<Content: View>: View {
    var color = Tint.card
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 12) { content }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(color, in: .rect(cornerRadius: Space.corner))
    }
}

struct Rows<Item, Row: View>: View {
    let items: [Item]
    @ViewBuilder let row: (Int, Item) -> Row

    var body: some View {
        VStack(spacing: 0) {
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                if index > 0 { Divider().padding(.leading, 16) }
                row(index, item)
            }
        }
        .background(Tint.card)
        .clipShape(.rect(cornerRadius: Space.corner))
    }
}

struct Tile: View {
    let symbol: String
    let color: Color

    var body: some View {
        Image(systemName: symbol)
            .font(.body.weight(.semibold))
            .foregroundStyle(Ink.dark)
            .frame(width: 38, height: 38)
            .background(color, in: .rect(cornerRadius: 10))
            .accessibilityHidden(true)
    }
}

struct ControlPanel<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(spacing: 12) { content }
            .padding(16)
            .background(Tint.panel, in: .rect(cornerRadius: 30))
            .shadow(color: .black.opacity(0.14), radius: 16, y: 4)
    }
}

struct FilterMenu<Item: Hashable>: View {
    let items: [Item]
    let label: (Item) -> String
    @Binding var chosen: Item?
    @Environment(\.speech) private var speech

    var body: some View {
        Menu {
            Picker(words.filter[speech], selection: $chosen) {
                Text(words.all[speech]).tag(Item?.none)
                ForEach(items, id: \.self) { Text(label($0)).tag(Item?.some($0)) }
            }
        } label: {
            Label(words.filter[speech], systemImage: chosen == nil ? "line.3.horizontal.decrease" : "line.3.horizontal.decrease.circle.fill")
        }
        .tint(.primary)
    }
}

struct TikSays: View {
    let tik: Tik
    let text: String

    var body: some View {
        HStack(spacing: 14) {
            TikImage(tik: tik, width: 60).accessibilityHidden(true)
            Text(text).font(.headline)
            Spacer(minLength: 0)
        }
        .accessibilityElement(children: .combine)
        .announces(text)
    }
}

struct Outcome<Action: View>: View {
    let right: Bool
    let title: String
    let why: String
    @ViewBuilder let action: Action

    var body: some View {
        Card(color: right ? Tint.rightSoft : Tint.notYetSoft) {
            HStack(alignment: .top, spacing: 14) {
                TikImage(tik: right ? .happy : .oops, width: 60).accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 4) {
                    Text(title).font(.title3.bold()).foregroundStyle(right ? Tint.right : Tint.notYet)
                    if !why.isEmpty { Text(why).fixedSize(horizontal: false, vertical: true) }
                }
            }
            action
        }
        .announces(title + " " + why)
    }
}

private struct Announcer: ViewModifier {
    let text: String

    func body(content: Content) -> some View {
        content.onChange(of: text, initial: false) { _, now in
            AccessibilityNotification.Announcement(now).post()
        }
    }
}

private struct DetailTitle: ViewModifier {
    let title: String
    let note: String

    func body(content: Content) -> some View {
        let named = content
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar(.hidden, for: .tabBar)
        if note.isEmpty {
            named
        } else if #available(iOS 26, *) {
            named.navigationSubtitle(note)
        } else {
            named.toolbar {
                ToolbarItem(placement: .principal) {
                    VStack(spacing: 0) {
                        Text(title).font(.headline)
                        Text(note).font(.caption).foregroundStyle(.secondary)
                    }
                }
            }
        }
    }
}

extension View {
    func announces(_ text: String) -> some View {
        modifier(Announcer(text: text))
    }

    func detailTitle(_ title: String, note: String = "") -> some View {
        modifier(DetailTitle(title: title, note: note))
    }

    func bottomBar<Bar: View>(@ViewBuilder _ bar: () -> Bar) -> some View {
        let content = VStack(spacing: 12, content: bar)
            .frame(maxWidth: Space.reading)
            .padding(.horizontal, Space.edge)
            .padding(.top, 20)
            .padding(.bottom, 10)
            .frame(maxWidth: .infinity)
            .background {
                LinearGradient(stops: [.init(color: Tint.background.opacity(0), location: 0), .init(color: Tint.background, location: 0.4)], startPoint: .top, endPoint: .bottom)
                    .ignoresSafeArea()
            }
        return safeAreaInset(edge: .bottom, spacing: 0) { content }
    }
}
