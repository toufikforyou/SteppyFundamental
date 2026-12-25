import Shared
import SwiftUI

struct Screen<Header: View, Content: View, Footer: View>: View {
    var spacing: CGFloat = 16
    @ViewBuilder let header: Header
    @ViewBuilder let content: Content
    @ViewBuilder let footer: Footer

    var body: some View {
        VStack(spacing: 0) {
            header.frame(maxWidth: Space.reading, alignment: .leading)
            ScrollView {
                VStack(alignment: .leading, spacing: spacing) { content }
                    .frame(maxWidth: Space.reading, alignment: .leading)
                    .padding(.horizontal, Space.edge)
                    .padding(.bottom, 16)
                    .frame(maxWidth: .infinity)
            }
            .scrollDismissesKeyboard(.interactively)
            footer
        }
        .background(Tint.background.ignoresSafeArea())
        .toolbar(.hidden, for: .navigationBar)
    }
}

struct Foot<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 8) { content }
            .frame(maxWidth: Space.reading, alignment: .leading)
            .padding(.horizontal, Space.edge)
            .padding(.top, 8)
            .padding(.bottom, 12)
            .frame(maxWidth: .infinity)
    }
}

struct TopBar: View {
    let title: String
    var note = ""
    let onBack: () -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        HStack(spacing: 4) {
            IconButton(icon: .back, label: words.back[speech], action: onBack)
            Title(title, size: 25)
            Spacer(minLength: 8)
            Copy(note, size: 15, weight: .bold, color: Tint.quiet).layoutPriority(1)
        }
        .padding(.leading, 12)
        .padding(.trailing, Space.edge)
        .padding(.vertical, 4)
    }
}

struct PartsBar: View {
    let part: Int
    let parts: Int
    let onLeave: () -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        HStack(spacing: 8) {
            IconButton(icon: .close, label: words.leave[speech], action: onLeave)
            HStack(spacing: 4) {
                ForEach(0..<parts, id: \.self) { index in
                    Rectangle().fill(index <= part ? Ink.stages[2] : Tint.raised).frame(height: 12)
                }
            }
            .accessibilityElement()
            .accessibilityLabel(words.part(count: Int32(part + 1), total: Int32(parts), speech: speech))
        }
        .padding(.leading, 12)
        .padding(.trailing, Space.edge)
        .padding(.vertical, 4)
    }
}

struct SearchBox: View {
    @Binding var text: String
    let hint: String
    var code = false

    var body: some View {
        TextField("", text: $text, prompt: SwiftUI.Text(hint).font(.anek(17)).foregroundStyle(Tint.quiet))
            .font(code ? .mono(16) : .anek(17))
            .foregroundStyle(Tint.text)
            .tint(Tint.selected)
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            .submitLabel(.done)
            .padding(.horizontal, 18)
            .frame(minHeight: 52)
            .background(Tint.surface)
            .clipShape(SteppedShape())
            .accessibilityLabel(hint)
    }
}

struct TikSays: View {
    let tik: Tik
    let text: String

    var body: some View {
        HStack(spacing: 16) {
            TikImage(tik: tik, width: 84).accessibilityHidden(true)
            Copy(text, size: 18, weight: .semibold)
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
        Foot {
            HStack(spacing: 16) {
                TikImage(tik: right ? .happy : .oops, width: 80).accessibilityHidden(true)
                Title(title, size: 22, color: right ? Tint.right : Tint.notYet)
            }
            .padding(.top, 8)
            Copy(why).padding(.bottom, 4)
            action
        }
        .background((right ? Tint.rightSoft : Tint.notYetSoft).ignoresSafeArea())
        .announces(title + " " + why)
    }
}

struct Card<Content: View>: View {
    let color: Color
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 8) { content }
            .padding(20)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(color)
            .clipShape(SteppedShape())
    }
}

struct ActionCard<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 0) { content }
            .padding(.horizontal, 20)
            .padding(.top, 24)
            .padding(.bottom, 20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(alignment: .top) { Ink.actionTop.frame(height: 10) }
            .background(Ink.action)
            .clipShape(SteppedShape())
    }
}

struct Rule: View {
    var body: some View {
        Rectangle().fill(Tint.raised).frame(height: 2)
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

extension View {
    func announces(_ text: String) -> some View {
        modifier(Announcer(text: text))
    }
}

extension UINavigationController: @retroactive UIGestureRecognizerDelegate {
    override open func viewDidLoad() {
        super.viewDidLoad()
        interactivePopGestureRecognizer?.delegate = self
    }

    public func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        viewControllers.count > 1
    }
}
