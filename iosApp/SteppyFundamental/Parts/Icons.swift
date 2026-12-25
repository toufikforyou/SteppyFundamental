import Shared
import SwiftUI

extension Family {
    var symbol: String {
        if self == .search { return "magnifyingglass" }
        if self == .sort { return "arrow.up.arrow.down" }
        if self == .structure { return "square.stack.3d.up.fill" }
        if self == .graph { return "point.3.connected.trianglepath.dotted" }
        return "arrow.left.and.right"
    }

    var color: Color { Ink.stages[self == .structure ? 1 : 2] }
}

struct TikImage: View {
    let tik: Tik
    let width: CGFloat
    @Environment(\.speech) private var speech

    var body: some View {
        PixelImage(art: tik, label: words.tik[speech], width: width)
    }
}

struct LogoImage: View {
    let width: CGFloat
    @Environment(\.speech) private var speech

    var body: some View {
        PixelImage(art: Logo.shared, label: words.logo[speech], width: width)
    }
}

private struct PixelImage: View {
    let art: PixelArt
    let label: String
    let width: CGFloat

    var body: some View {
        let columns = CGFloat(art.columns)
        let rows = CGFloat(art.rows)
        Canvas { context, area in
            let pixel = area.width / columns
            for dot in art.pixels {
                let box = CGRect(x: CGFloat(dot.x) * pixel, y: CGFloat(dot.y) * pixel, width: CGFloat(dot.width) * pixel, height: pixel)
                context.fill(SwiftUI.Path(box), with: .color(Color(argb: dot.color)), style: FillStyle(antialiased: false))
            }
        }
        .frame(width: width, height: width * rows / columns)
        .accessibilityElement()
        .accessibilityLabel(label)
        .accessibilityAddTraits(.isImage)
    }
}

struct Strength: View {
    let filled: Int
    let count: Int
    var label = ""

    var body: some View {
        Image(systemName: "cellularbars", variableValue: Double(filled) / Double(count))
            .foregroundStyle(Tint.accent)
            .accessibilityLabel(label)
            .accessibilityHidden(label.isEmpty)
    }
}
