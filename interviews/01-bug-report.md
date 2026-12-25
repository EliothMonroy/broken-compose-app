# 1. Bug report: a support ticket

**Time limit:** 60 minutes. A good split is 10 for questions and reproducing, 40 for finding and fixing, and 10 for explaining.

**What's being assessed**

- Turning a vague report into steps you can repeat.
- Asking good questions, and telling facts from guesses.
- Deciding what to fix first, and saying why.
- Finding the real cause, and fixing it with a small, safe change.
- Explaining it to someone who doesn't write code.

## The prompt

Support forwards you this ticket. The app is this repo. You have one hour, and your last ten minutes are for telling the interviewer what you found, what you fixed and what you'd do next.

You don't have to fix everything. Say your priorities out loud.

> **Subject: my sums are gone AGAIN**
>
> Hello, I clean houses and I do all my money in your calculator, I like that it keeps a list of the sums. But since the last update it is deleting them!! Not always. Last week everything was still there every morning. This week I opened it on Tuesday and half of Monday was missing. My son says it's the battery saver, he turned it on for me the same weekend.
>
> Also it freezes. I press an old sum and then the buttons don't do anything any more, so I have to close the app and open it again. I think that's what deletes my sums, because it's always when I open it again that they are gone.
>
> And the memory number is not right at the end of the day. Sometimes a little, sometimes a lot. Maybe it's all the same problem?
>
> Please fix it before the end of the month, I need those numbers for my taxes.

You can ask the reporter questions through support. Write your questions down **before** you open the next block.

<details><summary>What the reporter answers, if you ask</summary>

Open only the questions you really asked. If your question isn't here, the answer is "I don't know, sorry".

<details><summary>Phone, Android version, app version?</summary>

"A Pixel, my son keeps it up to date. The app is the one from the store."

</details>
<details><summary>Which sums are missing? What's the last one that's still there?</summary>

"The newest ones. The older ones never go away. On Tuesday the last one in the list was from Monday morning, it says `5÷0 = Infinity`. Everything I did after that is gone."

</details>
<details><summary>What did you do just before that, on Monday?</summary>

"The same as every morning. I divide a price by the number of houses, to see what I get for each one. But on Monday they cancelled, so I had 0 houses. It said Infinity. I pressed M+ like I always do. Then I saw that was silly, so I pressed MC and went on with my day."

</details>
<details><summary>Were the sums there before you closed the app?</summary>

"Yes! I looked at the list on Monday evening and they were all there."

</details>
<details><summary>Do they disappear every time you close the app?</summary>

"No. I close it most nights, and most days it's all fine."

</details>
<details><summary>Does it still happen with the battery saver off?</summary>

"I turned it off on Wednesday. I still have the problem sometimes."

</details>
<details><summary>Did you see an error message?</summary>

"No, nothing at all."

</details>
<details><summary>When it freezes, what exactly do you do and see?</summary>

"I open History and press one of my sums, any of them. The number shows up in the calculator. Then I press 5, and nothing. I press C, and nothing. The small gray number under it does change sometimes. If I close the app and open it, it works again."

</details>
<details><summary>Can you give an example of the memory being wrong?</summary>

"I put in 50 with M+ for a house. Then I took off 8 with M− for the cleaning products. MR said 58."

</details>
<details><summary>Which of these is the worst for you?</summary>

"The missing sums. The other things are annoying, but I can't get those numbers back."

</details>
</details>

<details><summary>Interviewer notes (open after the interview)</summary>

**How to run it.** Play the reporter: friendly, not technical, sure that it's one problem. Don't correct a wrong guess. If the candidate starts reading code before asking anything, let them, and ask after ten minutes: "What do you know for sure about this customer?"

**What's misleading in the ticket**

- The update and the battery saver have nothing to do with it. They happened at about the same time.
- "Closing the app deletes the sums" has the order wrong. The sums were never saved. Closing the app only makes that visible.
- There are three separate bugs. They meet because the freeze makes the reporter restart the app, and the restart is when they see the loss.

**If they get stuck** (each nudge costs a little)

1. "The app shows the sums on Monday evening, but not on Tuesday. Where were they on Monday evening?"
2. "What was different about Monday compared with last week?"
3. "Have you looked at logcat while you do the same steps?"

