import Shared
import SwiftUI

struct CodeEditor: View {
    let source: String
    let onEdit: (String) -> Void
    @Environment(\.speech) private var speech

    var body: some View {
        CodeField(source: source, hideLabel: words.hideKeys[speech], onEdit: onEdit)
            .background(Tint.code)
            .clipShape(.rect(cornerRadius: Space.corner))
    }
}

private final class KeyRow: UIInputView {
    init(keys: [String], hideLabel: String, onKey: @escaping (String) -> Void, onHide: @escaping () -> Void) {
        super.init(frame: CGRect(x: 0, y: 0, width: 0, height: 54), inputViewStyle: .keyboard)
        allowsSelfSizing = true
        let buttons = keys.map { key in
            var look = UIButton.Configuration.gray()
            look.attributedTitle = AttributedString(key, attributes: AttributeContainer([.font: UIFont.monospacedSystemFont(ofSize: 16, weight: .medium)]))
            look.baseForegroundColor = .label
            return button(look) { onKey(key) }
        }
        var look = UIButton.Configuration.plain()
        look.image = UIImage(systemName: "keyboard.chevron.compact.down")
        look.baseForegroundColor = .label
        let hide = button(look, action: onHide)
        hide.accessibilityLabel = hideLabel
        let row = UIStackView(arrangedSubviews: buttons + [hide])
        row.distribution = .fillEqually
        row.spacing = 6
        row.translatesAutoresizingMaskIntoConstraints = false
        addSubview(row)
        NSLayoutConstraint.activate([
            row.leadingAnchor.constraint(equalTo: safeAreaLayoutGuide.leadingAnchor, constant: 8),
            row.trailingAnchor.constraint(equalTo: safeAreaLayoutGuide.trailingAnchor, constant: -8),
            row.topAnchor.constraint(equalTo: topAnchor, constant: 5),
            row.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -5),
            row.heightAnchor.constraint(equalToConstant: 44),
        ])
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError()
    }

    private func button(_ look: UIButton.Configuration, action: @escaping () -> Void) -> UIButton {
        var look = look
        look.contentInsets = .zero
        return UIButton(configuration: look, primaryAction: UIAction { _ in
            UIDevice.current.playInputClick()
            action()
        })
    }
}

extension KeyRow: UIInputViewAudioFeedback {
    var enableInputClicksWhenVisible: Bool { true }
}

private final class CodeTextView: UITextView {
    override func closestPosition(to point: CGPoint) -> UITextPosition? {
        point.y > caretRect(for: endOfDocument).maxY ? endOfDocument : super.closestPosition(to: point)
    }
}

private struct CodeField: UIViewRepresentable {
    let source: String
    let hideLabel: String
    let onEdit: (String) -> Void

    func makeCoordinator() -> Coordinator { Coordinator(onEdit) }

    func makeUIView(context: Context) -> UITextView {
        let view = CodeTextView(usingTextLayoutManager: false)
        view.delegate = context.coordinator
        view.backgroundColor = .clear
        view.tintColor = UIColor(Ink.action)
        view.textContainerInset = UIEdgeInsets(top: 16, left: 12, bottom: 16, right: 12)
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
        let coordinator = context.coordinator
        view.inputAccessoryView = KeyRow(
            keys: Typing.shared.keys,
            hideLabel: hideLabel,
            onKey: { [weak view] in if let view { coordinator.press($0, in: view) } },
            onHide: { [weak view] in view?.resignFirstResponder() }
        )
        coordinator.show(source, cursor: (source as NSString).length, in: view)
        return view
    }

    func updateUIView(_ view: UITextView, context: Context) {
        let coordinator = context.coordinator
        coordinator.onEdit = onEdit
        if view.text != source { coordinator.show(source, cursor: (source as NSString).length, in: view) }
    }

    func sizeThatFits(_ proposal: ProposedViewSize, uiView: UITextView, context: Context) -> CGSize? {
        guard let width = proposal.width else { return nil }
        return CGSize(width: width, height: max(168, uiView.sizeThatFits(CGSize(width: width, height: .greatestFiniteMagnitude)).height))
    }

    final class Coordinator: NSObject, UITextViewDelegate {
        var onEdit: (String) -> Void

        init(_ onEdit: @escaping (String) -> Void) {
            self.onEdit = onEdit
        }

        func show(_ code: String, cursor: Int, in view: UITextView) {
            view.attributedText = NSAttributedString(string: code)
            paint(view)
            view.selectedRange = NSRange(location: cursor, length: 0)
        }

        func press(_ key: String, in view: UITextView) {
            let range = view.selectedRange
            apply(Typing.shared.press(key: key, text: view.text, start: Int32(range.location), end: Int32(range.location + range.length)), in: view)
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
            let base = UIFont.monospacedSystemFont(ofSize: 15, weight: .regular)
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
