# 3. Code review

**Time limit:** 40 minutes. A good split is 25 to read and write comments, and 15 to discuss them.

**What's being assessed**

- Finding the problems that matter, not only the ones that are easy to see.
- Checking what the description says against what the code does.
- Saying how serious each comment is, and what has to change before the merge.
- Knowing when unusual code is fine.
- Writing comments a teammate can use, and wants to read.

## The prompt

A teammate has opened this pull request and asked you for a review. They're an Android developer who joined the team last year. The app is this repo.

Read the pull request, write your comments, and finish with a decision: **approve**, **comment** or **request changes**. Then explain your most important comments to the interviewer as if they were the author.

Review only what the pull request adds. The rest of the app has plenty of problems of its own, and they're not the author's.

> **Add notes to calculations**
>
> People have been asking for a way to remember what a sum was for. This adds a Notes screen: every calculation from the history, with a text field under it.
>
> - Notes are saved in `files/notes.json`. The app saves 2 seconds after the last key press, so we don't write the file for every letter.
> - If the user leaves the screen sooner than that, `onCleared` saves right away, so an edit never gets lost.
> - All file access is off the main thread.
> - The same calculation always has the same note. If you do `120+50` again next week, your note is still there. That's on purpose, product agreed.
> - The list has stable keys, so it stays fast and keeps the focus when it changes.
>
> There's no button for it yet. The next pull request adds one to the History screen and opens Notes as a new destination in the `NavHost` there, so this one stays small.
>
> **Testing:** I used it on my phone for a while with three calculations: typed notes, closed the app, opened it again, and everything was there. I also added unit tests for saving and loading, and they pass.
>
> It's all in new files, so it can't break anything. Would be great to merge it today 🙂

The change is in [`03-code-review.patch`](03-code-review.patch): two new files, about 170 lines. Read it as it is, or apply it to your throwaway branch to run it:

```bash
git apply interviews/03-code-review.patch
```

On a branch without this folder, use `git show main:interviews/03-code-review.patch | git apply`. To remove it again, run the same command with `git apply -R`.

It should apply and build on `main`. If you've changed the app a lot and it doesn't, start your branch from the original code, as the [README](README.md) explains. Several of the app's own unit tests fail on purpose, so run only the new ones: `./gradlew testDebugUnitTest --tests "*NotesStoreTest*"`.

<details><summary>Interviewer notes (open after the interview)</summary>

**How to run it.** Play the author: friendly, confident, in a hurry to merge. Push back once on each blocker ("but it works on my phone"). Give in when the candidate explains what a user would see.

**What to watch for**

- Do they start with the blockers, or with names and strings?
- Do they check the claims in the description? Three of them are wrong: "an edit never gets lost", "all file access is off the main thread", and "they pass" as proof of anything.
- Do they say "this is wrong", or "this loses the last note if I type and press Back"?

**If they get stuck** (each nudge costs a little)

1. "The author says an edit never gets lost. Do you agree?"
2. "The author tested with three calculations. What would you test?"
3. "What would you have to break to make these tests fail?"

</details>

<details><summary>Answer key (open after the interview)</summary>

**Decision: request changes.** Two blockers and one problem that can delete all of a user's notes.

| | Where | Severity |
|---|---|---|
| 1 | `NotesViewModel.onCleared` | Blocker |
| 2 | `items(…, key = { it })` in `NotesScreen` | Blocker |
| 3 | `catch` in `NotesStore.load` | High |
| 4 | `NotesStore.load` runs on the main thread | Medium |
| 5 | `notesAreStillThereAfterARestart` | Medium |
| 6 | No `modifier` parameters, hard-coded strings | Nit |
| A | `_state.value = current.copy(…)` without `update` | Fine as it is |
| B | `LocalContext` used to create the ViewModel | Fine as it is |

**1. The save in `onCleared` never runs. (Blocker)**
The ViewModel's `viewModelScope` is cancelled **before** `onCleared` is called. A `launch` on a cancelled scope does nothing: no error and no log. The 2-second save is in the same scope, so it's cancelled too. The next pull request opens Notes as a `NavHost` destination. Its ViewModel is cleared when the user presses Back, so typing a note and pressing Back within 2 seconds loses the last edit.
Fix: do the save in a scope that lives longer than the screen, for example an application scope injected into the repository. Also save when the screen stops, because Android can kill the process without ever calling `onCleared`.

