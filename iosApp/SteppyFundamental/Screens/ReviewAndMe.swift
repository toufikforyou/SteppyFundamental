import Shared
import SwiftUI

struct ReviewTab: View {
    let start: (LessonEntry) -> Void
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        let ideas = state.due + state.resting
        Trail { _ in
            List {
                if !ideas.isEmpty {
                    Section { hero.padding(.vertical, 8) }
                    Section { ForEach(ideas, id: \.lesson.id, content: row) } footer: { Text(words.reviewGaps[speech]) }
                }
            }
            .scrollContentBackground(.hidden)
            .background(Tint.background)
            .overlay {
                if ideas.isEmpty {
                    ContentUnavailableView {
                        VStack(spacing: 16) {
                            TikImage(tik: .idle, width: 96)
                            Text(words.nothingDue[speech])
                        }
                    } description: {
                        Text(words.reviewEmpty[speech])
                    }
                }
            }
            .navigationTitle(words.review[speech])
        }
    }

    @ViewBuilder
    private var hero: some View {
        let count = Int32(app.state.due.count)
        if count == 0 {
            TikSays(tik: .happy, text: words.nothingDue[speech])
        } else {
            VStack(alignment: .leading, spacing: 18) {
                HStack(spacing: 12) {
                    Text(words.readyToReview(count: count, speech: speech)).font(.title2.bold())
                    Spacer(minLength: 0)
                    TikImage(tik: .idle, width: 76)
                }
                MainButton(words.start[speech]) { start(.review) }
            }
        }
    }

    private func row(_ item: ReviewItem) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(item.lesson.title[speech]).font(.headline)
                Text(words.lastSeen(daysAgo: item.daysAgo, speech: speech)).font(.subheadline).foregroundStyle(.secondary)
            }
            Spacer()
            Strength(filled: Int(item.strength), count: 4, label: words.strength(count: item.strength, speech: speech)).font(.title3)
        }
    }
}

struct MeTab: View {
    @EnvironmentObject private var app: AppLive
    @Environment(\.speech) private var speech

    var body: some View {
        let state = app.state
        let hands = app.store.algorithms.filter { !$0.decisions.isEmpty }.count
        Trail { _ in
            List {
                Section {
                    HStack(spacing: 4) { ForEach(state.week, id: \.index, content: day) }.padding(.vertical, 6)
                    if state.tailLost { TikSays(tik: .oops, text: words.tailLost[speech]) }
                } footer: {
                    if !state.tailLost { Text(words.inARow(count: state.streak, speech: speech) + " " + words.restRule[speech]) }
                }
                Section {
                    Staircase(stages: state.stages).padding(.vertical, 8)
                } footer: {
                    Text(words.onStage(number: state.stage.number, name: state.stage.name[speech], speech: speech))
                }
                Section {
                    LabeledContent(words.handCount[speech], value: words.share(count: Int32(state.byHand.count), total: Int32(hands), speech: speech))
                    LabeledContent(words.reviewCount[speech], value: words.share(count: state.reviewsRight, total: state.reviewsDone, speech: speech))
                }
                Section {
                    SpeechPicker()
                    NavigationLink(value: Route.languages) { LabeledContent(words.codeLanguage[speech], value: state.language) }
                }
            }
            .navigationTitle(words.climb[speech])
        }
    }

    private func day(_ day: WeekDay) -> some View {
        VStack(spacing: 8) {
            Text(words.weekdays[Int(day.index)][speech]).font(.caption).foregroundStyle(.secondary).lineLimit(1).minimumScaleFactor(0.7)
            ZStack {
                if day.status == .done {
                    Circle().fill(Tint.right)
                    Image(systemName: "checkmark").font(.footnote.bold()).foregroundStyle(Tint.card)
                } else if day.status == .rest {
                    Circle().fill(Tint.fill)
                    Image(systemName: "moon.zzz.fill").font(.footnote).foregroundStyle(.secondary)
                } else if day.status == .today {
                    Circle().strokeBorder(Ink.action, lineWidth: 4)
                } else {
                    Circle().fill(Tint.fill)
                }
            }
            .frame(width: 34, height: 34)
        }
        .frame(maxWidth: .infinity)
        .accessibilityElement()
        .accessibilityLabel([words.weekdays[Int(day.index)][speech], status(day.status)].joined(separator: ", "))
    }

    private func status(_ status: DayStatus) -> String {
        if status == .done { return words.done[speech] }
        if status == .rest { return words.rest[speech] }
        return status == .today ? words.today[speech] : ""
    }
}

private struct Staircase: View {
    let stages: [StageCount]
    @Environment(\.speech) private var speech

    var body: some View {
        HStack(alignment: .bottom, spacing: 8) {
            ForEach(Array(stages.enumerated()), id: \.offset) { index, count in
                let height = 50 + 26 * CGFloat(index)
                let share = count.total == 0 ? 0 : CGFloat(count.done) / CGFloat(count.total)
                VStack(spacing: 6) {
                    Ink.stages[index].opacity(0.28)
                        .frame(height: height)
                        .overlay(alignment: .bottom) { Ink.stages[index].frame(height: height * share) }
                        .clipShape(.rect(cornerRadius: 10))
                    Text(count.total == 0 ? words.later[speech] : words.share(count: count.done, total: count.total, speech: speech))
                        .font(.footnote.monospacedDigit())
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement()
                .accessibilityLabel("\(count.stage.name[speech]), \(words.outOf(count: count.done, total: count.total, speech: speech))")
            }
        }
    }
}
