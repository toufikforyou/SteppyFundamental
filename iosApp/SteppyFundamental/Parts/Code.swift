import Shared
import SwiftUI

func colored(_ code: String) -> AttributedString {
    var text = AttributedString(code)
    text.foregroundColor = Ink.code
    for span in Highlighter.shared.spans(code: code) {
        let range = NSRange(location: Int(span.start), length: Int(span.end - span.start))
        if let bounds = Range(range, in: code), let part = Range(bounds, in: text) {
            text[part].foregroundColor = Color(argb: span.color)
        }
    }
    return text
}

struct CodePanel: View {
    let lines: [String]
    var mark = Ink.codeLine
    var marked: (Int) -> Bool = { _ in false }
    @State private var room: CGFloat = 0

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            VStack(alignment: .leading, spacing: 0) {
                ForEach(Array(lines.enumerated()), id: \.offset) { row, line in
                    SwiftUI.Text(colored(line.isEmpty ? " " : line))
                        .font(.mono(14, .regular))
                        .fixedSize()
                        .padding(.horizontal, 14)
                        .padding(.vertical, 2)
                        .frame(minWidth: room, maxWidth: .infinity, alignment: .leading)
                        .background(marked(row) ? mark : .clear)
                }
            }
        }
        .onGeometryChange(for: CGFloat.self) { $0.size.width } action: { room = $0 }
        .padding(.vertical, 12)
        .background(Tint.code)
        .clipShape(SteppedShape())
    }
}

struct Tests: View {
    let tests: [TestLine]
    let issue: CodeIssue?
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let issue {
                Copy(words.onLine(line: issue.line, message: issue.message, speech: speech), size: 16, weight: .semibold, color: Tint.notYet)
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Tint.notYetSoft)
            }
            ForEach(Array(tests.enumerated()), id: \.offset) { _, test in
                HStack(spacing: 12) {
                    Mono(test.input.isEmpty ? "( )" : test.input, size: 14)
                    Spacer(minLength: 0)
                    Copy(label(test), size: 15, weight: .bold, color: color(test)).multilineTextAlignment(.trailing)
                }
                .padding(.vertical, 8)
                .frame(minHeight: 50)
                .accessibilityElement(children: .combine)
                Rule()
            }
        }
    }

    private func label(_ test: TestLine) -> String {
        if test.status == .passed { return words.passed[speech] }
        return words.got(value: test.status == .waiting ? "" : test.got, expected: test.expected, speech: speech)
    }

    private func color(_ test: TestLine) -> Color {
        if test.status == .passed { return Tint.right }
        return test.status == .waiting ? Tint.quiet : Tint.notYet
    }
}
