import Shared
import SwiftUI

extension Color {
    init(argb: Int64) {
        self.init(uiColor: UIColor(argb: argb))
    }

    fileprivate init(_ pick: @escaping (Palette) -> Int64) {
        self.init(uiColor: UIColor { traits in
            UIColor(argb: pick(traits.userInterfaceStyle == .dark ? Palette.companion.dark : Palette.companion.light))
        })
    }
}

extension UIColor {
    convenience init(argb: Int64) {
        self.init(
            red: CGFloat((argb >> 16) & 0xFF) / 255,
            green: CGFloat((argb >> 8) & 0xFF) / 255,
            blue: CGFloat(argb & 0xFF) / 255,
            alpha: CGFloat((argb >> 24) & 0xFF) / 255
        )
    }
}

enum Tint {
    static let background = Color(.systemGroupedBackground)
    static let card = Color(.secondarySystemGroupedBackground)
    static let panel = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark ? .tertiarySystemGroupedBackground : .secondarySystemGroupedBackground
    })
    static let fill = Color(.tertiarySystemFill)
    static let accent = Color { $0.selected }
    static let right = Color { $0.right }
    static let rightSoft = Color { $0.rightSoft }
    static let notYet = Color { $0.notYet }
    static let notYetSoft = Color { $0.notYetSoft }
    static let code = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark ? .secondarySystemGroupedBackground : UIColor(argb: Palette.companion.light.code)
    })

    static func bar(_ tone: Tone) -> Color {
        Color { Palette.companion.bar(tone: tone, palette: $0) }
    }
}

enum Ink {
    static let dark = Color(argb: Palette.companion.INK)
    static let paper = Color(argb: Palette.companion.PAPER)
    static let action = Color(argb: Palette.companion.ACTION)
    static let code = Color(argb: Palette.companion.CODE_TEXT)
    static let codeLine = Color(argb: Palette.companion.CODE_LINE)
    static let codeSlot = Color(argb: Palette.companion.CODE_SLOT)
    static let codeMistake = Color(argb: Palette.companion.CODE_MISTAKE)
    static let stages = Palette.companion.stages.map { Color(argb: $0.int64Value) }
}

enum Space {
    static let edge: CGFloat = 20
    static let corner: CGFloat = 24
    static let reading: CGFloat = 640
}
