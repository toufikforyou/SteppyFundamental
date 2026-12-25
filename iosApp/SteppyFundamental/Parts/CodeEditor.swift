import Shared
import SwiftUI

struct CodeEditor: View {
    let source: String
    let onEdit: (String) -> Void
    @State private var pressed: KeyPress?

    var body: some View {
        VStack(spacing: 8) {
            CodeField(source: source, onEdit: onEdit, pressed: $pressed)
                .background(Tint.code)
                .clipShape(SteppedShape())
            HStack(spacing: 6) {
                ForEach(Typing.shared.keys, id: \.self) { key in
                    Button { pressed = KeyPress(key: key) } label: {
                        Mono(key, size: 14)
                            .lineLimit(1)
                            .frame(maxWidth: .infinity, minHeight: 44)
                            .background(Tint.surface)
                    }
                    .buttonStyle(PressStyle())
                }
            }
        }
    }
}

struct KeyPress: Equatable {
    let id = UUID()
    let key: String
}

private final class CodeTextView: UITextView {
    override func closestPosition(to point: CGPoint) -> UITextPosition? {
        point.y > caretRect(for: endOfDocument).maxY ? endOfDocument : super.closestPosition(to: point)
    }
}

private struct CodeField: UIViewRepresentable {
    let source: String
    let onEdit: (String) -> Void
    @Binding var pressed: KeyPress?

    func makeCoordinator() -> Coordinator { Coordinator(onEdit) }

    func makeUIView(context: Context) -> UITextView {
        let view = CodeTextView(usingTextLayoutManager: false)
        view.delegate = context.coordinator
        view.backgroundColor = .clear
        view.tintColor = UIColor(Ink.action)
        view.textContainerInset = UIEdgeInsets(top: 14, left: 10, bottom: 14, right: 10)
        view.autocapitalizationType = .none
        view.autocorrectionType = .no
        view.spellCheckingType = .no
        view.smartQuotesType = .no
        view.smartDashesType = .no
        view.smartInsertDeleteType = .no
        view.keyboardType = .asciiCapable
        view.isScrollEnabled = false
        view.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        view.accessibilityLabel = "Code"
        context.coordinator.show(source, cursor: (source as NSString).length, in: view)
        return view
    }

    func updateUIView(_ view: UITextView, context: Context) {
        let coordinator = context.coordinator
        coordinator.onEdit = onEdit
        if view.text != source { coordinator.show(source, cursor: (source as NSString).length, in: view) }
        if let press = pressed, press != coordinator.handled {
            coordinator.handled = press
            let range = view.selectedRange
            let typed = Typing.shared.press(key: press.key, text: view.text, start: Int32(range.location), end: Int32(range.location + range.length))
            DispatchQueue.main.async { coordinator.apply(typed, in: view) }
        }
    }

    func sizeThatFits(_ proposal: ProposedViewSize, uiView: UITextView, context: Context) -> CGSize? {
        guard let width = proposal.width else { return nil }
        return CGSize(width: width, height: max(168, uiView.sizeThatFits(CGSize(width: width, height: .greatestFiniteMagnitude)).height))
    }

    final class Coordinator: NSObject, UITextViewDelegate {
        var onEdit: (String) -> Void
        var handled: KeyPress?

        init(_ onEdit: @escaping (String) -> Void) {
            self.onEdit = onEdit
        }

        func show(_ code: String, cursor: Int, in view: UITextView) {
            view.attributedText = NSAttributedString(string: code)
            paint(view)
            view.selectedRange = NSRange(location: cursor, length: 0)
        }

        func apply(_ typed: Typed, in view: UITextView) {
            show(typed.text, cursor: Int(typed.cursor), in: view)
            view.invalidateIntrinsicContentSize()
            onEdit(typed.text)
        }

        func textViewDidBeginEditing(_ view: UITextView) {
            DispatchQueue.main.async {
                guard view.selectedRange == NSRange(location: 0, length: 0) else { return }
                view.selectedRange = NSRange(location: (view.text as NSString).length, length: 0)
            }
        }

        func textViewDidChange(_ view: UITextView) {
            if view.markedTextRange == nil { paint(view) }
            onEdit(view.text)
        }

        func textView(_ view: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
            let start = Int32(range.location)
            let end = Int32(range.location + range.length)
            if text == "\n" {
                apply(Typing.shared.newline(text: view.text, start: start, end: end), in: view)
                return false
            }
            if text.isEmpty, range.length == 1, view.selectedRange.length == 0, let shorter = Typing.shared.backspace(text: view.text, cursor: end) {
                apply(shorter, in: view)
                return false
            }
            return true
        }

        private func paint(_ view: UITextView) {
            let base = UIFont(name: "SteppyMono-Regular", size: 14) ?? .monospacedSystemFont(ofSize: 14, weight: .regular)
            let spacing = NSMutableParagraphStyle()
            spacing.lineSpacing = 4
            let plain: [NSAttributedString.Key: Any] = [.font: UIFontMetrics.default.scaledFont(for: base), .foregroundColor: UIColor(Ink.code), .paragraphStyle: spacing]
            let storage = view.textStorage
            storage.beginEditing()
            storage.setAttributes(plain, range: NSRange(location: 0, length: storage.length))
            for span in Highlighter.shared.spans(code: storage.string) {
                storage.addAttribute(.foregroundColor, value: UIColor(argb: span.color), range: NSRange(location: Int(span.start), length: Int(span.end - span.start)))
            }
            storage.endEditing()
            view.typingAttributes = plain
        }
    }
}
