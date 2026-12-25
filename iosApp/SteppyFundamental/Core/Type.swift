import SwiftUI

enum TextWeight: String {
    case regular = "Regular"
    case medium = "Medium"
    case semibold = "SemiBold"
    case bold = "Bold"
}

extension Font {
    static func anek(_ size: CGFloat, _ weight: TextWeight = .regular) -> Font {
        .custom("SteppyAnek-\(weight.rawValue)", size: size, relativeTo: .body)
    }

    static func display(_ size: CGFloat) -> Font {
        .custom("SteppyAnekDisplay-ExtraBold", size: size, relativeTo: .title)
    }

    static func mono(_ size: CGFloat, _ weight: TextWeight = .semibold) -> Font {
        .custom("SteppyMono-\(weight.rawValue)", size: size, relativeTo: .body)
    }
}

struct Title: View {
    let text: String
    var size: CGFloat = 28
    var color = Tint.text

    init(_ text: String, size: CGFloat = 28, color: Color = Tint.text) {
        self.text = text
        self.size = size
        self.color = color
    }

    var body: some View {
        SwiftUI.Text(text)
            .font(.display(size))
            .foregroundStyle(color)
            .fixedSize(horizontal: false, vertical: true)
            .accessibilityAddTraits(.isHeader)
    }
}

struct Copy: View {
    let text: String
    var size: CGFloat = 17
    var weight = TextWeight.regular
    var color = Tint.text

    init(_ text: String, size: CGFloat = 17, weight: TextWeight = .regular, color: Color = Tint.text) {
        self.text = text
        self.size = size
        self.weight = weight
        self.color = color
    }

    var body: some View {
        SwiftUI.Text(text)
            .font(.anek(size, weight))
            .foregroundStyle(color)
            .fixedSize(horizontal: false, vertical: true)
    }
}

struct Mono: View {
    let text: String
    var size: CGFloat = 15
    var color = Tint.text

    init(_ text: String, size: CGFloat = 15, color: Color = Tint.text) {
        self.text = text
        self.size = size
        self.color = color
    }

    var body: some View {
        SwiftUI.Text(text)
            .font(.mono(size))
            .foregroundStyle(color)
    }
}
