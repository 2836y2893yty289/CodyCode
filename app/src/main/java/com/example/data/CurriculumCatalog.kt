package com.example.data

import com.example.model.Chapter
import com.example.model.ChapterProgress
import com.example.model.CodeChallenge
import com.example.model.Lesson
import com.example.model.LessonQuestion
import com.example.model.WorldType

object CurriculumCatalog {
    val CHAPTERS: List<Chapter> = listOf(
        Chapter(
            id = "spark",
            number = 1,
            title = "Spark Awakening",
            world = WorldType.ELECTRIC,
            tagline = "Wake the machine. Learn to make it speak.",
            lessons = listOf(
                Lesson(
                    id = "spark-1",
                    chapterId = "spark",
                    chapterNumber = 1,
                    chapterTitle = "Spark Awakening",
                    world = WorldType.ELECTRIC,
                    title = "Hello, Cody",
                    summary = "Make Python talk with print().",
                    concept = "print() sends whatever is inside its brackets to the screen.",
                    code = "print(\"Hello, Cody\")",
                    output = "Hello, Cody",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "Which line prints Hello?",
                            options = listOf("print('Hello')", "echo Hello", "say('Hello')"),
                            answerIndex = 0,
                            explain = "print() is the command that writes text to the screen."
                        ),
                        LessonQuestion(
                            prompt = "Complete the code so it prints Hi.",
                            code = "___('Hi')",
                            options = listOf("print", "show", "write"),
                            answerIndex = 0,
                            explain = "Every output starts with print."
                        ),
                        LessonQuestion(
                            prompt = "What appears on screen?",
                            code = "print(\"Code Quest\")",
                            options = listOf("Code Quest", "\"Code Quest\"", "Nothing"),
                            answerIndex = 0,
                            explain = "The quotes are part of the code, not part of the text."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print the words Hello, Cody",
                        starter = "# Type your code below\n",
                        expected = "Hello, Cody",
                        hint = "Use print(\"Hello, Cody\") — the comma is part of the text."
                    )
                ),
                Lesson(
                    id = "spark-2",
                    chapterId = "spark",
                    chapterNumber = 1,
                    chapterTitle = "Spark Awakening",
                    world = WorldType.ELECTRIC,
                    title = "Memory Cores",
                    summary = "Store values in variables and read them back.",
                    concept = "A variable is a named box. The = sign puts a value inside it.",
                    code = "hero = \"Cody\"\nprint(hero)",
                    output = "Cody",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "x = 5\nprint(x)",
                            options = listOf("x", "5", "An error"),
                            answerIndex = 1,
                            explain = "x holds 5, so print(x) shows 5."
                        ),
                        LessonQuestion(
                            prompt = "Which line creates a variable called age with the value 12?",
                            options = listOf("age = 12", "12 = age", "age == 12"),
                            answerIndex = 0,
                            explain = "One = stores a value. Two == compares values."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "name = \"Ada\"\nname = \"Grace\"\nprint(name)",
                            options = listOf("Ada", "Grace", "Ada Grace"),
                            answerIndex = 1,
                            explain = "The second assignment replaces the first value."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Create a variable named score with the value 42, then print it",
                        starter = "# Create the variable, then print it\n",
                        expected = "42",
                        hint = "Two lines: score = 42 and then print(score)."
                    )
                ),
                Lesson(
                    id = "spark-3",
                    chapterId = "spark",
                    chapterNumber = 1,
                    chapterTitle = "Spark Awakening",
                    world = WorldType.ELECTRIC,
                    title = "Power Math",
                    summary = "Add, subtract, multiply and divide inside Python.",
                    concept = "Python is a calculator: + add, - subtract, * multiply, / divide. Multiplication happens before addition.",
                    code = "print(2 + 3 * 4)",
                    output = "14",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "print(2 + 3 * 4)",
                            options = listOf("14", "20", "9"),
                            answerIndex = 0,
                            explain = "3 * 4 = 12 first, then 2 + 12 = 14."
                        ),
                        LessonQuestion(
                            prompt = "Which symbol multiplies?",
                            options = listOf("x", "*", "%"),
                            answerIndex = 1,
                            explain = "In code, multiplication is written with *."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "a = 6\nb = 7\nprint(a * b)",
                            options = listOf("13", "42", "67"),
                            answerIndex = 1,
                            explain = "6 * 7 = 42."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print the result of 7 multiplied by 6",
                        starter = "# Print the calculation\n",
                        expected = "42",
                        hint = "print(7 * 6)"
                    )
                )
            )
        ),
        Chapter(
            id = "ember",
            number = 2,
            title = "Ember Trials",
            world = WorldType.FIRE,
            tagline = "Teach your code to make decisions.",
            lessons = listOf(
                Lesson(
                    id = "ember-1",
                    chapterId = "ember",
                    chapterNumber = 2,
                    chapterTitle = "Ember Trials",
                    world = WorldType.FIRE,
                    title = "First Choice",
                    summary = "Run code only when a condition is true.",
                    concept = "if checks a condition. The indented lines below it run only when the condition is True.",
                    code = "age = 20\nif age >= 18:\n    print(\"adult\")",
                    output = "adult",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "Which word starts a condition?",
                            options = listOf("if", "when", "check"),
                            answerIndex = 0,
                            explain = "if is the keyword that opens a condition."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "if 5 > 3:\n    print('A')",
                            options = listOf("A", "Nothing", "An error"),
                            answerIndex = 0,
                            explain = "5 is greater than 3, so the indented line runs."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "if 2 > 9:\n    print('yes')",
                            options = listOf("yes", "Nothing", "An error"),
                            answerIndex = 1,
                            explain = "The condition is False, so the line is skipped."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print adult when age is at least 18",
                        starter = "age = 20\n\n",
                        expected = "adult",
                        hint = "if age >= 18: then an indented print('adult')."
                    )
                ),
                Lesson(
                    id = "ember-2",
                    chapterId = "ember",
                    chapterNumber = 2,
                    chapterTitle = "Ember Trials",
                    world = WorldType.FIRE,
                    title = "The Other Path",
                    summary = "Use else to handle everything the if missed.",
                    concept = "else runs when the if condition is False. elif checks one more condition before that.",
                    code = "score = 40\nif score >= 50:\n    print(\"pass\")\nelse:\n    print(\"retry\")",
                    output = "retry",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "if 3 > 5:\n    print('A')\nelse:\n    print('B')",
                            options = listOf("A", "B", "Nothing"),
                            answerIndex = 1,
                            explain = "3 is not greater than 5, so else runs."
                        ),
                        LessonQuestion(
                            prompt = "Which symbol compares two values for equality?",
                            options = listOf("=", "==", "=>"),
                            answerIndex = 1,
                            explain = "== asks a question, = stores a value."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "x = 10\nif x < 5:\n    print('low')\nelif x < 20:\n    print('mid')\nelse:\n    print('high')",
                            options = listOf("low", "mid", "high"),
                            answerIndex = 1,
                            explain = "10 is not below 5, but it is below 20, so elif runs."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print pass if score is 50 or more, otherwise print retry",
                        starter = "score = 40\n\n",
                        expected = "retry",
                        hint = "if score >= 50: print('pass') — then else: print('retry')."
                    )
                ),
                Lesson(
                    id = "ember-3",
                    chapterId = "ember",
                    chapterNumber = 2,
                    chapterTitle = "Ember Trials",
                    world = WorldType.FIRE,
                    title = "Two Flames",
                    summary = "Combine conditions with and, or and not.",
                    concept = "and needs both sides true, or needs one, not flips the value.",
                    code = "print(True and False)",
                    output = "False",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "print(True and False)",
                            options = listOf("True", "False", "An error"),
                            answerIndex = 1,
                            explain = "and needs both sides to be true."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "print(True or False)",
                            options = listOf("True", "False", "An error"),
                            answerIndex = 0,
                            explain = "or only needs one side to be true."
                        ),
                        LessonQuestion(
                            prompt = "Which keyword reverses a condition?",
                            options = listOf("not", "no", "non"),
                            answerIndex = 0,
                            explain = "not True becomes False."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print True when both a and b are greater than 1",
                        starter = "a = 3\nb = 4\n\n",
                        expected = "True",
                        hint = "print(a > 1 and b > 1)"
                    )
                )
            )
        ),
        Chapter(
            id = "frost",
            number = 3,
            title = "Frost Loops",
            world = WorldType.ICE,
            tagline = "Repeat without repeating yourself.",
            lessons = listOf(
                Lesson(
                    id = "frost-1",
                    chapterId = "frost",
                    chapterNumber = 3,
                    chapterTitle = "Frost Loops",
                    world = WorldType.ICE,
                    title = "Frozen Repetition",
                    summary = "Loop over a range of numbers with for.",
                    concept = "for i in range(n): repeats the indented block n times, counting from 0.",
                    code = "for i in range(3):\n    print(\"Hi\")",
                    output = "Hi\nHi\nHi",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "How many times is Hi printed?",
                            code = "for i in range(3):\n    print('Hi')",
                            options = listOf("2", "3", "4"),
                            answerIndex = 1,
                            explain = "range(3) gives three turns of the loop."
                        ),
                        LessonQuestion(
                            prompt = "Complete the loop.",
                            code = "___ i in range(5):\n    print(i)",
                            options = listOf("for", "loop", "each"),
                            answerIndex = 0,
                            explain = "Loops start with for."
                        ),
                        LessonQuestion(
                            prompt = "Which line must be indented?",
                            code = "for i in range(2):\nprint('Go')",
                            options = listOf("The print line", "The for line", "Neither"),
                            answerIndex = 0,
                            explain = "The body of a loop is indented under it."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print the numbers 0, 1 and 2 — each on its own line",
                        starter = "# Use a for loop\n",
                        expected = "0\n1\n2",
                        hint = "for i in range(3): print(i)"
                    )
                ),
                Lesson(
                    id = "frost-2",
                    chapterId = "frost",
                    chapterNumber = 3,
                    chapterTitle = "Frost Loops",
                    world = WorldType.ICE,
                    title = "Counting Ice",
                    summary = "Control where a range starts and stops.",
                    concept = "range(start, stop) counts from start up to — but not including — stop.",
                    code = "for i in range(1, 4):\n    print(i)",
                    output = "1\n2\n3",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "for i in range(3):\n    print(i)",
                            options = listOf("0 1 2", "1 2 3", "0 1 2 3"),
                            answerIndex = 0,
                            explain = "range(3) starts at 0 and stops before 3."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "for i in range(2, 5):\n    print(i)",
                            options = listOf("2 3 4", "2 3 4 5", "3 4 5"),
                            answerIndex = 0,
                            explain = "The stop value itself is never included."
                        ),
                        LessonQuestion(
                            prompt = "What is the first value of range(4)?",
                            options = listOf("0", "1", "4"),
                            answerIndex = 0,
                            explain = "Counting always begins at 0."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print the numbers 1 to 3, each on its own line",
                        starter = "# range(start, stop)\n",
                        expected = "1\n2\n3",
                        hint = "for i in range(1, 4): print(i)"
                    )
                ),
                Lesson(
                    id = "frost-3",
                    chapterId = "frost",
                    chapterNumber = 3,
                    chapterTitle = "Frost Loops",
                    world = WorldType.ICE,
                    title = "The Endless Winter",
                    summary = "Repeat while a condition stays true.",
                    concept = "while repeats as long as its condition is True — change the variable inside, or it never stops.",
                    code = "n = 3\nwhile n > 0:\n    print(n)\n    n = n - 1",
                    output = "3\n2\n1",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is the value of n at the end?",
                            code = "n = 0\nwhile n < 3:\n    n = n + 1\nprint(n)",
                            options = listOf("2", "3", "4"),
                            answerIndex = 1,
                            explain = "The loop stops the moment n reaches 3."
                        ),
                        LessonQuestion(
                            prompt = "What happens here?",
                            code = "n = 1\nwhile n > 0:\n    print(n)",
                            options = listOf("It prints once", "It loops forever", "It prints nothing"),
                            answerIndex = 1,
                            explain = "n never changes, so the condition never becomes False."
                        ),
                        LessonQuestion(
                            prompt = "Which order is correct?",
                            options = listOf("set n, check the condition, change n", "change n, set n, check", "check, stop, set"),
                            answerIndex = 0,
                            explain = "Create the value, test it, then update it inside the loop."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Count down from 3 to 1 with a while loop",
                        starter = "n = 3\n\n",
                        expected = "3\n2\n1",
                        hint = "while n > 0: print(n) then n = n - 1 inside the loop."
                    )
                )
            )
        ),
        Chapter(
            id = "nature",
            number = 4,
            title = "Verdant Lists",
            world = WorldType.NATURE,
            tagline = "Grow collections of data.",
            lessons = listOf(
                Lesson(
                    id = "nature-1",
                    chapterId = "nature",
                    chapterNumber = 4,
                    chapterTitle = "Verdant Lists",
                    world = WorldType.NATURE,
                    title = "Seeds of Data",
                    summary = "Keep many values in one list.",
                    concept = "A list holds values in order inside square brackets: [1, 2, 3].",
                    code = "fruits = [\"apple\", \"kiwi\"]\nprint(len(fruits))",
                    output = "2",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "Which brackets create a list?",
                            options = listOf("[ ]", "( )", "{ }"),
                            answerIndex = 0,
                            explain = "Lists use square brackets."
                        ),
                        LessonQuestion(
                            prompt = "How many items are in a?",
                            code = "a = [4, 5, 6]",
                            options = listOf("2", "3", "4"),
                            answerIndex = 1,
                            explain = "Three items, counted by len(a)."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "print(len([7, 8]))",
                            options = listOf("2", "7", "8"),
                            answerIndex = 0,
                            explain = "len() returns how many items the list holds."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Create a list named nums with 1 and 2, then print how many items it has",
                        starter = "# Build the list, then print its length\n",
                        expected = "2",
                        hint = "nums = [1, 2] then print(len(nums))."
                    )
                ),
                Lesson(
                    id = "nature-2",
                    chapterId = "nature",
                    chapterNumber = 4,
                    chapterTitle = "Verdant Lists",
                    world = WorldType.NATURE,
                    title = "Pick a Petal",
                    summary = "Read a single item by its index.",
                    concept = "Positions in a list start at 0, so a[0] is the first item.",
                    code = "a = [\"x\", \"y\", \"z\"]\nprint(a[1])",
                    output = "y",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "a = ['x', 'y', 'z']\nprint(a[1])",
                            options = listOf("x", "y", "z"),
                            answerIndex = 1,
                            explain = "Index 1 is the second item."
                        ),
                        LessonQuestion(
                            prompt = "Which index is the first item?",
                            options = listOf("0", "1", "-1"),
                            answerIndex = 0,
                            explain = "Counting starts at zero."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "a = [10, 20, 30]\nprint(a[2])",
                            options = listOf("30", "20", "10"),
                            answerIndex = 0,
                            explain = "Index 2 is the third item."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Print the second item of the list",
                        starter = "items = [10, 20, 30]\n\n",
                        expected = "20",
                        hint = "The second item sits at index 1."
                    )
                ),
                Lesson(
                    id = "nature-3",
                    chapterId = "nature",
                    chapterNumber = 4,
                    chapterTitle = "Verdant Lists",
                    world = WorldType.NATURE,
                    title = "Growing the Garden",
                    summary = "Add items and measure the list.",
                    concept = "append() adds an item to the end, len() tells you how many there are.",
                    code = "a = [1]\na.append(2)\nprint(a)",
                    output = "[1, 2]",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "a = [1]\na.append(2)\nprint(len(a))",
                            options = listOf("2", "3", "1"),
                            answerIndex = 0,
                            explain = "After append the list holds two items."
                        ),
                        LessonQuestion(
                            prompt = "Which method adds an item to a list?",
                            options = listOf("append", "add", "push"),
                            answerIndex = 0,
                            explain = "Python lists grow with append."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "a = [1, 2]\na.append(3)\nprint(a)",
                            options = listOf("[1, 2, 3]", "[3, 1, 2]", "[1, 2]"),
                            answerIndex = 0,
                            explain = "append adds to the end of the list."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Add 2 to the list, then print the list",
                        starter = "a = [1]\n\n",
                        expected = "[1, 2]",
                        hint = "a.append(2) then print(a)."
                    )
                )
            )
        ),
        Chapter(
            id = "space",
            number = 5,
            title = "Cosmic Functions",
            world = WorldType.SPACE,
            tagline = "Build reusable spells of your own.",
            lessons = listOf(
                Lesson(
                    id = "space-1",
                    chapterId = "space",
                    chapterNumber = 5,
                    chapterTitle = "Cosmic Functions",
                    world = WorldType.SPACE,
                    title = "Summon a Spell",
                    summary = "Define your own command with def.",
                    concept = "def names a block of code. Calling its name runs the block.",
                    code = "def hi():\n    print(\"Hi\")\nhi()",
                    output = "Hi",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "Which keyword defines a function?",
                            options = listOf("def", "func", "fn"),
                            answerIndex = 0,
                            explain = "def starts a function definition."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def hi():\n    print('Hi')\nhi()",
                            options = listOf("Hi", "hi", "Nothing"),
                            answerIndex = 0,
                            explain = "The function only runs when it is called."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def hi():\n    print('Hi')",
                            options = listOf("Hi", "Nothing", "An error"),
                            answerIndex = 1,
                            explain = "Defining a function does not run it."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Define a function that prints Launch, then call it",
                        starter = "# Define it, then call it\n",
                        expected = "Launch",
                        hint = "def go(): print('Launch') — then go() on the next line."
                    )
                ),
                Lesson(
                    id = "space-2",
                    chapterId = "space",
                    chapterNumber = 5,
                    chapterTitle = "Cosmic Functions",
                    world = WorldType.SPACE,
                    title = "Pass the Power",
                    summary = "Give functions values with parameters.",
                    concept = "The names inside def's brackets are parameters — they receive whatever you pass in.",
                    code = "def hi(name):\n    print(\"Hi\", name)\nhi(\"Dan\")",
                    output = "Hi Dan",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def hi(name):\n    print('Hi', name)\nhi('Dan')",
                            options = listOf("Hi Dan", "Hi name", "An error"),
                            answerIndex = 0,
                            explain = "name receives Dan."
                        ),
                        LessonQuestion(
                            prompt = "What are the values inside def's brackets called?",
                            options = listOf("Parameters", "Loops", "Indexes"),
                            answerIndex = 0,
                            explain = "They are parameters."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def double(x):\n    print(x * 2)\ndouble(5)",
                            options = listOf("10", "5", "25"),
                            answerIndex = 0,
                            explain = "5 is passed in and doubled."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Make a function that prints a greeting for the name it receives, then call it with Cody",
                        starter = "def greet(name):\n    # print the greeting\n\n",
                        expected = "Hello Cody",
                        hint = "print('Hello', name) then greet('Cody')."
                    )
                ),
                Lesson(
                    id = "space-3",
                    chapterId = "space",
                    chapterNumber = 5,
                    chapterTitle = "Cosmic Functions",
                    world = WorldType.SPACE,
                    title = "The Return Signal",
                    summary = "Send a value back with return.",
                    concept = "return hands a value back to whoever called the function, so you can store or print it.",
                    code = "def add(a, b):\n    return a + b\nprint(add(3, 4))",
                    output = "7",
                    questions = listOf(
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def add(a, b):\n    return a + b\nprint(add(2, 3))",
                            options = listOf("5", "6", "None"),
                            answerIndex = 0,
                            explain = "The function returns 2 + 3."
                        ),
                        LessonQuestion(
                            prompt = "What does return do?",
                            options = listOf("Sends a value back", "Prints it", "Deletes it"),
                            answerIndex = 0,
                            explain = "return hands the value back to the caller."
                        ),
                        LessonQuestion(
                            prompt = "What is printed?",
                            code = "def square(x):\n    return x * x\nprint(square(4))",
                            options = listOf("16", "8", "4"),
                            answerIndex = 0,
                            explain = "4 * 4 = 16."
                        )
                    ),
                    challenge = CodeChallenge(
                        task = "Write a function that returns the sum of two numbers, then print add(3, 4)",
                        starter = "def add(a, b):\n    # return the sum\n\n",
                        expected = "7",
                        hint = "return a + b inside the function, then print(add(3, 4))."
                    )
                )
            )
        )
    )

    val LESSONS: List<Lesson> = CHAPTERS.flatMap { it.lessons }
    val TOTAL_LESSONS: Int = LESSONS.size
    private val LESSON_MAP: Map<String, Lesson> = LESSONS.associateBy { it.id }

    fun lessonById(id: String): Lesson? = LESSON_MAP[id]

    fun nextLessonFor(completed: List<String>): Lesson? {
        val done = completed.toSet()
        return LESSONS.firstOrNull { it.id !in done }
    }

    fun chapterProgress(completed: List<String>): List<ChapterProgress> {
        val done = completed.toSet()
        return CHAPTERS.map { chapter ->
            val finished = chapter.lessons.count { it.id in done }
            ChapterProgress(
                chapter = chapter,
                finished = finished,
                total = chapter.lessons.size,
                complete = finished == chapter.lessons.size
            )
        }
    }
}
