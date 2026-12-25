import Shared
import SwiftUI

struct Glyph: View {
    let icon: Icon
    var tint = Tint.text
    var size: CGFloat = 26
    var fill: Color?
    var weight: CGFloat = 2.6

    var body: some View {
        Canvas { context, area in
            var path = SwiftUI.Path()
            for line in icon.lines {
                path.addLines(line.dots.map { CGPoint(x: CGFloat($0.x), y: CGFloat($0.y)) })
                if line.closed { path.closeSubpath() }
            }
            context.scaleBy(x: area.width / CGFloat(Icon.companion.SIZE), y: area.height / CGFloat(Icon.companion.SIZE))
            if icon.solid {
                context.fill(path, with: .color(tint))
            } else {
                if let fill { context.fill(path, with: .color(fill)) }
                context.stroke(path, with: .color(tint), lineWidth: weight)
            }
        }
        .frame(width: size, height: size)
        .accessibilityHidden(true)
    }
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

struct Meter: View {
    let filled: Int
    let count: Int
    var label = ""
    var on = Tint.text
    var off = Tint.border

    var body: some View {
        HStack(alignment: .bottom, spacing: 2) {
            ForEach(0..<count, id: \.self) { index in
                Rectangle()
                    .fill(index < filled ? on : off)
                    .frame(width: 9, height: 8 * CGFloat(index + 1))
            }
        }
        .accessibilityElement()
        .accessibilityLabel(label)
        .accessibilityHidden(label.isEmpty)
    }
}
