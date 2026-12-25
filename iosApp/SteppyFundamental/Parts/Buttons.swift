import SwiftUI

struct MainButton: View {
    let label: String
    var symbol: String?
    var floating = false
    let action: () -> Void
    @Environment(\.isEnabled) private var enabled

    init(_ label: String, symbol: String? = nil, floating: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.symbol = symbol
        self.floating = floating
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Wide(label: label, symbol: symbol).foregroundStyle(enabled ? AnyShapeStyle(Ink.dark) : AnyShapeStyle(.secondary))
        }
        .modifier(Main(floating: floating))
    }
}

struct SideButton: View {
    let label: String
    var floating = false
    let action: () -> Void

    init(_ label: String, floating: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.floating = floating
        self.action = action
    }

    var body: some View {
        Button(action: action) { Wide(label: label) }.modifier(Side(floating: floating, shape: .capsule))
    }
}

struct StepButton: View {
    let symbol: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: symbol).font(.title3).frame(width: 32, height: 28)
        }
        .modifier(Side(floating: false, shape: .circle))
        .accessibilityLabel(label)
    }
}

struct RowStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .background(configuration.isPressed ? Tint.fill : .clear)
    }
}

private struct Wide: View {
    let label: String
    var symbol: String?

    var body: some View {
        HStack(spacing: 8) {
            if let symbol { Image(systemName: symbol).accessibilityHidden(true) }
            Text(label)
        }
        .fontWeight(.semibold)
        .contentTransition(.identity)
        .multilineTextAlignment(.center)
        .frame(maxWidth: .infinity, minHeight: 28)
    }
}

private struct Main: ViewModifier {
    let floating: Bool

    func body(content: Content) -> some View {
        if #available(iOS 26, *), floating {
            content.buttonStyle(.glassProminent).buttonBorderShape(.capsule).controlSize(.large).tint(Ink.action)
        } else {
            content.buttonStyle(.borderedProminent).buttonBorderShape(.capsule).controlSize(.large).tint(Ink.action)
        }
    }
}

private struct Side: ViewModifier {
    let floating: Bool
    let shape: ButtonBorderShape

    func body(content: Content) -> some View {
        if #available(iOS 26, *), floating {
            content.buttonStyle(.glass).buttonBorderShape(shape).controlSize(.large)
        } else {
            content.buttonStyle(.bordered).buttonBorderShape(shape).controlSize(.large)
        }
    }
}
