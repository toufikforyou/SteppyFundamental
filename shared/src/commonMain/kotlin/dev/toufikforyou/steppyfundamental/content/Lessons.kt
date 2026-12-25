package dev.toufikforyou.steppyfundamental.content

object Lessons {
    private fun trace(code: String, watch: String, why: Txt) = Exercise(
        kind = ExerciseKind.TRACE,
        prompt = Txt("Follow the code line by line", "কোডটা লাইন ধরে ধরে দেখো"),
        why = why,
        code = code.trimIndent(),
        watch = watch,
    )

    private fun hand(algorithm: String, prompt: Txt, why: Txt) = Exercise(kind = ExerciseKind.HAND, prompt = prompt, why = why, algorithm = algorithm)

    private fun predict(code: String, options: List<String>, answer: Int, why: Txt) = Exercise(
        kind = ExerciseKind.PREDICT,
        prompt = Txt("What does this print?", "এটা কী দেখাবে?"),
        why = why,
        code = code.trimIndent(),
        options = options,
        answer = answer,
    )

    private fun arrange(prompt: Txt, code: String, extra: List<String>, why: Txt) = Exercise(
        kind = ExerciseKind.ARRANGE,
        prompt = prompt,
        why = why,
        code = code.trimIndent(),
        extra = extra,
    )

    private fun write(prompt: Txt, starter: String, function: String, cases: List<Case>, solution: String, why: Txt) = Exercise(
        kind = ExerciseKind.WRITE,
        prompt = prompt,
        why = why,
        code = starter.trimIndent(),
        function = function,
        cases = cases,
        solution = solution.trimIndent(),
    )

