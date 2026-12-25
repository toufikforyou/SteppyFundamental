package dev.toufikforyou.steppyfundamental.content

object Words {
    val headline = Txt("Learn to code, one step at a time", "এক ধাপ এক ধাপ করে কোড শেখো")
    val askSpeech = Txt("Which language do you want to learn in?", "কোন ভাষায় শিখতে চাও?")

    val askLevel = Txt("Where should we start?", "কোথা থেকে শুরু করবে?")
    val levelNote = Txt("You can move up or down the path at any time.", "যেকোনো সময় পথের উপরে বা নিচে যেতে পারবে।")
    val levels: List<Level> = listOf(
        Level(Txt("New to code", "কোডে নতুন"), Txt("Start from the very first line", "একদম প্রথম লাইন থেকে শুরু"), 1),
        Level(Txt("I know the basics", "বেসিক জানি"), Txt("Start at lists, stacks and hash maps", "লিস্ট, স্ট্যাক আর হ্যাশ ম্যাপ থেকে শুরু"), 2),
        Level(Txt("Preparing for interviews", "ইন্টারভিউর প্রস্তুতি"), Txt("Start at core algorithms", "মূল অ্যালগরিদম থেকে শুরু"), 3),
        Level(Txt("I work as a developer", "ডেভেলপার হিসেবে কাজ করি"), Txt("Fill gaps, then go deep", "ফাঁকগুলো ভরো, তারপর গভীরে যাও"), 3),
    )
    val goOn = Txt("Continue", "এগিয়ে যাও")

    val askLanguage = Txt("Pick a language", "একটা ভাষা বেছে নাও")
    val findLanguage = Txt("Find a language", "ভাষা খোঁজো")
    val languageFull = Txt("Lessons, and watch your own code run", "লেসন, আর নিজের কোড চলতে দেখা")
    val languageRead = Txt("Read algorithms in it", "এই ভাষায় অ্যালগরিদম পড়া")
    val languageLater = Txt("Opens later, with the online runner", "অনলাইন রানার এলে খুলবে")
    val pythonFirst = Txt("You write in Python for now. Algorithm pages show your language too.", "আপাতত লিখবে পাইথনে। অ্যালগরিদমের পাতায় তোমার ভাষাও দেখাবে।")
    val noLanguage = Txt("Not here yet.", "এখনো নেই।")
    val stage = Txt("Stage", "পর্যায়")
    val done = Txt("Done", "শেষ")
    val filter = Txt("Filter", "ছাঁকো")
    val hideKeys = Txt("Hide the keyboard", "কীবোর্ড লুকাও")
    val later = Txt("Later", "পরে")

    val path = Txt("Path", "পথ")
    val algorithms = Txt("Algorithms", "অ্যালগরিদম")
    val solve = Txt("Solve", "সমাধান")
    val review = Txt("Review", "রিভিউ")
    val me = Txt("Me", "আমি")

    val start = Txt("Start", "শুরু করো")
    val again = Txt("Do it again", "আবার করো")
    val beingWritten = Txt("These lessons are still being written.", "এই লেসনগুলো এখনো লেখা হচ্ছে।")
    val stageDone = Txt("You climbed this whole stage.", "এই ধাপের পুরোটা উঠে গেছ।")
    val nextStage = Txt("Next stage", "পরের পর্যায়")
    val previousStage = Txt("Previous stage", "আগের পর্যায়")

    val leave = Txt("Leave the lesson", "লেসন থেকে বের হও")
    val back = Txt("Back", "ফিরে যাও")
    val pickAnswer = Txt("Pick an answer", "একটা উত্তর বাছো")
    val check = Txt("Check", "দেখো ঠিক কিনা")
    val run = Txt("Run", "চালাও")
    val runAgain = Txt("Run again", "আবার চালাও")
    val right = Txt("ঠিক ঠিক! That’s right.", "ঠিক ঠিক!")
    val notYet = Txt("Not yet", "এখনো হয়নি")
    val tryAgain = Txt("Try again", "আবার চেষ্টা করো")
    val tapLines = Txt("Tap the next line. One does not belong.", "পরের লাইনটায় চাপ দাও। একটা লাইন বাড়তি।")
    val startReset = Txt("Start over", "আবার শুরু থেকে")
    val notRun = Txt("Not run yet", "এখনো চালানো হয়নি")
    val passed = Txt("Passed", "পাস")
    val changeAndRun = Txt("Change the code, then run it.", "কোড বদলাও, তারপর চালাও।")
    val allPass = Txt("ঠিক ঠিক! All tests pass.", "ঠিক ঠিক! সব টেস্ট পাস।")
    val someFail = Txt("Some tests did not pass yet.", "কিছু টেস্ট এখনো পাস হয়নি।")
    val backToPath = Txt("Back to the path", "পথে ফিরে যাও")
    val comesBack = Txt("It comes back tomorrow for a quick review.", "ছোট্ট রিভিউর জন্য কাল আবার আসবে।")
    val reviewOver = Txt("Review done", "রিভিউ শেষ")