**Other bugs they may run into.** The display clears itself after 30 seconds (#30), and leaving the calculator floods logcat (#31). A good candidate writes these down, mentions them, and goes back to the ticket.

</details>

<details><summary>Answer key (open after the interview)</summary>

| Order | Symptom | Bug | Why this place |
|---|---|---|---|
| 1 | New sums are gone after a restart | #37 | Data is lost for good, and the app says nothing |
| 2 | The memory number is wrong | #5 | A wrong number about money, also silent. A one-character fix, so doing it first is fine too |
| 3 | The buttons do nothing after picking an old sum | #25 | Very annoying, but nothing is lost, and a restart gets you out |

A different order is fine if the reasons are good.

**The missing sums (#37)**

- Steps: `5`, `÷`, `0`, `=`, then `M+` and `MC`. Do another sum, for example `7+1=`. It's in History. Force-stop the app and open it again: `7+1` is gone, but `5÷0 = Infinity` is still there. Logcat has one line, `AppScope: Background work failed`, with `Can't save Infinity to memory`.
- Cause: `Memory.save()` throws on purpose when the value is infinite. It runs in `appScope`, which is built on a plain `Job()`. One failed child cancels the whole scope, and after that every `appScope.launch` silently does nothing. `HistoryManager.save()` uses the same scope, so no sum is saved until the process restarts.
- Fix: use `SupervisorJob()`, so one failure doesn't stop the other work. Then stop the bad value earlier: `M+` shouldn't accept `Infinity`, so nothing has to throw in the background.
- Only checking for `Infinity` fixes this customer, but the next failed write breaks everything again. Only adding `SupervisorJob()` keeps the saves working, but the memory still holds `Infinity` until `MC`. Both are worth doing.
- What `5 ÷ 0` should show (#9) is a product question. Raise it, don't sneak it in.
- The lost sums can't be recovered. They were never on the disk.

**The wrong memory (#5)**

- Steps: `50`, `M+`, `C`, `8`, `M−`, `C`, `MR` gives `58`, not `42`.
- Cause and fix: the `"M−"` branch in `CalculatorViewModel.onButton` adds. It should subtract.

**The freeze (#25)**

- Steps: do a sum, open History, tap it, then press `5` or `C`. The display doesn't change.
- Cause: `CalculatorScreen` copies `selectedHistoryItem` to the display **during composition** and never clears it. Every key press recomposes the screen, and that puts the old value back.
- Fix: use the value once and then clear it, in an effect or when the row is tapped. The better design is to have no global variable: History calls the ViewModel, or passes the result back.

**What to tell the customer.** Something like: "You found three real problems. The missing sums happen after Infinity is added to the memory. Until the fix is out, don't press M+ when the screen says Infinity. If you did, close the app fully and open it again before you go on. I'm sorry, but we can't bring back the ones from Monday."

</details>

<details><summary>Follow-up questions (open after the interview)</summary>

- What's the difference between `Job()`, `SupervisorJob()` and `supervisorScope { }`?
- The `CoroutineExceptionHandler` logs every failure. Why did that make this harder to find? How would you hear about it in production?
- How would you write a test for "one failed save doesn't stop the next one"? What has to change so you can?
- Why is writing state during composition a problem, even when it seems to work?
- Do you ship this as a hotfix today, or in the next normal release? What would change your mind?
- How would you find out how many other users lost data?

</details>

## Scoring

Score yourself on each row. In a real interview, strong questions and a clear explanation can make up for a bug you didn't have time to fix.

<details><summary>Rubric (open after the interview)</summary>

| | Weak | Good | Strong |
|---|---|---|---|
| Questions | Starts coding, or asks only about versions | Asks what is missing, and when | Asks what was different on the bad day, and what is still there |
| Reproducing | Guesses from the code | Repeats two of the three problems | Repeats all three, and shows that the battery saver and closing the app aren't the cause |
| Priorities | Takes them in the order of the ticket | Puts the lost data first | Compares harm, workaround and effort, and says it out loud |
| Fixing | Hides the symptom, for example with a `try/catch` | Fixes the lost sums and one more, at the cause | Fixes all three, checks each one again, and names a test that would have caught it |
| Explaining | "It was a coroutine problem" | Explains each cause correctly | Also has a clear answer for the customer, and is honest that the old sums are gone |

</details>