    private val foundations = listOf(
        Lesson(
            id = "print",
            title = Txt("Print", "প্রিন্ট"),
            summary = Txt("Make the computer say something.", "কম্পিউটারকে দিয়ে কিছু বলাও।"),
            idea = Txt("print() shows a value on the screen. Text needs quotes. Numbers do not.", "print() স্ক্রিনে একটা মান দেখায়। লেখার জন্য উদ্ধৃতি চিহ্ন লাগে, সংখ্যার জন্য লাগে না।"),
            exercises = listOf(
                predict("print(\"Hello\")\nprint(3 + 4)", listOf("Hello\n7", "Hello\n3 + 4", "\"Hello\"\n7"), 0, Txt("Quotes mark text and do not print. 3 + 4 has no quotes, so it is worked out first.", "উদ্ধৃতি চিহ্ন দেখানো হয় না। 3 + 4-এ উদ্ধৃতি নেই, তাই আগে যোগ হয়।")),
                predict("print(\"3 + 4\")", listOf("7", "3 + 4", "34"), 1, Txt("Inside quotes, everything is just text.", "উদ্ধৃতির ভেতরে সবকিছু শুধু লেখা।")),
                arrange(Txt("Print Good first, then morning", "আগে Good, পরে morning দেখাও"), "print(\"Good\")\nprint(\"morning\")", listOf("print(morning)"), Txt("Lines run from top to bottom.", "লাইনগুলো উপর থেকে নিচে চলে।")),
                write(Txt("Return 6 times 7", "6 গুণ 7 ফেরত দাও"), "def answer():\n    return 0", "answer", listOf(Case("", "42")), "def answer():\n    return 6 * 7", Txt("* means multiply.", "* মানে গুণ।")),
            ),
        ),
        Lesson(
            id = "variables",
            title = Txt("Variables", "ভেরিয়েবল"),
            summary = Txt("Give a value a name.", "একটা মানকে নাম দাও।"),
            idea = Txt("A variable is a name for a value. The = sign puts the value on the right into the name on the left.", "ভেরিয়েবল হলো একটা মানের নাম। = চিহ্ন ডান দিকের মানটা বাম দিকের নামে রাখে।"),
            exercises = listOf(
                trace("cups = 2\ncups = cups + 3\ncups = cups * 2", "cups", Txt("Each line uses the newest value of cups.", "প্রতিটা লাইন cups-এর সর্বশেষ মান ব্যবহার করে।")),
                predict("a = 5\nb = a\na = 9\nprint(b)", listOf("9", "5", "a"), 1, Txt("b got the value 5. Changing a later does not change b.", "b পেয়েছিল 5। পরে a বদলালে b বদলায় না।")),
                arrange(Txt("Swap a and b using a spare name", "একটা বাড়তি নাম দিয়ে a আর b অদলবদল করো"), "spare = a\na = b\nb = spare", listOf("b = a"), Txt("Without the spare, the first value would be lost.", "বাড়তি নামটা না থাকলে প্রথম মানটা হারিয়ে যেত।")),
                write(Txt("Return the total price", "মোট দাম ফেরত দাও"), "def total(price, count):\n    return price", "total", listOf(Case("5, 3", "15"), Case("20, 1", "20"), Case("7, 0", "0")), "def total(price, count):\n    return price * count", Txt("Price times count gives the total.", "দাম আর সংখ্যা গুণ করলে মোট দাম।")),
            ),
        ),
        Lesson(
            id = "if-else",
            title = Txt("If and else", "ইফ আর এলস"),
            summary = Txt("Let the code choose.", "কোডকে বেছে নিতে দাও।"),
            idea = Txt("if runs its lines only when the test is true. else runs when it is not. The indent shows which lines belong to it.", "শর্ত সত্য হলে if-এর লাইন চলে, না হলে else-এর। কোন লাইন কার, সেটা ইনডেন্ট দেখে বোঝা যায়।"),
            exercises = listOf(
                predict("rain = True\nif rain:\n    print(\"umbrella\")\nelse:\n    print(\"cap\")", listOf("cap", "umbrella", "umbrella\ncap"), 1, Txt("rain is True, so only the first branch runs.", "rain সত্য, তাই শুধু প্রথম অংশটা চলে।")),
                predict("n = 10\nif n > 10:\n    print(\"big\")\nelif n > 5:\n    print(\"middle\")\nelse:\n    print(\"small\")", listOf("big", "middle", "small"), 1, Txt("10 is not bigger than 10, so the next test is tried.", "10 তো 10-এর চেয়ে বড় নয়, তাই পরের শর্তটা দেখা হয়।")),
                arrange(Txt("Print the bigger of a and b", "a আর b-এর মধ্যে বড়টা দেখাও"), "if a > b:\n    print(a)\nelse:\n    print(b)", listOf("if a < b:"), Txt("If a is bigger we print a. Otherwise b.", "a বড় হলে a, না হলে b।")),
                write(Txt("Return True when n is even", "n জোড় হলে True ফেরত দাও"), "def even(n):\n    return False", "even", listOf(Case("4", "True"), Case("7", "False"), Case("0", "True")), "def even(n):\n    return n % 2 == 0", Txt("% gives the remainder. Even numbers leave 0.", "% ভাগশেষ দেয়। জোড় সংখ্যায় ভাগশেষ 0।")),
            ),
        ),
        Lesson(
            id = "for-loops",
            title = Txt("For loops", "ফর লুপ"),
            summary = Txt("Repeat a line without writing it twice.", "একই লাইন দুবার না লিখে বারবার চালাও।"),
            idea = Txt("for runs its lines once for each item. range(4) gives 0, 1, 2, 3.", "for প্রতিটা জিনিসের জন্য একবার চলে। range(4) দেয় 0, 1, 2, 3।"),
            exercises = listOf(
                trace("total = 0\nfor i in range(4):\n    total = total + i", "total", Txt("i goes 0, 1, 2, 3. Each one is added.", "i হয় 0, 1, 2, 3। প্রতিটাই যোগ হয়।")),
                predict("for i in range(3):\n    print(i)", listOf("1\n2\n3", "0\n1\n2", "0\n1\n2\n3"), 1, Txt("range(3) starts at 0 and stops before 3.", "range(3) শুরু হয় 0 থেকে, থামে 3-এর আগে।")),
                arrange(Txt("Add up every price", "সব দাম যোগ করো"), "total = 0\nfor price in prices:\n    total += price\nprint(total)", listOf("total = price"), Txt("Start at 0, add inside the loop, print after it.", "0 দিয়ে শুরু, লুপের ভেতরে যোগ, শেষে দেখাও।")),
                write(Txt("Return the sum of 1 to n", "1 থেকে n পর্যন্ত যোগফল ফেরত দাও"), "def add_up(n):\n    total = 0\n    for i in range(n):\n        total += i\n    return total", "add_up", listOf(Case("3", "6"), Case("1", "1"), Case("10", "55")), "def add_up(n):\n    total = 0\n    for i in range(1, n + 1):\n        total += i\n    return total", Txt("range(1, n + 1) includes n.", "range(1, n + 1)-এ n-ও থাকে।")),
            ),
        ),
        Lesson(
            id = "while-loops",
            title = Txt("While loops", "হোয়াইল লুপ"),
            summary = Txt("Keep going until it is time to stop.", "থামার সময় না হওয়া পর্যন্ত চলো।"),
            idea = Txt("while repeats as long as its test is true. Something inside must change, or it never ends.", "শর্ত সত্য থাকলে while চলতেই থাকে। ভেতরে কিছু না বদলালে এটা কখনো থামে না।"),
            exercises = listOf(
                trace("water = 20\nwhile water > 3:\n    water = water // 2", "water", Txt("// divides and drops the rest. It stops once water is 3 or less.", "// ভাগ করে বাকিটা ফেলে দেয়। water 3 বা কম হলে থামে।")),
                predict("n = 3\nwhile n > 0:\n    print(n)\n    n -= 1", listOf("3\n2\n1", "3\n2\n1\n0", "3"), 0, Txt("When n becomes 0 the test is false, so 0 is not printed.", "n যখন 0 হয় শর্ত মিথ্যা, তাই 0 দেখায় না।")),
                arrange(Txt("Count the digits of n", "n-এ কয়টা অঙ্ক আছে গোনো"), "digits = 0\nwhile n > 0:\n    n = n // 10\n    digits += 1", listOf("n = n + 10"), Txt("Each // 10 removes one digit.", "প্রতিবার // 10 একটা অঙ্ক কমায়।")),
                write(Txt("How many times can n be halved before it reaches 1?", "1 হওয়ার আগে n-কে কতবার অর্ধেক করা যায়?"), "def halves(n):\n    count = 0\n    while n > 1:\n        count += 1\n        n -= 1\n    return count", "halves", listOf(Case("8", "3"), Case("1", "0"), Case("20", "4")), "def halves(n):\n    count = 0\n    while n > 1:\n        count += 1\n        n = n // 2\n    return count", Txt("Halving is n // 2. This is why binary search is so fast.", "অর্ধেক মানে n // 2। এ জন্যই বাইনারি সার্চ এত দ্রুত।")),
            ),
        ),
        Lesson(
            id = "functions",
            title = Txt("Functions", "ফাংশন"),
            summary = Txt("Name some steps and use them again.", "কয়েকটা ধাপকে নাম দিয়ে আবার ব্যবহার করো।"),
            idea = Txt("def names a group of lines. The names in brackets receive values, and return sends one back.", "def কয়েকটা লাইনকে একটা নাম দেয়। ব্র্যাকেটের নামগুলো মান নেয়, আর return একটা মান ফেরত দেয়।"),
            exercises = listOf(
                predict("def double(n):\n    return n * 2\n\nprint(double(double(3)))", listOf("6", "9", "12"), 2, Txt("The inner call gives 6. Then 6 is doubled.", "ভেতরের কলটা দেয় 6। তারপর 6 দ্বিগুণ হয়।")),
                predict("def greet(name):\n    print(\"Hi \" + name)\n\nprint(\"Start\")\ngreet(\"Mina\")", listOf("Hi Mina\nStart", "Start\nHi Mina", "Start"), 1, Txt("def only saves the steps. They run when you call greet.", "def শুধু ধাপগুলো মনে রাখে। greet ডাকলে তখন চলে।")),
                arrange(Txt("Return the bigger number", "বড় সংখ্যাটা ফেরত দাও"), "def bigger(a, b):\n    if a > b:\n        return a\n    return b", listOf("    print(b)"), Txt("return ends the function, so the last line runs only when a is not bigger.", "return ফাংশন শেষ করে দেয়, তাই a বড় না হলেই শেষ লাইনটা চলে।")),
                write(Txt("Return the distance between a and b", "a আর b-এর দূরত্ব ফেরত দাও"), "def distance(a, b):\n    return a - b", "distance", listOf(Case("9, 4", "5"), Case("4, 9", "5"), Case("3, 3", "0")), "def distance(a, b):\n    if a > b:\n        return a - b\n    return b - a", Txt("A distance is never negative, so subtract the smaller one.", "দূরত্ব কখনো ঋণাত্মক হয় না, তাই ছোটটা বাদ দাও।")),
            ),
        ),
    )

