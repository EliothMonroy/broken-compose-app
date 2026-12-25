# Broken Calc — Bug Hunt

This calculator compiles and mostly works, but it's full of bugs and bad practices on purpose.
Use it to practise the kind of debugging and refactoring you'd get in an Android live-coding interview.
For timed practice with vague bug reports, a code review, a feature and a design discussion, see [`interviews/`](interviews/README.md).

**How to use this list**

1. Pick a bug and reproduce it first. Don't open any hint yet.
2. Find the root cause, then fix it with the smallest change that makes sense.
3. Ideally, write a test that fails before the fix and passes after it.
4. Check the box and move on.

Each bug has **Steps**, **Expected** and **Actual**. They describe what a user or tester sees, not the cause. Under them there are up to three blocks you can open:

- **Hint 1: where to look** is a small push: a question, or a file to read. It never gives you the cause.
- **Hint 2: cause and fix** is the full explanation.
- **Follow-up questions** are what an interviewer might ask next. Some of them give the answer away, so open them after you've solved the bug.

After the title you'll find how hard the bug is (Easy, Medium or Hard) and what it needs, for example *(Android 14+)*. *(more practice: …)* means that a different bug teaches the same lesson, so you can skip this one.

Some bugs share a root cause, and fixing one can uncover another. That's intentional.
The Easy, Medium and Hard sections cover the core calculator, and **More calculator bugs** adds a few more. The sections after them are grouped by topic. Many end with a "Bad practices in this area" list. Read that list last, because it names some of the causes.

**Use an emulator with API 36 or newer.** A few bugs only show up on newer Android versions, and on API 36+ you can reproduce all of them. The titles say when a bug needs a minimum version.

**Step 0: fix these first**

These three get in the way of almost everything else, so fix them before you start on the rest, in this order:

1. **#38: opening Settings crashes the app.** Everything in Settings is out of reach until it's fixed: #6, #7, #16, #18, #39, #40, #108, the WorkManager section (#73–#77), the Permissions section (#93–#97) and #103.
2. **#31: leaving the calculator screen slows the whole app down.** Its log spam pushes other lines out of logcat, and after a few trips `=` stops working. Until it's fixed, start your logcat filter before you act, and restart the app often.
3. **#30: the display clears itself about 30 seconds after the calculator opens,** even in the middle of a test.

**Core path**

Short on time? These 36 bugs cover what interviewers ask about most. They're in an order that works: no fix hides a bug that comes later in the path.

| Topic | Bugs, in order |
|---|---|
| Step 0 | #38, #31, #30 |
| Testing | #53, #54, #55 |
| Compose state | #27, #25, #18 |
| Lazy lists | #109, #110 |
| ViewModel and dependency injection | #26, #41, #42, #39 |
| Coroutines | #29, #35, #34, #32, #36, #37 |
| Flow | #33, #83, #91 |
| Lifecycle and process death | #64, #65, #66, #67 |
| Networking | #58, #60, #61, #113, #114 |
| Performance | #68, #69, #71 |

A few tests stay red on this path, because they wait for #9, #14 and #15. #26 or #41 may also stop `CalculatorViewModelTest.kt` from compiling, see the list below. If the job uses Room or Navigation Compose, add #45 and #46, or #50 and #51.

**Keep these in mind**

- **#36: History crashes once any result is 1,000 or more.** Avoid big results while you work on History bugs, or fix #36 early. (It also hides #22.)
- **#67: after a shake, rotating or pressing Home crashes the app.**
- Some sections have a bug that hides the rest of that section: #58 (converter), #88 (search) and #93 (Export). Each section says so at the top.
- **The app remembers things between launches:** history, memory, constants, settings, and the app language. If a step gives a different number than the one written here, press `MC` and `C`, or start clean with `adb shell pm clear com.interviewprep.brokencalc`. That also resets the app language and the notification permission.
- **After you fix #6, set Decimal places back to 10** when you're done testing it. A low number hides the wrong digits in #15 and #48.

**Reproduce these before you fix the bug they depend on**

Working through the list in order mostly works, but a few fixes remove the thing a *later* bug needs in order to show up. Reproduce the later bugs first (or take notes), then fix:

- **#3 (several decimal points):** if your fix changes which errors `=` handles, #10 stops crashing. Reproduce #10 first.
- **#6 (decimal places):** the steps with `÷` in #106 only work before this fix, and some fixes for #15 hide it too. #106 has other steps for afterwards.
- **#9 (dividing by zero):** #37 and #90 need an `Infinity` result, and #54's test only looks wrong while `5 ÷ 0` still gives one. History entries you create now stay around after the fix. Some fixes for #15 have the same effect.
- **#14 (several `−` or `÷` in a row):** #56's test only looks wrong while the app still shows `7` for `10 − 5 − 2`.
- **#15 (`0.1 + 0.2`):** if `Calculator.evaluate` returns a different type after your fix, `CalculatorTest.kt` stops compiling (its `assertEquals` calls expect a `Double`), and then **no** JVM unit test runs, although `assembleDebug` still passes. Update those assertions as part of the fix.
- **#21 (results of 1,000 or more):** #22, #36 and the crash part of #48 need a result shown as `1,000`. Fix #36 **before** #21, then look at #22 and #48 while big results still have commas.
- **#24 (Clear history):** if your fix replaces the way screens find out about history changes, #33 may disappear. Reproduce #33 first.
- **#26 and #41 (`CalculatorViewModel`):** if your fix changes the constructor, `CalculatorViewModelTest.kt` stops compiling (for example `No value passed for parameter …`). That blocks **every** JVM unit test, #53–#55 included, while `assembleDebug` still passes. Reproduce #53–#55 first, or update how that test creates the ViewModel.
- **#28 (typing right after `=`):** if `=` gives its result immediately after your fix, `twoPlusThreeIsFive` starts failing and half of #56 disappears. Reproduce #56 first.
- **#29 (stale preview):** a good fix may also make #55's test pass. Reproduce #55 first.
- **#35 (stats never settle):** fix it before you time #34, otherwise the stats line hardly ever shows a result.
- **#74 (extra daily backups):** the steps of #77 use one of those extra backups. Reproduce #77 first.
- **#76 (long history):** a good fix may also fix #77. Reproduce #77 first.

If a fix has already hidden a later bug, you can still study it: read the code, or put the earlier bug back for a moment (`git stash` is handy), reproduce, and restore.

To rotate an emulator that has auto-rotate turned off, run `adb shell settings put system user_rotation 1`, and `user_rotation 0` to go back.

---

## Easy

- [ ] **1. Backspace on an empty display crashes the app** · Easy
  - Steps: open the app (or press `C`), then press `⌫`.
  - Expected: nothing happens.
  - Actual: the app crashes with `StringIndexOutOfBoundsException`.
  <details><summary>Hint 1: where to look</summary>What is <code>display</code> right after you press <code>C</code>? Look at the <code>"⌫"</code> branch in <code>CalculatorViewModel.onButton</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The branch always runs <code>display.substring(0, display.length - 1)</code>. On an empty string that's <code>substring(0, -1)</code>, which throws. Check for an empty display first, or use <code>dropLast(1)</code>, which is safe on an empty string.</details>

- [ ] **2. Leading zeros are allowed** · Easy
  - Steps: press `0`, `0`, `7`.
  - Expected: display shows `7`.
  - Actual: display shows `007`.
  <details><summary>Hint 1: where to look</summary>Look at the digit branch in <code>onButton</code>. What does it check before it adds the digit?</details>
  <details><summary>Hint 2: cause and fix</summary>The digit branch appends blindly. A lone <code>0</code> should be replaced by the next digit. Make sure <code>10</code>, <code>0.05</code> and <code>5+0.5</code> still work.</details>

- [ ] **3. A number can have several decimal points, and then `=` crashes the app** · Easy
  - Steps: press `1`, `.`, `2`, `.`, `3`, `=`. Pressing `.` then `=` also does it.
  - Expected: the second `.` in the same number is ignored.
  - Actual: display shows `1.2.3`, and `=` crashes the app with `NumberFormatException`.
  <details><summary>Hint 1: where to look</summary>What does the <code>"."</code> branch check before it adds the point? And which exceptions does <code>calculate()</code> catch?</details>
  <details><summary>Hint 2: cause and fix</summary>Two problems: the <code>"."</code> branch never checks the current number, and the <code>catch</code> in <code>calculate()</code> only catches <code>IllegalStateException</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What does an uncaught exception do inside <code>GlobalScope.launch</code>?</details>

- [ ] **4. The error state isn't cleared when you type** · Easy
  - Steps: press `5`, `+`, `×`, `3`, `=` (shows `Error`), then press `7`.
  - Expected: display shows `7`.
  - Actual: display shows `Error7`, and `=` on that "works" and gives `7`.
  <details><summary>Hint 1: where to look</summary>Compare what the success path and the error path in <code>calculate()</code> do with <code>justEvaluated</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The success path sets <code>justEvaluated = true</code>, so the next digit starts a new number. The error path doesn't, so the digit is added to <code>Error</code>. <code>=</code> then gives <code>7</code> because the tokenizer skips every character it doesn't know.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does the tokenizer accept letters at all?</details>

- [ ] **5. `M−` adds to memory instead of subtracting** · Easy
  - Steps: `MC` first (memory is saved between launches), then `5`, `M+`, `C`, `2`, `M−`, `C`, `MR`.
  - Expected: `3`.
  - Actual: `7`.
  <details><summary>Hint 1: where to look</summary>Put the <code>"M+"</code> and <code>"M−"</code> branches of <code>onButton</code> side by side.</details>
  <details><summary>Hint 2: cause and fix</summary>Copy-paste bug. Both branches add. <code>M−</code> should subtract.</details>