**2. Two equal calculations crash the screen. (Blocker)**
The key is the text of the calculation, and history can hold `2+2 = 4` twice. As soon as both rows are on or near the screen: `IllegalArgumentException: Key "2+2 = 4" was already used`. The author's own sentence, "if you do `120+50` again", describes the crash. Same lesson as #111.
Fix: calculations with the same text share a note, so show each one once with `distinct()`. If both rows should stay, history entries need a real ID.

**3. If the file can't be read, all notes are deleted. (High)**
`catch (e: Exception)` treats every problem like "no file yet". If the file is damaged, `load()` returns an empty map. The user sees no notes and types one, and the next save replaces the whole file with that single note. A damaged file is realistic, because `writeText` empties the file first and then writes. If the process dies in between, the file is empty or cut off.
Fix: return "no notes" only if the file doesn't exist. For other errors, tell the user and don't overwrite the file. Write with `AtomicFile`, or use Room or DataStore, which handle this for you.

**4. `load()` reads the file on the main thread. (Medium)**
`suspend` doesn't move work to another thread. `viewModelScope` uses the main thread, and `load()` never leaves it. StrictMode logs a `DiskReadViolation` when the screen opens. `save()` does it right, with `withContext(Dispatchers.IO)`.
Mention this too: the obvious fix brings a new bug. Once `load()` really suspends, the user can type before it finishes. `init` then replaces what they typed with the notes from the file, and the pending save writes only the new note over all the old ones. So don't accept edits until the notes are loaded, or merge the two maps and save the current state instead of an old copy.

**5. The second test can't fail. (Medium)**
It starts a coroutine in its own `CoroutineScope` and returns. JUnit doesn't wait, and an exception in that coroutine never reaches the test. Make `save` do nothing, and the test still passes. The stack trace may show up in the output, and it can even make another test in the same run fail.
Fix: use `runTest`, as the first test does, and call `save` and `load` directly in it. And nothing tests the ViewModel, where both the delay and the lost edit are.

**6. Style. (Nit)**
`NotesScreen` and `NoteRow` have no `modifier: Modifier = Modifier` parameter, and the texts aren't in `strings.xml`. Say it once, mark it as a nit, and don't block the merge for it.

**A. `_state.value = current.copy(…)` looks like a lost update, but it's fine.**
Everything that changes `_state` runs on the main thread, and there is no suspension point between reading and writing. Nothing can come in between. `update { }` would be a good habit, but it's a suggestion, not a bug. (Compare #87, where there is a `delay` in the middle.)

**B. `LocalContext` in the `viewModel { }` block looks like a leaked Activity, but it isn't.**
The context is only used to get `filesDir`. The ViewModel keeps a `NotesStore`, and that keeps a `File`, which is just a path. Nothing holds on to the Activity after a rotation.

**Other fair comments.** Splitting the file into store, ViewModel and UI. Reading `HistoryManager` directly instead of getting the list from outside, which makes the ViewModel hard to test. A `StateFlow` behind a text field can cause cursor problems if updates ever become asynchronous.

**A comment the author can use:** "Blocking: I think the last edit can get lost. `viewModelScope` is already cancelled when `onCleared` runs, so this `launch` never starts. To see it: type a note, press Back within 2 seconds, open Notes again. Could the store save in an application scope instead? Happy to pair on it."

</details>

<details><summary>Follow-up questions (open after the interview)</summary>

- The author says: "`onCleared` is where you clean up, so why isn't it a good place to save?" What do you answer?
- What is `withContext(NonCancellable)` for? Would it help in `onCleared`?
- When is a crash because of a duplicate key better than hiding the duplicate?
- Would you ask for Room here? What if the release is tomorrow?
- The author fixes the blockers, and asks to do the test in a later pull request. Do you agree?
- You found ten things. How many comments do you write?
- Which of these problems could a lint rule or a CI check have found?

</details>

## Scoring

<details><summary>Rubric (open after the interview)</summary>

| | Weak | Good | Strong |
|---|---|---|---|
| Finding problems | Mostly style | One blocker, and two of 3, 4 and 5 | Both blockers, 3, and most of the rest |
| Checking claims | Believes the description | Doubts one claim and checks the code | Checks each claim, and proves at least one wrong by running it |
| Severity | Every comment looks the same | Separates blockers from nits | Also says what can wait, and why |
| False alarms | Asks to change A or B as if they were bugs | Isn't sure, and asks | Explains why they're fine |
| Tone | Orders, or "why didn't you just…" | Clear and polite | Says what a user would see, offers a way to fix it, and mentions something good |

</details>
