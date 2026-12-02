/**
 * The Python curriculum: 5 chapters, 15 lessons, each set inside its own world.
 * Every lesson mixes quick checks with a hands-on code challenge so players arrive
 * with any level of experience and still finish with something that runs.
 */
export const CHAPTERS = [
  {
    id: "spark",
    number: 1,
    title: "Spark Awakening",
    world: "electric",
    tagline: "Wake the machine. Learn to make it speak.",
    lessons: [
      {
        id: "spark-1",
        title: "Hello, Cody",
        summary: "Make Python talk with print().",
        concept: "print() sends whatever is inside its brackets to the screen.",
        code: 'print("Hello, Cody")',
        output: "Hello, Cody",
        questions: [
          {
            prompt: "Which line prints Hello?",
            options: ["print('Hello')", "echo Hello", "say('Hello')"],
            answer: 0,
            explain: "print() is the command that writes text to the screen.",
          },
          {
            prompt: "Complete the code so it prints Hi.",
            code: "___('Hi')",
            options: ["print", "show", "write"],
            answer: 0,
            explain: "Every output starts with print.",
          },
          {
            prompt: "What appears on screen?",
            code: 'print("Code Quest")',
            options: ["Code Quest", "\"Code Quest\"", "Nothing"],
            answer: 0,
            explain: "The quotes are part of the code, not part of the text.",
          },
        ],
        challenge: {
          task: "Print the words Hello, Cody",
          starter: '# Type your code below\n',
          expected: "Hello, Cody",
          hint: 'Use print("Hello, Cody") — the comma is part of the text.',
        },
      },
      {
        id: "spark-2",
        title: "Memory Cores",
        summary: "Store values in variables and read them back.",
        concept: "A variable is a named box. The = sign puts a value inside it.",
        code: 'hero = "Cody"\nprint(hero)',
        output: "Cody",
        questions: [
          {
            prompt: "What is printed?",
            code: "x = 5\nprint(x)",
            options: ["x", "5", "An error"],
            answer: 1,
            explain: "x holds 5, so print(x) shows 5.",
          },
          {
            prompt: "Which line creates a variable called age with the value 12?",
            options: ["age = 12", "12 = age", "age == 12"],
            answer: 0,
            explain: "One = stores a value. Two == compares values.",
          },
          {
            prompt: "What is printed?",
            code: 'name = "Ada"\nname = "Grace"\nprint(name)',
            options: ["Ada", "Grace", "Ada Grace"],
            answer: 1,
            explain: "The second assignment replaces the first value.",
          },
        ],
        challenge: {
          task: "Create a variable named score with the value 42, then print it",
          starter: "# Create the variable, then print it\n",
          expected: "42",
          hint: "Two lines: score = 42 and then print(score).",
        },
      },
      {
        id: "spark-3",
        title: "Power Math",
        summary: "Add, subtract, multiply and divide inside Python.",
        concept: "Python is a calculator: + add, - subtract, * multiply, / divide. Multiplication happens before addition.",
        code: "print(2 + 3 * 4)",
        output: "14",
        questions: [
          {
            prompt: "What is printed?",
            code: "print(2 + 3 * 4)",
            options: ["14", "20", "9"],
            answer: 0,
            explain: "3 * 4 = 12 first, then 2 + 12 = 14.",
          },
          {
            prompt: "Which symbol multiplies?",
            options: ["x", "*", "%"],
            answer: 1,
            explain: "In code, multiplication is written with *.",
          },
          {
            prompt: "What is printed?",
            code: "a = 6\nb = 7\nprint(a * b)",
            options: ["13", "42", "67"],
            answer: 1,
            explain: "6 * 7 = 42.",
          },
        ],
        challenge: {
          task: "Print the result of 7 multiplied by 6",
          starter: "# Print the calculation\n",
          expected: "42",
          hint: "print(7 * 6)",
        },
      },
    ],
  },
  {
    id: "ember",
    number: 2,
    title: "Ember Trials",
    world: "fire",
    tagline: "Teach your code to make decisions.",
    lessons: [
      {
        id: "ember-1",
        title: "First Choice",
        summary: "Run code only when a condition is true.",
        concept: "if checks a condition. The indented lines below it run only when the condition is True.",
        code: "age = 20\nif age >= 18:\n    print(\"adult\")",
        output: "adult",
        questions: [
          {
            prompt: "Which word starts a condition?",
            options: ["if", "when", "check"],
            answer: 0,
            explain: "if is the keyword that opens a condition.",
          },
          {
            prompt: "What is printed?",
            code: "if 5 > 3:\n    print('A')",
            options: ["A", "Nothing", "An error"],
            answer: 0,
            explain: "5 is greater than 3, so the indented line runs.",
          },
          {
            prompt: "What is printed?",
            code: "if 2 > 9:\n    print('yes')",
            options: ["yes", "Nothing", "An error"],
            answer: 1,
            explain: "The condition is False, so the line is skipped.",
          },
        ],
        challenge: {
          task: "Print adult when age is at least 18",
          starter: 'age = 20\n\n',
          expected: "adult",
          hint: "if age >= 18: then an indented print('adult').",
        },
      },
      {
        id: "ember-2",
        title: "The Other Path",
        summary: "Use else to handle everything the if missed.",
        concept: "else runs when the if condition is False. elif checks one more condition before that.",
        code: "score = 40\nif score >= 50:\n    print(\"pass\")\nelse:\n    print(\"retry\")",
        output: "retry",
        questions: [
          {
            prompt: "What is printed?",
            code: "if 3 > 5:\n    print('A')\nelse:\n    print('B')",
            options: ["A", "B", "Nothing"],
            answer: 1,
            explain: "3 is not greater than 5, so else runs.",
          },
          {
            prompt: "Which symbol compares two values for equality?",
            options: ["=", "==", "=>"],
            answer: 1,
            explain: "== asks a question, = stores a value.",
          },
          {
            prompt: "What is printed?",
            code: "x = 10\nif x < 5:\n    print('low')\nelif x < 20:\n    print('mid')\nelse:\n    print('high')",
            options: ["low", "mid", "high"],
            answer: 1,
            explain: "10 is not below 5, but it is below 20, so elif runs.",
          },
        ],
        challenge: {
          task: "Print pass if score is 50 or more, otherwise print retry",
          starter: "score = 40\n\n",
          expected: "retry",
          hint: "if score >= 50: print('pass') — then else: print('retry').",
        },
      },
      {
        id: "ember-3",
        title: "Two Flames",
        summary: "Combine conditions with and, or and not.",
        concept: "and needs both sides true, or needs one, not flips the value.",
        code: "print(True and False)",
        output: "False",
        questions: [
          {
            prompt: "What is printed?",
            code: "print(True and False)",
            options: ["True", "False", "An error"],
            answer: 1,
            explain: "and needs both sides to be true.",
          },
          {
            prompt: "What is printed?",
            code: "print(True or False)",
            options: ["True", "False", "An error"],
            answer: 0,
            explain: "or only needs one side to be true.",
          },
          {
            prompt: "Which keyword reverses a condition?",
            options: ["not", "no", "non"],
            answer: 0,
            explain: "not True becomes False.",
          },
        ],
        challenge: {
          task: "Print True when both a and b are greater than 1",
          starter: "a = 3\nb = 4\n\n",
          expected: "True",
          hint: "print(a > 1 and b > 1)",
        },
      },
    ],
  },
  {
    id: "frost",
    number: 3,
    title: "Frost Loops",
    world: "ice",
    tagline: "Repeat without repeating yourself.",
    lessons: [
      {
        id: "frost-1",
        title: "Frozen Repetition",
        summary: "Loop over a range of numbers with for.",
        concept: "for i in range(n): repeats the indented block n times, counting from 0.",
        code: 'for i in range(3):\n    print("Hi")',
        output: "Hi\nHi\nHi",
        questions: [
          {
            prompt: "How many times is Hi printed?",
            code: "for i in range(3):\n    print('Hi')",
            options: ["2", "3", "4"],
            answer: 1,
            explain: "range(3) gives three turns of the loop.",
          },
          {
            prompt: "Complete the loop.",
            code: "___ i in range(5):\n    print(i)",
            options: ["for", "loop", "each"],
            answer: 0,
            explain: "Loops start with for.",
          },
          {
            prompt: "Which line must be indented?",
            code: "for i in range(2):\nprint('Go')",
            options: ["The print line", "The for line", "Neither"],
            answer: 0,
            explain: "The body of a loop is indented under it.",
          },
        ],
        challenge: {
          task: "Print the numbers 0, 1 and 2 — each on its own line",
          starter: "# Use a for loop\n",
          expected: "0\n1\n2",
          hint: "for i in range(3): print(i)",
        },
      },
      {
        id: "frost-2",
        title: "Counting Ice",
        summary: "Control where a range starts and stops.",
        concept: "range(start, stop) counts from start up to — but not including — stop.",
        code: "for i in range(1, 4):\n    print(i)",
        output: "1\n2\n3",
        questions: [
          {
            prompt: "What is printed?",
            code: "for i in range(3):\n    print(i)",
            options: ["0 1 2", "1 2 3", "0 1 2 3"],
            answer: 0,
            explain: "range(3) starts at 0 and stops before 3.",
          },
          {
            prompt: "What is printed?",
            code: "for i in range(2, 5):\n    print(i)",
            options: ["2 3 4", "2 3 4 5", "3 4 5"],
            answer: 0,
            explain: "The stop value itself is never included.",
          },
          {
            prompt: "What is the first value of range(4)?",
            options: ["0", "1", "4"],
            answer: 0,
            explain: "Counting always begins at 0.",
          },
        ],
        challenge: {
          task: "Print the numbers 1 to 3, each on its own line",
          starter: "# range(start, stop)\n",
          expected: "1\n2\n3",
          hint: "for i in range(1, 4): print(i)",
        },
      },
      {
        id: "frost-3",
        title: "The Endless Winter",
        summary: "Repeat while a condition stays true.",
        concept: "while repeats as long as its condition is True — change the variable inside, or it never stops.",
        code: "n = 3\nwhile n > 0:\n    print(n)\n    n = n - 1",
        output: "3\n2\n1",
        questions: [
          {
            prompt: "What is the value of n at the end?",
            code: "n = 0\nwhile n < 3:\n    n = n + 1\nprint(n)",
            options: ["2", "3", "4"],
            answer: 1,
            explain: "The loop stops the moment n reaches 3.",
          },
          {
            prompt: "What happens here?",
            code: "n = 1\nwhile n > 0:\n    print(n)",
            options: ["It prints once", "It loops forever", "It prints nothing"],
            answer: 1,
            explain: "n never changes, so the condition never becomes False.",
          },
          {
            prompt: "Which order is correct?",
            options: ["set n, check the condition, change n", "change n, set n, check", "check, stop, set"],
            answer: 0,
            explain: "Create the value, test it, then update it inside the loop.",
          },
        ],
        challenge: {
          task: "Count down from 3 to 1 with a while loop",
          starter: "n = 3\n\n",
          expected: "3\n2\n1",
          hint: "while n > 0: print(n) then n = n - 1 inside the loop.",
        },
      },
    ],
  },
  {
    id: "nature",
    number: 4,
    title: "Verdant Lists",
    world: "nature",
    tagline: "Grow collections of data.",
    lessons: [
      {
        id: "nature-1",
        title: "Seeds of Data",
        summary: "Keep many values in one list.",
        concept: "A list holds values in order inside square brackets: [1, 2, 3].",
        code: 'fruits = ["apple", "kiwi"]\nprint(len(fruits))',
        output: "2",
        questions: [
          {
            prompt: "Which brackets create a list?",
            options: ["[ ]", "( )", "{ }"],
            answer: 0,
            explain: "Lists use square brackets.",
          },
          {
            prompt: "How many items are in a?",
            code: "a = [4, 5, 6]",
            options: ["2", "3", "4"],
            answer: 1,
            explain: "Three items, counted by len(a).",
          },
          {
            prompt: "What is printed?",
            code: "print(len([7, 8]))",
            options: ["2", "7", "8"],
            answer: 0,
            explain: "len() returns how many items the list holds.",
          },
        ],
        challenge: {
          task: "Create a list named nums with 1 and 2, then print how many items it has",
          starter: "# Build the list, then print its length\n",
          expected: "2",
          hint: "nums = [1, 2] then print(len(nums)).",
        },
      },
      {
        id: "nature-2",
        title: "Pick a Petal",
        summary: "Read a single item by its index.",
        concept: "Positions in a list start at 0, so a[0] is the first item.",
        code: 'a = ["x", "y", "z"]\nprint(a[1])',
        output: "y",
        questions: [
          {
            prompt: "What is printed?",
            code: "a = ['x', 'y', 'z']\nprint(a[1])",
            options: ["x", "y", "z"],
            answer: 1,
            explain: "Index 1 is the second item.",
          },
          {
            prompt: "Which index is the first item?",
            options: ["0", "1", "-1"],
            answer: 0,
            explain: "Counting starts at zero.",
          },
          {
            prompt: "What is printed?",
            code: "a = [10, 20, 30]\nprint(a[2])",
            options: ["30", "20", "10"],
            answer: 0,
            explain: "Index 2 is the third item.",
          },
        ],
        challenge: {
          task: "Print the second item of the list",
          starter: "items = [10, 20, 30]\n\n",
          expected: "20",
          hint: "The second item sits at index 1.",
        },
      },
      {
        id: "nature-3",
        title: "Growing the Garden",
        summary: "Add items and measure the list.",
        concept: "append() adds an item to the end, len() tells you how many there are.",
        code: "a = [1]\na.append(2)\nprint(a)",
        output: "[1, 2]",
        questions: [
          {
            prompt: "What is printed?",
            code: "a = [1]\na.append(2)\nprint(len(a))",
            options: ["2", "3", "1"],
            answer: 0,
            explain: "After append the list holds two items.",
          },
          {
            prompt: "Which method adds an item to a list?",
            options: ["append", "add", "push"],
            answer: 0,
            explain: "Python lists grow with append.",
          },
          {
            prompt: "What is printed?",
            code: "a = [1, 2]\na.append(3)\nprint(a)",
            options: ["[1, 2, 3]", "[3, 1, 2]", "[1, 2]"],
            answer: 0,
            explain: "append adds to the end of the list.",
          },
        ],
        challenge: {
          task: "Add 2 to the list, then print the list",
          starter: "a = [1]\n\n",
          expected: "[1, 2]",
          hint: "a.append(2) then print(a).",
        },
      },
    ],
  },
  {
    id: "space",
    number: 5,
    title: "Cosmic Functions",
    world: "space",
    tagline: "Build reusable spells of your own.",
    lessons: [
      {
        id: "space-1",
        title: "Summon a Spell",
        summary: "Define your own command with def.",
        concept: "def names a block of code. Calling its name runs the block.",
        code: 'def hi():\n    print("Hi")\nhi()',
        output: "Hi",
        questions: [
          {
            prompt: "Which keyword defines a function?",
            options: ["def", "func", "fn"],
            answer: 0,
            explain: "def starts a function definition.",
          },
          {
            prompt: "What is printed?",
            code: "def hi():\n    print('Hi')\nhi()",
            options: ["Hi", "hi", "Nothing"],
            answer: 0,
            explain: "The function only runs when it is called.",
          },
          {
            prompt: "What is printed?",
            code: "def hi():\n    print('Hi')",
            options: ["Hi", "Nothing", "An error"],
            answer: 1,
            explain: "Defining a function does not run it.",
          },
        ],
        challenge: {
          task: "Define a function that prints Launch, then call it",
          starter: "# Define it, then call it\n",
          expected: "Launch",
          hint: "def go(): print('Launch') — then go() on the next line.",
        },
      },
      {
        id: "space-2",
        title: "Pass the Power",
        summary: "Give functions values with parameters.",
        concept: "The names inside def's brackets are parameters — they receive whatever you pass in.",
        code: 'def hi(name):\n    print("Hi", name)\nhi("Dan")',
        output: "Hi Dan",
        questions: [
          {
            prompt: "What is printed?",
            code: "def hi(name):\n    print('Hi', name)\nhi('Dan')",
            options: ["Hi Dan", "Hi name", "An error"],
            answer: 0,
            explain: "name receives Dan.",
          },
          {
            prompt: "What are the values inside def's brackets called?",
            options: ["Parameters", "Loops", "Indexes"],
            answer: 0,
            explain: "They are parameters.",
          },
          {
            prompt: "What is printed?",
            code: "def double(x):\n    print(x * 2)\ndouble(5)",
            options: ["10", "5", "25"],
            answer: 0,
            explain: "5 is passed in and doubled.",
          },
        ],
        challenge: {
          task: "Make a function that prints a greeting for the name it receives, then call it with Cody",
          starter: "def greet(name):\n    # print the greeting\n\n",
          expected: "Hello Cody",
          hint: "print('Hello', name) then greet('Cody').",
        },
      },
      {
        id: "space-3",
        title: "The Return Signal",
        summary: "Send a value back with return.",
        concept: "return hands a value back to whoever called the function, so you can store or print it.",
        code: "def add(a, b):\n    return a + b\nprint(add(3, 4))",
        output: "7",
        questions: [
          {
            prompt: "What is printed?",
            code: "def add(a, b):\n    return a + b\nprint(add(2, 3))",
            options: ["5", "6", "None"],
            answer: 0,
            explain: "The function returns 2 + 3.",
          },
          {
            prompt: "What does return do?",
            options: ["Sends a value back", "Prints it", "Deletes it"],
            answer: 0,
            explain: "return hands the value back to the caller.",
          },
          {
            prompt: "What is printed?",
            code: "def square(x):\n    return x * x\nprint(square(4))",
            options: ["16", "8", "4"],
            answer: 0,
            explain: "4 * 4 = 16.",
          },
        ],
        challenge: {
          task: "Write a function that returns the sum of two numbers, then print add(3, 4)",
          starter: "def add(a, b):\n    # return the sum\n\n",
          expected: "7",
          hint: "return a + b inside the function, then print(add(3, 4)).",
        },
      },
    ],
  },
];

export const LESSONS = CHAPTERS.flatMap((chapter) =>
  chapter.lessons.map((lesson) => ({ ...lesson, chapterId: chapter.id, chapterNumber: chapter.number, world: chapter.world, chapterTitle: chapter.title }))
);

export const LESSON_MAP = Object.fromEntries(LESSONS.map((l) => [l.id, l]));

export function lessonById(id) {
  return LESSON_MAP[id] || null;
}

export function nextLessonFor(completed = []) {
  const done = new Set(completed);
  return LESSONS.find((l) => !done.has(l.id)) || null;
}

export function chapterProgress(completed = []) {
  const done = new Set(completed);
  return CHAPTERS.map((chapter) => {
    const finished = chapter.lessons.filter((l) => done.has(l.id)).length;
    return { ...chapter, finished, total: chapter.lessons.length, complete: finished === chapter.lessons.length };
  });
}

export const TOTAL_LESSONS = LESSONS.length;