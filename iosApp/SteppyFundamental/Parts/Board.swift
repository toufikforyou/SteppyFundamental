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
        HStack(alignment: .bottom, spacing: 6) {
            ForEach(Array(cells.enumerated()), id: \.offset) { index, cell in
                if let onPick {
                    Button { onPick(index) } label: { bar(cell) }.buttonStyle(.plain)
                } else {
                    bar(cell)
                }
            }
        }
        .frame(height: height, alignment: .bottom)
    }

    private func bar(_ cell: Cell) -> some View {
        Text(cell.label)
            .font(.system(cell.label.count > 2 ? .footnote : .body, design: .rounded).weight(.semibold))
            .foregroundStyle(cell.tone == .wrong ? Ink.paper : Ink.dark)
            .lineLimit(1)
            .minimumScaleFactor(0.6)
            .padding(.bottom, 6)
            .frame(maxWidth: .infinity)
            .frame(height: 34 + (height - 34) * CGFloat(cell.height), alignment: .bottom)
            .background(Tint.bar(cell.tone), in: .rect(cornerRadius: 8))
            .animation(.snappy(duration: 0.25), value: cell)
    }
}

private struct Cells: View {
    let cells: [Cell]
    let height: CGFloat

    var body: some View {
        HStack(spacing: 6) {
            ForEach(Array(cells.enumerated()), id: \.offset) { _, cell in
                Text(cell.label)
                    .font(.system(cell.label.count > 2 ? .footnote : .title3, design: .rounded).weight(.semibold))
                    .foregroundStyle(cell.tone == .wrong ? Ink.paper : Ink.dark)
                    .lineLimit(2)
                    .minimumScaleFactor(0.6)
                    .frame(maxWidth: 60, minHeight: 56)
                    .background(Tint.bar(cell.tone), in: .rect(cornerRadius: 12))
                    .animation(.snappy(duration: 0.25), value: cell)
            }
        }
        .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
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
                    context.stroke(path, with: .color(Color(.systemGray3)), style: StrokeStyle(lineWidth: 3, lineCap: .round))
                }
            }
            ForEach(frame.nodes, id: \.label) { node in
                Text(node.label)
                    .font(.system(.title3, design: .rounded).weight(.semibold))
                    .foregroundStyle(node.tone == .wrong ? Ink.paper : Ink.dark)
                    .frame(width: 46, height: 46)
                    .background(Tint.bar(node.tone), in: .circle)
                    .position(x: CGFloat(node.x) * area.size.width, y: CGFloat(node.y) * area.size.height)
                    .animation(.snappy(duration: 0.25), value: node)
            }
        }
        .frame(height: height)
    }
}

struct Variables: View {
    let variables: [Variable]

    var body: some View {
        Flow(spacing: 6) {
            ForEach(variables, id: \.name) { variable in
                HStack(alignment: .firstTextBaseline, spacing: 6) {
                    Text(variable.name).foregroundStyle(.secondary)
                    Text(variable.value).fontWeight(.semibold)
                }
                .font(.code(.footnote))
                .padding(.horizontal, 12)
                .padding(.vertical, 7)
                .background(Tint.fill, in: .rect(cornerRadius: 14))
                .accessibilityElement(children: .combine)
            }
        }
        .frame(minHeight: 32, alignment: .top)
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