    val findAlgorithm = Txt("Find an algorithm", "অ্যালগরিদম খোঁজো")
    val all = Txt("All", "সব")
    val noMatch = Txt("No match yet. Try “sort” or “search”.", "মেলেনি। “সর্ট” বা “সার্চ” লিখে দেখো।")
    val watch = Txt("Watch", "দেখো")
    val doIt = Txt("Do it", "নিজে করো")
    val yourNumbers = Txt("Use your own values", "নিজের মান দাও")
    val badInput = Txt("That does not fit here. Try up to 10 values, written the same way.", "এটা এখানে মেলে না। একইভাবে লেখা সর্বোচ্চ 10টা মান দাও।")
    val play = Txt("Play", "চালাও")
    val pause = Txt("Pause", "থামাও")
    val playAgain = Txt("Play again", "আবার চালাও")
    val step = Txt("Step", "ধাপ")
    val stepBack = Txt("Step back", "এক ধাপ পেছনে")
    val stepForward = Txt("Step forward", "এক ধাপ সামনে")
    val byHandDone = Txt("ঠিক ঠিক! You ran it by hand.", "ঠিক ঠিক! নিজের হাতে চালালে।")

    val ownProblems = Txt("Problems by Steppy", "স্টেপির নিজের সমস্যা")
    val solved = Txt("Solved", "সমাধান হয়েছে")
    val allSolved = Txt("All solved", "সব সমাধান হয়েছে")
    val watchIdea = Txt("Watch the idea", "ভাবনাটা দেখো")
    val writeCode = Txt("Write code", "কোড লেখো")
    val watchYours = Txt("Watch your code", "তোমার কোড দেখো")
    val fixIt = Txt("Fix it", "ঠিক করো")
    val example = Txt("For example", "যেমন")
    val gives = Txt("gives", "দিলে উত্তর")
    val hint = Txt("Show a hint", "একটা ইঙ্গিত দেখাও")
    val firstWrong = Txt("First wrong step", "প্রথম ভুল ধাপ")
    val yours = Txt("Yours", "তোমারটা")
    val shouldBe = Txt("Should be", "হওয়ার কথা")
    val sameSteps = Txt("The steps match, but the answer does not. Check what the code returns.", "ধাপগুলো মিলছে, কিন্তু উত্তর মিলছে না। কোড কী ফেরত দেয়, দেখো।")
    val firstWrongNote = Txt("This is where your code goes a different way.", "এখানেই তোমার কোড অন্য পথে গেছে।")

    val readThere = Txt("Read it and submit there. Steppy shows the idea here.", "ওখানে পড়ো আর জমা দাও। ভাবনাটা স্টেপি এখানে দেখায়।")
    val ideaFirst = Txt("Think about the idea first", "আগে ভাবনাটা ভাবো")
    val handle = Txt("Your Codeforces handle", "তোমার Codeforces হ্যান্ডেল")
    val checkResult = Txt("I submitted it, check my result", "জমা দিয়েছি, ফল দেখো")
    val checking = Txt("Checking…", "দেখা হচ্ছে…")
    val accepted = Txt("Accepted on Codeforces. Solved!", "Codeforces-এ গৃহীত। সমাধান হয়েছে!")
    val notFound = Txt("No accepted answer found yet for this handle.", "এই হ্যান্ডেলে এখনো গৃহীত উত্তর পাওয়া যায়নি।")
    val offline = Txt("Could not reach Codeforces. Check the handle and your internet.", "Codeforces-এ পৌঁছানো যায়নি। হ্যান্ডেল আর ইন্টারনেট দেখো।")
    val markSolved = Txt("I solved it there", "ওখানে সমাধান করেছি")

    val nothingDue = Txt("Nothing to review today", "আজ রিভিউ নেই")
    val reviewGaps = Txt("Ideas return after 1, 3, 7, then 21 days.", "ভাবনাগুলো ১, ৩, ৭, তারপর ২১ দিন পরে ফিরে আসে।")
    val reviewEmpty = Txt("Finish a lesson and it will come back here the next day.", "একটা লেসন শেষ করো, পরদিন এখানে ফিরে আসবে।")

