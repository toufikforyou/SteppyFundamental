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
    static let background = Color { $0.background }
    static let surface = Color { $0.surface }
    static let raised = Color { $0.raised }
    static let border = Color { $0.border }
    static let text = Color { $0.text }
    static let quiet = Color { $0.quiet }
    static let selected = Color { $0.selected }
    static let onSelected = Color { $0.onSelected }
    static let right = Color { $0.right }
    static let rightSoft = Color { $0.rightSoft }
    static let notYet = Color { $0.notYet }
    static let notYetSoft = Color { $0.notYetSoft }
    static let banner = Color { $0.banner }
    static let ahead = Color { $0.ahead }
    static let aheadTop = Color { $0.aheadTop }
    static let aheadText = Color { $0.aheadText }
    static let done = Color { $0.done }
    static let doneTop = Color { $0.doneTop }
    static let doneText = Color { $0.doneText }
    static let code = Color { $0.code }

    static func bar(_ tone: Tone) -> Color {
        Color { Palette.companion.bar(tone: tone, palette: $0) }
    }
}

enum Ink {
    static let dark = Color(argb: Palette.companion.INK)
    static let paper = Color(argb: Palette.companion.PAPER)
    static let action = Color(argb: Palette.companion.ACTION)
    static let actionTop = Color(argb: Palette.companion.ACTION_TOP)
    static let code = Color(argb: Palette.companion.CODE_TEXT)
    static let codeLine = Color(argb: Palette.companion.CODE_LINE)
    static let codeSlot = Color(argb: Palette.companion.CODE_SLOT)
    static let codeMistake = Color(argb: Palette.companion.CODE_MISTAKE)
    static let bannerQuiet = Color(argb: Palette.companion.BANNER_QUIET)
    static let stages = Palette.companion.stages.map { Color(argb: $0.int64Value) }
}

enum Space {
    static let edge: CGFloat = 24
    static let button: CGFloat = 56
    static let touch: CGFloat = 48
    static let reading: CGFloat = 560
}

struct SteppedShape: Shape {
    func path(in rect: CGRect) -> SwiftUI.Path {
        let step: CGFloat = 4
        let right = rect.maxX
        let bottom = rect.maxY
        var path = SwiftUI.Path()
        path.addLines([
            CGPoint(x: 0, y: 2 * step), CGPoint(x: step, y: 2 * step), CGPoint(x: step, y: step), CGPoint(x: 2 * step, y: step), CGPoint(x: 2 * step, y: 0),
            CGPoint(x: right - 2 * step, y: 0), CGPoint(x: right - 2 * step, y: step), CGPoint(x: right - step, y: step), CGPoint(x: right - step, y: 2 * step), CGPoint(x: right, y: 2 * step),
            CGPoint(x: right, y: bottom - 2 * step), CGPoint(x: right - step, y: bottom - 2 * step), CGPoint(x: right - step, y: bottom - step), CGPoint(x: right - 2 * step, y: bottom - step), CGPoint(x: right - 2 * step, y: bottom),
            CGPoint(x: 2 * step, y: bottom), CGPoint(x: 2 * step, y: bottom - step), CGPoint(x: step, y: bottom - step), CGPoint(x: step, y: bottom - 2 * step), CGPoint(x: 0, y: bottom - 2 * step),
        ])
        path.closeSubpath()
        return path
    }
}
