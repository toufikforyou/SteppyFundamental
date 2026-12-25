import Shared
import SwiftUI

struct PressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .overlay(Ink.dark.opacity(configuration.isPressed ? 0.16 : 0).allowsHitTesting(false))
            .contentShape(Rectangle())
    }
}

struct SteppedStyle: ButtonStyle {
    let color: Color

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .background(color)
            .overlay(Ink.dark.opacity(configuration.isPressed ? 0.16 : 0).allowsHitTesting(false))
            .clipShape(SteppedShape())
            .contentShape(Rectangle())
    }
}

enum ButtonLook {
    case action, strong, paper, soft, ink

    var back: Color {
        switch self {
        case .action: Ink.action
        case .strong: Tint.text
        case .paper: Ink.paper
        case .soft: Tint.raised
        case .ink: Ink.dark
        }
    }

    var front: Color {
        switch self {
        case .action, .paper: Ink.dark
        case .strong: Tint.background
        case .soft: Tint.text
        case .ink: Ink.paper
        }
    }
}

struct BigButton: View {
    let label: String
    var look = ButtonLook.action
    var height = Space.button
    let action: () -> Void
    @Environment(\.isEnabled) private var enabled

    init(_ label: String, look: ButtonLook = .action, height: CGFloat = Space.button, action: @escaping () -> Void) {
        self.label = label
        self.look = look
        self.height = height
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Copy(label, size: 18, weight: .bold, color: enabled ? look.front : Tint.aheadText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
                .frame(maxWidth: .infinity, minHeight: height)
        }
        .buttonStyle(SteppedStyle(color: enabled ? look.back : Tint.raised))
    }
}

struct IconButton: View {
    let icon: Icon
    let label: String
    var tint = Tint.text
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Glyph(icon: icon, tint: tint).frame(width: Space.touch, height: Space.touch)
        }
        .buttonStyle(PressStyle())
        .accessibilityLabel(label)
    }
}

struct StepButton: View {
    let icon: Icon
    let label: String
    let action: () -> Void
    @Environment(\.isEnabled) private var enabled

    var body: some View {
        Button(action: action) {
            Glyph(icon: icon, tint: enabled ? Tint.text : Tint.quiet).frame(width: Space.button, height: Space.button)
        }
        .buttonStyle(SteppedStyle(color: Tint.raised))
        .accessibilityLabel(label)
    }
}

struct LinkButton: View {
    let label: String
    let action: () -> Void

    init(_ label: String, action: @escaping () -> Void) {
        self.label = label
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Copy(label, weight: .bold, color: Tint.selected).padding(.horizontal, 4).frame(minHeight: Space.touch)
        }
        .buttonStyle(PressStyle())
    }
}

struct Chips<Item: Hashable>: View {
    let items: [Item]
    let chosen: Item
    var edge = Space.edge
    let label: (Item) -> String
    let onPick: (Item) -> Void

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(items, id: \.self) { item in
                    let on = item == chosen
                    Button { onPick(item) } label: {
                        Copy(label(item), size: 16, weight: .bold, color: on ? Tint.onSelected : Tint.text)
                            .fixedSize()
                            .padding(.horizontal, 14)
                            .frame(minHeight: 44)
                            .background(on ? Tint.selected : Tint.surface)
                    }
                    .buttonStyle(PressStyle())
                    .accessibilityAddTraits(on ? .isSelected : [])
                }
            }
            .padding(.horizontal, edge)
        }
    }
}
