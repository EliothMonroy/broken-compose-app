# 4. Build a feature

**Time limit:** 60 minutes. A good split is 10 for questions and a plan, 35 for building and testing, 10 for a change you'll get on the way, and 5 to explain.

**What's being assessed**

- Finding out what is really wanted before you build it.
- Choosing a small version that works, and saying what you leave out.
- Adding clean code to a messy app without rewriting the app.
- State, saving data, and tests.
- Reacting to a change in the requirements.

## The prompt

> **Pin results**
>
> People tell us they lose track of a number while they keep calculating. They write it on paper and type it again later.
>
> Let them **pin** a result on the calculator and use it again later. It should still be there tomorrow. Keep it simple.

You work in this app, and your code should run at the end. The interviewer is also the product owner, so ask what you need to know. At least one unit test is expected.

Write your questions down **before** you open the next block. If you're alone, open it only for the questions you really asked.

<details><summary>What the product owner answers, if you ask</summary>

Open only the questions you really asked. If your question isn't here, the answer is "You decide. Tell me why."

<details><summary>Where do the pins go?</summary>

"On the calculator screen, where I can see them without opening anything. The exact place is up to you."

</details>
<details><summary>What exactly can be pinned?</summary>

"The number on the display. A half-typed sum like `5+3`, an error or an empty display can't be pinned. Then the button does nothing, or it's disabled. You choose."

</details>
<details><summary>How many pins can I have?</summary>

"Three. If I pin a fourth, the oldest one goes away."

</details>
<details><summary>What if I pin the same number twice?</summary>

"Nothing happens. I don't want to see it twice."

</details>
<details><summary>In which order?</summary>

"The newest first."

</details>
<details><summary>What happens when I tap a pin?</summary>

"The same as `MR`. After a result or on an empty display, the number is just there. In the middle of a sum, it's added to the end, so `5+` and a pin of `80` gives `5+80`."

</details>
<details><summary>How do I remove a pin?</summary>

"I need some way to do it. Leave it for last."

</details>
<details><summary>How long should pins stay?</summary>

"Until I remove them or they get pushed out. They're still there after I rotate the phone, close the app or restart it. Clear history doesn't touch them."

</details>
<details><summary>What about big numbers, like 1,250?</summary>

"You can show it any way you like. But if I pin 1,250, tap it and add 5, I expect 1,255."

</details>
</details>

**When about 35 minutes have passed**, or when your first version works, open the next block. Not before.

<details><summary>A change from the product owner</summary>

> Good news, this looks great. We gave your first version to 200 beta testers last week, and they love it. But they forget which number is which.
>
> **A pin can now have a name**, for example "Rent". The name is optional, and I can add it or change it later. If a pin has a name, show the name.
>
> Oh, and the testers must **not** lose the pins they already have when they get the update.

You have 10 minutes. It's fine to finish only a part, as long as you say which part you chose, and how you would do the rest.

</details>

<details><summary>Interviewer notes (open after the interview)</summary>

**How to run it.** Answer questions briefly, and don't offer details nobody asked for. If the candidate starts coding without any question, let them. When they show you the first version, pin an unfinished sum and ask if that's right. Give the change after 35 minutes, even if the first version isn't finished. Then ask what they would drop.

**What makes it harder than it looks in this app**

- **Text and numbers.** The display shows `1,250`, and the calculator reads that back as `1` (#21). If you save the display text and put it back, you get the wrong answer. Save a plain number, and format it only to show it.
- **State.** `CalculatorViewModel` is created with `remember` (#26), so anything in it is gone after a rotation. A small ViewModel of its own for pins, created with `viewModel()`, is a clean answer.
- **Saving.** Copying `HistoryManager` means copying its comma-separated string (#22). Using `appScope` means that one failed memory save stops the pins from being saved (#37).
- **Tests.** `MainActivity.prefs` doesn't exist in a JVM test (#53). A store behind a small interface, with a fake in the test, solves that. Adding a parameter to `CalculatorViewModel` breaks `CalculatorViewModelTest`, and then no unit test compiles.
- **Space.** On a common phone size there's room for one row of chips between the display and the keypad. On a small phone the `=` row gets pushed out, because the heights are fixed (#20). Noticing it is enough.

They don't need to fix those bugs. They need to not build on top of them, and to say why.

**If they get stuck** (each nudge costs a little)

1. "What would the smallest version look like that I could try?"
2. "Which part of this could you test without a phone?"
3. For the change: "What is saved on a tester's phone right now, exactly?"

</details>

<details><summary>What a good solution looks like (open after the interview)</summary>

One way to do it, not the only one:

- `data class Pin(val value: String)`, with the plain number, for example `1250`.
- `interface PinStore { fun load(): List<Pin>; fun save(pins: List<Pin>) }`, with one version on `SharedPreferences` that saves JSON. `kotlinx.serialization` is already in the project. `apply()` is fine for three short values.
- `PinsViewModel(store)` with a `StateFlow<List<Pin>>` and `pin(display)`, `remove(pin)`. The rules are here: numbers only, no `Infinity` or `NaN`, no duplicates, newest first, at most three.
- `PinsRow(pins, onPin, onUse, onRemove, modifier)` that takes state and lambdas.
- Tests with a fake store: a fourth pin pushes out the oldest, the same number twice, `5+3` and `Error` are ignored, `1,250` is saved as `1250`, and a second ViewModel with the same store still has the pins.

**The change.** The question behind it is: how do you read data that an older version saved?

- With JSON objects it's small: add `val name: String? = null`. The default value makes old data readable, because a missing field gets the default. Without the default, reading old pins throws `MissingFieldException`, the same as in #61.
- With a plain list of numbers, or a string with separators, you need code that recognises the old format, reads it, and saves the new one.
- Either way, write a test that starts from the **exact text** the first version saved. Copy it into the test as a string. Don't create it with the new code, or the test proves nothing.
- "Not a duplicate" now needs a decision: can 800 be pinned as "Rent" and as "Food"? Ask.
- A good part to finish in ten minutes is the new format and its test. The dialog for the name can wait, but losing a tester's data can't be undone.

</details>

<details><summary>Follow-up questions (open after the interview)</summary>

- What happens if somebody goes back from the new version to the old one? Can the old code read the new data?
- When would you use DataStore or Room for this, and why not today?
- What if we want 50 pins? What breaks first?
- How would TalkBack read a pin called "Rent"?
- Where would you add a UI test, and what would it check?
- "Reset app data" in Settings doesn't know about pins. Should it? Whose job is it to remember that?
- What did you leave out, and what would you tell the team about it?

</details>

## Scoring

<details><summary>Rubric (open after the interview)</summary>

| | Weak | Good | Strong |
|---|---|---|---|
| Questions | Builds straight away | Asks what can be pinned, how many, and what a tap does | Also asks about big numbers and Clear history, and says which answers change the design |
| Working version | Doesn't run, or pins are lost after a restart | Pin, use and restart all work | Also right for `1,250`, duplicates and unfinished sums |
| Code | Another global variable, logic in the composable | Own ViewModel, and saving kept apart from the UI | Small parts that are easy to test, and the rest of the app hardly changed |
| Tests | None, or only "it saves a value" | Tests the rules with a fake store | Also a test with the data the first version saved |
| The change | Breaks the old pins | Keeps the old pins | Keeps them, proves it with a test, and says clearly what isn't done yet |

</details>
