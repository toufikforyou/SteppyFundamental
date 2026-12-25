package dev.toufikforyou.steppyfundamental.content

object Algorithms {
    private const val LANGUAGES = "JavaScript C++ Java Kotlin"

    private fun ports(vararg sources: String): List<Port> = LANGUAGES.split(" ").zip(sources) { language, source ->
        val rows = source.trimIndent().lines().map { it.split("|", limit = 2) }
        Port(language, rows.joinToString("\n") { it[1] }, rows.map { it[0].trim().toIntOrNull() ?: 0 })
    }

    val all: List<Algorithm> = listOf(
        Algorithm(
            id = "linear-search",
            name = Txt("Linear search", "লিনিয়ার সার্চ"),
            summary = Txt("Check one by one", "একটা একটা করে দেখো"),
            family = Family.SEARCH,
            cost = "O(n)",
            program = Program(
                code = """
                    def find(a, x):
                        for i in range(len(a)):
                            if a[i] == x:
                                return i
                        return -1
                """.trimIndent(),
                function = "find",
                inputs = listOf(Input("a", "[5, 2, 8, 1, 4, 7]"), Input("x", "4")),
                board = Board(BoardKind.BARS, "a", active = "k == i", finished = "k == result"),
                notes = mapOf(
                    2 to Txt("Move to the next number.", "পরের সংখ্যায় যাও।"),
                    3 to Txt("Is {a[i]} the {x} we want?", "{a[i]} কি আমাদের {x}?"),
                    4 to Txt("Yes. It is at position {i}.", "হ্যাঁ। এটা {i} নম্বর জায়গায়।"),
                    5 to Txt("We checked them all. It is not here.", "সব দেখা শেষ। এটা এখানে নেই।"),
                ),
                finish = Txt("Done. The position is {result}.", "শেষ। জায়গাটা {result}।"),
            ),
            decisions = mapOf(3 to Decision(Txt("Is {a[i]} the {x} we want?", "{a[i]} কি আমাদের {x}?"), Txt("Found it", "পেয়েছি"), Txt("Next", "পরেরটা"))),
            ports = ports(
                """
                1|function find(a, x) {
                2|  for (let i = 0; i < a.length; i++) {
                3|    if (a[i] === x)
                4|      return i;
                0|  }
                5|  return -1;
                0|}
                """,
                """
                1|int find(vector<int>& a, int x) {
                2|  for (int i = 0; i < a.size(); i++) {
                3|    if (a[i] == x)
                4|      return i;
                0|  }
                5|  return -1;
                0|}
                """,
                """
                1|int find(int[] a, int x) {
                2|  for (int i = 0; i < a.length; i++) {
                3|    if (a[i] == x)
                4|      return i;
                0|  }
                5|  return -1;
                0|}
                """,
                """
                1|fun find(a: IntArray, x: Int): Int {
                2|  for (i in a.indices) {
                3|    if (a[i] == x)
                4|      return i
                0|  }
                5|  return -1
                0|}
                """,
            ),
        ),
        Algorithm(
            id = "binary-search",
            name = Txt("Binary search", "বাইনারি সার্চ"),
            summary = Txt("Throw away half each time", "প্রতিবার অর্ধেক বাদ দাও"),
            family = Family.SEARCH,
            cost = "O(log n)",
            program = Program(
                code = """
                    def find(a, x):
                        low = 0
                        high = len(a) - 1
                        while low <= high:
                            mid = (low + high) // 2
                            if a[mid] == x:
                                return mid
                            if a[mid] < x:
                                low = mid + 1
                            else:
                                high = mid - 1
                        return -1
                """.trimIndent(),
                function = "find",
                inputs = listOf(Input("a", "[1, 3, 4, 6, 8, 9, 12, 15]"), Input("x", "12")),
                board = Board(BoardKind.BARS, "a", active = "low <= mid <= high and k == mid", range = "low <= k <= high", finished = "k == result"),
                notes = mapOf(
                    2 to Txt("The list is already sorted. Start with all of it.", "লিস্ট আগে থেকেই সাজানো। পুরোটা দিয়ে শুরু করো।"),
                    4 to Txt("Is there anything left to check?", "দেখার কিছু কি বাকি আছে?"),
                    5 to Txt("Look at the middle one.", "মাঝেরটা দেখো।"),
                    6 to Txt("The middle is {a[mid]}. Is it {x}?", "মাঝেরটা {a[mid]}। এটা কি {x}?"),
                    7 to Txt("Yes. It is at position {mid}.", "হ্যাঁ। এটা {mid} নম্বর জায়গায়।"),
                    8 to Txt("Is {a[mid]} smaller than {x}?", "{a[mid]} কি {x}-এর চেয়ে ছোট?"),
                    9 to Txt("Too small. Keep the right half.", "ছোট। ডান অর্ধেক রাখো।"),
                    11 to Txt("Too big. Keep the left half.", "বড়। বাম অর্ধেক রাখো।"),
                    12 to Txt("Nothing is left. It is not here.", "আর কিছু নেই। এটা এখানে নেই।"),
                ),
                finish = Txt("Done. The position is {result}.", "শেষ। জায়গাটা {result}।"),
            ),
            decisions = mapOf(
                6 to Decision(Txt("The middle is {a[mid]}. Is it {x}?", "মাঝেরটা {a[mid]}। এটা কি {x}?"), Txt("Found it", "পেয়েছি"), Txt("Not yet", "এখনো না")),
                8 to Decision(Txt("Which half can hold {x}?", "{x} কোন অর্ধেকে থাকতে পারে?"), Txt("Right half", "ডান অর্ধেক"), Txt("Left half", "বাম অর্ধেক")),
            ),
            ports = ports(
                """
                1|function find(a, x) {
                2|  let low = 0;
                3|  let high = a.length - 1;
                4|  while (low <= high) {
                5|    const mid = (low + high) >> 1;
                6|    if (a[mid] === x)
                7|      return mid;
                8|    if (a[mid] < x)
                9|      low = mid + 1;
                10|    else
                11|      high = mid - 1;
                0|  }
                12|  return -1;
                0|}
                """,
                """
                1|int find(vector<int>& a, int x) {
                2|  int low = 0;
                3|  int high = a.size() - 1;
                4|  while (low <= high) {
                5|    int mid = low + (high - low) / 2;
                6|    if (a[mid] == x)
                7|      return mid;
                8|    if (a[mid] < x)
                9|      low = mid + 1;
                10|    else
                11|      high = mid - 1;
                0|  }
                12|  return -1;
                0|}
                """,
                """
                1|int find(int[] a, int x) {
                2|  int low = 0;
                3|  int high = a.length - 1;
                4|  while (low <= high) {
                5|    int mid = low + (high - low) / 2;
                6|    if (a[mid] == x)
                7|      return mid;
                8|    if (a[mid] < x)
                9|      low = mid + 1;
                10|    else
                11|      high = mid - 1;
                0|  }
                12|  return -1;
                0|}
                """,
                """
                1|fun find(a: IntArray, x: Int): Int {
                2|  var low = 0
                3|  var high = a.size - 1
                4|  while (low <= high) {
                5|    val mid = low + (high - low) / 2
                6|    if (a[mid] == x)
                7|      return mid
                8|    if (a[mid] < x)
                9|      low = mid + 1
                10|    else
                11|      high = mid - 1
                0|  }
                12|  return -1
                0|}
                """,
            ),
        ),
        Algorithm(
            id = "bubble-sort",
            name = Txt("Bubble sort", "বাবল সর্ট"),
            summary = Txt("Swap neighbours", "পাশাপাশি দুটো অদলবদল"),
            family = Family.SORT,
            cost = "O(n²)",
            program = Program(
                code = """
                    def sort(a):
                        for end in range(len(a) - 1, 0, -1):
                            for i in range(end):
                                if a[i] > a[i + 1]:
                                    a[i], a[i + 1] = a[i + 1], a[i]
                        return a
                """.trimIndent(),
                function = "sort",
                inputs = listOf(Input("a", "[5, 2, 8, 1, 4]")),
                board = Board(BoardKind.BARS, "a", active = "k == i or k == i + 1", done = "k > end", finished = "True"),
                notes = mapOf(
                    2 to Txt("Start a new pass from the left.", "বাম থেকে নতুন করে শুরু করো।"),
                    3 to Txt("Move to the next pair.", "পরের জোড়ায় যাও।"),
                    4 to Txt("Is {a[i]} bigger than {a[i + 1]}?", "{a[i]} কি {a[i + 1]}-এর চেয়ে বড়?"),
                    5 to Txt("Yes. Swap {a[i]} and {a[i + 1]}.", "হ্যাঁ। {a[i]} আর {a[i + 1]} অদলবদল করো।"),
                    6 to Txt("Every pair is in order.", "সব জোড়া ঠিক আছে।"),
                ),
                finish = Txt("Sorted. Every number is in its place.", "সাজানো শেষ। সব সংখ্যা নিজের জায়গায়।"),
            ),
            decisions = mapOf(4 to Decision(Txt("Swap {a[i]} and {a[i + 1]}, or keep them?", "{a[i]} আর {a[i + 1]} অদলবদল করবে, নাকি রাখবে?"), Txt("Swap", "অদলবদল"), Txt("Keep", "রাখো"))),
            ports = ports(
                """
                1|function sort(a) {
                2|  for (let end = a.length - 1; end > 0; end--) {
                3|    for (let i = 0; i < end; i++) {
                4|      if (a[i] > a[i + 1])
                5|        [a[i], a[i + 1]] = [a[i + 1], a[i]];
                0|    }
                0|  }
                6|  return a;
                0|}
                """,
                """
                1|void sort(vector<int>& a) {
                2|  for (int end = a.size() - 1; end > 0; end--) {
                3|    for (int i = 0; i < end; i++) {
                4|      if (a[i] > a[i + 1])
                5|        swap(a[i], a[i + 1]);
                0|    }
                0|  }
                6|}
                """,
                """
                1|void sort(int[] a) {
                2|  for (int end = a.length - 1; end > 0; end--) {
                3|    for (int i = 0; i < end; i++) {
                4|      if (a[i] > a[i + 1]) {
                5|        int t = a[i];
                5|        a[i] = a[i + 1];
                5|        a[i + 1] = t;
                0|      }
                0|    }
                0|  }
                6|}
                """,
                """
                1|fun sort(a: IntArray) {
                2|  for (end in a.lastIndex downTo 1) {
                3|    for (i in 0 until end) {
                4|      if (a[i] > a[i + 1])
                5|        a[i] = a[i + 1].also { a[i + 1] = a[i] }
                0|    }
                0|  }
                6|}
                """,
            ),
        ),
        Algorithm(
            id = "selection-sort",
            name = Txt("Selection sort", "সিলেকশন সর্ট"),
            summary = Txt("Find the smallest, place it", "সবচেয়ে ছোটটা খুঁজে বসাও"),
            family = Family.SORT,
            cost = "O(n²)",
            program = Program(
                code = """
                    def sort(a):
                        for start in range(len(a)):
                            best = start
                            for i in range(start + 1, len(a)):
                                if a[i] < a[best]:
                                    best = i
                            a[start], a[best] = a[best], a[start]
                        return a
                """.trimIndent(),
                function = "sort",
                inputs = listOf(Input("a", "[5, 2, 8, 1, 4]")),
                board = Board(BoardKind.BARS, "a", active = "k == i", range = "k == best", done = "k < start", finished = "True"),
                notes = mapOf(
                    2 to Txt("Fill the next place.", "পরের জায়গাটা পূরণ করো।"),
                    3 to Txt("Guess that the first one is the smallest.", "ধরে নাও প্রথমটাই সবচেয়ে ছোট।"),
                    4 to Txt("Look at the next one.", "পরেরটা দেখো।"),
                    5 to Txt("Is {a[i]} smaller than {a[best]}?", "{a[i]} কি {a[best]}-এর চেয়ে ছোট?"),
                    6 to Txt("Yes. {a[i]} is the smallest so far.", "হ্যাঁ। এখন পর্যন্ত {a[i]} সবচেয়ে ছোট।"),
                    7 to Txt("Put {a[best]} in its place.", "{a[best]} তার জায়গায় বসাও।"),
                ),
                finish = Txt("Sorted. Every number is in its place.", "সাজানো শেষ। সব সংখ্যা নিজের জায়গায়।"),
            ),
            decisions = mapOf(5 to Decision(Txt("Is {a[i]} a new smallest? The best is {a[best]}.", "{a[i]} কি নতুন সবচেয়ে ছোট? এখন সেরা {a[best]}।"), Txt("New smallest", "নতুন ছোট"), Txt("Keep the best", "সেরাটাই রাখো"))),
            ports = ports(
                """
                1|function sort(a) {
                2|  for (let start = 0; start < a.length; start++) {
                3|    let best = start;
                4|    for (let i = start + 1; i < a.length; i++) {
                5|      if (a[i] < a[best])
                6|        best = i;
                0|    }
                7|    [a[start], a[best]] = [a[best], a[start]];
                0|  }
                8|  return a;
                0|}
                """,
                """
                1|void sort(vector<int>& a) {
                2|  for (int start = 0; start < a.size(); start++) {
                3|    int best = start;
                4|    for (int i = start + 1; i < a.size(); i++) {
                5|      if (a[i] < a[best])
                6|        best = i;
                0|    }
                7|    swap(a[start], a[best]);
                0|  }
                8|}
                """,
                """
                1|void sort(int[] a) {
                2|  for (int start = 0; start < a.length; start++) {
                3|    int best = start;
                4|    for (int i = start + 1; i < a.length; i++) {
                5|      if (a[i] < a[best])
                6|        best = i;
                0|    }
                7|    int t = a[start];
                7|    a[start] = a[best];
                7|    a[best] = t;
                0|  }
                8|}
                """,
                """
                1|fun sort(a: IntArray) {
                2|  for (start in a.indices) {
                3|    var best = start
                4|    for (i in start + 1 until a.size) {
                5|      if (a[i] < a[best])
                6|        best = i
                0|    }
                7|    a[start] = a[best].also { a[best] = a[start] }
                0|  }
                8|}
                """,
            ),
        ),
        Algorithm(
            id = "insertion-sort",
            name = Txt("Insertion sort", "ইনসার্শন সর্ট"),
            summary = Txt("Slide each into its place", "একেকটাকে সরিয়ে জায়গায় বসাও"),
            family = Family.SORT,
            cost = "O(n²)",
            program = Program(
                code = """
                    def sort(a):
                        for i in range(1, len(a)):
                            j = i
                            while j > 0 and a[j - 1] > a[j]:
                                a[j - 1], a[j] = a[j], a[j - 1]
                                j -= 1
                        return a
                """.trimIndent(),
                function = "sort",
                inputs = listOf(Input("a", "[5, 2, 8, 1, 4]")),
                board = Board(BoardKind.BARS, "a", active = "k == j or k == j - 1", range = "k <= i", finished = "True"),
                notes = mapOf(
                    2 to Txt("Pick up the next number.", "পরের সংখ্যাটা নাও।"),
                    3 to Txt("The left side is already in order.", "বাম দিকটা আগেই সাজানো।"),
                    4 to Txt("Is the number on the left bigger?", "বাম পাশেরটা কি বড়?"),
                    5 to Txt("Yes. Slide {a[j]} one place left.", "হ্যাঁ। {a[j]} এক ঘর বামে সরাও।"),
                    6 to Txt("Follow it to its new place.", "নতুন জায়গায় তার সাথে যাও।"),
                ),
                finish = Txt("Sorted. Every number is in its place.", "সাজানো শেষ। সব সংখ্যা নিজের জায়গায়।"),
            ),
            decisions = mapOf(4 to Decision(Txt("Should {a[j]} slide left?", "{a[j]} কি বামে সরবে?"), Txt("Slide left", "বামে সরাও"), Txt("Stay here", "এখানেই থাক"))),
            ports = ports(
                """
                1|function sort(a) {
                2|  for (let i = 1; i < a.length; i++) {
                3|    let j = i;
                4|    while (j > 0 && a[j - 1] > a[j]) {
                5|      [a[j - 1], a[j]] = [a[j], a[j - 1]];
                6|      j--;
                0|    }
                0|  }
                7|  return a;
                0|}
                """,
                """
                1|void sort(vector<int>& a) {
                2|  for (int i = 1; i < a.size(); i++) {
                3|    int j = i;
                4|    while (j > 0 && a[j - 1] > a[j]) {
                5|      swap(a[j - 1], a[j]);
                6|      j--;
                0|    }
                0|  }
                7|}
                """,
                """
                1|void sort(int[] a) {
                2|  for (int i = 1; i < a.length; i++) {
                3|    int j = i;
                4|    while (j > 0 && a[j - 1] > a[j]) {
                5|      int t = a[j];
                5|      a[j] = a[j - 1];
                5|      a[j - 1] = t;
                6|      j--;
                0|    }
                0|  }
                7|}
                """,
                """
                1|fun sort(a: IntArray) {
                2|  for (i in 1 until a.size) {
                3|    var j = i
                4|    while (j > 0 && a[j - 1] > a[j]) {
                5|      a[j - 1] = a[j].also { a[j] = a[j - 1] }
                6|      j--
                0|    }
                0|  }
                7|}
                """,
            ),
        ),
        Algorithm(
            id = "merge-sort",
            name = Txt("Merge sort", "মার্জ সর্ট"),
            summary = Txt("Split, sort, join", "ভাগ করো, সাজাও, জোড়া দাও"),
            family = Family.SORT,
            cost = "O(n log n)",
            program = Program(
                code = """
                    def sort(a):
                        if len(a) <= 1:
                            return a
                        half = len(a) // 2
                        left = sort(a[:half])
                        right = sort(a[half:])
                        out = []
                        while left and right:
                            if left[0] <= right[0]:
                                out.append(left.pop(0))
                            else:
                                out.append(right.pop(0))
                        return out + left + right
                """.trimIndent(),
                function = "sort",
                inputs = listOf(Input("a", "[5, 2, 8, 1]")),
                board = Board(BoardKind.BARS, "a", range = "k < half", finished = "True"),
                notes = mapOf(
                    2 to Txt("Is there only one number here?", "এখানে কি একটাই সংখ্যা?"),
                    3 to Txt("One number is already in order.", "একটা সংখ্যা এমনিতেই সাজানো।"),
                    4 to Txt("Find the halfway point.", "মাঝখানটা বের করো।"),
                    5 to Txt("Sort the left half first.", "আগে বাম অর্ধেক সাজাও।"),
                    6 to Txt("Now sort the right half.", "এবার ডান অর্ধেক সাজাও।"),
                    7 to Txt("Both halves are sorted. Join them.", "দুই অর্ধেকই সাজানো। এবার জোড়া দাও।"),
                    8 to Txt("Are there numbers on both sides?", "দুই দিকেই কি সংখ্যা আছে?"),
                    9 to Txt("Which front number is smaller, {left[0]} or {right[0]}?", "সামনের কোনটা ছোট, {left[0]} নাকি {right[0]}?"),
                    10 to Txt("Take {left[0]} from the left.", "বাম থেকে {left[0]} নাও।"),
                    12 to Txt("Take {right[0]} from the right.", "ডান থেকে {right[0]} নাও।"),
                    13 to Txt("Add whatever is left over.", "যা বাকি আছে জুড়ে দাও।"),
                ),
                finish = Txt("Sorted: {result}.", "সাজানো শেষ: {result}।"),
            ),
            decisions = mapOf(9 to Decision(Txt("Left has {left[0]}, right has {right[0]}. Take which?", "বামে {left[0]}, ডানে {right[0]}। কোনটা নেবে?"), Txt("Take left", "বাম থেকে"), Txt("Take right", "ডান থেকে"))),
        ),
        Algorithm(
            id = "stack",
            name = Txt("Stack", "স্ট্যাক"),
            summary = Txt("Last in, first out", "শেষে ঢোকে, আগে বের হয়"),
            family = Family.STRUCTURE,
            cost = "O(1)",
            program = Program(
                code = """
                    def play(moves):
                        stack = []
                        for move in moves:
                            if move == "pop":
                                stack.pop()
                            else:
                                stack.append(move)
                        return stack
                """.trimIndent(),
                function = "play",
                inputs = listOf(Input("moves", "[3, 7, 'pop', 5, 9, 'pop']")),
                board = Board(BoardKind.CELLS, "stack", active = "k == len(stack) - 1", finished = "True"),
                notes = mapOf(
                    2 to Txt("Start with an empty stack.", "খালি স্ট্যাক দিয়ে শুরু।"),
                    3 to Txt("Read the next move.", "পরের কাজটা পড়ো।"),
                    4 to Txt("The move is {move}. Is it a pop?", "কাজটা {move}। এটা কি pop?"),
                    5 to Txt("Take {stack[-1]} off the top.", "উপর থেকে {stack[-1]} তুলে নাও।"),
                    7 to Txt("Put {move} on top.", "উপরে {move} রাখো।"),
                ),
                finish = Txt("Done. The stack holds {result}.", "শেষ। স্ট্যাকে আছে {result}।"),
            ),
            decisions = mapOf(4 to Decision(Txt("The move is {move}. What happens?", "কাজটা {move}। কী হবে?"), Txt("Take the top off", "উপরেরটা তোলো"), Txt("Put it on top", "উপরে রাখো"))),
        ),
        Algorithm(
            id = "queue",
            name = Txt("Queue", "কিউ"),
            summary = Txt("First in, first out", "আগে ঢোকে, আগে বের হয়"),
            family = Family.STRUCTURE,
            cost = "O(1)",
            program = Program(
                code = """
                    from collections import deque

                    def play(moves):
                        queue = deque()
                        for move in moves:
                            if move == "serve":
                                queue.popleft()
                            else:
                                queue.append(move)
                        return list(queue)
                """.trimIndent(),
                function = "play",
                inputs = listOf(Input("moves", "[3, 7, 'serve', 5, 9, 'serve']")),
                board = Board(BoardKind.CELLS, "queue", active = "k == 0", finished = "True"),
                notes = mapOf(
                    4 to Txt("Start with an empty queue.", "খালি লাইন দিয়ে শুরু।"),
                    5 to Txt("Read the next move.", "পরের কাজটা পড়ো।"),
                    6 to Txt("The move is {move}. Is it serve?", "কাজটা {move}। এটা কি serve?"),
                    7 to Txt("Serve {queue[0]} from the front.", "সামনে থেকে {queue[0]} কে সেবা দাও।"),
                    9 to Txt("{move} joins at the back.", "{move} পেছনে দাঁড়াল।"),
                ),
                finish = Txt("Done. Still waiting: {result}.", "শেষ। এখনো অপেক্ষায়: {result}।"),
            ),
            decisions = mapOf(6 to Decision(Txt("The move is {move}. What happens?", "কাজটা {move}। কী হবে?"), Txt("Front one leaves", "সামনেরটা যায়"), Txt("Joins at the back", "পেছনে দাঁড়ায়"))),
        ),
        Algorithm(
            id = "hash-lookup",
            name = Txt("Hash lookup", "হ্যাশ লুকআপ"),
            summary = Txt("Jump to the right bucket", "সোজা ঠিক বালতিতে যাও"),
            family = Family.STRUCTURE,
            cost = "O(1) avg",
            program = Program(
                code = """
                    def build(keys, x):
                        buckets = [[], [], [], [], []]
                        for key in keys:
                            slot = key % 5
                            buckets[slot].append(key)
                        slot = x % 5
                        return x in buckets[slot]
                """.trimIndent(),
                function = "build",
                inputs = listOf(Input("keys", "[12, 7, 25, 31, 18]"), Input("x", "31")),
                board = Board(BoardKind.CELLS, "buckets", active = "k == slot", finished = "k == slot"),
                notes = mapOf(
                    2 to Txt("Make five empty buckets.", "পাঁচটা খালি বালতি নাও।"),
                    3 to Txt("Take the next key.", "পরের সংখ্যাটা নাও।"),
                    4 to Txt("The remainder of {key} by 5 picks its bucket.", "{key}-কে ৫ দিয়ে ভাগ করলে যা বাকি থাকে, সেটাই বালতি।"),
                    5 to Txt("Drop {key} in bucket {slot}.", "{key} রাখো {slot} নম্বর বালতিতে।"),
                    6 to Txt("Now look for {x}. Work out its bucket.", "এবার {x} খোঁজো। তার বালতি বের করো।"),
                    7 to Txt("Only bucket {slot} needs checking.", "শুধু {slot} নম্বর বালতি দেখলেই হবে।"),
                ),
                finish = Txt("Is it there? {result}.", "আছে? {result}।"),
            ),
        ),
        Algorithm(
            id = "bfs",
            name = Txt("BFS", "বিএফএস"),
            summary = Txt("Visit level by level", "ধাপে ধাপে চারপাশ দেখো"),
            family = Family.GRAPH,
            cost = "O(V+E)",
            program = Program(
                code = """
                    def visit(graph, start):
                        queue = [start]
                        seen = [start]
                        while queue:
                            node = queue.pop(0)
                            for near in graph[node]:
                                if near not in seen:
                                    seen.append(near)
                                    queue.append(near)
                        return seen
                """.trimIndent(),
                function = "visit",
                inputs = listOf(Input("graph", GRAPH), Input("start", "'A'")),
                board = Board(BoardKind.GRAPH, "graph", active = "k == near", range = "k == node", done = "k in seen", finished = "True"),
                notes = mapOf(
                    2 to Txt("Put the start in the queue.", "শুরুর বিন্দু লাইনে রাখো।"),
                    3 to Txt("Mark it as seen.", "একে দেখা বলে চিহ্ন দাও।"),
                    4 to Txt("Is anyone waiting in the queue?", "লাইনে কেউ কি আছে?"),
                    5 to Txt("Take {queue[0]} from the front.", "সামনে থেকে {queue[0]} নাও।"),
                    6 to Txt("Look at the next neighbour of {node}.", "{node}-এর পরের প্রতিবেশী দেখো।"),
                    7 to Txt("Is {near} new?", "{near} কি নতুন?"),
                    8 to Txt("Yes. Mark {near} as seen.", "হ্যাঁ। {near} দেখা বলে চিহ্ন দাও।"),
                    9 to Txt("{near} waits in the queue.", "{near} লাইনে অপেক্ষা করুক।"),
                ),
                finish = Txt("Visited in this order: {result}.", "এই ক্রমে দেখা হলো: {result}।"),
            ),
            decisions = mapOf(7 to Decision(Txt("We are at {node}. Is {near} new?", "আমরা {node}-এ। {near} কি নতুন?"), Txt("New, add it", "নতুন, যোগ করো"), Txt("Seen, skip it", "দেখা, বাদ দাও"))),
        ),
        Algorithm(
            id = "dfs",
            name = Txt("DFS", "ডিএফএস"),
            summary = Txt("Go deep, then back", "গভীরে যাও, তারপর ফেরো"),
            family = Family.GRAPH,
            cost = "O(V+E)",
            program = Program(
                code = """
                    def visit(graph, start):
                        stack = [start]
                        seen = []
                        while stack:
                            node = stack.pop()
                            if node not in seen:
                                seen.append(node)
                                for near in reversed(graph[node]):
                                    stack.append(near)
                        return seen
                """.trimIndent(),
                function = "visit",
                inputs = listOf(Input("graph", GRAPH), Input("start", "'A'")),
                board = Board(BoardKind.GRAPH, "graph", active = "k == node", range = "k in stack and k not in seen", done = "k in seen", finished = "True"),
                notes = mapOf(
                    2 to Txt("Put the start on the stack.", "শুরুর বিন্দু স্ট্যাকে রাখো।"),
                    4 to Txt("Is anything left on the stack?", "স্ট্যাকে কিছু কি বাকি?"),
                    5 to Txt("Take {stack[-1]} off the top.", "উপর থেকে {stack[-1]} নাও।"),
                    6 to Txt("Is {node} new?", "{node} কি নতুন?"),
                    7 to Txt("Yes. Visit {node}.", "হ্যাঁ। {node}-এ যাও।"),
                    8 to Txt("Look at its next neighbour.", "এর পরের প্রতিবেশী দেখো।"),
                    9 to Txt("Put {near} on the stack for later.", "পরে দেখার জন্য {near} স্ট্যাকে রাখো।"),
                ),
                finish = Txt("Visited in this order: {result}.", "এই ক্রমে দেখা হলো: {result}।"),
            ),
            decisions = mapOf(6 to Decision(Txt("{node} came off the stack. Is it new?", "স্ট্যাক থেকে {node} এলো। এটা কি নতুন?"), Txt("New, visit it", "নতুন, যাও"), Txt("Seen, skip it", "দেখা, বাদ দাও"))),
        ),
        Algorithm(
            id = "two-pointers",
            name = Txt("Two pointers", "টু পয়েন্টার"),
            summary = Txt("Close in from both ends", "দুই দিক থেকে এগোও"),
            family = Family.PATTERN,
            cost = "O(n)",
            program = Program(
                code = """
                    def pair(a, x):
                        left = 0
                        right = len(a) - 1
                        while left < right:
                            total = a[left] + a[right]
                            if total == x:
                                return [left, right]
                            if total < x:
                                left += 1
                            else:
                                right -= 1
                        return []
                """.trimIndent(),
                function = "pair",
                inputs = listOf(Input("a", "[1, 3, 4, 6, 8, 11]"), Input("x", "10")),
                board = Board(BoardKind.BARS, "a", active = "k == left or k == right", range = "left < k < right", finished = "k in result"),
                notes = mapOf(
                    2 to Txt("One pointer at each end of a sorted list.", "সাজানো লিস্টের দুই মাথায় দুই পয়েন্টার।"),
                    4 to Txt("Are the pointers still apart?", "পয়েন্টার দুটো কি এখনো আলাদা?"),
                    5 to Txt("Add {a[left]} and {a[right]}.", "{a[left]} আর {a[right]} যোগ করো।"),
                    6 to Txt("The total is {total}. Is it {x}?", "যোগফল {total}। এটা কি {x}?"),
                    7 to Txt("Yes. This is the pair.", "হ্যাঁ। এটাই সেই জোড়া।"),
                    8 to Txt("Is {total} smaller than {x}?", "{total} কি {x}-এর চেয়ে ছোট?"),
                    9 to Txt("Too small. Move the left pointer.", "ছোট। বাম পয়েন্টার সরাও।"),
                    11 to Txt("Too big. Move the right pointer.", "বড়। ডান পয়েন্টার সরাও।"),
                    12 to Txt("No pair adds up to {x}.", "কোনো জোড়ার যোগফল {x} নয়।"),
                ),
                finish = Txt("Done. The positions are {result}.", "শেষ। জায়গা দুটো {result}।"),
            ),
            decisions = mapOf(
                6 to Decision(Txt("The total is {total}. Is it {x}?", "যোগফল {total}। এটা কি {x}?"), Txt("Found it", "পেয়েছি"), Txt("Not yet", "এখনো না")),
                8 to Decision(Txt("{total} is not {x}. Which pointer moves?", "{total} তো {x} নয়। কোন পয়েন্টার সরবে?"), Txt("Left one", "বামেরটা"), Txt("Right one", "ডানেরটা")),
            ),
            ports = ports(
                """
                1|function pair(a, x) {
                2|  let left = 0;
                3|  let right = a.length - 1;
                4|  while (left < right) {
                5|    const total = a[left] + a[right];
                6|    if (total === x)
                7|      return [left, right];
                8|    if (total < x)
                9|      left++;
                10|    else
                11|      right--;
                0|  }
                12|  return [];
                0|}
                """,
                """
                1|vector<int> pair(vector<int>& a, int x) {
                2|  int left = 0;
                3|  int right = a.size() - 1;
                4|  while (left < right) {
                5|    int total = a[left] + a[right];
                6|    if (total == x)
                7|      return {left, right};
                8|    if (total < x)
                9|      left++;
                10|    else
                11|      right--;
                0|  }
                12|  return {};
                0|}
                """,
                """
                1|int[] pair(int[] a, int x) {
                2|  int left = 0;
                3|  int right = a.length - 1;
                4|  while (left < right) {
                5|    int total = a[left] + a[right];
                6|    if (total == x)
                7|      return new int[]{left, right};
                8|    if (total < x)
                9|      left++;
                10|    else
                11|      right--;
                0|  }
                12|  return new int[0];
                0|}
                """,
                """
                1|fun pair(a: IntArray, x: Int): List<Int> {
                2|  var left = 0
                3|  var right = a.lastIndex
                4|  while (left < right) {
                5|    val total = a[left] + a[right]
                6|    if (total == x)
                7|      return listOf(left, right)
                8|    if (total < x)
                9|      left++
                10|    else
                11|      right--
                0|  }
                12|  return emptyList()
                0|}
                """,
            ),
        ),
    )

    fun find(id: String): Algorithm = all.first { it.id == id }
}

private const val GRAPH = "{'A': ['B', 'C'], 'B': ['A', 'D', 'E'], 'C': ['A', 'F'], 'D': ['B'], 'E': ['B', 'F'], 'F': ['C', 'E']}"