    val climb = Txt("Your climb", "তোমার ওঠা")
    val restRule = Txt("One rest day a week keeps the streak.", "সপ্তাহে এক দিন বিশ্রাম নিলেও ধারা থাকে।")
    val tailLost = Txt("Tik lost his tail. One lesson and it starts growing back.", "টিকের লেজ খসে গেছে। একটা লেসন করলেই আবার গজাবে।")
    val rest = Txt("Rest", "বিশ্রাম")
    val today = Txt("Today", "আজ")
    val weekdays: List<Txt> = listOf(Txt("M", "সোম"), Txt("T", "মঙ্গল"), Txt("W", "বুধ"), Txt("T", "বৃহঃ"), Txt("F", "শুক্র"), Txt("S", "শনি"), Txt("S", "রবি"))
    val handCount = Txt("algorithms done by hand", "অ্যালগরিদম নিজের হাতে করা")
    val reviewCount = Txt("reviews right", "রিভিউ ঠিক হয়েছে")
    val appLanguage = Txt("App language", "অ্যাপের ভাষা")
    val codeLanguage = Txt("Coding language", "কোডের ভাষা")
    val logo = Txt("Steppy Fundamental logo", "স্টেপি ফান্ডামেন্টাল লোগো")
    val tik = Txt("Tik the gecko", "টিকটিকি টিক")

    fun outOf(count: Int, total: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("${total}টির ${count}টি", speech) else "$count of $total"

    fun share(count: Int, total: Int, speech: Speech): String = digits("$count/$total", speech)

    fun days(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("$count দিন", speech) else if (count == 1) "1 day" else "$count days"

    fun steps(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("$count ধাপ", speech) else "$count steps"

    fun startParts(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("শুরু করো, ${count}টা কাজ", speech) else "Start, $count parts"

    fun linesToGo(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("আর ${count}টা লাইন", speech) else if (count == 1) "1 line to go" else "$count lines to go"

    fun part(count: Int, total: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("${total}টা কাজের ${count} নম্বর", speech) else "Part $count of $total"

    fun lessonOver(title: String, speech: Speech): String =
        if (speech == Speech.BANGLA) "$title শেষ" else "$title, done"

    fun earned(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("$count ধাপ উঠলে।", speech) else "$count steps earned."

    fun readyToReview(count: Int, speech: Speech): String = when {
        speech == Speech.BANGLA -> digits("${count}টা ভাবনা ফিরে আসার জন্য তৈরি", speech)
        count == 1 -> "1 idea is ready to come back"
        else -> "$count ideas are ready to come back"
    }

    fun lastSeen(daysAgo: Int, speech: Speech): String = when {
        speech == Speech.BANGLA && daysAgo == 0 -> "আজ দেখেছ"
        speech == Speech.BANGLA -> digits("$daysAgo দিন আগে দেখেছ", speech)
        daysAgo == 0 -> "Last seen today"
        daysAgo == 1 -> "Last seen yesterday"
        else -> "Last seen $daysAgo days ago"
    }

    fun inARow(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("টানা $count দিন।", speech) else if (count == 1) "1 day in a row." else "$count days in a row."

    fun onStage(number: Int, name: String, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("তুমি এখন $number নম্বর পর্যায়ে, $name।", speech) else "You are on stage $number, $name."

    fun nextProblem(name: String, speech: Speech): String =
        if (speech == Speech.BANGLA) "এরপর: $name" else "Next: $name"

    fun livesOn(site: String, speech: Speech): String =
        if (speech == Speech.BANGLA) "এটা আছে $site-এ" else "This one lives on $site"

    fun openOn(site: String, speech: Speech): String =
        if (speech == Speech.BANGLA) "$site-এ খোলো" else "Open on $site"

    fun got(value: String, expected: String, speech: Speech): String = when {
        value.isEmpty() && speech == Speech.BANGLA -> "উত্তর $expected"
        value.isEmpty() -> "Wants $expected"
        speech == Speech.BANGLA -> "পেলাম $value, দরকার $expected"
        else -> "Got $value, not $expected"
    }

    fun onLine(line: Int, message: String, speech: Speech): String = when {
        line <= 0 -> message
        speech == Speech.BANGLA -> digits("লাইন $line: ", speech) + message
        else -> "Line $line: $message"
    }

    fun tapWindow(size: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("একটা ঘণ্টায় চাপ দাও। সেখান থেকে $size ঘণ্টার উইন্ডো শুরু হবে।", speech) else "Tap an hour to start a $size-hour window there."

    fun strength(count: Int, speech: Speech): String =
        if (speech == Speech.BANGLA) digits("মনে থাকার জোর ৪-এর মধ্যে $count", speech) else "Strength $count of 4"

    private fun digits(text: String, speech: Speech): String = Digits.of(text, speech)
}

data class Level(val name: Txt, val note: Txt, val stage: Int)