- [ ] **6. The "Decimal places" setting does nothing** · Easy *(needs #38 fixed first)*
  - Steps: Settings → set decimal places to 2 → back to Calc → `1`, `÷`, `3`, `=`.
  - Expected: `0.33`.
  - Actual: `0.3333333333333333`.
  <details><summary>Hint 1: where to look</summary>Follow the value from the slider in <code>SettingsScreen</code> to <code>Calculator.format</code>. Where is it saved, and where is it read?</details>
  <details><summary>Hint 2: cause and fix</summary>Compare the SharedPreferences key the setting is <b>written</b> with to the key <code>Calculator.format</code> <b>reads</b>. It's saved as <code>precision</code> and read as <code>precission</code>, so <code>format</code> always gets the default value.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>How do you stop this class of bug for good?</details>

- [ ] **7. In dark mode the display text can't be read** · Easy *(needs #38 fixed first)*
  - Steps: Settings → enable Dark mode → restart the app (see #18).
  - Expected: light text on a dark background.
  - Actual: the display number is black on a near-black background.
  <details><summary>Hint 1: where to look</summary>Where does the colour of the big number come from? Compare it with the labels in Settings, which you can read in dark mode.</details>
  <details><summary>Hint 2: cause and fix</summary>Hard-coded colour in <code>CalculatorScreen</code>. It's black in both themes. Take it from <code>MaterialTheme.colorScheme</code> instead.</details>

- [ ] **8. System Back on History or Settings closes the app** · Easy
  - Steps: open History, then press the system Back button or swipe back.
  - Expected: you return to the calculator.
  - Actual: the app exits.
  <details><summary>Hint 1: where to look</summary>How does the app remember which screen it's on, and who handles Back? Look at <code>Globals.kt</code> and <code>App.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Navigation is a global string, and nothing handles Back. Look into <code>BackHandler</code>, or better, Navigation Compose.</details>

- [ ] **9. Dividing by zero shows `Infinity` or `NaN`** · Easy
  - Steps: `5`, `÷`, `0`, `=`. Also try `0`, `÷`, `0`, `=`.
  - Expected: a clear error message, for example `Can't divide by zero`.
  - Actual: `Infinity` or `NaN`, and these also get saved to history.
  <details><summary>Hint 1: where to look</summary>What does Kotlin give you for <code>5.0 / 0.0</code>? Look at <code>parseTerm</code> in <code>Calculator</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>Double</code> division by zero doesn't throw. It returns <code>Infinity</code> or <code>NaN</code>, so the <code>catch</code> in <code>calculate()</code> never runs. Check for it yourself and report an error.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Who should decide that this is an error: the parser, the ViewModel or the formatter?</details>

## Medium

- [ ] **10. `=` crashes on an empty or unfinished expression** · Medium *(reproduce this before fixing #3)*
  - Steps: from a fresh start, press `=`. Also try `5`, `+`, `=`, or just `−`, `=`.
  - Expected: nothing happens, or `Error` is shown.
  - Actual: the app crashes with `IndexOutOfBoundsException`, about 300 ms after the tap.
  <details><summary>Hint 1: where to look</summary>Read the stack trace. What does <code>parseFactor</code> expect to find after the last operator?</details>
  <details><summary>Hint 2: cause and fix</summary><code>parseFactor</code> indexes <code>tokens[pos]</code> without a bounds check.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is the crash delayed?</details>

- [ ] **11. Two operators in a row give an error** · Medium
  - Steps: `5`, `+`, `×`, `3`, `=`.
  - Expected: the second operator replaces the first, so the result is `15`. `5`, `×`, `−`, `3` should still work as "5 × -3".
  - Actual: `Error`.
  <details><summary>Hint 1: where to look</summary>Which code sees the second operator first: the ViewModel or the parser?</details>
  <details><summary>Hint 2: cause and fix</summary>Fix it at input time in the ViewModel, not in the parser. If the display already ends with an operator, replace it. Let <code>−</code> through after <code>×</code> or <code>÷</code>, because there it starts a negative number.</details>

- [ ] **12. `%` wipes out an expression** · Medium
  - Steps: `5`, `0`, `+`, `1`, `0`, `%`.
  - Expected: clarify the requirement first. What should `50+10%` mean? Some calculators read `10%` as `0.1`, so the display becomes `50+0.1` and the answer is `50.1`. Many others read it as 10% **of 50**, so the answer is `55`. Pick one reading and be ready to defend it. With either one, `50+` must not disappear.
  - Actual: display shows `0.0`, and `50+` is gone. Also, `5`, `0`, `%` shows `0.5`, which is correct, but it's formatted differently from `=` results.
  <details><summary>Hint 1: where to look</summary>What does <code>toDoubleOrNull()</code> return for <code>50+10</code>? Look at the <code>"%"</code> branch in <code>onButton</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>display.toDoubleOrNull() ?: 0.0</code>: the silent fallback hides the problem. An expression isn't a number, so it counts as <code>0.0</code>, and that result replaces the whole display. Find the last number and change only that. For the second reading you also need the operator and the value before it. The branch also uses <code>toString()</code> instead of <code>Calculator.format</code>, which is why the format is different.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What should <code>50×10%</code> give in the reading you picked? And <code>200−10%</code>? How would you raise an unclear requirement like this in an interview or in a ticket?</details>

- [ ] **13. `±` flips the wrong number** · Medium
  - Steps: `5`, `+`, `3`, `±`.
  - Expected: `5+-3`, because the current number is negated.
  - Actual: `-5+3`.
  <details><summary>Hint 1: where to look</summary>What does the <code>"±"</code> branch look at: the whole display, or the number you're typing?</details>
  <details><summary>Hint 2: cause and fix</summary>Same idea as #12: both need a way to find the last number in the expression. Today the branch only looks at the first character of the display.</details>

- [ ] **14. Several `−` or `÷` in a row give the wrong answer** · Medium
  - Steps: `1`, `0`, `−`, `5`, `−`, `2`, `=`. Also try `8 ÷ 4 ÷ 2` and `2 − 3 + 4`.
  - Expected: `3`, `1`, `3`.
  - Actual: `7`, `4`, `-5`.
  <details><summary>Hint 1: where to look</summary>Work out <code>10 − 5 − 2</code> on paper, exactly the way <code>parseExpression</code> does it. Which part is calculated first?</details>
  <details><summary>Hint 2: cause and fix</summary><code>parseExpression</code> and <code>parseTerm</code> recurse on the right-hand side, which makes operators right-associative. So <code>10 − 5 − 2</code> is worked out as <code>10 − (5 − 2)</code>. Use a loop instead.</details>

- [ ] **15. `0.1 + 0.2` shows `0.30000000000000004`** · Medium
  - Steps: `0`, `.`, `1`, `+`, `0`, `.`, `2`, `=`. Then `1000000.1 + 0.2 =`.
  - Expected: `0.3` and `1000000.3`.
  - Actual: `0.30000000000000004` and `1000000.2999999999`. Once #6 is fixed, the first one is rounded to `0.3` and looks fine, but the second one still shows the problem.
  <details><summary>Hint 1: where to look</summary>Can a <code>Double</code> store <code>0.1</code> exactly? Look at the type that <code>Calculator.evaluate</code> works with.</details>
  <details><summary>Hint 2: cause and fix</summary>Rounding when displaying hides it. <code>BigDecimal</code> fixes it.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain why <code>BigDecimal</code> fixes it. Why is <code>BigDecimal("0.1")</code> not the same as <code>BigDecimal(0.1)</code>? What do you do about <code>1 ÷ 3</code>?</details>

- [ ] **16. With 0 decimal places, numbers ending in 0 lose digits** · Medium *(you'll only see this after fixing #6, which needs #38)*
  - Steps: Settings → decimal places 0 → `1`, `0`, `.`, `4`, `=`.
  - Expected: `10`.
  - Actual: `1`.
  <details><summary>Hint 1: where to look</summary>Run the last line of <code>Calculator.format</code> in your head for <code>10.4</code> with 0 decimal places. What is left at each step?</details>
  <details><summary>Hint 2: cause and fix</summary><code>trimEnd('0')</code> runs even when there's no decimal point. <code>10.4</code> becomes <code>10</code>, and then the last <code>0</code> is trimmed away too.</details>

- [ ] **17. Long numbers are cut off** · Medium
  - Steps: type about 15 digits.
  - Expected: the text shrinks or scrolls so the newest digits stay visible.
  - Actual: the end of the number is clipped, so you can't see what you're typing.
  <details><summary>Hint 1: where to look</summary>Look at the display <code>Text</code> in <code>CalculatorScreen</code>. Which of its parameters decide what happens when the text doesn't fit?</details>
  <details><summary>Hint 2: cause and fix</summary>Fixed <code>56.sp</code>, <code>softWrap = false</code>, <code>TextOverflow.Clip</code>. Look into auto-sizing text or a horizontal scroll pinned to the end.</details>

- [ ] **18. The dark mode toggle only takes effect after a restart or rotation** · Medium *(needs #38 fixed first)*
  - Steps: Settings → toggle Dark mode.
  - Expected: the theme changes right away.
  - Actual: nothing changes until the Activity is recreated.
  <details><summary>Hint 1: where to look</summary>When does the app read the dark mode preference? Start in <code>MainActivity.onCreate</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>MainActivity.onCreate</code> reads the preference once and passes a plain <code>Boolean</code> to the theme. Nothing tells the theme that the value changed. Keep it in state that the theme can observe.</details>

- [ ] **19. The top bar sits under the status bar, and the `=` row sits under the navigation bar** · Medium *(Android 15+)*
  - Steps: run on an API 35+ device or emulator, ideally with 3-button navigation.
  - Expected: content avoids the system bars.
  - Actual: the title overlaps the clock and icons, and the bottom row can end up behind the nav bar.
  <details><summary>Hint 1: where to look</summary>What changes for apps that target SDK 35 or higher? Who tells the layout how big the system bars are?</details>
  <details><summary>Hint 2: cause and fix</summary><code>targetSdk = 36</code> turns on edge-to-edge. Handle window insets, for example with <code>Scaffold</code> or <code>Modifier.safeDrawingPadding()</code>.</details>

- [ ] **20. In landscape, buttons are cut off** · Medium
  - Steps: rotate the device.
  - Expected: the whole keypad fits on screen, or the layout changes for landscape.
  - Actual: the bottom rows are off-screen and can't be reached. Your input is also lost, see #26.
  <details><summary>Hint 1: where to look</summary>Add up the heights of the display and the keypad rows in <code>CalculatorScreen</code>. How tall is the screen in landscape?</details>
  <details><summary>Hint 2: cause and fix</summary>Fixed heights in dp (<code>180</code>, <code>72</code>, <code>56</code>). Use <code>weight</code> instead.</details>

## Hard

- [ ] **21. Using a result of 1,000 or more in the next calculation gives the wrong answer** · Hard
  - Steps: `9`, `9`, `9`, `+`, `1`, `=` (shows `1,000`), then `+`, `5`, `=`.
  - Expected: `1005`.
  - Actual: `1`.
  <details><summary>Hint 1: where to look</summary>After <code>999+1=</code>, what exact text does <code>Calculator.evaluate</code> get when you press <code>+</code>, <code>5</code>, <code>=</code>? Follow it through the tokenizer and the parser.</details>
  <details><summary>Hint 2: cause and fix</summary>There are three problems here. (a) <code>format</code> adds grouping separators that end up back in the input. (b) The tokenizer treats <code>,</code> as a separator between two numbers. (c) The parser never checks that it used up every token, so trailing tokens are silently dropped. <code>2(3)</code> and <code>5)</code> show (c) too.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Bonus: <code>String.format</code> without a <code>Locale</code> behaves differently in, say, <code>de_DE</code>.</details>

- [ ] **22. History is corrupted after restarting the app** · Hard *(reproduce this before fixing #21)*
  - Steps: calculate `999+1` so the result is `1,000`, then force-stop and reopen the app. Look at the History button in the top bar.
  - Expected: `History (1)`, with one entry, `999+1 = 1,000`.
  - Actual: `History (2)`. Opening History crashes because of #36, so fix that one first to see the list: it has two entries, `999+1 = 1` and `000`, and tapping `000` crashes the app.
  <details><summary>Hint 1: where to look</summary>How does <code>HistoryManager</code> turn the list into one string, and how does it split it again?</details>
  <details><summary>Hint 2: cause and fix</summary>History is saved as one string joined with <code>,</code>. What's a better storage format? Consider JSON, a <code>StringSet</code>, DataStore or Room. Also, <code>split(" = ")[1]</code> assumes the format without checking.</details>

- [ ] **23. History entries are duplicated after rotating** · Hard
  - Steps: do a few calculations, rotate the device, then open History.
  - Expected: the same entries as before.
  - Actual: every entry appears twice. Rotate again and it's three times.
  <details><summary>Hint 1: where to look</summary>Where is <code>HistoryManager.load()</code> called, and how often does that code run?</details>
  <details><summary>Hint 2: cause and fix</summary><code>MainActivity.onCreate</code> calls <code>load()</code>, and <code>onCreate</code> runs again after a rotation. <code>HistoryManager</code> is a global object, so its list still has the old items, and <code>load()</code> adds the saved ones to a list that already has items.</details>

- [ ] **24. "Clear history" doesn't update the screen** · Hard
  - Steps: History → Clear history.
  - Expected: the list is emptied right away.
  - Actual: the list stays until you leave the screen and come back.
  <details><summary>Hint 1: where to look</summary>The list changes, but who tells the screen? Look at the type of <code>HistoryManager.items</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Compose can't observe a plain <code>ArrayList</code>. Think about how state should flow.</details>

- [ ] **25. After picking a history entry, the calculator stops responding to input** · Hard
  - Steps: History → tap any entry → try typing digits or pressing `C`.
  - Expected: the result loads, then you can keep going from there.
  - Actual: the display is stuck on that value. Every key press is undone straight away. (The gray preview underneath may show what you typed, which makes it even more confusing.)
  <details><summary>Hint 1: where to look</summary>What happens to <code>selectedHistoryItem</code> after it has been used? Look at the top of <code>CalculatorScreen</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>CalculatorScreen</code> writes state during composition and never clears <code>selectedHistoryItem</code>. Every recomposition resets the display. Side effects belong in effects or event handlers.</details>

- [ ] **26. Input is lost on rotation, and when switching to History or Settings and back** · Hard
  - Steps: type `123+`, then rotate, or open History and come back.
  - Expected: `123+` is still there.
  - Actual: the display goes back to `0`.
  <details><summary>Hint 1: where to look</summary>Who creates the <code>CalculatorViewModel</code>, and how long does that object live?</details>
  <details><summary>Hint 2: cause and fix</summary><code>remember { CalculatorViewModel() }</code> is not how you get a ViewModel. Look at <code>viewModel()</code> from <code>lifecycle-viewmodel-compose</code>, and at <code>SavedStateHandle</code> for process death.</details>

- [ ] **27. The memory indicator `M` doesn't show up after `M+`** · Hard
  - Steps: press `MC` and `C` first, so the memory is empty and no `M` is showing (memory is saved between launches). Then press `5`, wait a second, and press `M+`.
  - Expected: a small `M` appears above the display right away.
  - Actual: it only appears after you press another key. `MC` has the same problem in reverse.
  <details><summary>Hint 1: where to look</summary>The value changes, but who tells the screen? Look at <code>Memory</code> in <code>Globals.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>Memory.value</code> is a plain <code>var</code>, so Compose has no way to know it changed.</details>

- [ ] **28. Typing right after `=` gets overwritten, and a quick double tap on `=` misbehaves** · Hard *(more practice: same lesson as #29)*
  - Steps: `2`, `+`, `2`, `=`, then immediately press `9`, within 300 ms.
  - Expected: the `9` is handled after or instead of the result, and never silently lost.
  - Actual: the `9` shows for a moment, then the result `4` replaces it. Tapping `=` twice quickly can add duplicate history entries.
  <details><summary>Hint 1: where to look</summary>What can the user do between the tap on <code>=</code> and the moment <code>calculate()</code> writes to <code>display</code>?</details>
  <details><summary>Hint 2: cause and fix</summary><code>GlobalScope</code> plus an artificial <code>delay</code>, results written back without checking whether the input has changed, and a shared mutable parser (<code>Calculator.tokens</code> and <code>pos</code>) with no synchronisation. Use <code>viewModelScope</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Does this even need to be async?</details>

## More calculator bugs

These were found later, so their numbers are higher, but they belong to the core calculator too.

- [ ] **106. Adding 1 to a very small result gives a negative number** · Medium
  - Steps: `1`, `÷`, `3`, `0`, `0`, `0`, `=`, then `+`, `1`, `=`. If you've already fixed #6, use `0`, `.`, `0`, `1`, `%`, then `+`, `1`, `=` instead.
  - Expected: about `1.0003`. With the second steps, `1.0001`.
  - Actual: the first result shows as `3.333333333333333E-4`, and the second one is `-1.666666666666667`. With the second steps, `1.0E-4` and then `-4`. Once #14 is fixed, the wrong answers change to `0.33333333333333304` and `-2`. Fixing #21 doesn't help here.
  <details><summary>Hint 1: where to look</summary>Look at the display after the first <code>=</code>. What does the tokenizer do with each of those characters?</details>
  <details><summary>Hint 2: cause and fix</summary><code>Double.toString()</code> switches to scientific notation for numbers below 0.001. The display text goes back into the tokenizer, which skips the <code>E</code> and reads the minus as a subtraction, so <code>3.333333333333333E-4</code> becomes <code>3.333333333333333</code>, <code>−</code>, <code>4</code>. You can write numbers without an exponent (<code>BigDecimal(…).toPlainString()</code>), or teach the tokenizer to read one. The better fix is to keep the exact value of the last result next to the text, so the calculator never has to read its own output.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is display text a bad place to keep a value? Which other bugs in this list come from the same idea (#21, #48)? <code>%</code> and <code>=</code> turn a number into text in two different ways: where should that code live? How would you test that every number <code>format</code> can write is read back correctly?</details>

- [ ] **107. Recalling a big number from memory gives the wrong number** · Medium
  - Steps: press `MC` and `C`. Type `10000000`, then press `M+`, `C`, `MR`, `=`.
  - Expected: `MR` shows `10000000`, and `=` keeps that value.
  - Actual: `MR` shows `1.0E7`, and `=` gives `1`. `MR`, `+`, `5`, `=` also gives `1`. Once #21 is fixed, you may see `Error` instead of `1`. That's more honest, but it's still wrong.
  <details><summary>Hint 1: where to look</summary>How does the <code>"MR"</code> branch turn the saved number into text? Compare that with what <code>=</code> does.</details>
  <details><summary>Hint 2: cause and fix</summary><code>Memory.value.toString()</code> uses scientific notation from 10,000,000 up, and <code>removeSuffix(".0")</code> doesn't help with that. The tokenizer skips the <code>E</code>, so <code>1.0E7</code> becomes two numbers, <code>1.0</code> and <code>7</code>. The parser reads the first one and drops the rest, which is part (c) of #21. Write the number in a form the calculator can read back, with one shared function for every place that puts a number on the display.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary><code>insertConstant</code> in <code>ConstantsDialog.kt</code> has a copy of the same line. How would you find all the copies? After #21, <code>=</code> says <code>Error</code>: is a loud failure better than a wrong number, and is it enough? What's the biggest whole number a <code>Double</code> can hold exactly?</details>

- [ ] **108. In landscape, you can't reach the lower half of Settings** · Easy *(needs #38 fixed first)*
  - Steps: open Settings and rotate the device to landscape. Try to swipe up.
  - Expected: you can get to every section: History backup, Export and Reset.
  - Actual: the screen ends after "This session: …", and swiping does nothing. In portrait everything fits at the normal font size, but with a font scale of 1.5 the **Reset app data** button is cut off at the bottom.
  <details><summary>Hint 1: where to look</summary>What does a <code>Column</code> do with children that don't fit on the screen? Look at the root of <code>SettingsScreen</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>A plain <code>Column</code> doesn't scroll. Children that don't fit get little or no height, and the user can't reach them. Add <code>Modifier.verticalScroll(rememberScrollState())</code> to it. Put it before <code>padding</code>, so the padding scrolls with the content.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>When is <code>Column</code> with <code>verticalScroll</code> fine, and when do you need <code>LazyColumn</code>? What happens if you put a <code>LazyColumn</code> inside a <code>Column</code> that scrolls vertically? How would you catch this with a <code>@Preview</code> or a UI test? Which other screens in this app have the same problem (#20)?</details>

## Coroutines

These cover what interviewers usually ask about: scopes, cancellation, dispatchers, `async`/`await`, exception propagation, `SupervisorJob`, and Flow. There's more about waiting for jobs and about `StateFlow`/`SharedFlow` in **Jobs and hot flows** (#103–#105), near the end.

> ⚠️ **#31 slows the whole app down** every time you leave the calculator screen, and its log spam hides other log output. If it gets in your way, fix it first.

- [ ] **29. The live preview sometimes shows an old result** · Medium
  - Steps: quickly type `1+2+3+4+5` and watch the gray preview under the display. Try it a few times.
  - Expected: the preview always ends at `= 15`.
  - Actual: it often ends at an older value, like `= 10`, or disappears because the last result to arrive was for `1+2+3+4+`.
  <details><summary>Hint 1: where to look</summary>How many coroutines are running after you quickly type <code>1+2+3</code>, and which one finishes last? Look at <code>updatePreview()</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>updatePreview()</code> starts a new <code>GlobalScope</code> coroutine on every key press, with a random delay, and never cancels the previous one. Whichever finishes last wins. Keep a <code>Job</code> and cancel it, or model the input as a <code>Flow</code> and use <code>debounce</code> plus <code>mapLatest</code>/<code>collectLatest</code>. Also think about what <code>catch (e: Exception)</code> does once cancellation starts happening here.</details>

- [ ] **30. The display is wiped while you're typing** · Easy
  - Steps: type a digit every few seconds for about 30 seconds.
  - Expected: the display only clears after 30 seconds with **no** input.
  - Actual: it clears 30 seconds after the screen opened, even in the middle of typing.
  <details><summary>Hint 1: where to look</summary>When does the idle timer in <code>CalculatorScreen</code> start counting, and what makes it start again?</details>
  <details><summary>Hint 2: cause and fix</summary><code>LaunchedEffect(Unit)</code> never restarts. What should its key be? The text on the display is a good candidate. Once the key is right, you probably don't need the counter at all.</details>

- [ ] **31. Leaving the calculator pegs the CPU, and after a few trips `=` stops working** · Hard
  - Steps: open History, or rotate. Check the CPU in Android Studio's profiler, or run `adb shell top`, and watch `adb logcat -s IdleTimer`. Go back and forth about four times, then try `3`, `+`, `3`, `=`.
  - Expected: nothing runs once the calculator is off screen.
  - Actual: `IdleTimer: tick failed: The coroutine scope left the composition` is logged hundreds of thousands of times per second, CPU goes over 100%, and eventually `=` and the preview never produce anything.
  <details><summary>Hint 1: where to look</summary>Look at the idle timer loop in <code>CalculatorScreen</code>. What is supposed to end it when you leave the screen?</details>
  <details><summary>Hint 2: cause and fix</summary><code>catch (e: Exception)</code> also catches <code>CancellationException</code>. The loop never ends, and once the job is cancelled <code>delay()</code> throws straight away, so it spins on a <code>Dispatchers.Default</code> thread forever. Each trip adds another spinning thread until the default pool (one thread per CPU core) is full, and then <code>GlobalScope.launch</code> work for <code>=</code> never gets a thread. Rethrow <code>CancellationException</code>, or catch only what you mean to, and use <code>while (isActive)</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is <code>withContext(Dispatchers.Default)</code> pointless for a timer?</details>

- [ ] **32. Clear history freezes the UI, and the "Saving…" indicator never shows** · Medium
  - Steps: start `adb logcat -s Choreographer` **before** you tap. (#31 floods logcat once you leave the calculator, so reading the log afterwards with `adb logcat -d` usually misses the line.) Then History → Clear history, and watch the ripple.
  - Expected: the UI stays responsive and "Saving…" shows while the write happens.
  - Actual: the app freezes for about 0.8 s (`Skipped 47 frames!`), and "Saving…" never appears.
  <details><summary>Hint 1: where to look</summary>Which thread runs <code>HistoryManager.clear()</code>? When could Compose draw a frame with "Saving…" in it?</details>
  <details><summary>Hint 2: cause and fix</summary><code>runBlocking</code> on the main thread blocks it. <code>isSaving</code> goes <code>true</code> and back to <code>false</code> before a frame can be drawn. Use a scope tied to a lifecycle, and move the disk write to <code>Dispatchers.IO</code> with <code>withContext</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why was <code>delay(800)</code> never the right fix for "nothing gets lost"?</details>

- [ ] **33. Every trip between screens makes `Notifying N listeners` go up** · Hard *(easiest to see once #31 is fixed)*
  - Steps: run `adb logcat -s HistoryManager`. Do a calculation, switch between Calc and History three times, then do another calculation.
  - Expected: `Notifying 1 listeners` every time.
  - Actual: the number keeps growing (1 → 7 → 13 …).
  <details><summary>Hint 1: where to look</summary>Find where a listener is added and where it's removed. Look at <code>HistoryManager.changes()</code> and at the code that calls it in <code>App.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The History badge leaks a listener every time the top bar recomposes. Two problems. <code>awaitClose { }</code> doesn't unregister the listener. And <code>HistoryManager.changes()</code> creates a <b>new</b> <code>Flow</code> on every recomposition, so <code>collectAsState</code> restarts the collection each time. Remove the listener in <code>awaitClose</code>, and expose one shared flow (for example <code>stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), …)</code>), or <code>remember</code> it.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Bonus: <code>listeners</code> is an <code>ArrayList</code> changed on the main thread and iterated on a background thread.</details>

- [ ] **34. History stats take about 1.5 s to load when they should take about 0.5 s** · Easy *(easiest to see after fixing #35)*
  - Steps: do a calculation, then open History and time the "Calculating stats…" text. While #35 is still there, the stats keep restarting and the result only flashes, so fix #35 first.
  - Expected: roughly the time of one `slowStat` call (about 500 ms), because the three stats are independent.
  - Actual: about 1.5 s.
  <details><summary>Hint 1: where to look</summary>When does the second stat start? Read the three <code>async</code> lines in <code>HistoryStats</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The three stats run one after another. <code>async { … }.await()</code> on the same line is just sequential code with extra steps. Start all three, then <code>await</code> them, or use <code>awaitAll</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Is <code>Dispatchers.IO</code> the right dispatcher for CPU work?</details>

- [ ] **35. History stats never settle: "Calculating stats…" keeps coming back** · Medium
  - Steps: open History and watch the stats line for a few seconds.
  - Expected: it's computed once, then only again when the history changes.
  - Actual: it almost always says "Calculating stats…" (11 of 12 samples in a row on the emulator). The result only flashes for a moment before the next round starts, and it keeps recomputing forever.
  <details><summary>Hint 1: where to look</summary>What starts the stats coroutine in <code>HistoryStats</code>, and how often does that line run?</details>
  <details><summary>Hint 2: cause and fix</summary><code>scope.launch</code> is called directly in the <code>HistoryStats</code> composable body. Every write to <code>stats</code> causes a recomposition, which starts another coroutine. Side effects belong in <code>LaunchedEffect(key)</code> or in event callbacks, and <code>rememberCoroutineScope</code> is for events such as clicks.</details>

- [ ] **36. Opening History crashes even though the stats code has a `try/catch`** · Hard *(reproduce and fix this before fixing #21)*
  - Steps: `9`, `9`, `9`, `+`, `1`, `=` (result `1,000`), then open History.
  - Expected: the stats line shows "Stats unavailable", which is what the `catch` is for, and the app keeps working.
  - Actual: the app crashes with `NumberFormatException: For input string: "1,000"`.
  <details><summary>Hint 1: where to look</summary>In which coroutine is the exception thrown, and which coroutine has the <code>try/catch</code>? Look at <code>HistoryStats</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>An exception inside a child <code>async</code> cancels its <b>parent</b> straight away. That happens whether or not someone calls <code>await()</code>, so a <code>try/catch</code> around <code>await()</code> can't stop it. Handle the error inside the <code>async</code> block, or wrap the children in <code>supervisorScope { }</code>, and know why each works.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>This is a very common interview question: "what's the difference between exceptions in <code>launch</code> and in <code>async</code>?"</details>

- [ ] **37. After one failed background save, nothing is ever saved again** · Medium *(reproduce this before fixing #9)*
  - Steps: `5`, `÷`, `0`, `=` (result `Infinity`), then `M+`. Then do `2`, `+`, `2`, `=`. Force-stop and reopen the app.
  - Expected: the Infinity memory write is rejected, but `2+2 = 4` is still saved to history.
  - Actual: `2+2 = 4` is gone after the restart, and so is every later calculation. Logcat shows a single `AppScope: Background work failed … Can't save Infinity to memory`.
  <details><summary>Hint 1: where to look</summary>Which scope do <code>Memory.save()</code> and <code>HistoryManager.save()</code> share? What state is it in after the first failure?</details>
  <details><summary>Hint 2: cause and fix</summary><code>appScope</code> is built on a plain <code>Job()</code>. When one child fails, the whole scope is cancelled, and every later <code>appScope.launch</code> silently does nothing. The <code>CoroutineExceptionHandler</code> only logs the failure, which hides the problem. <code>SupervisorJob()</code> keeps the siblings alive.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Should a <code>require</code> run inside a fire-and-forget coroutine at all, or should the input be checked before launching?</details>

## Dependency injection (Hilt)

The app is only partly moved to Hilt. `CalcApp` is annotated `@HiltAndroidApp`, and there are modules, qualifiers and an entry point in `Di.kt`, but most of the code still reaches into global objects. These bugs cover the parts of Hilt that interviewers like to ask about, and what goes wrong when an app is only half migrated.

> ⚠️ **#38 crashes the Settings screen**, and many other bugs need Settings. It's the first one in **Step 0** at the top.

- [ ] **38. Opening Settings crashes the app** · Easy
  - Steps: tap **Settings**.
  - Expected: the Settings screen opens.
  - Actual: `IllegalStateException: Given component holder class MainActivity does not implement interface dagger.hilt.internal.GeneratedComponent …`
  <details><summary>Hint 1: where to look</summary>Read the whole exception message. What does <code>hiltViewModel()</code> need from the Activity that hosts it?</details>
  <details><summary>Hint 2: cause and fix</summary><code>hiltViewModel()</code> needs the hosting Activity to be part of Hilt's component tree. <code>MainActivity</code> is missing <code>@AndroidEntryPoint</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does this fail at runtime instead of at compile time?</details>

- [ ] **39. "This session" in Settings always says 0 calculations and 0 errors** · Medium
  - Steps: do a calculation and trigger an error with `(`, `)`, `=` (the display shows `Error`), then open Settings.
  - Expected: `This session: 1 calculations, 1 errors`.
  - Actual: `This session: 0 calculations, 0 errors`.
  <details><summary>Hint 1: where to look</summary>How many <code>SessionTracker</code> objects are there? Look for every place that can create one, starting in <code>Di.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>SessionTracker</code> is annotated <code>@Singleton</code>, so why isn't it one? Look at <code>AppModule</code>: an explicit <code>@Provides</code> takes priority over the <code>@Inject constructor</code>, and that <code>@Provides</code> has no scope. Every injection and every <code>appEntryPoint().sessionTracker()</code> call gets a new instance. The fix can be deleting code.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What does "scoped" actually mean in Dagger, and what's the difference between <code>Provider&lt;T&gt;</code> and <code>Lazy&lt;T&gt;</code>?</details>

- [ ] **40. The "Haptic feedback" setting resets after restarting the app** · Easy
  - Steps: Settings → turn off Haptic feedback → force-stop and reopen → Settings.
  - Expected: it's still off.
  - Actual: it's back on.
  <details><summary>Hint 1: where to look</summary>Which class is really behind <code>SettingsStore</code> when the app runs? Start in <code>Di.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Look at what <code>SettingsModule</code> <code>@Binds</code> <code>SettingsStore</code> to. It's <code>InMemorySettingsStore</code>, which never saves anything. <code>PrefsSettingsStore</code> is the real one. Test and preview fakes shouldn't be bound in the production graph. They belong in the test source set, swapped in with <code>@TestInstallIn</code> or <code>@BindValue</code>.</details>

- [ ] **41. Long-pressing the display to copy the result crashes the app** · Medium
  - Steps: do a calculation, then long-press the big number.
  - Expected: the result is copied and a "Copied …" toast appears.
  - Actual: `UninitializedPropertyAccessException: lateinit property clipboardHelper has not been initialized`.
  <details><summary>Hint 1: where to look</summary>Who creates the <code>CalculatorViewModel</code>, and who is supposed to fill in <code>clipboardHelper</code>?</details>
  <details><summary>Hint 2: cause and fix</summary>Putting <code>@Inject</code> on a field does nothing unless <b>Hilt</b> creates the object, or an <code>@AndroidEntryPoint</code> injects it. <code>CalculatorViewModel</code> is created with <code>remember { CalculatorViewModel() }</code>. The proper fix is <code>@HiltViewModel</code> with constructor injection plus <code>hiltViewModel()</code>, which also fixes #26.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is constructor injection better than field injection?</details>

- [ ] **42. After fixing #41, copying still crashes, now when the toast is shown** · Medium *(you'll only see this after fixing #41)*
  - Steps: long-press the result.
  - Expected: the "Copied …" toast appears.
  - Actual: `NullPointerException: Can't toast on a thread that has not called Looper.prepare()`.
  <details><summary>Hint 1: where to look</summary>On which thread is the toast shown? Follow both dispatchers in <code>ClipboardHelper</code> back to the place that provides them.</details>
  <details><summary>Hint 2: cause and fix</summary>Read <code>AppModule</code> carefully. The function names say one thing, but the qualifiers say another. <code>@MainDispatcher</code> actually provides <code>Dispatchers.IO</code>, and the clipboard write is running on Main.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>How could a test catch a swapped binding like this?</details>

## Room

**Long-press `MR`** to open **Constants**: you can save named numbers (for example `tax = 0.16`) and tap one to insert it into the expression. The constants live in a Room database (`ConstantsDb.kt`), and the dialog is in `ConstantsDialog.kt`. These bugs cover entities, queries, observing data, editing rows and updating the app.

> ⚠️ **#45 makes the list lag behind the database.** After you add, edit or delete a constant, close the dialog and open it again to see what's really stored, or fix #45 first. Also, the calculator clears itself 30 seconds after it opens (#30), so do the calculator part of each test quickly.

- [ ] **43. Tapping a saved constant inserts a slightly wrong number** · Easy
  - Steps: long-press `MR` → Name `tax`, Value `0.16` → Save → Close. Long-press `MR` again, tap `tax = 0.16`, then press `×`, `1`, `0`, `0`, `=`.
  - Expected: `0.16` is inserted and the result is `16`.
  - Actual: `0.1599999964237213` is inserted and the result is `15.999999642372131`, even though the list says `0.16`. Big values lose digits too: `1234567.89` is saved as `1234567.9`.
  <details><summary>Hint 1: where to look</summary>Follow <code>0.16</code> from the text field to the database and back to the display. What type is it at each step?</details>
  <details><summary>Hint 2: cause and fix</summary>Look at the type of <code>value</code> in the <code>Constant</code> entity. It's a <code>Float</code>, which has about 7 significant digits. The list prints the <code>Float</code> itself, and that gets rounded to the short text <code>0.16</code>. When you tap it, it becomes a <code>Double</code>, and the extra digits show up. <code>Double</code> is enough here.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>SQLite stores both <code>Float</code> and <code>Double</code> as <code>REAL</code>, so does changing the Kotlin type need a migration, and what happens to rows that are already saved? How would you store money exactly?</details>

- [ ] **44. Long-pressing a constant to delete it crashes the app** · Easy
  - Steps: save any constant, reopen the dialog, then long-press the constant.
  - Expected: it's deleted.
  - Actual: `IllegalStateException: Cannot access database on the main thread since it may potentially lock the UI for a long period of time.` (After you fix this, the row may still show until you reopen the dialog. That's #45.)
  <details><summary>Hint 1: where to look</summary>Compare <code>deleteById</code> with <code>insert</code> in <code>ConstantsDao</code>, and look at where <code>Constants.delete</code> is called from.</details>
  <details><summary>Hint 2: cause and fix</summary><code>insert</code> is a <code>suspend</code> function, so Room runs it on its own background thread. <code>deleteById</code> is a normal function, and the long-press handler calls it directly on the main thread. Make it <code>suspend</code> and call it from a coroutine.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does Room check this at runtime? Why is <code>allowMainThreadQueries()</code> the wrong answer? Bonus: a destructive action with no confirmation and no undo.</details>

- [ ] **45. A new constant doesn't show up in the list until you reopen the dialog** · Medium
  - Steps: run `adb logcat -s ConstantsDb`. Long-press `MR`, add `tax` = `0.16`, then Save.
  - Expected: `tax = 0.16` appears in the list straight away.
  - Actual: the form clears but the list still says "No constants yet". Close and reopen the dialog and it's there. Logcat prints `Opening constants database` on every open and every save.
  <details><summary>Hint 1: where to look</summary>How many times does logcat print <code>Opening constants database</code>, and how many times would you expect it?</details>
  <details><summary>Hint 2: cause and fix</summary>How many <code>RoomDatabase</code> objects exist? A Room <code>Flow</code> only re-runs its query when a write goes through <b>the same</b> database instance, because change tracking lives inside that instance. Look at <code>ConstantsModule</code> and compare it with bug #39. The <code>@Provides</code> function has no scope, so every call builds a new database. Make it <code>@Singleton</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What does <code>enableMultiInstanceInvalidation()</code> do, and why isn't it the fix here? What does each extra instance cost?</details>

- [ ] **46. Renaming a constant to a name that's already taken deletes it** · Medium
  - Steps: save `tax` = `0.16` and `vat` = `0.08`. Reopen the dialog, tap **Edit** next to `tax`, change the name to `vat`, then tap Update. Close and reopen the dialog.
  - Expected: a "vat already exists" message, and both constants are unchanged.
  - Actual: the message appears, but `tax` is gone.
  <details><summary>Hint 1: where to look</summary>Read <code>Constants.update</code> line by line. What has already been saved when the message appears?</details>
  <details><summary>Hint 2: cause and fix</summary><code>Constants.update</code> does two separate writes. What happens to the first one when the second one throws? Look into <code>@Transaction</code> and <code>withTransaction</code>. Also ask whether "delete, then insert" is the right way to edit a row at all: what happens to its <code>id</code>, and what would <code>@Update</code> do?</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why would switching the insert to <code>OnConflictStrategy.REPLACE</code> hide the message but silently delete <code>vat</code> instead?</details>

- [ ] **47. After updating the app, opening Constants crashes** · Hard
  - Steps: this needs an old build installed first. The first release of the feature had database version 1 and no index on `name`. Its schema is in `app/schemas/…ConstantsDatabase/1.json`.
    1. In `ConstantsDb.kt`, temporarily change `version = 2` to `version = 1`, and remove `indices = [Index(value = ["name"], unique = true)]` from `@Entity`.
    2. `./gradlew installDebug`, open the app, and save a constant.
    3. Undo both edits and run `./gradlew installDebug` again. Don't uninstall the app.
    4. Long-press `MR`.
  - Expected: the dialog opens, and the saved constant is still there.
  - Actual: `IllegalStateException: A migration from 1 to 2 was required but not found.`
  <details><summary>Hint 1: where to look</summary>How does Room know how to turn a version 1 database into a version 2 database? Compare <code>1.json</code> and <code>2.json</code> in <code>app/schemas</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Someone added the unique index and bumped the version, but never told Room how to move existing users from 1 to 2. Look at <code>Migration</code> and <code>addMigrations</code>, or <code>@AutoMigration</code>, which is why the old schema JSON is checked in.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is <code>fallbackToDestructiveMigration()</code> not a fix for users' data? What should a migration do if an old database already has two constants with the same name? How would you test a migration without reinstalling by hand? (Look at <code>MigrationTestHelper</code>.)</details>

**Bad practices in this area**

- [ ] `Constants` is a global object that fetches the DAO through an entry point (built on `MainActivity.instance`) on every call.
- [ ] The composable talks to the DAO directly. There's no repository and no ViewModel, and the query `Flow` is created in the UI.
- [ ] `ConstantsDao` mixes `suspend` and blocking functions without a reason.
- [ ] Validation by catching `SQLiteConstraintException` in the UI, instead of checking first or returning a result.
- [ ] `valueText.toFloatOrNull() ?: 0f` silently saves `0` for bad input, and the Value field doesn't use a number keyboard.
- [ ] The Room entity is used directly as the UI model, and the database name is a hard-coded string.
- [ ] `showConstants` is global mutable state, and the only way to open the dialog is a hidden long-press with no accessibility action.

**Stretch goals**

- [ ] Write a `MigrationTestHelper` test for version 1 → 2 using the exported schemas in `app/schemas`.
- [ ] Write DAO tests with `Room.inMemoryDatabaseBuilder`, including one that proves the edit flow (#46) is atomic.
- [ ] Add a `ConstantsRepository` and a `@HiltViewModel` that exposes the list as a `StateFlow` with `stateIn`.
- [ ] Replace delete-then-insert with `@Update` or `@Upsert`, and explain when each one is right.

## Navigation Compose

The top level of the app still uses the `currentScreen` string (see #8). Inside History, though, there is a small Navigation Compose flow: `HistoryScreen` hosts a `NavHost` with the list as the start destination, and the `›` button on each row opens an entry screen with the expression, the result and a "Delete entry" button. Tapping the row text itself still loads the result into the calculator (#25). These bugs cover passing data between screens, the back stack, and state that belongs to one screen.

> ⚠️ On the entry screen, #51 means you only ever see the **first** entry you opened since the app started. To try #48 on several entries, close the app with Back or force-stop it between tries, or fix #51 first.

- [ ] **48. The entry screen shows a slightly different result than the list** · Medium *(the crash part only shows after fixing #36, and before fixing #21)*
  - Steps: `0`, `.`, `1`, `+`, `0`, `.`, `2`, `=`. Open History and tap `›` on that row. Also try `1`, `÷`, `3`, `=`.
  - Expected: the entry screen shows the same result as the list, `0.30000000000000004`.
  - Actual: it shows `0.30000001192092896`. `1÷3` shows `0.3333333432674408` instead of `0.3333333333333333`. And once #36 is fixed, tapping `›` on `999+1 = 1,000` crashes with `IllegalArgumentException: Navigation destination that matches route detail/999+1/1,000 cannot be found in the navigation graph`.
  <details><summary>Hint 1: where to look</summary>Look at how the route is built in <code>HistoryList</code> and how the <code>result</code> argument is declared in <code>HistoryScreen</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The formatted display text is squeezed into a <code>Float</code>, which has about 7 significant digits, and <code>1,000</code> isn't a valid float at all, so the route doesn't match any destination. The lost digits are the same lesson as #43, but the route is the bigger problem. What should a route carry: display text, or a stable ID the next screen can use to look the data up?</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Think about characters like <code>/</code>, <code>?</code>, <code>#</code> and <code>%</code> in a string route, and how type-safe routes (<code>@Serializable</code> classes) change this.</details>

- [ ] **49. A quick double tap on `›` opens the entry screen twice** · Medium
  - Steps: History → double-tap `›` on any row quickly → press system Back.
  - Expected: one Back press returns to the list.
  - Actual: you're still on the entry screen. You need to press Back twice.
  <details><summary>Hint 1: where to look</summary>What happens if a second tap arrives while the first transition is still running? Look at the <code>›</code> button in <code>HistoryList</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Every tap calls <code>navigate()</code>, and nothing stops the second one while the first transition is still running. Compare <code>launchSingleTop = true</code> with ignoring clicks unless the current back stack entry is <code>RESUMED</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary><code>launchSingleTop</code>, or ignoring clicks unless the entry is <code>RESUMED</code>: which one fits a detail screen whose argument changes? Interviewers like this one because it's a real crash-report and QA favourite.</details>

- [ ] **50. Deleting an entry leaves a blank History screen** · Medium
  - Steps: History → `›` on any row → Delete entry.
  - Expected: you're back on the list, and the entry is gone.
  - Actual: everything under the "All calculations" label is empty. Back exits the app. The list only comes back after you switch to Calc and back to History.
  <details><summary>Hint 1: where to look</summary>Read the <code>popBackStack</code> call in <code>HistoryDetail</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>What does <code>inclusive = true</code> do to the start destination, and what does a <code>NavHost</code> draw when its back stack is empty? With <code>inclusive = true</code> the list is popped too, so the back stack is empty and the <code>NavHost</code> has nothing to draw. A plain <code>popBackStack()</code> goes back to the list.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain the difference between <code>popBackStack()</code>, <code>popBackStack(route, inclusive)</code>, <code>navigateUp()</code> and <code>navigate(…) { popUpTo(…) }</code>.</details>

- [ ] **51. The entry screen always shows the first entry you opened** · Medium
  - Steps: do `2+2=` and `5×6=`. History → `›` on `2+2 = 4` → Back → `›` on `5×6 = 30`.
  - Expected: the second entry screen shows `5×6` and `30`.
  - Actual: it still shows `2+2` and `4`. Rotating doesn't help. It only resets when you leave the app with Back or the process dies.
  <details><summary>Hint 1: where to look</summary>Where is <code>HistoryDetailViewModel</code> created, and which <code>ViewModelStoreOwner</code> is in scope there?</details>
  <details><summary>Hint 2: cause and fix</summary>A <code>viewModel()</code> call outside the <code>NavHost</code> is owned by the Activity, so every entry screen shares one instance, and the "don't load twice" guard does the rest. Inside a <code>composable { }</code> destination, the owner is the <code>NavBackStackEntry</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>When do you want each scope? Why is reading the argument from <code>SavedStateHandle</code> better than passing it into a <code>load()</code> function?</details>

- [ ] **52. The "‹ Back" link and the "Calculation" title never appear on the entry screen** · Medium
  - Steps: History → `›` on any row. Rotate the device too.
  - Expected: the label above the content changes to "Calculation", and a "‹ Back" link appears next to it.
  - Actual: it always says "All calculations", and there's no "‹ Back" link.
  <details><summary>Hint 1: where to look</summary>What would make <code>HistoryHeader</code> recompose when you navigate?</details>
  <details><summary>Hint 2: cause and fix</summary><code>HistoryHeader</code> reads <code>navController.currentDestination</code> during composition. That's a plain property, not Compose state, so nothing recomposes the header when you navigate. And on the first composition the graph isn't even set yet. Which <code>NavController</code> API gives you the current back stack entry as <code>State</code>? (Look up <code>currentBackStackEntryAsState()</code>.)</details>

**Bad practices in this area**

- [ ] String routes (`"detail/{expression}/{result}"`) are built by hand with string concatenation and compared as strings in several places. Use `@Serializable` route classes (type-safe navigation).
- [ ] `NavController` is passed down into `HistoryList` and `HistoryDetail`. Screens should take lambdas such as `onOpenEntry(id)` and `onBack()`, so they can be previewed and tested without navigation.
- [ ] `HistoryDetailViewModel` has no `SavedStateHandle` and gets its data through a `load()` call from a `LaunchedEffect`, with a hand-rolled `loaded` flag.
- [ ] Deleting an entry changes `HistoryManager.items` straight from a click handler in the UI.
- [ ] Two navigation systems live side by side: the global `currentScreen` string and a nested `NavHost`.

**Stretch goals**

- [ ] Replace `currentScreen` with a single app-level `NavHost` (Calc, History, Settings) and keep History's detail as a nested graph. Make sure Back works everywhere (#8).
- [ ] Migrate the app to [Navigation 3](https://android-developers.googleblog.com/2025/11/jetpack-navigation-3-is-stable.html), stable since November 2025. You own the back stack as a plain list of keys, and `NavDisplay` shows it. Do #48–#52 with Navigation Compose first, then compare: which of those bugs could still happen, and where does a ViewModel live now?
- [ ] Write a Compose UI test with `TestNavHostController` that opens an entry, deletes it, and checks that the back stack still holds the list.

## Testing

The app now has a small test suite, but the tests have bugs of their own. Some fail for the wrong reason, some pass when they shouldn't, and one can't even start. These bugs are in the **test code and test setup**. The fix is usually a better test, sometimes plus a change that makes the app code testable.

Run the JVM unit tests with `./gradlew testDebugUnitTest` (report: `app/build/reports/tests/testDebugUnitTest/index.html`). Run the device tests with an emulator or device connected: `./gradlew connectedDebugAndroidTest` (report: `app/build/reports/androidTests/connected/debug/index.html`). Add `--tests "*CalculatorTest*"` to run one unit test class, or `-Pandroid.testInstrumentationRunnerArguments.class=com.interviewprep.brokencalc.SessionTrackerTest` to run one device test class.

> ⚠️ **Some failures are honest.** These tests are correct and fail because of app bugs, so they are *not* test bugs: `CalculatorTest.subtractionIsLeftToRight` and `divisionIsLeftToRight` fail until you fix #14, and `CalculatorTest.pointOnePlusPointTwo` fails until you fix #15. `SessionTrackerTest.sessionTrackerIsASingleton` fails until you fix #39, but you'll only get that far after fixing #57.

- [ ] **53. `CalculatorFormatTest` crashes before it checks anything** · Medium
  - Steps: `./gradlew testDebugUnitTest --tests "*CalculatorFormatTest*"`.
  - Expected: `format(4.0)` returns `"4"` and `format(0.5)` returns `"0.5"`, so both tests pass.
  - Actual: both tests fail with `kotlin.UninitializedPropertyAccessException: lateinit property prefs has not been initialized`. The fix should let `Calculator.format` run in a plain JVM test with no Activity, and let the test choose the number of decimal places.
  <details><summary>Hint 1: where to look</summary>Follow the stack trace into <code>Calculator.format</code>. What does it read, and who sets that?</details>
  <details><summary>Hint 2: cause and fix</summary>A function that reaches into a static <code>lateinit</code> has a hidden input the test can't see or control. Make the input explicit, for example a parameter. Resist "fixing" the test by assigning <code>MainActivity.prefs</code> a fake: that global then leaks into every other test in the same JVM.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What makes code hard to unit test?</details>

- [ ] **54. `divideByZeroIsAnError` passes even though `5 ÷ 0` gives `Infinity`** · Easy *(reproduce this before fixing #9)*
  - Steps: `./gradlew testDebugUnitTest --tests "*CalculatorTest.divideByZeroIsAnError*"`. Then press `5`, `÷`, `0`, `=` in the app (#9).
  - Expected: the test fails until #9 is fixed, with the message `5÷0 should not give a number`.
  - Actual: the test passes, although the app is broken. The fix should make the test fail today and pass only once dividing by zero is really an error. If you already fixed #9, put the old behaviour back for a moment: the test should fail, and right now it doesn't.
  <details><summary>Hint 1: where to look</summary>What does <code>fail()</code> actually do to stop a test? And what is the <code>catch</code> block catching?</details>
  <details><summary>Hint 2: cause and fix</summary><code>fail()</code> throws an <code>AssertionError</code>. That's a <code>Throwable</code>, so the test's own <code>catch (e: Throwable)</code> swallows it and the test passes. Look at <code>assertThrows</code>, and think about which exact exception #9's fix should throw.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>A test that can't fail is worse than no test, because it gives you false confidence. Check that a test fails at least once before you trust it.</details>

- [ ] **55. `previewShowsResultWhileTyping` fails even though the test "skips" the delay** · Hard *(reproduce this before fixing #29)*
  - Steps: `./gradlew testDebugUnitTest --tests "*CalculatorViewModelTest*"`.
  - Expected: after `2`, `+`, `3` and `advanceUntilIdle()`, `vm.preview` is `"5"`.
  - Actual: `org.junit.ComparisonFailure: expected:<[5]> but was:<[]>`. It still fails after you fix #53. The fix should make the test control the preview coroutine, so it passes right away with no real waiting and no `Thread.sleep`.
  <details><summary>Hint 1: where to look</summary>The test sets <code>Dispatchers.setMain</code> and uses <code>runTest</code>, so it looks right. But which scope and dispatcher does <code>updatePreview()</code> actually launch on?</details>
  <details><summary>Hint 2: cause and fix</summary>Virtual time only controls coroutines that run on the test's scheduler. The ViewModel has to let the test in, for example with <code>viewModelScope</code> or an injected dispatcher.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>How do you test code that uses <code>delay</code>? A common follow-up is a reusable <code>MainDispatcherRule</code>.</details>

- [ ] **56. `tenMinusFiveMinusTwoIsThree` passes even though the app shows `7`** · Hard *(reproduce this before fixing #14)*
  - Steps: `./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.interviewprep.brokencalc.CalculatorScreenTest`. Then do `10 − 5 − 2 =` by hand (#14).
  - Expected: the test fails until #14 is fixed.
  - Actual: both UI tests pass, although the app is broken. The fix should check the number on the **display**, and should wait until the result has arrived. If you already fixed #14, the test is now "right" by luck: put the bug back for a moment and see that it still passes.
  <details><summary>Hint 1: where to look</summary>Which node does <code>onNodeWithText("3")</code> find? Look at the screen: how many things say "3"?</details>
  <details><summary>Hint 2: cause and fix</summary>The test finds the <code>3</code> key, which is always there. It never looks at the display. Once the finder is fixed, try it again: what does the display show at the moment of the check? <code>waitForIdle()</code> only waits for Compose and Espresso. It knows nothing about a <code>GlobalScope</code> coroutine with a <code>delay</code>. Look at <code>Modifier.testTag</code>, <code>onNodeWithTag</code>, <code>waitUntil</code>, and idling resources.</details>

- [ ] **57. The Hilt test can't start: "cannot use a @HiltAndroidApp application"** · Hard
  - Steps: `./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.interviewprep.brokencalc.SessionTrackerTest`.
  - Expected: Hilt injects two `SessionTracker`s and the test runs its assertion.
  - Actual: `IllegalStateException: Hilt test, com.interviewprep.brokencalc.SessionTrackerTest, cannot use a @HiltAndroidApp application but found com.interviewprep.brokencalc.CalcApp.` The fix should let the test's assertion run. It will then fail honestly because of #39.
  <details><summary>Hint 1: where to look</summary>Which <code>Application</code> class does the test runner create? Read <code>HiltTestRunner</code> and the <code>testInstrumentationRunner</code> line in <code>app/build.gradle.kts</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Hilt tests need a test application so every test gets a fresh component that it can replace parts of. The runner should create <code>HiltTestApplication</code> instead of <code>CalcApp</code>. Heads up: once every test runs on that application, <code>CalculatorScreenTest</code> starts failing with <code>The component was not created</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does <code>CalculatorScreenTest</code> start failing then? Buttons call <code>appEntryPoint()</code>. What does that tell you about service locators?</details>

**Bad practices in this area**

- [ ] Tests reach into global singletons (`Calculator`, `HistoryManager`, `Memory`) and never reset them, so the order they run in could change the result.
- [ ] No `MainDispatcherRule`: every coroutine test class sets and resets `Dispatchers.Main` by hand.
- [ ] UI tests find nodes by visible text instead of `testTag` or content description, so they break when copy changes and can match the wrong node.
- [ ] `assertEquals(Double, Double, 0.0)`: an exact comparison of floating-point numbers.
- [ ] Only happy paths are tested. There are no tests for edge cases such as empty input, `⌫` on an empty display, or `=` pressed twice.
- [ ] No fakes for storage: nothing in the app can run in a test without a real `SharedPreferences`.

**Stretch goals**

- [ ] Write a `MainDispatcherRule` and use it in every ViewModel test.
- [ ] Parameterise the `Calculator` tests (JUnit `Parameterized`) so each math bug is one row in a table.
- [ ] Make every UI test a `@HiltAndroidTest` and replace `SettingsStore` with `@BindValue` or `@TestInstallIn`.
- [ ] Add screenshot or golden tests for the keypad in light and dark mode.

## Networking (Retrofit / OkHttp)

The `$` button in the top bar opens a small currency converter. It converts the number on the display from USD, EUR or MXN using the free [Frankfurter](https://frankfurter.dev) API. It's built with Retrofit, OkHttp and kotlinx.serialization, and wired up with Hilt in `NetworkModule.kt`. Watch the traffic with `adb logcat -s okhttp.OkHttpClient`. The exact rates change every day, so your numbers will differ from the ones below.

> ⚠️ **#58 crashes the converter as soon as it opens.** Fix it first. #59–#62 only show up after that.

- [ ] **58. Opening the currency converter crashes the app** · Easy
  - Steps: type `100`, then tap `$` in the top bar.
  - Expected: a dialog shows 100 USD in EUR and MXN.
  - Actual: the app crashes with `SecurityException: Permission denied (missing INTERNET permission?)`.
  <details><summary>Hint 1: where to look</summary>Which permission does every app that talks to a server need, and where is it declared?</details>
  <details><summary>Hint 2: cause and fix</summary>The app never declares <code>android.permission.INTERNET</code> in its manifest. It's a "normal" permission, so there's no runtime prompt.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does this only fail at runtime? Bonus: on older Android versions the same mistake can show up as an <code>IOException</code> instead (for example <code>SocketException: socket failed: EPERM</code>), and then the dialog's <code>catch</code> would show "No internet connection" on a phone that is online. Why is that message misleading?</details>

- [ ] **59. Tapping "Retry" in the converter crashes the app** · Easy *(you'll only see this after fixing #58)*
  - Steps: turn on airplane mode (`adb shell cmd connectivity airplane-mode enable`). Type `100`, tap `$`. The dialog shows "No internet connection". Tap **Retry**. Turn airplane mode off again afterwards (`… airplane-mode disable`).
  - Expected: it tries again and shows the error again, without freezing or crashing.
  - Actual: the app crashes with `android.os.NetworkOnMainThreadException`.
  <details><summary>Hint 1: where to look</summary>Compare how the <code>LaunchedEffect</code> calls <code>loadRates</code> with how the Retry button calls it. Which thread runs a click handler?</details>
  <details><summary>Hint 2: cause and fix</summary><code>Call.execute()</code> blocks the calling thread. The first load is wrapped in <code>withContext(Dispatchers.IO)</code>. Retry calls <code>loadRates</code> directly, on the main thread.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Compare <code>execute()</code> vs <code>enqueue()</code> vs a <code>suspend</code> function in the Retrofit interface, and where retry logic should live (a ViewModel with <code>viewModelScope</code>, not the composable).</details>

- [ ] **60. Converting `0` crashes the app** · Medium *(you'll only see this after fixing #58)*
  - Steps: force-stop and reopen the app, so nothing is cached. With the display at `0`, tap `$`. Also try it with an unfinished expression such as `5+3` on the display.
  - Expected: a friendly message such as "Enter a number above 0", ideally without sending a request at all.
  - Actual: the app crashes with `NullPointerException` in `loadRates`. The OkHttp log shows `<-- 422` and `{"message":"invalid amount"}`.
  <details><summary>Hint 1: where to look</summary>What does <code>Response.body()</code> return when the status code isn't 2xx?</details>
  <details><summary>Hint 2: cause and fix</summary>For a 422 it returns <code>null</code>. <code>!!</code> turns that into a crash, and the <code>catch</code> only handles <code>IOException</code>. Also, why is the amount <code>0</code> for <code>5+3</code>? Look at <code>toDoubleOrNull() ?: 0.0</code>. An expression isn't a number, so the app asks the server to convert <code>0</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>With a <code>suspend</code> Retrofit function you'd get an <code>HttpException</code> instead. How would you turn network errors, HTTP errors and bad input into one UI state (Loading / Success / Error)?</details>

- [ ] **61. Switching the converter to EUR or MXN crashes the app** · Medium *(you'll only see this after fixing #58)*
  - Steps: type `100`, tap `$`, then tap **EUR** (or **MXN**) at the top of the dialog.
  - Expected: it shows 100 EUR in USD and MXN.
  - Actual: the app crashes with `kotlinx.serialization.MissingFieldException: Field 'EUR' is required for type with serial name '…Rates', but it was missing at path: $.rates` (`'MXN'` if you tapped MXN).
  <details><summary>Hint 1: where to look</summary>Put the response body from the OkHttp log next to the <code>Rates</code> class. Which currency does the API leave out, and which fields are required?</details>
  <details><summary>Hint 2: cause and fix</summary>The API leaves out the currency you convert <b>from</b>, but <code>eur</code> and <code>mxn</code> have no default value, so both must be there. <code>kotlinx.serialization</code> throws when one is missing.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does it work for USD? Why doesn't the <code>catch (e: IOException)</code> catch it? <code>ignoreUnknownKeys</code> only helps with <i>extra</i> keys, not <i>missing</i> ones. How would you model a JSON object whose keys depend on the request?</details>

- [ ] **62. Converting a different number shows the old result** · Easy *(you'll only see this after fixing #58)*
  - Steps: force-stop and reopen the app. Type `100`, tap `$` (shows about `1812 MXN`), then **Close**. Press `C`, type `5`, tap `$` again.
  - Expected: about `90 MXN` for 5 USD.
  - Actual: the title says "Convert 5", but it still shows the result for 100. The OkHttp log shows no new request.
  <details><summary>Hint 1: where to look</summary>The request includes the amount, so what is <code>rateCache</code> keyed by?</details>
  <details><summary>Hint 2: cause and fix</summary>It's keyed by the currency only, so 100 USD and 5 USD share one entry. A cache key has to include everything that changes the response. The other option is to cache the rate for 1 unit and multiply locally.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>When does this cache ever expire, and is a plain <code>HashMap</code> safe when it's written from <code>Dispatchers.IO</code> and read from the main thread? Compare in-memory cache vs OkHttp's HTTP cache (<code>Cache-Control</code>) vs a database, and cache invalidation.</details>

**Bad practices in this area**

- [ ] The `@Provides` functions in `NetworkModule` aren't `@Singleton`, so every `ratesApi()` call builds a new `Retrofit` and a new `OkHttpClient`, each with its own connection pool and threads.
- [ ] `HttpLoggingInterceptor.Level.BODY` is on in every build, release too. It logs full responses (a privacy risk) and slows requests down. Tie it to `BuildConfig.DEBUG`.
- [ ] A blocking `Call<T>` with `execute()`, wrapped in `withContext(Dispatchers.IO)`, instead of a `suspend` function in the Retrofit interface.
- [ ] The composable fetches its own dependencies with `EntryPointAccessors` and does the networking itself. There's no ViewModel, no repository, and no single UI state (three separate `var`s instead).
- [ ] Global mutable state again: `showConverter`, `converterAmount` (written during composition in `CalculatorScreen`) and a global `rateCache` that never expires.
- [ ] Every `IOException` is shown as "No internet connection". Nothing checks connectivity, and the real cause is only in logcat.
- [ ] `Double` for money, `String.format` without a `Locale`, and a hard-coded base URL, currency list, strings and colours.

**Stretch goals**

- [ ] Write JVM tests for `RatesApi` with `MockWebServer` (already a test dependency): a 200 response, a 422, the EUR-based body from #61, and malformed JSON.
- [ ] Move the converter to a `@HiltViewModel` that exposes `StateFlow<ConverterUiState>`, with `suspend` Retrofit calls and a repository that owns the cache.
- [ ] Show the last cached rates with their date when offline, and use `ConnectivityManager` to tell "offline" apart from other errors.

## Lifecycle and process death

These bugs are about what happens when the Activity stops, gets recreated, or when Android kills the whole process in the background. A classic interview question is "what survives a rotation, and what survives process death?"

To shake the emulator, run `adb emu sensor set acceleration 0:40:0` and then `adb emu sensor set acceleration 0:9.81:0`. On a real phone, just shake it.

To simulate process death: press Home, run `adb shell am kill com.interviewprep.brokencalc`, then reopen the app from Recents (or with `adb shell am start -n com.interviewprep.brokencalc/.MainActivity`). You can also use the "Terminate application" button in Android Studio's Logcat while the app is in the background. A force-stop is **not** the same thing, because it throws away the saved state too.

> ⚠️ **#67 crashes the app** when it rotates or goes to the background after a shake. While you test #63, switch screens with the top bar instead of rotating, or shake twice (clear, then restore) before you rotate.

> ⚠️ The "Welcome back" toasts are long and they queue up, so with #64 they can keep showing for a while. `adb logcat -s WelcomeBack` makes them easier to count.

- [ ] **63. One shake fires several times, even on other screens** · Medium
  - Steps: run `adb logcat -s Shake`. Open History, go back to Calc, and do that once more. Type `12`, then shake.
  - Expected: one `Shake detected` line and one toast per shake. Shaking on History does nothing.
  - Actual: one line per visit to the calculator (3 here). Open History and shake: the "Cleared" or "Restored" toasts still show up. `adb shell dumpsys sensorservice` lists one accelerometer connection from `ShakeToClearKt` for every visit.
  <details><summary>Hint 1: where to look</summary>Look at the <code>DisposableEffect</code> in <code>ShakeToClear.kt</code>. What is <code>onDispose</code> for?</details>
  <details><summary>Hint 2: cause and fix</summary><code>onDispose</code> is empty, so the sensor listener is never unregistered. Every old listener also holds on to its old <code>vm</code> and the <code>Context</code> it captured. After a rotation that context is a destroyed Activity, which is a memory leak.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Should a sensor keep running while the app is in the background? Compare tying it to composition with tying it to <code>ON_START</code>/<code>ON_STOP</code>, for example with <code>LifecycleStartEffect</code>.</details>

- [ ] **64. The "Welcome back" toast shows up over and over** · Medium
  - Steps: open the app, type `123`, press Home, wait at least 5 seconds, then come back. Watch `adb logcat -s WelcomeBack`.
  - Expected: one "Welcome back!" toast.
  - Actual: four toasts, each with a different "Last input" (`0`, `1`, `12`, `123`). The more you type before leaving, the more toasts you get.
  <details><summary>Hint 1: where to look</summary>Which line of <code>WelcomeBack</code> adds the lifecycle observer, and how often does that line run?</details>
  <details><summary>Hint 2: cause and fix</summary><code>WelcomeBack</code> calls <code>lifecycle.addObserver</code> directly in the composable body. That runs on every recomposition, and nothing ever calls <code>removeObserver</code>. Each observer captured the <code>lastInput</code> from its own recomposition, which is why the texts differ. Side effects belong in effects: <code>DisposableEffect(lifecycleOwner)</code> with <code>removeObserver</code> in <code>onDispose</code>, or <code>LifecycleEventEffect</code> from <code>lifecycle-runtime-compose</code>. Once there's only one observer, how does it see the latest <code>lastInput</code>? (Look up <code>rememberUpdatedState</code>.)</details>

- [ ] **65. "Active time" keeps counting while the app is in the background** · Medium
  - Steps: open the app and wait 10 seconds. Press Home, wait 15 seconds, then come back and read "Active time" in the toast. You can also watch `adb logcat -s UsageTimer` after pressing Home.
  - Expected: about 10 s. The timer pauses while the app isn't visible.
  - Actual: about 25 s. `UsageTimer` keeps logging every second while the app is in the background.
  <details><summary>Hint 1: where to look</summary>What is supposed to stop the timer when the app goes to the background? Look at <code>startUsageTimer()</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>startUsageTimer()</code> collects a flow inside <code>lifecycleScope.launch</code>. <code>lifecycleScope</code> is only cancelled in <code>onDestroy</code>, so the collection keeps going while the Activity is stopped. Look at <code>repeatOnLifecycle(Lifecycle.State.STARTED)</code>, <code>flowWithLifecycle</code>, and <code>collectAsStateWithLifecycle</code> in Compose. Watch out: where you declare <code>last</code> matters. If it lives outside the restarted block, the first tick after coming back still adds the whole gap.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain why <code>launchWhenStarted</code> was deprecated.</details>

- [ ] **66. After process death, "Welcome back" says you were away for about 20,000 days** · Medium
  - Steps: open the app, press Home, run `adb shell am kill com.interviewprep.brokencalc`, then reopen the app from Recents.
  - Expected: the toast shows how long you were really gone (a few seconds).
  - Actual: "Welcome back! You were away 20726 days", which is the time since 1 January 1970.
  <details><summary>Hint 1: where to look</summary>About 20,000 days ago it was 1970, so which time was <code>0</code>? Look at the two pieces of state in <code>WelcomeBack.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Half of this feature's state survives process death and half doesn't. <code>wasAway</code> is in <code>rememberSaveable</code>, so it comes back from the saved-instance <code>Bundle</code>. <code>leftAt</code> is a plain top-level <code>var</code>, so the new process starts it at <code>0</code> again. A force-stop hides the bug because it throws away the saved state too.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Which of <code>remember</code>, <code>rememberSaveable</code>, <code>SavedStateHandle</code> and disk storage survive a rotation, process death, and a force-stop? Why doesn't your calculator input come back either (see #26)?</details>

- [ ] **67. After a shake, rotating or leaving the app crashes it** · Medium
  - Steps: type `23`, shake once so the display clears, then rotate the device or press Home.
  - Expected: the app keeps running, and shaking again after a rotation still brings back `23`.
  - Actual: `IllegalStateException: MutableState(value=ClearedInput(text=23, …)) cannot be saved using the current SaveableStateRegistry.` Shaking a second time before you leave (so the display is restored) avoids the crash.
  <details><summary>Hint 1: where to look</summary>What kind of values can <code>rememberSaveable</code> save? Look at what <code>ShakeToClear</code> gives it.</details>
  <details><summary>Hint 2: cause and fix</summary><code>rememberSaveable</code> can only hold what fits in a <code>Bundle</code>: primitives, <code>String</code>, <code>Parcelable</code>, <code>Serializable</code> and so on. <code>ClearedInput</code> is a plain data class. The check happens when the state is <b>saved</b> in <code>onSaveInstanceState</code>, not when you write to it, so everything looks fine until then. Fix it with <code>@Parcelize</code> (needs the <code>kotlin-parcelize</code> plugin), a custom <code>Saver</code> (<code>listSaver</code> or <code>mapSaver</code>), or by saving only the <code>String</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why can't the compiler catch this?</details>

**Bad practices in this area**

- [ ] Listeners, lifecycle observers and flow collection are started with no matching stop. Every "register" needs an "unregister" at the mirrored lifecycle point (`onStart`/`onStop`, or composition enter/leave).
- [ ] Sensor listeners and observers capture an Activity `Context` and outlive it.
- [ ] Top-level `var`s (`leftAt`, `activeMillis`) hold state that should be saved or persisted.
- [ ] Durations are measured with the wall clock (`System.currentTimeMillis()`), which jumps when the user changes the time. `SystemClock.elapsedRealtime()` doesn't.
- [ ] A ticker logs every second, forever.

**Stretch goals**

- [ ] Write a Compose UI test with `StateRestorationTester` that catches #67 without rotating a device.
- [ ] Turn on "Don't keep activities" in Developer options and use the app normally. What else loses state?
- [ ] Use `ActivityScenario.recreate()` in an instrumented test to check that the shake undo survives a configuration change.
- [ ] Add LeakCanary and confirm that #63 leaks the old Activity after a rotation.

## Performance and recomposition

None of these crash anything. The app just does more work than it needs to, does it on the wrong thread, or does it at the wrong time. In an interview "it feels slow" isn't an answer, so each bug comes with a way to **measure** it:

- Android Studio's **Layout Inspector**, with "Show recomposition counts" turned on.
- `adb shell dumpsys gfxinfo com.interviewprep.brokencalc` for frame times. Add `reset` to start counting from zero.
- `adb shell am start -W -n com.interviewprep.brokencalc/.MainActivity` for startup time (`TotalTime`).
- **StrictMode**, which debug builds now turn on. It logs to `adb logcat -s StrictMode`.

The numbers below come from an API 37 emulator on a fast laptop. A cheap phone will be several times slower.

> ⚠️ Once you leave the calculator screen, #31 floods logcat and can push StrictMode lines out of the buffer. Check logcat right after a fresh start, or fix #31 first. #68 only shows while the gray preview is visible, and #29 sometimes hides the preview. Try again if it disappears.

- [ ] **68. The app stays busy while the `=` key glows, even when you do nothing** · Hard
  - Steps: type `2`, `+`, `3` and wait for the gray `= 5` preview. The `=` key starts to pulse. Don't touch anything, and watch the recomposition count of the `CalcButton` for `=` in Layout Inspector.
  - Expected: the button recomposes when the pulse starts and when it stops, and the count doesn't move in between.
  - Actual: the count goes up by about 60 every second (we saw about 190 in 3 seconds of doing nothing). Every other key stays at 0. It goes on for as long as the preview is showing.
  <details><summary>Hint 1: where to look</summary>Where is the animated value read: in the composable body, or inside a lambda that runs later?</details>
  <details><summary>Hint 2: cause and fix</summary>Here it's read in the body, so every new value recomposes the button. But the pulse only changes how the key is drawn. Compose has three phases: composition, layout and drawing. A value that only changes how something is <i>drawn</i> can be read in the draw phase, for example in <code>Modifier.drawBehind { }</code> or <code>Modifier.graphicsLayer { alpha = … }</code>, and then composition and layout are skipped for every frame. With that change the count stays still while the key keeps pulsing.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What does "deferring state reads" mean, and why might a composable take a <code>() -&gt; Float</code> instead of a <code>Float</code>?</details>

- [ ] **69. Scrolling the History list does extra work on every frame** · Medium
  - Steps: do about 20 calculations so the History list is longer than the screen. Open History and scroll down until "↑ Top" appears next to "Clear history". Watch `ScrollToTopButton` in Layout Inspector while you scroll up and down.
  - Expected: it recomposes when it appears and when it disappears, and not in between.
  - Actual: the count goes up on every frame of the scroll. One swipe gave about 50 recompositions, even though the button appeared only once.
  <details><summary>Hint 1: where to look</summary>What does <code>ScrollToTopButton</code> read, and how often does that value change while you scroll?</details>
  <details><summary>Hint 2: cause and fix</summary><code>scrollState.value</code> changes on every scrolled pixel, but the button only cares whether it's above 300. Which API turns a state that changes often into one that only changes when the <i>result</i> changes? Know when <code>derivedStateOf</code> is worth it and when it's just overhead (it isn't needed when the input and the output change at the same rate).</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What would happen if <code>scrollState.value</code> were read one level higher, in <code>HistoryList</code>?</details>

- [ ] **70. Every key press makes the UI stutter** · Medium
  - Steps: run `adb shell dumpsys gfxinfo com.interviewprep.brokencalc reset`. Type `1`, `2`, `3`, `C`, `4`, `5`, `6`, `C`, `7`, `8` at a normal pace, then run `adb shell dumpsys gfxinfo com.interviewprep.brokencalc`. You can also record a CPU trace or watch allocations in the Android Studio profiler.
  - Expected: a key press costs a few milliseconds on the main thread. The 99th percentile frame time stays around 20 ms.
  - Actual: every key press spends about 35–55 ms on the main thread. The 99th percentile goes up to about 65 ms, compared with about 20 ms without this bug, and the frame for each key press takes 50–65 ms. The profiler shows a new 2 MB allocation on every key press, a `Bitmap` of 1079 × 473 pixels on the emulator.
  <details><summary>Hint 1: where to look</summary>Look at <code>rememberLcdTexture</code>. What does the texture actually depend on, and what is it keyed on?</details>
  <details><summary>Hint 2: cause and fix</summary>It's keyed on the display text, but the drawing never uses the text. So every key press builds a new bitmap. A <code>remember</code> key should list exactly the inputs of the calculation, no more and no fewer. Then ask whether this work belongs in composition at all. It could be drawn directly with <code>drawBehind</code> and a <code>Brush</code>, or built once off the main thread.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Bonus: <code>setPixel</code> in a loop vs <code>setPixels</code> with an <code>IntArray</code>, and what happens to the texture's width after a rotation.</details>

- [ ] **71. StrictMode logs disk violations on every key press** · Medium
  - Steps: start the app fresh, run `adb logcat -s StrictMode`, then type a few digits.
  - Expected: no StrictMode output while typing.
  - Actual: every key press logs several `DiskReadViolation`s and a `DiskWriteViolation`, each taking a few milliseconds and each with a stack trace.
  <details><summary>Hint 1: where to look</summary>Follow the stack trace to <code>InputLog.record</code> and the <code>LaunchedEffect</code> in <code>CalculatorScreen</code> that calls it. The comment says "in the background". Which thread does a <code>LaunchedEffect</code> run on?</details>
  <details><summary>Hint 2: cause and fix</summary>A coroutine isn't a thread: this one runs on the main thread until something switches it, for example <code>withContext(Dispatchers.IO)</code>. The whole file is read, rewritten and <code>fsync</code>ed every time the display changes. After that, think about the design. Rewriting the whole file on every key press, an <code>fsync</code> on every write, and two quick key presses could write at the same time. Would appending, batching or <code>debounce</code> be better?</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does an app need a file with everything the user typed?</details>

- [ ] **72. The app takes about half a second longer to open, and rotating freezes it** · Medium
  - Steps: run `adb shell am force-stop com.interviewprep.brokencalc`, then `adb shell am start -W -n com.interviewprep.brokencalc/.MainActivity`, a few times, and read `TotalTime`. Then rotate the device.
  - Expected: startup is as fast as the app can draw its first frame, and rotating is instant.
  - Actual: `TotalTime` is about 1.4 s instead of about 0.85 s, and the screen freezes for 0.7–1 s on every rotation.
  <details><summary>Hint 1: where to look</summary>What runs before the first frame? Look at <code>startupTasks()</code>, which <code>MainActivity.onCreate</code> calls.</details>
  <details><summary>Hint 2: cause and fix</summary>Before the first frame, the main thread evaluates the same expression 120,000 times. Is "warming up the JIT" by hand a real fix for a slow first calculation? Anything in <code>onCreate</code> delays the first frame, and <code>onCreate</code> runs again after every configuration change.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain how you'd measure startup (<code>am start -W</code>, the <code>Displayed</code> line in logcat, Macrobenchmark), what Baseline Profiles do, and how you'd delay or move startup work (lazy initialisation, a background thread, the App Startup library).</details>

**Bad practices in this area**

- [ ] StrictMode only logs (`penaltyLog()`), so violations pile up and nobody notices. Consider `penaltyDialog()` or `penaltyDeath()` in debug builds, and a `VmPolicy` as well (leaked closeables, leaked activities).
- [ ] `CalcRow` gets a new `listOf(…)` on every recomposition, so it can never be skipped. The Compose compiler reports show which composables are skippable and which parameters are unstable.
- [ ] The display width comes from `LocalConfiguration.screenWidthDp` and the height `180.dp` is duplicated in `LcdTexture.kt`, instead of using the size that's actually drawn (`size` inside `drawBehind`, or `onSizeChanged`).
- [ ] Magic numbers everywhere: the `300` px scroll threshold, 50 log lines, 120,000 warm-up rounds.
- [ ] No performance tests at all: no Macrobenchmark, no Baseline Profile, no `JankStats`.

**Stretch goals**

- [ ] Turn on the Compose compiler reports (`composeCompiler { reportsDestination = … }`) and read what they say about `CalcButton` and `CalcRow`.
- [ ] Add a Macrobenchmark module that measures cold startup and a "type 20 keys" scenario with `FrameTimingMetric`. Then add a Baseline Profile and compare.
- [ ] Track jank in the app with `JankStats` and log the slow frames with the current screen as state.

## WorkManager

The app now backs up your history to a file (`files/history_backup.txt`). A "daily backup" is scheduled every time the app starts, and Settings has a **History backup** section with a "Back up now" button and a status line. The code is in `BackupWorker.kt`, `BackupSection.kt` and `CalcApp.kt`. These bugs cover setup, scheduling, constraints, and running while the app is closed.

> ⚠️ The backup controls live in Settings, so **fix #38 first**. #77 only shows up after #73 is fixed.

> ⚠️ Most of these depend on whether the device is charging. On an emulator you can fake it: plug in with `adb shell dumpsys battery set ac 1` and `adb shell dumpsys battery set status 2`, unplug with `adb shell dumpsys battery unplug` and `adb shell dumpsys battery set status 3`. Run `adb shell dumpsys battery reset` when you're done. Android Studio's **App Inspection → Background Task Inspector** shows every worker and its state.

- [ ] **73. "Back up now" always fails** · Hard
  - Steps: make sure the device is charging (see above). Run `adb logcat -s WM-WorkerFactory WM-WorkerWrapper` and leave it running. Open Settings and tap **Back up now**.
  - Expected: the status says `SUCCEEDED` and "Last backup" shows the time and the number of entries.
  - Actual: the status says `FAILED` and "Last backup" stays `never`. Logcat shows `Could not instantiate com.interviewprep.brokencalc.BackupWorker` with `NoSuchMethodException: …BackupWorker.<init> [class android.content.Context, class androidx.work.WorkerParameters]`. The daily backup fails the same way.
  <details><summary>Hint 1: where to look</summary><code>CalcApp</code> implements <code>Configuration.Provider</code> with the <code>HiltWorkerFactory</code>, so why is the default factory creating the worker?</details>
  <details><summary>Hint 2: cause and fix</summary>Open the <b>Merged Manifest</b> tab for <code>AndroidManifest.xml</code> and look for <code>androidx.startup.InitializationProvider</code>. WorkManager's own initializer runs before <code>Application.onCreate</code> with a default <code>Configuration</code>, and then your provider is never asked. The default factory can only call a <code>(Context, WorkerParameters)</code> constructor, and an <code>@AssistedInject</code> worker with extra dependencies doesn't have one. Remove that initializer from the merged manifest (<code>tools:node="remove"</code>), so WorkManager is set up on demand with your configuration.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain on-demand initialization, why this fails at runtime and not at compile time, and how you'd catch it in a test (<code>WorkManagerTestInitHelper</code>).</details>

- [ ] **74. Every app launch adds another "daily" backup** · Medium
  - Steps: open the app and force-stop it three times. Then run `adb shell dumpsys jobscheduler com.interviewprep.brokencalc | grep -c "JOB .*BackupWorker"`. You can also look at the Background Task Inspector.
  - Expected: `1`. There is one daily backup, however many times the app starts.
  - Actual: `3`, and one more for every launch. Once #73 is fixed and the device is charging, a backup also runs on every launch (watch the "Last backup" time).
  <details><summary>Hint 1: where to look</summary>Look at <code>BackupScheduler.scheduleDailyBackup</code> and where it's called.</details>
  <details><summary>Hint 2: cause and fix</summary>WorkManager saves work in its own database, so it survives restarts. Plain <code>enqueue</code> always adds a new request. Look at <code>enqueueUniquePeriodicWork</code> and <code>ExistingPeriodicWorkPolicy</code>, and be ready to explain <code>KEEP</code> vs <code>UPDATE</code> vs <code>CANCEL_AND_REENQUEUE</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>How would you clean up the duplicates that are already scheduled on users' phones?</details>

- [ ] **75. "Back up now" does nothing unless the phone is charging** · Medium
  - Steps: unplug the device (see above). Open Settings and tap **Back up now**. Wait a minute, and tap it again.
  - Expected: a backup the user asked for runs right away.
  - Actual: the status stays `ENQUEUED` for as long as the device is unplugged, and extra taps are ignored. It only runs once you plug the device in.
  <details><summary>Hint 1: where to look</summary>Which constraints does <code>backupNow</code> use, and who were they written for?</details>
  <details><summary>Hint 2: cause and fix</summary>"Only when charging" is a good rule for a nightly job but not for something the user just tapped. Also look at <code>ExistingWorkPolicy.KEEP</code>: while the old request is stuck, every new tap is dropped, and the old request still holds the <b>old</b> history snapshot. When is <code>REPLACE</code> better? For user-initiated work, look at <code>setExpedited</code> and which constraints it allows.</details>

- [ ] **76. "Back up now" crashes once the history is long** · Medium
  - Steps: `1`, `÷`, `3`, `=`, then press `=` about 250 more times. Each press adds another history entry. On a 1080×2400 screen you can run `for i in $(seq 250); do adb shell input tap 671 1970; done`. Then open Settings and tap **Back up now**.
  - Expected: the backup is queued, however long the history is.
  - Actual: the app crashes with `IllegalStateException: Data cannot occupy more than 10240 bytes when serialized`. With about 200 entries it still works.
  <details><summary>Hint 1: where to look</summary>What is WorkManager's <code>Data</code> meant for? Look at <code>setInputData</code> in <code>backupNow</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>Data</code> is meant for small things like IDs and flags, and it has a hard 10 KB limit (<code>Data.MAX_DATA_BYTES</code>). The crash happens on the main thread while <b>building</b> the request, not in the worker. Pass a reference instead, and let the worker read the data from where it's stored.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is "take a snapshot" still a reasonable goal, and how else could you get it?</details>

- [ ] **77. The daily backup wipes the backup file when the app isn't open** · Hard *(you'll only see this after fixing #73, and before fixing #74 or #76)*
  - Steps:
    1. Plug in. Do three calculations, then Settings → **Back up now**. "Last backup" shows `3 entries`.
    2. Unplug. Press Home, then `adb shell am kill com.interviewprep.brokencalc`. Reopen the app, press Home and run `am kill` again. Reopening schedules a new daily backup (#74) that waits for the charger.
    3. Plug in. Find that backup's job: in `adb shell dumpsys jobscheduler com.interviewprep.brokencalc`, it's the `BackupWorker` job whose "Unsatisfied constraints" is only `CHARGING`. Run it with `adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.interviewprep.brokencalc <job id>`. On a real phone, plugging it in overnight does the same thing.
    4. Run `adb logcat -d -s BackupWorker` and `adb shell run-as com.interviewprep.brokencalc cat /data/data/com.interviewprep.brokencalc/files/history_backup.txt`.
  - Expected: the backup still has your 3 entries.
  - Actual: logcat shows `Backing up 0 entries`, and the backup file is empty. The good backup has been overwritten.
  <details><summary>Hint 1: where to look</summary>Who fills <code>HistoryManager.items</code>, and does that code run when no screen is open?</details>
  <details><summary>Hint 2: cause and fix</summary>When JobScheduler starts the app to run a worker, only <code>Application.onCreate</code> runs. No Activity is created. A worker has to load its data from the place it's stored (for example an injected repository), not from in-memory globals.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>How would you test this (<code>TestListenableWorkerBuilder</code> with a fake store)? Should a backup with 0 entries be allowed to replace a non-empty one?</details>

**Bad practices in this area**

- [ ] Work is scheduled from `Application.onCreate` with no unique name, and `BackupScheduler` is a global `object` that can't be injected or faked.
- [ ] The worker reads global mutable state (`HistoryManager.items`) from a background thread instead of using an injected repository.
- [ ] `BackupSection` calls `WorkManager.getInstance` and reads a file (`readLines()`) on the main thread during composition, instead of a ViewModel exposing a `StateFlow`.
- [ ] `SimpleDateFormat` without a `Locale`, and hard-coded strings in the backup UI.
- [ ] No tests for the worker or for the scheduling.

**Stretch goals**

- [ ] Test the worker with `TestListenableWorkerBuilder` and a fake `BackupStore`.
- [ ] Test scheduling with `WorkManagerTestInitHelper` and `TestDriver` (`setAllConstraintsMet`, `setPeriodDelayMet`), including "launching twice keeps one daily backup".
- [ ] Add a "Restore from backup" button, and show progress with `setProgress`.

## Accessibility and i18n

Someone started on accessibility and a Spanish translation. Two strings now live in `res/values/strings.xml`, with a Spanish copy in `res/values-es/strings.xml`. The manifest declares the app's languages (`res/xml/locales_config.xml`), so Android 13+ shows a per-app **Language** setting, and it now says the app supports right-to-left (RTL) languages. `Accessibility.kt` has the TalkBack info for the display and the text size of the keypad labels. These bugs cover plurals, translations, RTL layouts, font scaling and screen readers.

Useful commands (all need API 33+ for the per-app language):
- Change the app language: `adb shell cmd locale set-app-locales com.interviewprep.brokencalc --locales es-MX` (or `ar` for Arabic). Reset it with `--locales ""`. On the device: Settings → Apps → Broken Calc → Language.
- Change the font size: `adb shell settings put system font_scale 2.0`. Reset it with `font_scale 1.0`.
- See what TalkBack sees without turning it on: `adb shell uiautomator dump /sdcard/u.xml && adb shell cat /sdcard/u.xml`, then look at the `text` and `content-desc` of each node. Android Studio's Layout Inspector and the Accessibility Scanner app work too.

> ⚠️ Changing the language or font size recreates the Activity. Your input is lost (#26) and History entries get duplicated (#23). So change the setting **first**, then follow the steps. Clearing the app's data also resets its language.

- [ ] **78. History says "1 calculations" (and "1 cálculos" in Spanish)** · Easy
  - Steps: switch the app to Spanish (`--locales es-MX`). Press `2`, `+`, `2`, `=`, then open History. Do the same in English.
  - Expected: `1 cálculo` in Spanish and `1 calculation` in English. `2 cálculos` / `2 calculations` for two.
  - Actual: `1 cálculos` and `1 calculations`.
  <details><summary>Hint 1: where to look</summary>Look at <code>history_count</code> in both <code>strings.xml</code> files.</details>
  <details><summary>Hint 2: cause and fix</summary>Plurals can't be built by pasting a number in front of a word, and every language has its own rules (English has two forms, Arabic has six). Look at <code>&lt;plurals&gt;</code>, <code>pluralStringResource</code> and <code>getQuantityString</code>. Lint already warns about this one (<code>PluralsCandidate</code>).</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why shouldn't you use the <code>zero</code> quantity for "No calculations yet" in English? Where else in the app is a count glued to a word?</details>

- [ ] **79. In Spanish, saving a constant with a name that's taken crashes the app** · Easy
  - Steps: switch the app to Spanish. Long-press `MR`, save `tax` = `0.16`, then save `tax` = `1` again.
  - Expected: a toast like `Ya existe una constante llamada tax`, the same as the `tax already exists` toast in English.
  - Actual: the app crashes with `java.util.IllegalFormatConversionException: d != java.lang.String`. English works fine. (This also turns the message in #46 into a crash in Spanish.)
  <details><summary>Hint 1: where to look</summary>Put the English and Spanish <code>constant_exists</code> strings side by side.</details>
  <details><summary>Hint 2: cause and fix</summary>What does <code>%1$d</code> expect, and what is passed to <code>getString</code>? The Spanish string asks for a number (<code>%1$d</code>), but the code passes the name. It should be <code>%1$s</code>. <code>./gradlew lintDebug</code> reports it (<code>StringFormatMatches</code>), but <code>assembleDebug</code> doesn't run lint.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>A translation is code too: a mistake there crashes only for users in that language, so it's easy to ship. How do you stop broken translations from shipping? Think about lint in CI, pseudo-locales, and a test that formats every string in every language.</details>

- [ ] **80. In Arabic, the keypad is mirrored and `8 ÷ 4` shows as `4÷8`** · Hard
  - Steps: switch the app to Arabic (`--locales ar`). The keys move, so find them by their labels. Press `8`, `÷`, `4`.
  - Expected: the keypad keeps the usual calculator layout (`7 8 9 ÷` from left to right), and the display shows `8÷4`.
  - Actual: the whole keypad is mirrored (`÷ 9 8 7`, `=` on the left, `M+` shows as `+M`), and the display shows `4÷8`. Pressing `=` gives `2`, so the screen doesn't match the answer.
  <details><summary>Hint 1: where to look</summary>Which line in the manifest turns mirroring on? And does everything on this screen need to be mirrored?</details>
  <details><summary>Hint 2: cause and fix</summary>Look at the manifest: <code>android:supportsRtl="true"</code> turns on mirroring for every <code>Row</code>. Mirroring is right for most UI, but a keypad and a math expression shouldn't flip. For the display, think about the Unicode bidi algorithm: digits have a weak direction and <code>×</code>/<code>÷</code> are neutral, so the text takes the layout's RTL direction. Look at <code>LocalLayoutDirection</code>, and at <code>TextStyle(textDirection = …)</code> or <code>BidiFormatter</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What should and shouldn't mirror in an RTL layout (icons, progress, media controls, numbers)? What's the difference between <code>start</code>/<code>end</code> and <code>left</code>/<code>right</code>?</details>

- [ ] **81. Keypad labels ignore the system font size** · Medium
  - Steps: open the app and look at the keypad. Then run `adb shell settings put system font_scale 2.0`, reopen the app and compare. Reset it with `font_scale 1.0`.
  - Expected: the key labels get bigger, like the top bar and the display do.
  - Actual: the key labels stay exactly the same size. In `uiautomator dump`, the `7` is 39 px wide at both sizes. Before this feature it grew to 55 px.
  <details><summary>Hint 1: where to look</summary>Look at <code>keyTextSize</code> in <code>Accessibility.kt</code>. Which unit does it start from, and which unit does it return?</details>
  <details><summary>Hint 2: cause and fix</summary>Turning a <code>dp</code> value into <code>sp</code> with <code>LocalDensity</code> cancels out the user's font scale. That's why <code>sp</code> exists. Users with low vision rely on this setting, and blocking it is an accessibility failure. The real problem the comment talks about is a layout that can't grow: fixed <code>dp</code> heights. Look at <code>heightIn(min = …)</code> and <code>weight</code> instead.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What's non-linear font scaling (Android 14+), and how would you test a screen at 200% font size with <code>@Preview(fontScale = 2f)</code>?</details>

- [ ] **82. TalkBack reads "Calculator display" instead of the number** · Medium
  - Steps: type `12+`. Run `adb shell uiautomator dump /sdcard/u.xml && adb shell cat /sdcard/u.xml` and find the display node. With TalkBack on, tap the display or type a few digits.
  - Expected: TalkBack reads what's on the display (`12+`), and announces the new value when it changes.
  - Actual: the node has `text="12+"` and `content-desc="Calculator display"`. TalkBack reads the description instead of the text, so it says "Calculator display" and never the number. The label is in English even when the app is in Spanish.
  <details><summary>Hint 1: where to look</summary>What does a screen reader say when a node has both a text and a description? Look at <code>displaySemantics()</code> in <code>Accessibility.kt</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>A <code>contentDescription</code> replaces the text for screen readers. It doesn't add to it. And the <code>liveRegion</code> can only ever announce that same label. Remove the description and let the text speak, or build a description that includes the value.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Think about whether every key press should be announced, or only results. Compare <code>contentDescription</code> vs <code>stateDescription</code> vs <code>Modifier.semantics(mergeDescendants = true)</code> vs <code>clearAndSetSemantics</code>. How would a Compose UI test catch this (<code>assertContentDescriptionEquals</code>, <code>onNodeWithContentDescription</code>)?</details>

**Bad practices in this area**

- [ ] The translation is half done: in Spanish almost the whole UI is still English (top bar, keypad, dialogs, toasts), so users see mixed languages.
- [ ] Accessibility text is hard-coded in Kotlin (`"Calculator display"`) instead of in `strings.xml`, so it can't be translated.
- [ ] `locales_config.xml` is written by hand and can drift from the `values-*` folders. AGP can generate it (`generateLocaleConfig`).
- [ ] No pseudo-locales (`en-XA` for long text, `ar-XB` for RTL) to catch these problems before real translations arrive.
- [ ] The top bar can't cope with large text. At font scale 2.0 the title wraps one letter per line ("Cal / cul / ato / r").
- [ ] `Color.Gray` text on white (History count, preview, "No calculations yet") is below the 4.5:1 contrast ratio WCAG asks for small text.

**Stretch goals**

- [ ] Add `@Preview`s for the calculator with `locale = "es"`, `locale = "ar"` and `fontScale = 2f`, or screenshot tests for the same.
- [ ] Write a JVM or instrumented test that formats every string in every language with sample arguments, so #79 can't come back.
- [ ] Turn on accessibility checks in UI tests (`enableAccessibilityChecks()` in Espresso, or the Compose equivalent) and fix what they find.

## UI state and one-off events

**Long-press `%`** to open **Tip & split**. It takes the number on the display as the bill. You pick a tip, add the people who are paying, tap Calculate, and copy a summary. It's built the "modern" way: its own ViewModel (`TipSplitViewModel.kt`) exposes a `StateFlow<TipSplitUiState>` plus a stream of one-off events, and the dialog is in `TipSplitDialog.kt`. These bugs cover unidirectional data flow: keeping the UI state correct, and sending one-off messages to the UI.

Run `adb logcat -s TipSplit` while you test. It logs when the ViewModel sends an event, when the dialog receives one, when a calculation finishes, and when the "copied" toast is shown.

> ⚠️ **#86 hides the names you add** until you close and reopen the dialog. The "Split between N people" line is right, so trust that. Also, the calculator clears itself 30 seconds after it opens (#30), and rotating loses the calculator input (#26), which the dialog then reads as a bill of `0`. So type the bill and open the dialog right away, and don't rotate while it's open.

- [ ] **83. "Summary copied" shows up again later, but not when you copy a second time** · Medium
  - Steps: type `50`, long-press `%`, add `Ana`, tap **Calculate**, then **Copy summary**. Now open History and come back to Calc, or rotate the device. Then long-press `%` again, tap **Calculate** and **Copy summary** once more.
  - Expected: one "Summary copied" toast for each tap on Copy summary, and none at any other time.
  - Actual: the first copy shows the toast. Coming back from History shows it again, and so does every rotation, even though nothing was copied. The second real copy shows no toast at all. Logcat has one `Showing copied toast` line per visit to the calculator screen.
  <details><summary>Hint 1: where to look</summary>Look at <code>summaryCopied</code> in <code>TipSplitUiState</code>. Who ever sets it back to <code>false</code>?</details>
  <details><summary>Hint 2: cause and fix</summary>State describes what the screen looks like <i>now</i>, and a <code>StateFlow</code> gives its current value to every new collector, so anything in it "happens again" whenever the UI is rebuilt. The <code>LaunchedEffect</code> key also only changes the first time. Two common answers: send it as a one-off event, or keep it in state and have the UI report back that it has shown the message (for example <code>onCopiedMessageShown()</code>), which is what Android's architecture guide recommends.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>"State vs events" is a common interview topic. What are the trade-offs of each, and what happens to a toast that should show while the app is in the background?</details>

- [ ] **84. Opening Tip & split with no bill doesn't warn you** · Hard *(more practice: same lesson as #83)*
  - Steps: run `adb logcat -s TipSplit`. Press `C` so the display shows `0`, then long-press `%`.
  - Expected: a "Type the bill on the calculator first" toast, and the dialog closes.
  - Actual: the dialog stays open with `Bill: $0.00`, and Calculate happily gives `$0.00 each`. Logcat shows `No bill to split` from the ViewModel, but never `Got event`.
  <details><summary>Hint 1: where to look</summary>Logcat shows that the ViewModel sends the event, but the dialog never gets it. Who is listening at that moment?</details>
  <details><summary>Hint 2: cause and fix</summary>Look at how <code>_events</code> is created, and compare <b>when</b> <code>start()</code> emits with when the dialog starts collecting. A <code>MutableSharedFlow()</code> with no replay and no buffer simply drops a value if nobody is collecting at that moment. Both <code>LaunchedEffect</code>s start in the same frame, in the order they're written. Swapping them makes it work, but why is that a fragile fix? Compare <code>Channel(Channel.BUFFERED).receiveAsFlow()</code>, <code>MutableSharedFlow(replay = …)</code> or <code>extraBufferCapacity</code>, and putting the message in state.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Can a <code>Channel</code> event still get lost, for example when the collector is cancelled right after receiving it? (#105 goes deeper into <code>emit</code> vs <code>tryEmit</code> and buffers.)</details>

- [ ] **85. The error, the spinner and an old result all show at the same time** · Medium
  - Steps: type `50`, long-press `%`. Without adding anyone, tap **Calculate**. You get "Add at least one person". Now add `Ana` and tap **Calculate** again, then once more.
  - Expected: while it's calculating, only the spinner shows. When it's done, only `$57.50 each` shows.
  - Actual: the spinner shows together with the red "Add at least one person". When it finishes, `$57.50 each` appears right under that error, which stays there. The third time, the spinner, the error and the old result are all on screen together.
  <details><summary>Hint 1: where to look</summary>Which fields of <code>TipSplitUiState</code> say what's going on right now? How many combinations of them make sense?</details>
  <details><summary>Hint 2: cause and fix</summary><code>isLoading</code>, <code>error</code> and <code>perPerson</code> are three independent fields, and each update only changes one of them. That type allows eight combinations, and most of them make no sense. How would you model "nothing yet / loading / error / result" so the impossible combinations can't even be written? A <code>sealed interface</code> is the usual interview answer.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Should the old result stay visible while a new one is calculated? If yes, how would you model that on purpose?</details>

- [ ] **86. People you add don't show up in the list** · Medium
  - Steps: type `50`, long-press `%`. Type `Ana` in Name and tap **Add**, then add `Ben`. Try tapping a different tip too.
  - Expected: `Ana` and `Ben` appear in the list, each with a `✕` to remove them.
  - Actual: "Split between 2 people" counts them, but the list stays empty, even after changing the tip. Close the dialog and open it again, and they're both there. Removing someone with `✕` has the same problem.
  <details><summary>Hint 1: where to look</summary>Look at <code>addPerson</code>. Does the <code>StateFlow</code> see a new value?</details>
  <details><summary>Hint 2: cause and fix</summary><code>_state.value = _state.value</code> sets the very same object again, and a <code>StateFlow</code> only emits when the new value isn't equal to the old one. The count only updates because clearing the Name field recomposes the dialog. <code>PeopleList</code> still gets the same <code>MutableList</code> object every time, and Compose skips a composable when its unstable parameters are the same instance. Keep state immutable: a read-only <code>List</code> and <code>copy(people = people + name)</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Explain why immutable state matters for <code>StateFlow</code>, <code>distinctUntilChanged</code> and Compose stability. What do <code>@Immutable</code> and <code>kotlinx.collections.immutable</code> give you?</details>

- [ ] **87. Changing the tip while it's calculating gets undone** · Medium *(more practice: same lesson as #29)*
  - Steps: type `50`, long-press `%` and add `Ana`. Tap **Calculate**, and while the spinner is showing, tap `20%`. The dialog grows a little when the spinner appears, so the chips move slightly.
  - Expected: the tip stays at 20%, and the result is for 20% (`$60.00 each`).
  - Actual: the header says `+ 20% tip` for a moment, then jumps back to `+ 15% tip`, and the result is `$57.50 each`. Logcat says `Calculated with 15% tip`.
  <details><summary>Hint 1: where to look</summary>When does <code>calculate()</code> read the state, and when does it write it back?</details>
  <details><summary>Hint 2: cause and fix</summary><code>calculate()</code> reads the state once, waits, and then writes back a copy of that <b>old</b> snapshot. Anything that changed in between is lost. That's the classic lost update from "read, change, write" with a suspension point in the middle. <code>MutableStateFlow.update { it.copy(…) }</code> does the read and the write in one atomic step. But <code>update</code> alone still leaves a result for the old tip on screen. Should a tip change cancel and restart the calculation (keep the <code>Job</code>, or use <code>mapLatest</code>/<code>collectLatest</code> on the inputs), or should the tip chips be disabled while it's loading?</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Is <code>_state.value = _state.value.copy(…)</code> safe from two threads even without a <code>delay</code>?</details>

**Bad practices in this area**

- [ ] `TipSplitDialog` takes the whole `TipSplitViewModel` instead of state and lambdas, so it can't be previewed or tested on its own.
- [ ] The ViewModel comes from `viewModel()` in `TipSplitHost`, so it's scoped to the Activity. The dialog's tip, people and flags outlive the dialog. Is that on purpose?
- [ ] There's no single entry point for user actions (an `onAction(TipSplitAction)`), so "MVI" is really a bag of public functions.
- [ ] `collectAsState()` instead of `collectAsStateWithLifecycle()`.
- [ ] Money is a `Double`, formatted with `String.format("%.2f")` and no `Locale`, and nobody decides who pays the leftover cent when $10 is split three ways.
- [ ] The bill is read from the calculator display string, with commas stripped by hand.
- [ ] A fake 1.5 s `delay` lives inside the ViewModel, hard-coded strings, and "Split between 1 people".
- [ ] Like Constants, the only way to open it is a hidden long-press controlled by a global flag (`showTipSplit`), with no accessibility action.

**Stretch goals**

- [ ] Write JVM tests for `TipSplitViewModel` with `kotlinx-coroutines-test` (`runTest`, `Dispatchers.setMain`, `advanceTimeBy`). Include one that changes the tip during `calculate()` (#87) and one that starts collecting events after `start()` (#84).
- [ ] Move the logic into a pure `reduce(state, action): TipSplitUiState` function and test it without coroutines at all.
- [ ] Save the tip and the people in `SavedStateHandle` so they survive process death.

## Flow operators

The History list now has a **search field**, filter chips (**All**, **No errors**, **≥ 100**, **< 0**) and a summary line ("N matches · sum S"). While a query or a chip other than **All** is active, the normal list is hidden and the search results show in its place. The code is in `HistorySearch.kt`: `HistorySearchViewModel` builds the results with one Flow pipeline (`combine`, `debounce`, `map`, `flatMapMerge`, `catch`, `stateIn`). The search pretends to be slow: short queries take longer, "like a real database". Run `adb logcat -s HistorySearch` to see every search that starts. These bugs cover how those operators really behave.

> ⚠️ Because of #88, the search does nothing until you tap a chip. For #89–#92, tap **All** once before you start typing. Avoid results of 1,000 or more while testing, because #36 crashes History.

- [ ] **88. The search does nothing until you tap a chip** · Medium
  - Steps: do a few calculations, for example `56+1=` and `150+6=`. Open History, tap the search field and type `56`. Wait a few seconds. Then tap the **All** chip, which already looks selected.
  - Expected: after a short pause the results for `56` show up, without touching the chips.
  - Actual: the summary says "Searching…" forever and logcat shows no search at all. As soon as you tap **All**, the results appear. Leaving History and coming back resets it.
  <details><summary>Hint 1: where to look</summary>When does <code>combine</code> emit its first value? Look at each of its inputs and ask which one has a value before the user does anything.</details>
  <details><summary>Hint 2: cause and fix</summary>A <code>MutableSharedFlow</code> without an initial value is quiet until someone emits into it, and the "selected" look of the chip comes from a different piece of state. Give the chip a starting value: a <code>MutableStateFlow</code> with "All", or <code>onStart { emit(…) }</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Compare <code>StateFlow</code> vs <code>SharedFlow</code> (state vs events), <code>replay</code>, and <code>onStart { emit(…) }</code>. Is a chip selection really an event? More practice with state and events in flows: #83, #84 and #105.</details>

- [ ] **89. Results for an older query replace the results for what you typed** · Medium *(more practice: same lesson as #29)*
  - Steps: with the calculations above plus `5+5=`, open History, tap **All**, then tap the search field. Type `1`, wait about half a second, then type `5`, so the field says `15`. Wait 3 seconds. The pause matters: anything between about 0.3 and 0.8 seconds works. Shorter, and the 300 ms `debounce` merges both keys into one search. Longer, and the search for `1` finishes before the one for `15` starts. Try a few times if you don't see it.
  - Expected: `1 match · sum 156`, only `150+6 = 156`.
  - Actual: you may see `1 match` for a split second, then it switches to `3 matches · sum 223`. Those are the results for `1`, and they stay, even though the field says `15`. Logcat shows both searches started.
  <details><summary>Hint 1: where to look</summary>Which operator turns each query into a search? What does it do with the search that's already running?</details>
  <details><summary>Hint 2: cause and fix</summary>The search for <code>1</code> is slower than the search for <code>15</code>, so it finishes last. <code>flatMapMerge</code> runs them all at the same time and passes on every result in the order they finish. Compare it with <code>flatMapConcat</code> and <code>flatMapLatest</code>, and explain which one cancels the old search. <code>flatMapLatest</code> is the one you want here.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Does <code>debounce</code> fix this on its own? What if the user just types slowly?</details>

- [ ] **90. After one search that includes `Infinity`, search says "No matches" forever** · Hard *(needs an `Infinity` entry in History, so do `5÷0=` before fixing #9)*
  - Steps: do `5÷0=` (result `Infinity`) and a few other calculations. Open History, tap **All**, then search for `5`. Now tap **No errors**, or change the query to `57`, or to anything else.
  - Expected: `5` shows its matches (or at least a clear error), and **No errors** leaves out the `Infinity` row, so the search works again.
  - Actual: `5` says "No matches". After that every query and every chip also says "No matches", and logcat shows no new searches. Logcat has one `W/HistorySearch: search error, showing no results` with a `NumberFormatException` from `BigDecimal`. Search only comes back after you leave History and return, or rotate the device.
  <details><summary>Hint 1: where to look</summary>Find the line of code that writes <code>search error, showing no results</code>. Is the pipeline still running after that?</details>
  <details><summary>Hint 2: cause and fix</summary>There are two problems. First, what does <code>BigDecimal("Infinity")</code> do? Second, and more important: where is <code>catch</code> in the chain? When an exception reaches <code>catch</code>, the upstream flow is already finished. <code>catch</code> can emit a last value, but it can't restart anything.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain exception transparency, why a <code>catch</code> at the end of the chain ends the whole flow, and the options: handle the error for each item inside the <code>map</code>, catch inside the inner flow of <code>flatMap…</code>, or <code>retry</code>/<code>retryWhen</code>. Why does leaving History "fix" it?</details>

- [ ] **91. Rotating the device runs the whole search again** · Medium
  - Steps: tap **All**, search for `15` and wait for `1 match`. Run `adb logcat -s HistorySearch`. Rotate the device.
  - Expected: the same results stay on screen, with no new search.
  - Actual: the summary goes back to "Searching…" for about a second, and logcat shows another `search #2 for '15'`. Every rotation starts a new search. (The results may also change, because of #23.)
  <details><summary>Hint 1: where to look</summary>Read the <code>SharingStarted</code> argument of <code>stateIn</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>The ViewModel survives the rotation, but that isn't enough here. During a rotation the old screen stops collecting before the new one starts. What does a stop timeout of <code>0</code> do in that gap? Why is <code>WhileSubscribed(5_000)</code> the usual choice, and when would you pick <code>Eagerly</code> or <code>Lazily</code> instead?</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What does the second parameter, <code>replayExpirationMillis</code>, change?</details>

- [ ] **92. Typing a space re-runs the search** · Easy
  - Steps: tap **All**, search for `15` and wait for the results. Run `adb logcat -s HistorySearch`. Type a space at the end of the query.
  - Expected: nothing happens, because the search text is still `15`.
  - Actual: the summary flashes "Searching…" and logcat shows `search #N for '15'` again, with exactly the same query.
  <details><summary>Hint 1: where to look</summary><code>StateFlow</code> never emits the same value twice in a row. What about the operators after it?</details>
  <details><summary>Hint 2: cause and fix</summary><code>map { it.trim() }</code> turns two different strings into the same one, and neither <code>map</code> nor <code>combine</code> drops repeats. Which operator does, and where does it belong in the chain? (It's <code>distinctUntilChanged()</code>.)</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Does it matter whether it goes before or after <code>debounce</code>?</details>

**Bad practices in this area**

- [ ] State is stringly typed: `status` is `"idle"`, `"searching"` or `"done"`, and the chips are compared as strings. Use a sealed interface for the state and an enum for the chips.
- [ ] `historySearchActive` is a global `mutableStateOf` that the ViewModel writes and `History.kt` reads, instead of state that the screen gets from its ViewModel.
- [ ] The ViewModel keeps the query twice (`queryText` for the text field and a `MutableStateFlow` for the pipeline) and mixes Compose state with flows.
- [ ] `collectAsState()` instead of `collectAsStateWithLifecycle()`, so collection keeps going while the app is in the background.
- [ ] `HistoryManager.itemsFlow()` reads the list only once, when collection starts. The search never sees new or deleted entries until it's restarted.
- [ ] The fake search latency (`delay`) and hard-coded strings are in the ViewModel. No tests for the pipeline.

**Stretch goals**

- [ ] Test the pipeline with `runTest` and a `TestDispatcher`: `advanceTimeBy` past the `debounce`, and check that only the last query's results come out. Try Turbine-style checks with `take(n).toList()` if you don't want to add a library.
- [ ] Give `HistoryManager` a real `StateFlow<List<String>>` and build the search on it, so results update when the history changes. Keep an eye on #24 and #33 while you do it.

## Permissions, notifications and foreground services

Settings now has an **Export** section. **Export history** starts a foreground service (`ExportService.kt`) that writes your history to `files/history_export.csv` over a few seconds, shows a progress bar in a notification, and then posts an "Export done" notification that opens the app when you tap it. **Remind me** sets an alarm that posts "Time to review your history" in one hour (`ReviewReminder.kt`). The WorkManager backup (#73–#77) now posts a "Backup finished" notification too. All the notification code is in `Notifications.kt`. These bugs cover the Android 12–14 changes that interviewers like to ask about: the notification permission, notification channels, `PendingIntent` flags, foreground service types, and exact alarms. The app targets SDK 36, and the messages below come from an API 37 emulator.

Useful commands:
- See the app's notifications: `adb shell dumpsys notification --noredact | grep -E "NotificationRecord.*brokencalc|AppSettings: com.interviewprep"`. The `AppSettings` line says `importance=NONE` when the app isn't allowed to post at all.
- Grant or take away the notification permission: `adb shell pm grant com.interviewprep.brokencalc android.permission.POST_NOTIFICATIONS` (or `pm revoke`). To forget earlier "Don't allow" answers: `adb shell pm clear-permission-flags com.interviewprep.brokencalc android.permission.POST_NOTIFICATIONS user-set user-fixed`.
- Exact alarm access: `adb shell appops get com.interviewprep.brokencalc SCHEDULE_EXACT_ALARM`, `appops set com.interviewprep.brokencalc SCHEDULE_EXACT_ALARM allow`, and `appops reset com.interviewprep.brokencalc` to undo.
- Running services: `adb shell dumpsys activity services com.interviewprep.brokencalc`.
- `adb shell pm clear com.interviewprep.brokencalc` also deletes the app's notification channels and resets the notification permission.

> ⚠️ Export and Remind me live in Settings, so **fix #38 first**. #93 crashes Export straight away, so #94 and #95 only show up after it's fixed. #97 needs #73 fixed.

- [ ] **93. "Export history" crashes the app** · Medium *(Android 14+)*
  - Steps: run `adb logcat -s AndroidRuntime`. Open Settings and tap **Export history**.
  - Expected: a progress notification appears and the CSV file is written.
  - Actual: the app crashes with `RuntimeException: Unable to start service …ExportService…`. Scroll down to the `Caused by:` line: `SecurityException: Starting FGS with type dataSync callerApp=… targetSDK=36 requires permissions: all of the permissions [android.permission.FOREGROUND_SERVICE_DATA_SYNC]`, thrown by `startForeground` in `ExportService`. Android may retry the service when the app restarts, so sometimes you see the crash twice.
  <details><summary>Hint 1: where to look</summary>Compare the <code>&lt;uses-permission&gt;</code> lines in the manifest with what the <code>&lt;service&gt;</code> declares.</details>
  <details><summary>Hint 2: cause and fix</summary>Since Android 14, every foreground service needs a <code>foregroundServiceType</code>, and every type needs its own permission on top of <code>FOREGROUND_SERVICE</code>. They're normal permissions, so there's no dialog, and at runtime nothing checks them until <code>startForeground</code> runs. Lint does flag it (<code>ForegroundServicePermission</code>), but <code>assembleDebug</code> doesn't run lint. Here the missing one is <code>FOREGROUND_SERVICE_DATA_SYNC</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Which type fits a file export, and what changes for <code>dataSync</code> on Android 15 (a time limit)? Does this even need a foreground service, or would WorkManager (expedited work, or <code>setForeground</code>) be a better fit? What's a <code>shortService</code>?</details>

- [ ] **94. Export never asks to show notifications, and none ever appear** · Medium *(Android 13+, you'll only see this after fixing #93)*
  - Steps: start fresh with `adb shell pm clear com.interviewprep.brokencalc`. Open Settings, tap **Export history** and pull down the notification shade while it runs. Then run the `dumpsys notification` command above.
  - Expected: the first time, the app says why it wants to notify you and asks "Allow Broken Calc to send you notifications?". Then an "Exporting history" progress bar shows, followed by "Export done". If you say no, the export still works.
  - Actual: no dialog, and the shade says "You're all caught up". The export does run (`dumpsys activity services` shows `isForeground=true`), but `dumpsys notification` shows `AppSettings: com.interviewprep.brokencalc … importance=NONE`, so every notification is dropped without an error. After `pm grant … POST_NOTIFICATIONS`, the progress bar shows up. "Backup finished" and the reminder are silently dropped the same way.
  <details><summary>Hint 1: where to look</summary>On Android 13+, is a line in the manifest enough to post notifications? Where does this app ask the user?</details>
  <details><summary>Hint 2: cause and fix</summary><code>POST_NOTIFICATIONS</code> is declared in the manifest, but since Android 13 it's a <b>runtime</b> permission, like the camera. For apps that target 13+, the system never asks on your behalf. Look at <code>rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())</code>, a <code>Build.VERSION.SDK_INT &gt;= 33</code> check, and <code>ContextCompat.checkSelfPermission</code>. Ask in context (when the user taps Export), not on app start. Then handle "no": after two refusals the dialog never shows again, so the button must not silently do nothing. Offer a link to the app's notification settings instead (<code>Settings.ACTION_APP_NOTIFICATION_SETTINGS</code>).</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Where does <code>shouldShowRequestPermissionRationale</code> fit in? What did <code>@SuppressLint("MissingPermission")</code> in <code>Notifications.kt</code> hide?</details>

- [ ] **95. The app crashes a few seconds after an export starts** · Easy *(Android 12+, you'll only see this after fixing #93)*
  - Steps: run `adb logcat -s AndroidRuntime`. Open Settings, tap **Export history**, and wait about 4 seconds.
  - Expected: an "Export done" notification that opens the app when you tap it.
  - Actual: the file is written (`adb shell run-as com.interviewprep.brokencalc cat files/history_export.csv`), then the app crashes on a background thread with `IllegalArgumentException: com.interviewprep.brokencalc: Targeting S+ (version 31 and above) requires that one of FLAG_IMMUTABLE or FLAG_MUTABLE be specified when creating a PendingIntent.` The review reminder crashes the same way when it goes off (once #96 is fixed).
  <details><summary>Hint 1: where to look</summary>Look at <code>Notifications.openAppIntent</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Since Android 12, every <code>PendingIntent</code> must say whether the app that fires it may change its <code>Intent</code>. Which flag fits "open my own screen", and when do you really need <code>FLAG_MUTABLE</code> (inline replies, bubbles)? <code>FLAG_IMMUTABLE</code> is enough for everything in this app.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Every notification here uses request code <code>0</code> with <code>FLAG_UPDATE_CURRENT</code>. If each one carried different extras (say, "open this history entry"), what would tapping an older notification do? Why does an exception on a plain <code>thread { }</code> kill the whole app?</details>

- [ ] **96. "Remind me" crashes the app, even though the permission is in the manifest** · Medium *(Android 14+)*
  - Steps: run `adb logcat -s AndroidRuntime`. Open Settings and tap **Remind me**. Also run `adb shell appops get com.interviewprep.brokencalc SCHEDULE_EXACT_ALARM`.
  - Expected: "OK, we'll remind you in 1 hour". If the app isn't allowed to set exact alarms, it says so and offers a way to allow it, or it uses a normal alarm. It never crashes.
  - Actual: `SecurityException: Caller com.interviewprep.brokencalc needs to hold android.permission.SCHEDULE_EXACT_ALARM or android.permission.USE_EXACT_ALARM to set exact alarms.` After `appops set … SCHEDULE_EXACT_ALARM allow` it works, so remember to run `appops reset` afterwards.
  <details><summary>Hint 1: where to look</summary>What kind of permission is <code>SCHEDULE_EXACT_ALARM</code>? Compare the manifest with what <code>appops get</code> prints.</details>
  <details><summary>Hint 2: cause and fix</summary><code>SCHEDULE_EXACT_ALARM</code> isn't a normal permission, and it doesn't have a dialog either. It's a special app access ("Alarms &amp; reminders") that the user turns on in system settings, and since Android 14 it's off by default for new installs. Check <code>AlarmManager.canScheduleExactAlarms()</code> before calling <code>setExact…</code>, and send the user to <code>Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM</code> if needed.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>The bigger interview question: does "remind me in about an hour" need an exact alarm at all? Compare <code>set()</code>, <code>setWindow()</code> and WorkManager, and know why <code>USE_EXACT_ALARM</code> is only for alarm clock and calendar apps. Bonus: what happens to this alarm when the phone reboots?</details>

- [ ] **97. "Backup finished" never shows up unless you've used Export** · Medium *(you'll only see this after fixing #73)*
  - Steps: run `adb shell pm clear com.interviewprep.brokencalc`, then grant the notification permission (see above, or fix #94). Plug the device in (see the WorkManager section). Run `adb logcat -s NotificationService`. Do a calculation, open Settings and tap **Back up now**. Then tap **Export history** once, and tap **Back up now** again.
  - Expected: a "Backup finished" notification after both backups.
  - Actual: the first backup says `SUCCEEDED` but no notification appears, and logcat shows `E NotificationService: No Channel found for pkg=com.interviewprep.brokencalc, channelId=calc_updates, id=3, …`. After one export, "Backup finished" works, until you clear the app's data or reinstall it.
  <details><summary>Hint 1: where to look</summary>Find every call to <code>Notifications.createChannel</code>.</details>
  <details><summary>Hint 2: cause and fix</summary>Since Android 8, a notification posted to a channel that doesn't exist is dropped, and the only trace is that logcat line. Create your channels once, early (for example in <code>Application.onCreate</code>). Creating a channel that already exists is cheap and changes nothing.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Once a channel exists, the user owns its importance and sound, so changing <code>IMPORTANCE_…</code> in code does nothing for people who already have the app. How would you ship a change like that? Why is one channel for progress bars, results, backups and reminders a bad idea for the user?</details>

**Bad practices in this area**

- [ ] `@SuppressLint("MissingPermission")` and `@SuppressLint("ScheduleExactAlarm")` silence lint instead of handling the missing permission.
- [ ] One notification channel for everything, and hard-coded channel names, notification texts and IDs instead of `strings.xml` and named constants.
- [ ] The service works on a raw `thread { }` with `Thread.sleep`. Nothing can cancel it, `onDestroy` doesn't stop it, and the notification has no Cancel action.
- [ ] The CSV is built with `replace(" = ", ",")` and no quoting, so a result like `1,000` (#21) splits into extra columns. The file is also reopened for every row with `appendText`.
- [ ] The service reads the global `HistoryManager.items`, and the composable starts the service directly instead of going through a ViewModel.
- [ ] The reminder uses wall-clock time (`RTC_WAKEUP` with `System.currentTimeMillis()`), is lost after a reboot, and can't be cancelled.

**Stretch goals**

- [ ] Rewrite the export as a `CoroutineWorker` with `setForeground`, and compare it with the service: who handles process death, retries and constraints?
- [ ] Add a Cancel action to the progress notification, and make "Export done" share the file with `FileProvider` and `Intent.ACTION_SEND`.
- [ ] Make tapping "Backup finished" or the reminder open the History screen, with a `PendingIntent` per destination.

## Adaptive UI

On a tablet, the calculator screen now shows the History list next to the keypad, or under it when the tablet is in portrait. Tap an entry in that side pane and it shows up in a card at the top, and Back clears it again. The code is in `TwoPane.kt`. The app also accepts a hardware keyboard (`HardwareKeyboard.kt`), and on the calculator Back should ask "Press Back again to exit" (`BackToExit.kt`). These bugs cover window size classes, multi-window, keeping state across configuration changes, predictive back and keyboard input.

Useful commands:
- Pretend the emulator is a tablet: `adb shell wm size 2560x1600` and `adb shell wm density 320`. Undo it with `adb shell wm size reset` and `adb shell wm density reset`. A Pixel Tablet or "Resizable" emulator works too.
- Rotate while auto-rotate is off: `adb shell settings put system user_rotation 1`. Use `0` to go back to the normal orientation.
- Split-screen: on a tablet emulator, open Recents, tap the app's icon and choose **Split screen**. From the command line: `adb shell am start --windowingMode 6 -n com.interviewprep.brokencalc/.MainActivity`, find the task number with `adb shell dumpsys activity activities | grep "A=.*brokencalc"` (the `#NNN`), then `adb shell am task resize NNN 0 0 1100 1600` to make the window about 550 × 800 dp. To go back to full screen, run the same `am start` command with `--windowingMode 1`.
- Keyboard: the emulator passes your computer's keyboard through, so you can just type. You can also send keys with `adb shell input keyevent KEYCODE_1`.

> ⚠️ **#101 swallows every Back press on the calculator screen of a tablet**, so try #100 on a phone (or fix #101 first). Rotating a tablet also triggers #23, #26 and #72. That's expected.

- [ ] **98. In split-screen on a tablet, the keypad is cut off** · Medium
  - Steps: make the emulator a tablet (see above) and open the app. The History pane sits next to the calculator. Now put the app in split-screen at about half the width, or use the `am task resize` command above.
  - Expected: a window this narrow (about 550 dp) gets the normal phone layout, with the whole keypad.
  - Actual: the tablet layout stays. The History pane takes the bottom 320 dp of the window, and the keypad is cut off after the `7 8 9 ÷` row, so `=` can't be reached.
  <details><summary>Hint 1: where to look</summary>Look at <code>isTablet()</code> in <code>TwoPane.kt</code>. What does <code>computeMaximumWindowMetrics</code> measure: the screen, or the window your app actually has?</details>
  <details><summary>Hint 2: cause and fix</summary>It measures the biggest window the screen allows, so the answer never changes when your window gets smaller. In split-screen, in desktop-style windows and on foldables, those are very different. "Is this a tablet?" is the wrong question. Ask "how much space does my window have right now?" Look at <code>currentWindowAdaptiveInfo().windowSizeClass</code> (material3-adaptive) or <code>calculateWindowSizeClass(activity)</code>, and at the 600 dp / 840 dp width breakpoints.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>A big phone in landscape is about 900 dp wide. Should it get two panes, and what happens to #20 if it does? Why is checking <code>Build.MODEL</code> even worse, and how would a <code>values-sw600dp</code> boolean behave in split-screen?</details>

- [ ] **99. The selected History entry disappears when you rotate the tablet** · Medium
  - Steps: make the emulator a tablet, in landscape. Do `2+2=` and `5×6=`, then tap `5×6 = 30` in the side pane, so the card at the top shows it. Rotate to portrait (`user_rotation 1`).
  - Expected: `5×6 = 30` is still selected. (The display going back to `0` is #26, a separate bug.)
  - Actual: the card is gone and the pane says "Tap an entry to see it here". Rotate back to landscape and the old selection comes back.
  <details><summary>Hint 1: where to look</summary>The selection is in <code>rememberSaveable</code>, so why is it lost?</details>
  <details><summary>Hint 2: cause and fix</summary>Saved values are stored by their <b>position</b> in the composition. Look at where <code>HistoryPane</code> is called in <code>TwoPaneCalculator</code>: once in each branch of an <code>if</code>. To Compose those are two different places, each with its own saved slot, which is also why the old value comes back when you rotate back. Hoist the state above the <code>if</code> and pass it down, or keep it in a ViewModel with <code>SavedStateHandle</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Be ready to explain state hoisting, what <code>key()</code> and <code>movableContentOf</code> do, and what else resets when a layout switches (scroll position, text fields). Once #98 is fixed, resizing or folding switches layouts too, so the question gets more important.</details>

- [ ] **100. "Press Back again to exit" never shows: the first Back closes the app** · Medium *(Android 16+)*
  - Steps: on a phone, open the app, stay on the calculator and press Back once.
  - Expected: a "Press Back again to exit" toast. Only a second Back within 2 seconds closes the app.
  - Actual: the app closes straight away and the toast never appears. On Android 15 and older it works as expected.
  <details><summary>Hint 1: where to look</summary>Look at <code>onBackPressed()</code> in <code>MainActivity</code>. Why is it marked deprecated?</details>
  <details><summary>Hint 2: cause and fix</summary>The app targets SDK 36, and on Android 16+ that turns on predictive back by default: the system no longer calls <code>onBackPressed()</code> or sends <code>KEYCODE_BACK</code>. Adding <code>android:enableOnBackInvokedCallback="false"</code> to the manifest makes the toast show again. The supported way is <code>OnBackPressedDispatcher</code> with an <code>OnBackPressedCallback</code>, or <code>BackHandler</code> in Compose. Watch out: if your callback is enabled on every screen, History and Settings will show the toast instead of closing the app (#8 is still there). Also, any enabled callback turns off the back-to-home preview.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why is <code>android:enableOnBackInvokedCallback="false"</code> only a temporary opt-out? Is "press Back again to exit" still a good pattern with predictive back?</details>

- [ ] **101. On a tablet, Back never leaves the calculator** · Easy
  - Steps: make the emulator a tablet and open the app on the calculator. Tap an entry in the side pane, then press Back, which clears the card. Now press Back a few more times, or swipe back from the edge.
  - Expected: once nothing is selected, Back works as usual: it leaves the app (or shows #100's toast), and the swipe shows the back-to-home preview.
  - Actual: nothing happens. The app never closes with Back while the calculator is showing on a tablet. (Open History from the top bar and Back closes the app there, see #8.)
  <details><summary>Hint 1: where to look</summary>Look at the <code>BackHandler</code> in <code>HistoryPane</code>. Which <code>enabled</code> value does it use when you don't pass one?</details>
  <details><summary>Hint 2: cause and fix</summary>An enabled callback tells the system "I'll handle Back" <b>before</b> the gesture starts. That's why the system can't play the back-to-home animation, and why a callback that does nothing traps the user. <code>enabled</code> should follow your state, for example <code>enabled = selected != null</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Explain why predictive back needs to know in advance who handles Back, and how <code>PredictiveBackHandler</code> lets you animate the card away while the user is still swiping.</details>

- [ ] **102. A hardware keyboard types every key twice** · Easy
  - Steps: with the emulator focused, type `1` then `2` on your keyboard (or use `adb shell input keyevent`). Then tap `C`, `8`, `9` on the screen and press Backspace on the keyboard. Also try typing `7` and then `=`.
  - Expected: the display shows `12`. Backspace leaves `8`. `7` `=` adds one History entry.
  - Actual: the display shows `1122`. Backspace removes both digits. `7` `=` shows `77` and adds `77 = 77` to History twice. (Until #1 is fixed, Backspace on a single digit even crashes the app, because the second Backspace nobody pressed hits an empty display.)
  <details><summary>Hint 1: where to look</summary>Log every <code>KeyEvent</code> the listener in <code>HardwareKeyboard.kt</code> gets. How many events does one key press send?</details>
  <details><summary>Hint 2: cause and fix</summary>One key press sends two events, and the listener handles both. Look at <code>event.action</code> (<code>ACTION_DOWN</code> and <code>ACTION_UP</code>) and at <code>repeatCount</code> for a key that's held down. In Compose you'd normally use <code>Modifier.onKeyEvent</code> or <code>onPreviewKeyEvent</code> and check <code>KeyEventType.KeyDown</code>. Then you need a focused node, so think about what happens to focus when the user taps the screen (touch mode).</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary><code>Shift</code>+<code>8</code> should type <code>×</code> on a US keyboard, so how would you read modifiers or the typed character? How would you add <code>Ctrl</code>+<code>C</code> to copy the result?</details>

**Bad practices in this area**

- [ ] "Is it a tablet?" is one `Boolean` with a hard-coded `600`, instead of window size classes that are re-read whenever the window changes.
- [ ] The layout is picked from `LocalConfiguration.orientation`. Orientation says nothing about how much space there is: a tablet in portrait (800 dp wide) has far more room than a phone in landscape.
- [ ] Fixed pane sizes (`width(360.dp)`, `height(320.dp)`) instead of weights or a pane scaffold such as `ListDetailPaneScaffold` (that needs the `adaptive-layout` library, which isn't a dependency yet).
- [ ] `HistoryPane` copies the list code from `HistoryList`, reads the global `HistoryManager` directly, and splits strings on `" = "` again.
- [ ] `HardwareKeyboard` hooks the whole window's root view from inside one composable, ignores Shift and Ctrl, and has no keyboard shortcut help (`onProvideKeyboardShortcuts`).
- [ ] The "Press Back again to exit" toast text is hard-coded, and `lastBackPress` is a global `var`.

**Stretch goals**

- [ ] Write a Compose UI test that forces a size (`DeviceConfigurationOverride.ForcedSize`) and checks both layouts on one device.
- [ ] Add a tabletop layout for foldables with `WindowInfoTracker` and `FoldingFeature` (`androidx.window` is already a dependency): display on the top half, keypad on the bottom half.
- [ ] Make the selection survive process death and window changes by moving it into a ViewModel with `SavedStateHandle`.

## Jobs and hot flows

Three small features that all run on `appScope`. Settings has a **Reset** section that deletes your history, memory and saved files (`AppReset.kt`). History has a **Save as text** button that writes every entry to `files/history.txt`, and tapping it again starts over with the latest history (`SaveAsText.kt`). `Analytics.kt` records every keypad press and sends it to a slow, pretend server. Run `adb logcat -s Analytics` to watch what gets sent. These bugs cover starting, stopping and waiting for coroutines, and what hot flows do with the values you put in them.

> ⚠️ All three run on `appScope`, so once #37 has happened in a run (a failed memory save), they silently do nothing. Restart the app before each test. #103 is in Settings, so it needs #38 fixed. Avoid results of 1,000 or more, because #36 crashes History.

- [ ] **103. "Reset app data" says everything was reset, but nothing changes until you restart** · Medium
  - Steps: `2`, `+`, `2`, `=`, then `M+`. Open Settings and tap **Reset app data**. Look at the History count in the top bar, then go back to the calculator and press `C`, `MR`. Now force-stop and reopen the app.
  - Expected: right after the reset, History is empty and `MR` gives `0`.
  - Actual: the toast says "Everything was reset", but History still shows `(1)` and `MR` still gives `4`. After the restart both are gone. Logcat shows `AppReset: Saved data wiped` about half a second after the tap.
  <details><summary>Hint 1: where to look</summary>Look at the order of things in <code>ResetSection</code>'s <code>onClick</code>.</details>
  <details><summary>Hint 2: cause and fix</summary><code>wipeSavedData</code> starts the work and returns straight away, so everything after it runs <b>before</b> the wipe. It even returns the <code>Job</code>, and nobody uses it. You need the reload to wait: launch a coroutine (for example from <code>rememberCoroutineScope()</code>) and call <code>job.join()</code> before reloading. Even better, make <code>wipeSavedData</code> a <code>suspend</code> function that uses <code>withContext(Dispatchers.IO)</code>, so callers can't forget to wait.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary><code>join()</code> doesn't throw when the job failed, but <code>await()</code> does. How would you tell the user that the reset failed? What does <code>join()</code> return on a scope that #37 has already cancelled? Who should own this work if the user leaves Settings halfway through?</details>

- [ ] **104. Tapping "Save as text" twice saves some entries twice, in a jumbled order** · Hard
  - Steps: do five quick sums: `1+1=`, `2+2=`, `3+3=`, `4+4=`, `1+2=`. Open History and tap **Save as text**. Wait for the toast, then tap it twice, about half a second apart. Read the file with `adb shell run-as com.interviewprep.brokencalc cat files/history.txt`.
  - Expected: one tap gives "Saved 5 lines to history.txt". A second tap starts over, so the file still ends up with each entry once, in order.
  - Actual: one tap works. Two taps give "Saved 7 lines to history.txt" (the number depends on your timing), and the file has entries twice and out of order, for example `1+1`, `4+4`, `2+2`, `1+2`, `3+3`, `4+4`, `1+2`.
  <details><summary>Hint 1: where to look</summary>What does the old save do after the second tap? Look at <code>TextSaver</code>, and at what its loop does between two lines.</details>
  <details><summary>Hint 2: cause and fix</summary><code>job?.cancel()</code> only <i>asks</i> the old coroutine to stop. Cancellation is cooperative: a coroutine notices it at a suspension point (<code>delay</code>, <code>withContext</code>, <code>yield</code>) or when it checks <code>isActive</code>/<code>ensureActive()</code>. <code>Thread.sleep</code> and file writes don't check, so the old save keeps writing next to the new one. Two changes are needed: make the loop cooperative, and make the new save wait until the old one has really stopped, with <code>cancelAndJoin()</code> inside the new coroutine.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What happens if you only add <code>cancelAndJoin()</code>? And what if you only make the loop cooperative? Why does the old save never show its own toast? When would a <code>Mutex</code> be the better tool, and what is <code>withContext(NonCancellable)</code> for?</details>

- [ ] **105. Analytics loses taps: repeated keys are sent once, and fast typing skips keys** · Hard *(more practice: same lesson as #83)*
  - Steps: run `adb logcat -s Analytics` and open the app. Press `5` three times, about a second apart. Then press `1`, `2`, `3`, `4` as fast as you can.
  - Expected: logcat shows `app_open`, three `key 5` events, then `key 1`, `key 2`, `key 3` and `key 4`: eight events in total.
  - Actual: logcat shows `Sent "app_open"`, one `Sent "key 5"`, then `Sent "key 1"` and `Sent "key 4"`. Only four events arrive, and the display itself is fine.
  <details><summary>Hint 1: where to look</summary>Look at what <code>Analytics.events</code> is. What does that type do when you give it the same value twice, or two values while the collector is busy?</details>
  <details><summary>Hint 2: cause and fix</summary>A <code>StateFlow</code> holds <i>state</i>: it never emits a value equal to the current one, and a slow collector only sees the newest value (conflation). That's right for a screen, but wrong for events where every single one counts. Would replacing <code>events.value = event</code> with <code>events.emit(event)</code> help? (On a <code>MutableStateFlow</code> they do the same thing.) What about a <code>MutableSharedFlow&lt;String&gt;()</code> with <code>tryEmit</code>? Try it: with no buffer, <code>tryEmit</code> fails every time a collector is listening, and it only tells you through its return value. Compare <code>MutableSharedFlow(extraBufferCapacity = …)</code> with <code>tryEmit</code>, <code>emit</code> from a coroutine (it suspends until there's room), and a <code>Channel</code> with <code>receiveAsFlow()</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Which of those options survives a burst of 100 taps, and what should happen when the buffer is full (<code>BufferOverflow</code>)?</details>

**Bad practices in this area**

- [ ] `wipeSavedData` returns a `Job` instead of being a `suspend` function, and the UI does storage work directly in an `onClick`.
- [ ] `TextSaver` keeps a global `var job`, calls `Thread.sleep` inside a coroutine, opens the file again for every line, and reads `HistoryManager.items` from a background thread while the main thread can change it.
- [ ] `Analytics` is a global object, and its `sent` counter is changed from background threads with no synchronization.

**Stretch goals**

- [ ] Send analytics in batches: buffer events in a `Channel` and upload 10 at a time, or every 5 seconds, whichever comes first.

## Lazy lists

**Long-press `M+`** to open the **Price list**. It has two tabs. **List** has about 30 items. Each row has a tick (it's in the cart), a price, `−` and `+` for the quantity, and `✕` to delete it. You can add your own items, and they go to the top. The total is at the bottom, and **Insert total** puts it on the calculator. **Compare** shows every price, sorted A–Z, cheapest first or dearest first. Tap a price there to use it on the calculator.

Both tabs use a `LazyColumn` (`PriceListDialog.kt`), and the items live in `PriceListViewModel.kt`. These are the only lazy lists in the app. The bugs cover item keys, where row state lives, and the scroll position.

> ⚠️ #109 and #110 are both in the **List** tab, and #109 moves the quantities as well as the ticks. So watch only the **ticks** for #109. For #110, only scroll: don't add or delete anything. #111 and #112 are both in **Compare**. #111 crashes the app, and the list starts fresh after a restart, so items you added are gone.

- [ ] **109. Deleting or adding an item moves the ticks to other items** · Medium
  - Steps: long-press `M+` and tick `Eggs`. Delete `Milk`, the row above it, with `✕`. Then start again (force-stop the app and open it), tick `Milk`, and add an item `Jam` with price `2`.
  - Expected: `Eggs` stays ticked after the delete. `Milk` stays ticked after the add, and `Jam` is not ticked.
  - Actual: after the delete, `Eggs` has no tick and `Bread` is ticked. After the add, `Jam` is ticked and `Milk` isn't. The tick stays at the same place on the screen while the items move.
  <details><summary>Hint 1: where to look</summary>Look at the <code>items(…)</code> call in <code>ItemList</code>. How does the list know that a row is still the same item after the items move? Compare it with the other <code>LazyColumn</code> in the file.</details>
  <details><summary>Hint 2: cause and fix</summary>Without a <code>key</code>, a <code>LazyColumn</code> uses the position as the identity of a row. Everything the row remembers belongs to "row 1", not to "Eggs". When <code>Milk</code> is deleted, <code>Bread</code> becomes row 1 and gets the tick. Give each row a stable, unique key: <code>items(vm.items, key = { it.id })</code>. Now the state moves with the item. After this fix, an item you add while you're at the top lands just <b>above</b> the first visible row, so you have to scroll up to see it. That has the same cause as #112.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why would <code>key = { it.hashCode() }</code> or the index be a bad key? Which types can a key have on Android, and why? After the fix, the ticks still disappear when you open Compare and come back, even though they use <code>rememberSaveable</code>. Why? What does <code>Modifier.animateItem()</code> need to work? What is <code>contentType</code> for, and when does it help?</details>

- [ ] **110. Quantities go back to 0 when you scroll away, but the total still counts them** · Medium
  - Steps: long-press `M+` and tap `+` on `Milk` three times. The total is `$3.60`. Scroll down until `Milk` is well off the screen, then scroll back to the top. Now tap `+` on `Milk` once more.
  - Expected: `Milk` still shows `3` after scrolling. The last tap makes it `4`, and the total `$4.80`.
  - Actual: `Milk` shows `0`, but the total still says `$3.60`. The last tap makes it `1`, and the total drops to `$1.20`. Rotating, or opening Compare and coming back, resets the number in the same way.
  <details><summary>Hint 1: where to look</summary>Look at <code>quantity</code> in <code>PriceRow</code>, and at what the total is calculated from. What happens to a row in a <code>LazyColumn</code> when it leaves the screen?</details>
  <details><summary>Hint 2: cause and fix</summary>A <code>LazyColumn</code> only keeps the rows that are on or near the screen. When a row scrolls away it leaves the composition, and everything in <code>remember</code> is lost. The quantity also exists twice: once in the row and once in <code>vm.quantities</code>, and the total uses the second one. Keep only the one in the ViewModel. Pass it in with <code>quantity = vm.quantities[item.id] ?: 0</code>, delete the <code>remember</code>, and have the buttons call <code>onQuantity(quantity + 1)</code> and <code>onQuantity(quantity - 1)</code>. Changing <code>remember</code> to <code>rememberSaveable</code> fixes the scrolling, but there are still two copies, and the number still resets when you open Compare and come back.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does the tick survive scrolling when the quantity doesn't? Where does a <code>LazyColumn</code> keep <code>rememberSaveable</code> values for rows that are off the screen, and what does that cost with 10,000 rows? What else restarts when a row comes back, for example a <code>LaunchedEffect(Unit)</code> or an animation? When is it fine to keep state in a row? If the ticks moved to the ViewModel too, would #109 still need a key?</details>

- [ ] **111. Compare crashes once two items have the same name** · Easy
  - Steps: long-press `M+`. Add an item `Bread` with price `2` (there's already a `Bread` for `$1.50`). Tap **Compare**. Then open the app again and do the same with `Soap`: open Compare and scroll down.
  - Expected: Compare shows both items with their prices.
  - Actual: with `Bread` the app crashes as soon as you tap Compare. With `Soap`, Compare opens fine, and the crash comes when you scroll down to it. Logcat shows `IllegalArgumentException: Key "Bread" was already used. If you are using LazyColumn/Row please make sure you provide a unique key for each item.`
  <details><summary>Hint 1: where to look</summary>The exception message says what went wrong. Then look at how <code>CompareList</code> tells the list which row is which.</details>
  <details><summary>Hint 2: cause and fix</summary>The key is <code>it.name</code>, and nothing stops two items from having the same name. Two rows with the same key can't be in the list at the same time, so Compose throws. Use something that is unique by design: <code>key = { it.id }</code>. Blocking duplicate names would also stop this crash, but the same item at two prices is a fair thing to compare.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Why does the crash only come when both rows are on or near the screen, and what does that mean for your tests? Where would you get a key if the server sends no id? Paging can load the same item twice while the data changes. What would you do about it? Is it better to crash here, or to remove duplicates quietly with <code>distinctBy</code>?</details>

- [ ] **112. Tapping "Cheapest" doesn't show the cheapest items** · Medium
  - Steps: long-press `M+` and tap **Compare**. The list starts with `Apples`. Without scrolling, tap **Cheapest**, then **Dearest**.
  - Expected: the list starts at the top each time: `Water` (`$0.45`) for Cheapest and `Olive oil` (`$7.90`) for Dearest.
  - Actual: `Apples` stays the first row you see, both times. Under it are `Juice`, `Tea` and `Butter` for Cheapest, and `Potatoes`, `Chocolate` and `Rice` for Dearest. The sorting is right, but you have to scroll up to find `Water` or `Olive oil`.
  <details><summary>Hint 1: where to look</summary>The sorting in <code>CompareList</code> is fine. Scroll up after you tap Cheapest and see what's there. What does the <code>LazyColumn</code> try to keep in place when its items move?</details>
  <details><summary>Hint 2: cause and fix</summary>When a list has keys, the <code>LazyColumn</code> remembers the key of the first visible row and follows it. That's what you want when new items arrive above the row someone is reading, but not after a new sort. Create the state with <code>rememberLazyListState()</code>, pass it to the <code>LazyColumn</code>, and call <code>listState.requestScrollToItem(0)</code> in the chip's <code>onClick</code>, next to <code>sort = option</code>. A <code>LaunchedEffect(sort) { listState.scrollToItem(0) }</code> works too, but it also runs when the list first appears, so it would throw away a restored scroll position. Removing the key looks like a fix too, but only while the list is at the top. If you've scrolled down, a new sort still leaves you in the middle.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What's the difference between <code>scrollToItem</code>, <code>animateScrollToItem</code> and <code>requestScrollToItem</code>? Which of them suspend? In a chat or a feed, when should the list jump to a new item, and when should it stay where it is? How would you show a "3 new items" button without recomposing on every scrolled pixel (see #69)?</details>

**Bad practices in this area**

- [ ] `PriceListDialog`, `AddItemRow`, `ItemList` and `CompareList` all take the whole `PriceListViewModel`, so none of them can be previewed or tested on their own.
- [ ] `items` and `quantities` are public and mutable, so any composable can change them. `ItemList` writes to `quantities` directly.
- [ ] `CompareList` sorts the list inside the composable, on every recomposition and sometimes twice. Sort in the ViewModel, or use `remember` with the right keys.
- [ ] The tab and the sort order are strings (`"list"`, `"Cheapest"`), and the label on the chip is also the value the code compares with.
- [ ] A price that isn't a number silently becomes `0.0`. Prices are `Double`, and the total is rounded by hand to hide the errors.
- [ ] `−`, `+` and `✕` are small `Text`s with `clickable`: they're smaller than 48 dp and have no button role. TalkBack can't say which item they belong to.
- [ ] Delete has no confirmation and no undo.
- [ ] The list is only in memory, so everything you add is gone after a restart.
- [ ] Another hidden long-press with a global flag (`showPriceList`).

**Stretch goals**

- [ ] Animate adds, deletes and sorts with `Modifier.animateItem()`, then remove the keys and see what changes.
- [ ] Group the items under sticky headers (`stickyHeader`), with a different `contentType` for headers and rows.
- [ ] Delete with a swipe (`SwipeToDismissBox`), with an "Undo" snackbar that puts the item back in the same place.
- [ ] Write Compose UI tests for #109, #110 and #112. `performScrollToIndex` and `performScrollToKey` help. Which of these bugs would a test with three items miss?

## Sign-in, retries and timeouts

Long-press `M−` on the keypad to open **Cloud sync**. It signs in to a pretend account and uploads or downloads your history. The networking code is in `CloudApi.kt` (Retrofit, OkHttp, tokens) and `CloudSync.kt` (what each button does). The state is in `CloudSyncViewModel.kt`.

There is no real server. `CloudServer.kt` and `CloudServerSocket.kt` pretend to be one inside the app, so this works offline and without the `INTERNET` permission. **Those two files are not part of the exercise. Don't change them to fix a bug.** The comment at the top of `CloudServer.kt` is the API documentation, so read it like you would read a backend team's docs. OkHttp itself is real: interceptors, an `Authenticator`, timeouts and cancelling all work as usual.

Good to know:

- Watch both sides with `adb logcat -s CloudServer CloudSync`. `CloudServer` lines are what the server received and answered.
- An access token works for 30 seconds. A refresh token works once.
- Every tap on **Upload history** adds your whole history to what the server already has. That part is on purpose.
- The bottom row of the dialog changes how the server behaves. **Slow once** makes the next answer take 5 seconds. **Busy** makes the server answer `503 Service Unavailable` for a while. Both go back to **Normal** by themselves.
- The server keeps everything in memory. Force-stop the app to start again with an empty server.

> ⚠️ The calculator clears its display after 30 seconds (#30). That's fine here, because the dialog stays open.

- [ ] **113. 30 seconds after you sign in, uploads and downloads stop working** · Medium
  - Steps: force-stop and reopen the app. Type `1+1=`, then long-press `M−`. Tap **Sign in as demo**, then **Download**. Leave the dialog open for 30 seconds and tap **Download** again. Try **Upload history** too.
  - Expected: both keep working. The user stays signed in.
  - Actual: the first download works. After 30 seconds, every upload and download shows "Something went wrong (401)". It only works again after **Sign out** and **Sign in as demo**.
  <details><summary>Hint 1: where to look</summary>Compare the <code>CloudServer</code> log lines of the first download and the second one. What does the server say about the token? Read in the API docs what the app can do about that. Then look in <code>CloudApi.kt</code> and <code>CloudSync.kt</code>: which code reacts to that answer?</details>
  <details><summary>Hint 2: cause and fix</summary>The access token has expired, so the server answers 401. <code>TokenInterceptor</code> only adds the token, and nothing handles the 401, even though the app has a refresh token. Add an OkHttp <code>Authenticator</code> to <code>CloudClient</code>. OkHttp calls it on every 401. In <code>authenticate()</code>, get new tokens with <code>auth/refresh</code>, save them in <code>Session</code>, and return <code>response.request</code> with the new <code>Authorization</code> header. OkHttp then sends the request again, and the user notices nothing. <code>authenticate()</code> isn't a <code>suspend</code> function, so <code>runBlocking</code> is acceptable there: it runs on an OkHttp thread, not on the main thread. Two traps: return <code>null</code> if <code>response.priorResponse</code> isn't <code>null</code>, or a token that is always rejected gives you up to 20 refreshes in a row before OkHttp gives up. And send the refresh request with a second <code>OkHttpClient</code> that doesn't have this authenticator, or a rejected refresh calls the authenticator again.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What is the difference between an <code>Authenticator</code> and an <code>Interceptor</code>, and between 401 and 403? The app knows when the token expires, so why isn't it enough to check the clock before each request? What should the user see when the refresh token is rejected too? Where would you store the tokens, and what happens to them after process death? Why have a short access token and a long refresh token at all?</details>

- [ ] **114. "Check account" signs you out if you've been signed in for a while** · Hard
  - Steps: force-stop and reopen the app. Long-press `M−`, tap **Sign in as demo**, then **Check account**. Leave the dialog open for 30 seconds and tap **Check account** again.
  - Expected: it shows "demo: 2 devices, 0 entries" both times.
  - Actual: the first time works. The second time says "You've been signed out. Please sign in again." It happens every time.
  <details><summary>Hint 1: where to look</summary>Look at the log for the second tap. How many times does the app call <code>auth/refresh</code>, and which refresh token does it send each time? Then read <code>accountInfo()</code> in <code>CloudSync.kt</code>, and the rule about refresh tokens in the API docs.</details>
  <details><summary>Hint 2: cause and fix</summary>This is a race condition. <code>accountInfo()</code> starts three coroutines, and all three see an expired token before any new one has arrived. So all three refresh with the same refresh token. The server accepts the first one and rejects the others, because the token works only once, and the app treats that as "signed out". Only one refresh may run at a time, and the others must wait for its result ("single flight"). Put the whole body of <code>refreshIfExpired()</code> inside <code>mutex.withLock { }</code>. The expiry check must be <b>inside</b> the lock: a coroutine that has waited then sees the new token and returns. If you fixed #113 with an <code>Authenticator</code>, it has the same problem when several requests get a 401 together (without <code>refreshIfExpired()</code>, you see "Something went wrong (401)" instead of the sign-out). There, use <code>synchronized</code>, and only refresh if the failed request's <code>Authorization</code> header still has the current token. If it has an older one, just send the request again with the current token.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>All three coroutines run on the main thread. How can they still race? Why a coroutine <code>Mutex</code> here and not <code>synchronized</code>? What goes wrong if the expiry check is outside the lock? Refreshing once before the three <code>async</code> calls also fixes this screen, so why is that a weaker fix? Now you may have two places that refresh, <code>refreshIfExpired()</code> and the <code>Authenticator</code>. How do you make sure they don't race with each other? What happens if the server accepts the refresh, but its answer never reaches the phone? Why do servers use refresh tokens that work only once?</details>

- [ ] **115. On a slow connection, one upload puts every entry on the server twice** · Medium
  - Steps: force-stop and reopen the app. Type `1+1=`, `C`, `2+2=`, `C`, `3+3=`. Long-press `M−` and tap **Sign in as demo**. Tap **Slow once**, then tap **Upload history** one time. Wait about 4 seconds, then tap **Download**.
  - Expected: "Uploaded 3 entries. The server now has 3."
  - Actual: "Uploaded 3 entries. The server now has 6." The download shows every entry twice. Without **Slow once**, the same upload is fine.
  <details><summary>Hint 1: where to look</summary>You tapped once. How many <code>POST /history</code> lines are in the <code>CloudServer</code> log, and what did the server answer to each one? Now find the <code>CloudSync</code> line between them, and the code that writes it. When the app gives up waiting, what does it know about the first request?</details>
  <details><summary>Hint 2: cause and fix</summary>The client waits 3 seconds (<code>readTimeout</code>), and the server needs 5. A timeout doesn't mean that the request failed. It means that you don't know. Here the server had already saved the entries, and only the answer was late. <code>upload()</code> then sends the same POST again, and POST isn't idempotent: doing it twice isn't the same as doing it once. Keep the retry, but let the server recognise it. Create one key per upload with <code>UUID.randomUUID().toString()</code> <b>before</b> the loop, and send it with every attempt in the <code>Idempotency-Key</code> header (<code>@Header("Idempotency-Key")</code> in <code>CloudApi</code>). The server then gives the first answer again and adds nothing. A new key for each attempt fixes nothing.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Which HTTP methods are idempotent, and which are safe to retry? Why is a longer timeout not a real fix? What if you removed the retry instead? What if the app is killed between the two attempts: where would the key have to live? How would you design the API so it doesn't need a key at all (for example <code>PUT</code> with an id for each entry)? OkHttp can retry by itself (<code>retryOnConnectionFailure</code>). Why didn't it retry here?</details>

- [ ] **116. When the server is busy, "Download" never finishes** · Medium
  - Steps: force-stop and reopen the app. Long-press `M−` and tap **Sign in as demo**. Tap **Busy**, then **Download**. Wait 10 seconds. Tap **Close**, wait a few seconds, and open Cloud sync again.
  - Expected: the download works after a few seconds, or it stops with a clear error.
  - Actual: the spinner never stops. The log shows `GET /history … -> 503` about 6 times per second, also while the dialog is closed. When you open it again, the spinner is still there and all the buttons above it are disabled, including **Sign out**.
  <details><summary>Hint 1: where to look</summary>Keep the log open while the spinner is showing. How many requests does the app send per second? Look at the headers in the API docs for a 503, and at what ends the busy period. Then read the loop in <code>download()</code>: what makes it stop, and what makes it wait?</details>
  <details><summary>Hint 2: cause and fix</summary><code>download()</code> tries again immediately and forever. The server is busy because of too many requests, and it only recovers when it gets 2 seconds of quiet, so the retries themselves keep it busy. Wait before each new attempt, and stop after a few. The server says how long to wait in the <code>Retry-After</code> header: <code>delay()</code> for that many seconds. If the header is missing, use exponential backoff (1 s, 2 s, 4 s…). After 5 attempts, for example, throw the <code>HttpException</code>, so the user gets an error instead of a spinner. The loop also keeps running after you close the dialog, because it runs in the <code>viewModelScope</code> of a ViewModel that belongs to the Activity.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What is jitter, and why does it matter when thousands of phones retry at the same moment? Which errors are worth a retry (503, 429, timeout), and which aren't (400, 404)? Would you put the retry in an interceptor, in the repository, or in a Flow with <code>retryWhen</code>? Should closing the dialog cancel the download? Should it cancel an upload? When is WorkManager with <code>setBackoffCriteria</code> a better choice than a loop?</details>

**Bad practices in this area**

- [ ] `Session` is a global object with public `var`s. Any code can change the tokens, from any thread, and the UI has its own copy of "signed in" (`signedIn`) that can get out of step.
- [ ] The app writes its tokens to logcat ("Signed in with access-1", "refreshing with refresh-1"). Never log real tokens.
- [ ] `CloudClient` and `CloudSync` are global objects, although the project has Hilt. You can't replace them with a fake in a test. `CloudClient` also builds a second `OkHttpClient` with its own thread pool, instead of sharing one with `newBuilder()`.
- [ ] `TokenInterceptor` also adds the `Authorization` header to `auth/login` and `auth/refresh`, which don't need it.
- [ ] `api.download()` returns `Response<T>` and the other calls return the body directly, so errors are handled in two different ways.
- [ ] Two hand-written retry loops in one file, with different rules.
- [ ] Users see raw status codes ("Something went wrong (401)"), and every `IOException` becomes "Can't reach the server".
- [ ] A testing control (the "Pretend the server is" row) is in the production dialog. It belongs in a debug build.
- [ ] Another hidden long-press controlled by a global flag (`showCloudSync`), with no accessibility action. All strings are hard-coded.

**Stretch goals**

- [ ] Write JVM tests with `MockWebServer` (already a test dependency): a 401 followed by a refresh, three parallel requests with exactly one refresh, and an upload that times out and sends the same `Idempotency-Key` twice.
- [ ] Move the retry rules into one function, for example `retryWithBackoff(maxAttempts) { … }`, with exponential backoff and jitter. Test it with `runTest` and virtual time.
- [ ] Do the upload with WorkManager, so it finishes even if the user closes the app. Where do you keep the idempotency key between attempts?
- [ ] Send only the entries that are new since the last upload. What has to change in the API to make that safe?

## Release builds and R8

Long-press `±` on the keypad to open **Number bases**. It shows the number on the display in hexadecimal, binary or octal, with a short note about the base. **More formats** adds Roman numerals and base 36. The code is in `NumberBases.kt` and `NumberBasesDialog.kt`.

Everything here works in the debug build. These bugs only show up in the **release** build, which is the one your users get. A release build runs R8, which removes code it thinks nobody uses and gives short new names to the rest. It also removes unused resources. The settings are in `app/build.gradle.kts` and `app/proguard-rules.pro`. Release is signed with the debug key here, so you can install it like a debug build:

```bash
./gradlew installRelease
adb shell am start -n com.interviewprep.brokencalc/.MainActivity
```

Good to know:

- In Android Studio, pick **release** in the **Build Variants** window. After every fix, test the release build again, not only debug.
- A release build isn't debuggable. You can't attach the debugger, and `adb shell run-as com.interviewprep.brokencalc …` doesn't work, so you can't read the app's files or preferences. `Log.d` and logcat still work. The other sections use `run-as` in a few steps, so go back to `./gradlew installDebug` for those.
- `adb logcat -b crash` shows only crashes, so the log spam from #31 can't hide them.
- R8 writes reports to `app/build/outputs/mapping/release/`. `mapping.txt` has the old and new name of every class and method.
- `retrace` turns an obfuscated stack trace back into real names. It comes with the SDK command-line tools (in Android Studio: **SDK Manager** > **SDK Tools** > **Android SDK Command-line Tools**):

  ```bash
  $ANDROID_HOME/cmdline-tools/latest/bin/retrace app/build/outputs/mapping/release/mapping.txt crash.txt
  ```

  If you don't have it, Gradle has already downloaded a copy:

  ```bash
  java -cp "$(find ~/.gradle/caches/modules-2 -name 'builder-8.13.2.jar' | head -1)" com.android.tools.r8.retrace.Retrace app/build/outputs/mapping/release/mapping.txt crash.txt
  ```

> ⚠️ Every release build overwrites `mapping.txt`. It only fits the APK from the same build, so retrace a crash **before** you change code and build again. Also, the calculator clears its display after 30 seconds (#30), and then the open dialog shows `0`.

- [ ] **117. "More formats" crashes the app, and the stack trace is unreadable** · Hard *(release build only)*
  - Steps: install the release build. Run `adb logcat -b crash -c`. Type `255`, long-press `±` and tap **More formats**. Save the crash with `adb logcat -b crash -d -v raw > crash.txt`. Start from that file, not from the source code: use `retrace` (see above) to find the line that crashed.
  - Expected: two more lines, `Roman: CCLV` and `Base 36: 73`, like in the debug build.
  - Actual: the app crashes. The last `Caused by:` in `crash.txt` is `java.lang.NoSuchMethodException: n5.v3.<init> []`, and the lines under it look like `at a0.l.b(r8-map-id-…:276)`. No class, method or file name from this app is readable. The short names can be different in your build.
  <details><summary>Hint 1: where to look</summary>In the retraced file, find the first line that belongs to this app. <code>retrace</code> doesn't translate the short class name inside the exception message, so look that one up yourself: <code>grep -e "-> n5.v3:" app/build/outputs/mapping/release/mapping.txt</code>. What does <code>&lt;init&gt;</code> mean, and which code in the app asks for it?</details>
  <details><summary>Hint 2: cause and fix</summary>The trace leads to <code>extraLines()</code> in <code>NumberBases.kt</code>, and the class is <code>RomanFormat</code>. <code>&lt;init&gt;</code> is its constructor. The app only creates the formats with reflection: <code>type.getDeclaredConstructor().newInstance()</code>. R8 reads your code, but it can't see which constructor that line calls. Nobody else calls <code>RomanFormat()</code>, so R8 removes the constructor as unused code. You can see it in <code>usage.txt</code>, next to <code>mapping.txt</code>, which lists everything R8 removed. The best fix is to not use reflection: <code>val extraFormats = listOf(RomanFormat(), Base36Format())</code>. Then R8 sees the constructor calls. If you want to create them later, use a list of functions: <code>listOf(::RomanFormat, ::Base36Format)</code>. If you can't avoid reflection, add a small rule to <code>proguard-rules.pro</code>: <code>-keepclassmembers class * implements com.interviewprep.brokencalc.ExtraFormat { &lt;init&gt;(); }</code>. Don't keep the whole package and don't turn R8 off. That hides the problem and makes the app bigger.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What do <code>-keep</code>, <code>-keepclassmembers</code> and <code>-keepnames</code> each protect? When would you use <code>@Keep</code>? What would change with <code>Class.forName("com.interviewprep.brokencalc." + name)</code>? With AGP 8, <code>-keep class X</code> also keeps the constructor without parameters. With AGP 9 it doesn't any more: how would you find out before your users do? Hilt, Room and Retrofit use generated code or reflection too, so why do they work here without any rules from you? Where do you keep the <code>mapping.txt</code> of each version you ship, and how does Play Console or Crashlytics get it?</details>

- [ ] **118. Number bases forgets the base you picked** · Medium *(release build only)*
  - Steps: install the release build. Type `255`, long-press `±` and tap **BIN**. Tap **Close**, then long-press `±` again.
  - Expected: the dialog opens with **BIN** selected and shows `11111111`, like in the debug build.
  - Actual: it opens with **HEX** selected and shows `FF`. It's the same with **OCT**, and after you restart the app. Nothing crashes, and logcat says nothing about it.
  <details><summary>Hint 1: where to look</summary>Look at <code>saveBase()</code> and <code>loadBase()</code> in <code>NumberBases.kt</code>. Which text goes into the preferences? Don't guess it from the source code: add a <code>Log.d</code> and read it in the release build.</details>
  <details><summary>Hint 2: cause and fix</summary><code>saveBase()</code> saves <code>javaClass.simpleName</code>. In debug that's <code>Binary</code>. In release R8 has renamed the class, so it saves something like <code>m</code>. But <code>loadBase()</code> compares with the text <code>"Binary"</code>, and R8 doesn't change text. Nothing matches, so it returns <code>Hex</code>. A class name is not data: it can change in every build. Save a value that you choose and never change, for example an <code>id</code> or the <code>title</code> (<code>"BIN"</code>), and read it with <code>allBases.firstOrNull { it.title == saved } ?: Hex</code>. A <code>-keepnames</code> rule also makes the bug go away, but then the saved value still breaks when somebody renames the class.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>What happens to people who already have the old value saved when you ship the fix? Is it safe to save the <code>name</code> of an enum value? And its <code>ordinal</code>? Imagine that <code>loadBase()</code> also compared with <code>Binary.javaClass.simpleName</code>. It would work in every test on one build, so when would it break? Where else do apps use class names as data (analytics events, log tags, JSON)? How could <code>loadBase()</code> make this kind of problem easier to notice?</details>

- [ ] **119. The note about each base is missing** · Medium *(release build only)*
  - Steps: install the release build. Type `255`, long-press `±` and look under the result. Tap **BIN** and **OCT** too.
  - Expected: a grey note under each result, for example "Two hex digits are exactly one byte. Colours and memory addresses use it." for HEX, like in the debug build.
  - Actual: there's no note for any base. Nothing crashes, and logcat says nothing about it.
  <details><summary>Hint 1: where to look</summary>The three notes are text files in <code>app/src/main/res/raw</code>. How does <code>baseNote()</code> in <code>NumberBases.kt</code> find them, and what does it do when it can't? Then look for the files in the release APK (<b>Build</b> > <b>Analyze APK</b>).</details>
  <details><summary>Hint 2: cause and fix</summary>The files aren't in the release APK. <code>isShrinkResources = true</code> removes every resource that nobody seems to use, and <code>app/build/outputs/mapping/release/resources.txt</code> says <code>raw/hex_note : reachable=false</code>. The code builds the name while the app runs (<code>base.title.lowercase() + "_note"</code>) and asks <code>getIdentifier()</code> for it, so there's no <code>R.raw.hex_note</code> in the code for the shrinker to find. <code>getIdentifier()</code> then returns <code>0</code>, and the code treats that as "this base has no note". Use the real ids: give <code>NumberBase</code> a <code>val note: Int</code> with <code>R.raw.hex_note</code> and so on. Now the compiler checks them too. If the name must be dynamic, add <code>res/raw/keep.xml</code> with <code>&lt;resources xmlns:tools="http://schemas.android.com/tools" tools:keep="@raw/*_note" /&gt;</code>.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Rename the files to <code>note_hex</code>, <code>note_bin</code> and <code>note_oct</code>, and build the name with <code>"note_" + …</code>. Now the bug is gone without a fix. Why? (Read <code>resources.txt</code>.) Would you trust that? What does <code>tools:shrinkMode="strict"</code> do? Why can't you use <code>isShrinkResources</code> without <code>isMinifyEnabled</code>? What did lint say about these three files? Which other names does nobody check at build time (deep links, font names from a server)?</details>

**Bad practices in this area**

- [ ] Reflection and class names do the work of a simple list or an `enum`. Normal code would be shorter, and the compiler and R8 could check it.
- [ ] Problems are hidden instead of reported: `baseNote()` returns an empty text for a missing file, and `loadBase()` returns `Hex` for a value it doesn't know. A log line would have shown both bugs quickly.
- [ ] `@SuppressLint("DiscouragedApi")` hides the lint warning about `getIdentifier()`.
- [ ] `baseNote()` opens and reads a file on the main thread, on every recomposition. It also never closes it.
- [ ] The notes are English text files in `res/raw`, so they can't be translated with the other strings. The rest of the text in the dialog is hard-coded.
- [ ] The UI model reads `MainActivity.prefs` directly, so you can't test `loadBase()` without an Activity.
- [ ] Release is signed with the debug key. That's fine for practice, but Google Play doesn't accept it. A real key must not be in the repo.
- [ ] `checkReleaseBuilds = false` turns off the lint check that normally runs with every release build. Turn it on again and see what it finds.
- [ ] Nobody tests the release build. The comment in `proguard-rules.pro` says that no rules are needed, and nobody checked.
- [ ] One more hidden long-press with a global flag (`showNumberBases`) and no accessibility action.

**Stretch goals**

- [ ] Make a check that would have caught all three bugs: run a small UI test against a minified build. Look at `testBuildType`, or add a third build type that is minified like release. Which keep rules do the tests themselves need?
- [ ] Prepare for AGP 9: add `android.r8.strictFullModeForKeepRules=true` and `android.r8.optimizedResourceShrinking=true` to `gradle.properties`, build release and test the app again. They're the default in AGP 9.
- [ ] Compare the size of the debug and release APKs with **Analyze APK**. How much smaller does R8 make the code, and how much of the rest is resources?
- [ ] Read a real signing key from environment variables or `local.properties`, and use the debug key only when it isn't there.

## Build setup

This one isn't a bug: the app works the same before and after. But "how do you manage dependencies in a multi-module project?" is a common interview question, and this build is a good example of what goes wrong without a plan. There's no `gradle/libs.versions.toml`. `app/build.gradle.kts` has 37 dependencies with a hard-coded version, and the root `build.gradle.kts` has 7 plugins, each with its own version. Many versions are copied by hand: Room `2.7.2` and Hilt `2.57.1` each appear five times across the two files and lifecycle `2.9.2` four times, Kotlin `2.2.10` is in three plugins and inside the KSP version, and the Compose BOM version is written twice.

Follow Android's guide, [Migrate your build to version catalogs](https://developer.android.com/build/migrate-to-catalogs).

- [ ] **Migrate the build to a version catalog**
  - Steps:
    1. Before you change anything, save what Gradle resolves today: `./gradlew -q :app:dependencies > deps-before.txt` and `./gradlew -q buildEnvironment > plugins-before.txt`. (`-q` leaves out the "BUILD SUCCESSFUL in 3s" line, which would otherwise show up in the diff.)
    2. Create `gradle/libs.versions.toml` with `[versions]`, `[libraries]` and `[plugins]`.
    3. In the root `build.gradle.kts`, use `alias(libs.plugins.…) apply false`. In `app/build.gradle.kts`, use `alias(libs.plugins.…)` and `libs.…` for every dependency.
    4. Run the two commands again into `deps-after.txt` and `plugins-after.txt`, and `diff` them against the "before" files.
  - Done when: no version string is left in either `build.gradle.kts`, `./gradlew assembleDebug` passes, and both diffs are empty. The unit tests and lint still fail exactly as before.
  <details><summary>Hint 1: where to look</summary>Which versions are really shared, and which ones only look the same today? Run the diff early, and let it tell you what changed.</details>
  <details><summary>Hint 2: cause and fix</summary>The diff is the point: a migration that quietly bumps or drops a version is the most common mistake, and the build will still pass. Watch these spots. The Compose BOM goes in the catalog once, as <code>platform(libs.…)</code>, and the libraries it manages get <b>no</b> version, so don't invent one. Give each family that is released together one shared version (<code>room</code>, <code>hilt</code>, <code>lifecycle</code>, <code>okhttp</code>, <code>retrofit</code>), and reuse <code>hilt</code> for the Hilt plugin and <code>room</code> for the Room plugin. But don't share a version just because the numbers match today: <code>navigation-compose</code> is <code>2.9.3</code>, not lifecycle's <code>2.9.2</code>. The KSP version (<code>2.2.10-2.0.2</code>) contains the Kotlin version but can't reference it, so it's its own entry. Remember it when you bump Kotlin.</details>
  <details><summary>Follow-up questions (open after you've solved it)</summary>Compare catalog vs <code>buildSrc</code> vs convention plugins (<code>build-logic</code>), and how they work together. When is a <code>[bundles]</code> entry worth it? Why can a catalog change rebuild less than a <code>buildSrc</code> change? How do Dependabot and Renovate update a catalog? Should <code>compileSdk</code> and <code>minSdk</code> live in the catalog too?</details>

**Stretch goals**

- [ ] Move the shared Android setup (`compileSdk`, `minSdk`, Java/Kotlin targets, Compose) into a convention plugin in an included `build-logic` build, so a second module would only need one `plugins { }` line.
- [ ] Add a Dependabot or Renovate config that understands `libs.versions.toml`, and decide which updates should be grouped (for example Kotlin, KSP and the Compose compiler plugin).

---

## Bad practices to refactor

These aren't user-visible bugs, but an interviewer will notice them. Being able to explain why each one matters is as important as fixing it.

- [ ] Static `MainActivity.instance` (Activity leak, hidden with `@SuppressLint("StaticFieldLeak")`).
- [ ] Global mutable state (`currentScreen`, `selectedHistoryItem`, `Memory`, `HistoryManager`) instead of state owned by a ViewModel and passed down.
- [ ] `GlobalScope` and `@OptIn(DelicateCoroutinesApi::class)` used to silence the warning.
- [ ] A hand-rolled global `appScope` that's never cancelled, instead of `viewModelScope` or a lifecycle-aware or injected application scope.
- [ ] Dispatchers are hard-coded everywhere (`Dispatchers.IO` for CPU work, `Default` for a timer), so the code can't be tested with a `TestDispatcher`.
- [ ] Fake `delay`s and `Random` latency used to make things "feel" async.
- [ ] `catch (e: Exception)` inside coroutines, which swallows cancellation.
- [ ] `appEntryPoint()` acts as a service locator, and it's built on the static `MainActivity.instance`. Entry points are for code Hilt can't reach, not a shortcut to avoid constructor injection.
- [ ] `EntryPointAccessors` is called on every button tap (`CalcButton`) and every calculation.
- [ ] Half-migrated DI: `HistoryManager`, `Memory`, `appScope` and `MainActivity.prefs` are still global objects, and SharedPreferences is reached two different ways.
- [ ] An `@Provides` that duplicates an `@Inject constructor`, and fakes (`InMemorySettingsStore`) living in the `main` source set.
- [ ] Every module, qualifier and entry point is in one `Di.kt` file. `object` modules and `abstract` modules are mixed without a reason.
- [ ] `SharedPreferences.commit()` on the main thread, and on **every recomposition** in `SettingsScreen`.
- [ ] Side effects (prefs writes, state writes) directly in composable bodies.
- [ ] Navigation with magic strings and an `if/else` chain. No type safety, no back stack.
- [ ] Stringly-typed button handling (`onButton(label: String)` with a giant `when`). Use a sealed class or enum for actions.
- [ ] Business logic, persistence and UI mixed together. `Calculator.format` reads SharedPreferences directly. `History.kt` has both storage and UI.
- [ ] Composables take the whole `CalculatorViewModel` instead of state plus lambdas (hard to preview and test).
- [ ] Composables have no `modifier: Modifier = Modifier` parameter, and `height: Int` is passed around instead of `Dp`.
- [ ] Hard-coded strings almost everywhere (only two are in `strings.xml`), plus hard-coded colours, dimensions and font sizes. The app name is hard-coded in the manifest, and file names such as `"history.txt"` and `"input_log.txt"` are repeated as literals in several files.
- [ ] Hard-coded colours instead of `MaterialTheme.colorScheme`. No typography or shapes in the theme.
- [ ] `Box` + `clickable` for buttons: no button role for accessibility, no ripple customisation, `⌫` has no content description, touch targets are fixed.
- [ ] `Column` + `verticalScroll` + `for` loop for a list that can grow without limit. Use `LazyColumn` with stable `key`s.
- [ ] `items.reversed()` allocates a new list on every recomposition.
- [ ] `!!` everywhere, `lateinit` statics, and a `catch` that's too narrow in one place and silent fallbacks (`?: 0.0`) in others.
- [ ] Java-style Kotlin: `for (i in 0 until expr.length)`, `"" + x` concatenation, `if (x) return a else return b`, `ArrayList` instead of `List`, `var` where `val` would do.
- [ ] `String.format` without a `Locale`.
- [ ] No `@Preview`s.
- [ ] Very few tests, and some of them are broken (see the Testing section). Most of the app has no tests at all.
- [ ] Nobody runs lint. `./gradlew lintDebug` fails with 6 errors and about 65 warnings, and most of those errors point straight at bugs in this list. Reading the lint report (`app/build/reports/lint-results-debug.html`) is a fair first move in an interview. Make it part of the build or CI once it's clean.
- [ ] No version catalog (`libs.versions.toml`). Versions are hard-coded in the Gradle files. The **Build setup** section turns this into an exercise.
- [ ] Manifest uses a platform `android:style` theme and the default system icon. `allowBackup="true"` with no backup rules.

## Stretch goals

- [ ] Extend the `Calculator` unit tests (tokenizer, parser, formatter) so every math bug above has a test.
- [ ] Add a Compose UI test for the history → calculator flow (#25) and the input-preservation bug (#26).
- [ ] Inject dispatchers into the ViewModel, then test the preview (#29), idle clear (#30) and stats (#34) with `runTest`, `StandardTestDispatcher` and virtual time (`advanceTimeBy`), so the tests don't actually wait. Do the same for `TextSaver`, and check that two saves in a row leave each entry in the file exactly once (#104).
- [ ] Move to a single `CalculatorUiState` data class exposed as `StateFlow` and collected with `collectAsStateWithLifecycle()`.
- [ ] Replace SharedPreferences with DataStore, and history with Room.
- [ ] Finish the Hilt migration. Constructor-inject everything, including an `@ApplicationScope` `CoroutineScope` in place of `appScope`, a `@HiltViewModel` `CalculatorViewModel`, and repositories for history, memory and settings. Then delete `appEntryPoint()` and `MainActivity.instance`.
- [ ] Write Hilt tests: use `HiltAndroidRule` with a custom test runner, replace `SettingsStore` with `@TestInstallIn` or `@BindValue`, and inject a `TestDispatcher` through the dispatcher qualifiers.
- [ ] Use Navigation Compose with type-safe routes for the whole app. Today only History's detail flow uses it, with string routes.
- [ ] Add a layout for phones in landscape, for example a scientific keypad. Tablets already get two panes.