    private val structures = listOf(
        Lesson(
            id = "lists",
            title = Txt("Lists", "লিস্ট"),
            summary = Txt("Keep many values under one name.", "এক নামে অনেক মান রাখো।"),
            idea = Txt("A list holds values in order. Positions start at 0, so the first value is a[0].", "লিস্ট মানগুলো ক্রমে রাখে। জায়গা গোনা শুরু 0 থেকে, তাই প্রথমটা a[0]।"),
            exercises = listOf(
                predict("a = [4, 7, 9]\nprint(a[1])", listOf("4", "7", "9"), 1, Txt("Positions are 0, 1, 2. Position 1 is the second value.", "জায়গা 0, 1, 2। 1 নম্বর জায়গা মানে দ্বিতীয় মান।")),
                trace("a = [3, 8, 5]\nbig = a[0]\nfor x in a:\n    if x > big:\n        big = x", "big", Txt("big only changes when a larger value appears.", "আরও বড় মান এলে তবেই big বদলায়।")),
                arrange(Txt("Keep only the even numbers", "শুধু জোড় সংখ্যাগুলো রাখো"), "out = []\nfor x in a:\n    if x % 2 == 0:\n        out.append(x)", listOf("        out = x"), Txt("append adds to the end of the list.", "append লিস্টের শেষে যোগ করে।")),
                write(Txt("Return the largest value", "সবচেয়ে বড় মানটা ফেরত দাও"), "def largest(a):\n    big = 0\n    for x in a:\n        if x > big:\n            big = x\n    return big", "largest", listOf(Case("[3, 9, 2]", "9"), Case("[5]", "5"), Case("[-4, -1, -7]", "-1")), "def largest(a):\n    big = a[0]\n    for x in a:\n        if x > big:\n            big = x\n    return big", Txt("Starting at 0 fails when every value is negative. Start with the first value.", "সব মান ঋণাত্মক হলে 0 দিয়ে শুরু করলে ভুল হয়। প্রথম মান দিয়ে শুরু করো।")),
            ),
        ),
        Lesson(
            id = "stacks",
            title = Txt("Stacks", "স্ট্যাক"),
            summary = Txt("The last plate goes on top.", "শেষ থালাটা সবার উপরে।"),
            idea = Txt("A stack gives back the newest item first, like a pile of plates. append adds, pop takes the top.", "থালার গাদার মতো, স্ট্যাক সবচেয়ে নতুনটা আগে দেয়। append রাখে, pop উপরেরটা তোলে।"),
            exercises = listOf(
                hand("stack", Txt("Be the stack", "তুমিই স্ট্যাক"), Txt("The newest item always leaves first.", "সবচেয়ে নতুনটা সব সময় আগে যায়।")),
                predict("s = [1, 2]\ns.append(3)\ns.pop()\nprint(s)", listOf("[1, 2]", "[2, 3]", "[1, 3]"), 0, Txt("pop removes the 3 that was just added.", "pop এইমাত্র রাখা 3 তুলে নেয়।")),
                write(Txt("Reverse the list with a stack", "স্ট্যাক দিয়ে লিস্ট উল্টাও"), "def turn(a):\n    out = []\n    while a:\n        out.append(a.pop(0))\n    return out", "turn", listOf(Case("[1, 2, 3]", "[3, 2, 1]"), Case("[]", "[]"), Case("[7, 7, 4]", "[4, 7, 7]")), "def turn(a):\n    out = []\n    while a:\n        out.append(a.pop())\n    return out", Txt("pop() takes from the end, so the order turns around.", "pop() শেষ থেকে নেয়, তাই ক্রম উল্টে যায়।")),
            ),
        ),
        Lesson(
            id = "queues",
            title = Txt("Queues", "কিউ"),
            summary = Txt("Whoever came first is served first.", "যে আগে এসেছে, সে আগে পাবে।"),
            idea = Txt("A queue is a fair line. New items join at the back, and the front one leaves first.", "কিউ হলো ন্যায্য লাইন। নতুনরা পেছনে দাঁড়ায়, সামনেরজন আগে যায়।"),
            exercises = listOf(
                hand("queue", Txt("Run the queue", "লাইনটা চালাও"), Txt("The oldest item always leaves first.", "যে সবচেয়ে আগে এসেছে, সে-ই আগে যায়।")),
                predict("q = [\"Ana\", \"Bo\"]\nq.append(\"Cy\")\nprint(q.pop(0))", listOf("Ana", "Bo", "Cy"), 0, Txt("pop(0) takes from the front.", "pop(0) সামনে থেকে নেয়।")),
                write(Txt("Serve the first k people and return who is left", "প্রথম k জনকে সেবা দাও, বাকিদের ফেরত দাও"), "def serve(line, k):\n    for i in range(k):\n        line.pop()\n    return line", "serve", listOf(Case("[1, 2, 3, 4], 2", "[3, 4]"), Case("[5], 1", "[]"), Case("[6, 8], 0", "[6, 8]")), "def serve(line, k):\n    for i in range(k):\n        line.pop(0)\n    return line", Txt("pop() takes the back. A queue needs pop(0).", "pop() পেছন থেকে নেয়। কিউতে লাগে pop(0)।")),
            ),
        ),
        Lesson(
            id = "hash-maps",
            title = Txt("Hash maps", "হ্যাশ ম্যাপ"),
            summary = Txt("Look things up by name.", "নাম দিয়ে খুঁজে বের করো।"),
            idea = Txt("A dictionary joins each key to a value. Finding a key is quick, however many there are.", "ডিকশনারি প্রতিটা কী-এর সাথে একটা মান রাখে। যতই থাকুক, কী খোঁজা দ্রুত হয়।"),
            exercises = listOf(
                predict("price = {\"tea\": 10, \"cake\": 25}\nprice[\"tea\"] = 12\nprint(price[\"tea\"])", listOf("10", "12", "25"), 1, Txt("Setting a key again replaces its value.", "একই কী আবার দিলে মান বদলে যায়।")),
                trace("seen = {}\nfor c in \"aba\":\n    seen[c] = seen.get(c, 0) + 1", "seen", Txt("get(c, 0) gives 0 the first time a letter appears.", "অক্ষরটা প্রথমবার এলে get(c, 0) দেয় 0।")),
                write(Txt("Count how often each word appears", "প্রতিটা শব্দ কতবার আছে গোনো"), "def count(words):\n    seen = {}\n    for w in words:\n        seen[w] = 1\n    return seen", "count", listOf(Case("['a', 'b', 'a']", "{'a': 2, 'b': 1}"), Case("[]", "{}"), Case("['x', 'x', 'x']", "{'x': 3}")), "def count(words):\n    seen = {}\n    for w in words:\n        seen[w] = seen.get(w, 0) + 1\n    return seen", Txt("Add 1 to the old count instead of starting over.", "নতুন করে শুরু না করে আগের গোনার সাথে 1 যোগ করো।")),
            ),
        ),
    )

