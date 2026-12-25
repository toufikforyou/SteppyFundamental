import Shared
import SwiftUI

struct ReviewTab: View {
    let start: (LessonEntry) -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        Screen(spacing: 0) {
            Title(words.review[speech], size: 34).padding(.horizontal, Space.edge).padding(.top, 16).padding(.bottom, 12)
        } content: {
            if state.due.isEmpty {
                TikSays(tik: .idle, text: (state.resting.isEmpty ? words.reviewEmpty : words.nothingDue)[speech])
            } else {
                ActionCard {
                    HStack(spacing: 12) {
                        Title(words.readyToReview(count: Int32(state.due.count), speech: speech), size: 25, color: Ink.dark)
                        Spacer(minLength: 0)
                        TikImage(tik: .idle, width: 84)
                    }
                    .padding(.bottom, 16)
                    BigButton(words.start[speech], look: .ink) { start(.review) }
                }
            }
            Copy(words.reviewGaps[speech], color: Tint.quiet).padding(.vertical, 16)
            ForEach(state.due + state.resting, id: \.lesson.id, content: row)
        } footer: {
            EmptyView()
        }
    }

    @ViewBuilder
    private func row(_ item: ReviewItem) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 0) {
                Copy(item.lesson.title[speech], size: 18, weight: .bold)
                Copy(words.lastSeen(daysAgo: item.daysAgo, speech: speech), size: 15, color: Tint.quiet)
            }
            Spacer()
            Meter(filled: Int(item.strength), count: 4, label: words.strength(count: item.strength, speech: speech))
        }
        .padding(.vertical, 8)
        .frame(minHeight: 66)
        Rule()
    }
}

struct MeTab: View {
    let open: (Route) -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        let hands = app.store.algorithms.filter { !$0.decisions.isEmpty }.count
        Screen {
            Title(words.climb[speech], size: 34).padding(.horizontal, Space.edge).padding(.top, 16).padding(.bottom, 12)
        } content: {
            HStack(spacing: 6) { ForEach(state.week, id: \.index, content: day) }
            if state.tailLost {
                TikSays(tik: .oops, text: words.tailLost[speech])
            } else {
                Copy(words.inARow(count: state.streak, speech: speech) + " " + words.restRule[speech])
            }
            Staircase(stages: state.stages)
            Copy(words.onStage(number: state.stage.number, name: state.stage.name[speech], speech: speech))
            HStack(spacing: 12) {
                Card(color: Tint.banner) {
                    Title(words.share(count: Int32(state.byHand.count), total: Int32(hands), speech: speech), size: 28, color: Ink.paper)
                    Copy(words.handCount[speech], size: 16, color: Ink.bannerQuiet)
                }
                Card(color: Tint.surface) {
                    Title(words.share(count: state.reviewsRight, total: state.reviewsDone, speech: speech), size: 28)
                    Copy(words.reviewCount[speech], size: 16, color: Tint.quiet)
                }
            }
            .fixedSize(horizontal: false, vertical: true)
            VStack(spacing: 0) {
                setting(words.appLanguage, speech == .bangla ? "বাংলা" : "English") {
                    app.store.speak(speech: speech == .bangla ? .english : .bangla)
                }
                setting(words.codeLanguage, state.language) { open(.languages(stage: 0)) }
            }
        } footer: {
            EmptyView()
        }
    }

    @ViewBuilder
    private func setting(_ label: Txt, _ value: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack {
                Copy(label[speech], weight: .semibold)
                Spacer()
                Copy(value, weight: .bold, color: Tint.selected)
            }
            .frame(minHeight: 56)
        }
        .buttonStyle(PressStyle())
        Rule()
    }

    private func day(_ day: WeekDay) -> some View {
        VStack(spacing: 6) {
            Copy(words.weekdays[Int(day.index)][speech], size: 14, weight: .semibold, color: Tint.quiet)
            ZStack {
                if day.status == .done {
                    Tint.text
                    Glyph(icon: .tick, tint: Tint.background, weight: 3.4)
                } else if day.status == .rest {
                    Tint.raised
                    small(words.rest, Tint.text)
                } else if day.status == .today {
                    Ink.action
                    small(words.today, Ink.dark)
                } else {
                    Tint.surface
                }
            }
            .frame(height: 44)
        }
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .combine)
    }

    private func small(_ text: Txt, _ color: Color) -> some View {
        SwiftUI.Text(text[speech]).font(.anek(12, .bold)).foregroundStyle(color).lineLimit(1).minimumScaleFactor(0.6)
    }
}

private struct Staircase: View {
    let stages: [StageCount]
    @Environment(\.speech) private var speech

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .bottom, spacing: 6) {
                ForEach(Array(stages.enumerated()), id: \.offset) { index, count in
                    let height = 60 + 30 * CGFloat(index)
                    let share = count.total == 0 ? 0 : CGFloat(count.done) / CGFloat(count.total)
                    Ink.stages[index].opacity(0.28)
                        .frame(height: height)
                        .overlay(alignment: .bottom) { Ink.stages[index].frame(height: height * share) }
                }
            }
            Rectangle().fill(Tint.text).frame(height: 4)
            HStack(alignment: .top, spacing: 6) {
                ForEach(stages, id: \.stage.number) { count in
                    VStack(spacing: 0) {
                        Copy(Digits.shared.of(text: "\(count.stage.number)", speech: speech), size: 16, weight: .bold)
                        Copy(count.total == 0 ? words.later[speech] : words.share(count: count.done, total: count.total, speech: speech), size: 15, color: Tint.quiet)
                    }
                    .frame(maxWidth: .infinity)
                    .accessibilityElement()
                    .accessibilityLabel("\(count.stage.name[speech]), \(words.outOf(count: count.done, total: count.total, speech: speech))")
                }
            }
            .padding(.top, 8)
        }
    }
}
