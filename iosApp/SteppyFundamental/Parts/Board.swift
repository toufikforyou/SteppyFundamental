import Shared
import SwiftUI

struct BoardView: View {
    let frame: Shared.Frame
    var height: CGFloat = 208

    var body: some View {
        Group {
            if frame.kind == .bars {
                Bars(cells: frame.cells, height: height)
            } else if frame.kind == .cells {
                Cells(cells: frame.cells, height: height * 0.56)
            } else if frame.kind == .graph {
                Graph(frame: frame, height: height * 1.2)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel((frame.cells.map(\.label) + frame.nodes.map(\.label)).joined(separator: ", "))
    }
}

struct Bars: View {
    let cells: [Cell]
    let height: CGFloat
    var onPick: ((Int) -> Void)?

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .bottom, spacing: 6) {
                ForEach(Array(cells.enumerated()), id: \.offset) { index, cell in
                    if let onPick {
                        Button { onPick(index) } label: { bar(cell) }.buttonStyle(PressStyle())
                    } else {
                        bar(cell)
                    }
                }
            }
            .frame(height: height, alignment: .bottom)
            Rectangle().fill(Tint.text).frame(height: 4)
        }
    }

    private func bar(_ cell: Cell) -> some View {
        ZStack(alignment: .bottom) {
            Tint.bar(cell.tone)
            Color.white.opacity(0.45).frame(height: 7).frame(maxHeight: .infinity, alignment: .top)
            Mono(cell.label, size: cell.label.count > 2 ? 13 : 17, color: cell.tone == .wrong ? Ink.paper : Ink.dark)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
                .padding(.bottom, 4)
        }
        .frame(maxWidth: .infinity)
        .frame(height: 34 + (height - 34) * CGFloat(cell.height))
        .animation(.easeOut(duration: 0.2), value: cell)
    }
}

private struct Cells: View {
    let cells: [Cell]
    let height: CGFloat

    var body: some View {
        HStack(spacing: 6) {
            ForEach(Array(cells.enumerated()), id: \.offset) { _, cell in
                Mono(cell.label, size: cell.label.count > 2 ? 13 : 18, color: Ink.dark)
                    .lineLimit(2)
                    .minimumScaleFactor(0.6)
                    .frame(maxWidth: 60, minHeight: 60)
                    .background(Tint.bar(cell.tone))
                    .animation(.easeOut(duration: 0.2), value: cell)
            }
        }
        .padding(.horizontal, 10)
        .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
        .background(Tint.surface)
    }
}

private struct Graph: View {
    let frame: Shared.Frame
    let height: CGFloat

    var body: some View {
        GeometryReader { area in
            Canvas { context, size in
                for edge in frame.edges {
                    var path = SwiftUI.Path()
                    path.move(to: CGPoint(x: CGFloat(edge.fromX) * size.width, y: CGFloat(edge.fromY) * size.height))
                    path.addLine(to: CGPoint(x: CGFloat(edge.toX) * size.width, y: CGFloat(edge.toY) * size.height))
                    context.stroke(path, with: .color(Tint.border), lineWidth: 4)
                }
            }
            ForEach(frame.nodes, id: \.label) { node in
                Mono(node.label, size: 18, color: Ink.dark)
                    .frame(width: 46, height: 46)
                    .background(Tint.bar(node.tone))
                    .position(x: CGFloat(node.x) * area.size.width, y: CGFloat(node.y) * area.size.height)
                    .animation(.easeOut(duration: 0.2), value: node)
            }
        }
        .frame(height: height)
        .background(Tint.surface)
    }
}

struct Variables: View {
    let variables: [Variable]

    var body: some View {
        Flow(spacing: 6) {
            ForEach(variables, id: \.name) { variable in
                HStack(alignment: .firstTextBaseline, spacing: 8) {
                    Mono(variable.name, size: 14, color: Tint.quiet)
                    Mono(variable.value, size: 14)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 6)
                .frame(minHeight: 36)
                .background(Tint.surface)
                .accessibilityElement(children: .combine)
            }
        }
        .frame(minHeight: 36, alignment: .top)
    }
}

struct Flow: Layout {
    var spacing: CGFloat

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let width = proposal.width ?? .infinity
        let places = arrange(subviews, width: width)
        let bottom = zip(places, subviews).map { place, view in place.y + size(view, width).height }.max() ?? 0
        return CGSize(width: proposal.width ?? 0, height: bottom)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        for (place, view) in zip(arrange(subviews, width: bounds.width), subviews) {
            view.place(at: CGPoint(x: bounds.minX + place.x, y: bounds.minY + place.y), proposal: ProposedViewSize(width: bounds.width, height: nil))
        }
    }

    private func size(_ view: LayoutSubview, _ width: CGFloat) -> CGSize {
        view.sizeThatFits(ProposedViewSize(width: width, height: nil))
    }

    private func arrange(_ subviews: Subviews, width: CGFloat) -> [CGPoint] {
        var places: [CGPoint] = []
        var x: CGFloat = 0
        var y: CGFloat = 0
        var tallest: CGFloat = 0
        for view in subviews {
            let box = size(view, width)
            if x > 0, x + box.width > width {
                x = 0
                y += tallest + spacing
                tallest = 0
            }
            places.append(CGPoint(x: x, y: y))
            x += box.width + spacing
            tallest = max(tallest, box.height)
        }
        return places
    }
}
