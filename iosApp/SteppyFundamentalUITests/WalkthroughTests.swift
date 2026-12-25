import XCTest

final class WalkthroughTests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() {
        continueAfterFailure = false
    }

    private func start(_ progress: String = "{\"started\":true}") {
        app.launchArguments = ["-progress", "\"\(progress.replacingOccurrences(of: "\"", with: "\\\""))\""]
        app.launch()
    }

    private func tap(_ label: String, file: StaticString = #filePath, line: UInt = #line) {
        let button = app.buttons.matching(NSPredicate(format: "label == %@ OR label BEGINSWITH %@", label, label)).firstMatch
        if !button.waitForExistence(timeout: 6) || !button.isHittable { scroll(to: button) }
        XCTAssertTrue(button.waitForExistence(timeout: 15), "No button \(label)", file: file, line: line)
        button.tap()
    }

    private func scroll(to button: XCUIElement) {
        for _ in 0..<6 where !button.exists || !button.isHittable { app.swipeUp() }
    }

    private func goBack() {
        app.navigationBars.buttons.element(boundBy: 0).tap()
    }

    private func see(_ text: String, file: StaticString = #filePath, line: UInt = #line) {
        let found = app.staticTexts.matching(NSPredicate(format: "label CONTAINS %@", text)).firstMatch
        XCTAssertTrue(found.waitForExistence(timeout: 15), "No text \(text)", file: file, line: line)
    }

    private func keep(_ name: String) {
        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = name
        shot.lifetime = .keepAlways
        add(shot)
    }

    func testOnboardingLeadsToThePath() {
        start("{}")
        keep("01-welcome")
        tap("English")
        see("Where should we start?")
        keep("02-level")
        tap("Continue")
        see("Pick a language")
        keep("03-languages")
        tap("Continue")
        see("Foundations")
        keep("04-path")
    }

    func testFirstLessonCanBeFinished() {
        start()
        tap("Start, 4 parts")
        tap("Hello\n3 + 4")
        tap("Check")
        see("Not yet")
        keep("05-wrong")
        tap("Try again")
        tap("Hello\n7")
        tap("Check")
        keep("06-right")
        tap("Continue")
        tap("3 + 4")
        tap("Check")
        tap("Continue")
        tap("print(\"Good\")")
        tap("print(\"morning\")")
        keep("07-arrange")
        tap("Check")
        tap("Continue")
        let editor = app.textViews.firstMatch
        XCTAssertTrue(editor.waitForExistence(timeout: 15))
        editor.tap()
        editor.typeText(XCUIKeyboardKey.delete.rawValue + "6 * 7")
        keep("08-write")
        tap("Run")
        see("That’s right")
        keep("09-passed")
        tap("Continue")
        see("Print, done")
        keep("10-over")
        tap("Back to the path")
        see("20 steps")
        keep("11-path")
        app.swipeUp()
        keep("29-path-scrolled")
    }

    func testAlgorithmsCanBeWatchedAndDoneByHand() {
        start()
        tap("Algorithms")
        keep("12-algorithms")
        tap("Bubble sort")
        tap("Step forward")
        tap("Step forward")
        keep("13-watch")
        tap("Play")
        tap("Pause")
        tap("Do it")
        keep("14-hand")
        tap("Keep")
        keep("15-hand-missed")
        goBack()
        tap("BFS")
        for _ in 0..<4 { tap("Step forward") }
        keep("16-graph")
    }

    func testWrongCodeShowsItsFirstWrongStep() {
        start()
        tap("Solve")
        keep("17-solve")
        tap("Tea stall rush")
        keep("18-window")
        tap("Write code")
        tap("Run")
        keep("19-failed")
        tap("Watch your code")
        see("Should be (total)")
        keep("20-replay")
        tap("Fix it")
        goBack()
        tap("Watch the idea")
        keep("21-watch-problem")
        goBack()
        goBack()
        tap("Watermelon")
        keep("22-linked")
    }

    func testBanglaAndDarkMode() {
        XCUIDevice.shared.appearance = .dark
        defer { XCUIDevice.shared.appearance = .light }
        start("{\"started\":true,\"speech\":\"BANGLA\",\"stage\":3}")
        keep("23-bangla-path")
        tap("অ্যালগরিদম")
        keep("24-bangla-algorithms")
        tap("লিনিয়ার সার্চ")
        tap("এক ধাপ সামনে")
        keep("28-bangla-watch")
        goBack()
        tap("রিভিউ")
        keep("25-bangla-review")
        tap("আমি")
        see("তোমার ওঠা")
        keep("26-bangla-me")
        tap("পথ")
        tap("শুরু করো")
        keep("27-bangla-lesson")
    }
}