    private val core = listOf(
        Lesson(
            id = "linear-search",
            title = Txt("Linear search", "লিনিয়ার সার্চ"),
            summary = Txt("Check one by one until you find it.", "না পাওয়া পর্যন্ত একটা একটা করে দেখো।"),
            idea = Txt("Linear search looks at every item in turn. It works on any list, but a long list takes long.", "লিনিয়ার সার্চ একে একে সব দেখে। যেকোনো লিস্টে চলে, তবে লিস্ট লম্বা হলে সময় লাগে।"),
            exercises = listOf(
                hand("linear-search", Txt("Find the number", "সংখ্যাটা খুঁজে বের করো"), Txt("You stopped as soon as you found it.", "পেয়ে যাওয়ার সাথে সাথেই তুমি থেমেছ।")),
                arrange(Txt("Build linear search", "লিনিয়ার সার্চ বানাও"), "def find(a, x):\n    for i in range(len(a)):\n        if a[i] == x:\n            return i\n    return -1", listOf("        if a[i] != x:"), Txt("-1 is returned only after every item was checked.", "সব দেখা শেষ হলেই -1 ফেরত যায়।")),
                write(Txt("Count how many times x appears", "x কতবার আছে গোনো"), "def times(a, x):\n    count = 0\n    for y in a:\n        if y == x:\n            return 1\n    return count", "times", listOf(Case("[2, 5, 2, 2], 2", "3"), Case("[1, 3], 9", "0"), Case("[4], 4", "1")), "def times(a, x):\n    count = 0\n    for y in a:\n        if y == x:\n            count += 1\n    return count", Txt("return stops too early. Keep counting to the end.", "return আগেই থামিয়ে দেয়। শেষ পর্যন্ত গোনো।")),
            ),
        ),
        Lesson(
            id = "binary-search",
            title = Txt("Binary search", "বাইনারি সার্চ"),
            summary = Txt("Throw away half of the list each time.", "প্রতিবার লিস্টের অর্ধেক বাদ দাও।"),
            idea = Txt("In a sorted list, the middle value tells you which half to keep. A million items need about 20 looks.", "সাজানো লিস্টে মাঝের মানটাই বলে দেয় কোন অর্ধেক রাখবে। দশ লাখ জিনিসে প্রায় 20 বার দেখলেই হয়।"),
            exercises = listOf(
                hand("binary-search", Txt("Halve your way to the number", "অর্ধেক করতে করতে সংখ্যাটায় পৌঁছাও"), Txt("Each look removed half of what was left.", "প্রতিবার বাকিটার অর্ধেক বাদ গেছে।")),
                trace("a = [2, 4, 6, 8, 10]\nlow = 0\nhigh = 4\nwhile low < high:\n    mid = (low + high) // 2\n    if a[mid] < 8:\n        low = mid + 1\n    else:\n        high = mid", "low", Txt("low jumps past the middle when the middle is too small.", "মাঝেরটা ছোট হলে low তার পরের ঘরে যায়।")),
                write(Txt("Fix the search so it finds the last item too", "শেষের জিনিসটাও যেন পাওয়া যায়, ঠিক করো"), "def find(a, x):\n    low = 0\n    high = len(a) - 1\n    while low < high:\n        mid = (low + high) // 2\n        if a[mid] == x:\n            return mid\n        if a[mid] < x:\n            low = mid + 1\n        else:\n            high = mid - 1\n    return -1", "find", listOf(Case("[1, 3, 5], 5", "2"), Case("[1, 3, 5], 1", "0"), Case("[1, 3, 5], 4", "-1")), "def find(a, x):\n    low = 0\n    high = len(a) - 1\n    while low <= high:\n        mid = (low + high) // 2\n        if a[mid] == x:\n            return mid\n        if a[mid] < x:\n            low = mid + 1\n        else:\n            high = mid - 1\n    return -1", Txt("With <= the last remaining item is checked too.", "<= দিলে শেষ বাকি জিনিসটাও দেখা হয়।")),
            ),
        ),
        Lesson(
            id = "bubble-sort",
            title = Txt("Bubble sort", "বাবল সর্ট"),
            summary = Txt("Big values move to the end, one swap at a time.", "প্রতি অদলবদলে বড় সংখ্যাগুলো শেষের দিকে সরে যায়।"),
            idea = Txt("Compare two neighbours and swap them if the left one is bigger. Each pass settles one more value at the end.", "পাশাপাশি দুটো তুলনা করো, বামেরটা বড় হলে অদলবদল করো। প্রতিবারে শেষে আরও একটা মান জায়গায় বসে।"),
            exercises = listOf(
                hand("bubble-sort", Txt("Sort the bars", "বারগুলো সাজাও"), Txt("You compared 10 pairs and swapped 6.", "তুমি 10টা জোড়া তুলনা করে 6 বার অদলবদল করেছ।")),
                predict("a = [5, 8, 2]\nfor i in range(2):\n    if a[i] > a[i + 1]:\n        a[i], a[i + 1] = a[i + 1], a[i]\nprint(a)", listOf("[2, 5, 8]", "[5, 2, 8]", "[8, 5, 2]"), 1, Txt("One pass only moves 8 to the end. 5 and 2 are never compared.", "একবারে শুধু 8 শেষে যায়। 5 আর 2 তুলনাই হয় না।")),
                arrange(Txt("Build bubble sort", "বাবল সর্ট বানাও"), "for end in range(len(a) - 1, 0, -1):\n    for i in range(end):\n        if a[i] > a[i + 1]:\n            a[i], a[i + 1] = a[i + 1], a[i]", listOf("        if a[i] < a[i + 1]:"), Txt("The outer loop shrinks the list. The inner loop compares neighbours.", "বাইরের লুপ লিস্ট ছোট করে। ভেতরের লুপ পাশাপাশি তুলনা করে।")),
                write(Txt("Pass all three tests", "তিনটা টেস্টই পাস করাও"), "def sort(a):\n    for end in range(len(a) - 1, 0, -1):\n        for i in range(end - 1):\n            if a[i] > a[i + 1]:\n                a[i], a[i + 1] = a[i + 1], a[i]\n    return a", "sort", listOf(Case("[1, 2, 3]", "[1, 2, 3]"), Case("[2, 1, 3]", "[1, 2, 3]"), Case("[3, 1, 2]", "[1, 2, 3]")), "def sort(a):\n    for end in range(len(a) - 1, 0, -1):\n        for i in range(end):\n            if a[i] > a[i + 1]:\n                a[i], a[i + 1] = a[i + 1], a[i]\n    return a", Txt("The last pair was never compared. The inner loop must run to end.", "শেষ জোড়াটা তুলনা হচ্ছিল না। ভেতরের লুপ end পর্যন্ত চলতে হবে।")),
            ),
        ),
        Lesson(
            id = "selection-sort",
            title = Txt("Selection sort", "সিলেকশন সর্ট"),
            summary = Txt("Find the smallest and put it first.", "সবচেয়ে ছোটটা খুঁজে আগে বসাও।"),
            idea = Txt("Look through what is left, pick the smallest, and swap it into the next place.", "যা বাকি আছে তার মধ্যে সবচেয়ে ছোটটা খুঁজে পরের জায়গায় বসাও।"),
            exercises = listOf(
                hand("selection-sort", Txt("Pick the smallest each time", "প্রতিবার সবচেয়ে ছোটটা বাছো"), Txt("Each round placed one number for good.", "প্রতি দফায় একটা সংখ্যা পাকাপাকি জায়গায় বসেছে।")),
                trace("a = [7, 3, 9, 1]\nbest = 0\nfor i in range(1, 4):\n    if a[i] < a[best]:\n        best = i", "best", Txt("best holds a position, not a value.", "best একটা জায়গা মনে রাখে, মান নয়।")),
                write(Txt("Return the position of the smallest value", "সবচেয়ে ছোট মানের জায়গাটা ফেরত দাও"), "def smallest(a):\n    best = 0\n    for i in range(len(a)):\n        if a[i] < best:\n            best = i\n    return best", "smallest", listOf(Case("[7, 3, 9, 1]", "3"), Case("[2, 5]", "0"), Case("[6, 4, 8]", "1")), "def smallest(a):\n    best = 0\n    for i in range(len(a)):\n        if a[i] < a[best]:\n            best = i\n    return best", Txt("Compare a[i] with a[best]. best alone is a position.", "a[i]-কে a[best]-এর সাথে তুলনা করো। best তো শুধু জায়গা।")),
            ),
        ),
        Lesson(
            id = "insertion-sort",
            title = Txt("Insertion sort", "ইনসার্শন সর্ট"),
            summary = Txt("Slide each number into its place.", "একেকটা সংখ্যা সরিয়ে নিজের জায়গায় বসাও।"),
            idea = Txt("The left side stays sorted. Take the next number and slide it left until it fits, like sorting cards in your hand.", "বাম দিকটা সব সময় সাজানো থাকে। পরের সংখ্যাটা ঠিক জায়গায় না বসা পর্যন্ত বামে সরাও, হাতে তাস সাজানোর মতো।"),
            exercises = listOf(
                hand("insertion-sort", Txt("Slide each number home", "প্রতিটা সংখ্যা জায়গায় সরাও"), Txt("Almost sorted lists need very few slides.", "প্রায় সাজানো লিস্টে খুব কম সরাতে হয়।")),
                arrange(Txt("Build insertion sort", "ইনসার্শন সর্ট বানাও"), "for i in range(1, len(a)):\n    j = i\n    while j > 0 and a[j - 1] > a[j]:\n        a[j - 1], a[j] = a[j], a[j - 1]\n        j -= 1", listOf("        j += 1"), Txt("j follows the number as it moves left.", "সংখ্যাটা বামে গেলে j-ও তার সাথে যায়।")),
                write(Txt("Put x into the sorted list a", "সাজানো লিস্ট a-তে x বসাও"), "def put(a, x):\n    a.append(x)\n    return a", "put", listOf(Case("[1, 4, 9], 5", "[1, 4, 5, 9]"), Case("[], 2", "[2]"), Case("[3, 6], 1", "[1, 3, 6]")), "def put(a, x):\n    a.append(x)\n    j = len(a) - 1\n    while j > 0 and a[j - 1] > a[j]:\n        a[j - 1], a[j] = a[j], a[j - 1]\n        j -= 1\n    return a", Txt("Add it at the end, then slide it left.", "শেষে যোগ করো, তারপর বামে সরাও।")),
            ),
        ),
    )

    val stages: List<Stage> = listOf(
        Stage(1, Txt("Foundations", "ভিত্তি"), foundations),
        Stage(2, Txt("Data structures", "ডেটা স্ট্রাকচার"), structures),
        Stage(3, Txt("Core algorithms", "মূল অ্যালগরিদম"), core),
        Stage(4, Txt("Interviews", "ইন্টারভিউ"), emptyList()),
        Stage(5, Txt("Expert", "এক্সপার্ট"), emptyList()),
    )

    val all: List<Lesson> = stages.flatMap { it.lessons }

    fun find(id: String): Lesson = all.first { it.id == id }
}
