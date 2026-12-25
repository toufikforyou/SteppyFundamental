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
                    Text(colored(line.isEmpty ? " " : line))
                        .font(.code(.subheadline))
                        .fixedSize()
                        .padding(.horizontal, 16)
                        .padding(.vertical, 3)
                        .frame(minWidth: room, maxWidth: .infinity, alignment: .leading)
                        .background(marked(row) ? mark : .clear)
                }
            }
        }
        .onGeometryChange(for: CGFloat.self) { $0.size.width } action: { room = $0 }
        .padding(.vertical, 14)
        .background(Tint.code)
        .clipShape(.rect(cornerRadius: Space.corner))
    }
}

struct Tests: View {
    let tests: [TestLine]
    let issue: CodeIssue?
    @Environment(\.speech) private var speech

    var body: some View {
        if let issue {
            Card(color: Tint.notYetSoft) {
                Label(words.onLine(line: issue.line, message: issue.message, speech: speech), systemImage: "exclamationmark.triangle.fill")
                    .fontWeight(.semibold)
                    .foregroundStyle(Tint.notYet)
            }
        }
        Rows(items: tests) { _, test in
            HStack(spacing: 12) {
                Image(systemName: symbol(test)).font(.title3).foregroundStyle(color(test)).accessibilityHidden(true)
                Text(test.input.isEmpty ? "( )" : test.input).font(.code(.subheadline))
                Spacer(minLength: 0)
                Text(label(test)).font(.subheadline).foregroundStyle(color(test)).multilineTextAlignment(.trailing)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
            .frame(minHeight: 50)
            .accessibilityElement(children: .combine)
        }
    }

    private func label(_ test: TestLine) -> String {
        if test.status == .passed { return words.passed[speech] }
        return words.got(value: test.status == .waiting ? "" : test.got, expected: test.expected, speech: speech)
    }

    private func symbol(_ test: TestLine) -> String {
        if test.status == .passed { return "checkmark.circle.fill" }
        return test.status == .waiting ? "circle.dashed" : "xmark.circle.fill"
    }

    private func color(_ test: TestLine) -> Color {
        if test.status == .passed { return Tint.right }
        return test.status == .waiting ? .secondary : Tint.notYet
    }
}
