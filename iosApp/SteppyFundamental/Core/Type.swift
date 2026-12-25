import SwiftUI

typealias Text = SwiftUI.Text

extension Font {
    static func code(_ style: Font.TextStyle = .body) -> Font {
        .system(style, design: .monospaced)
    }
}
