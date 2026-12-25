# 2. Bug report: a store review

**Time limit:** 60 minutes. A good split is 10 for questions and reproducing, 40 for finding and fixing, and 10 for explaining.

**What's being assessed**

- Finding facts in an angry report that mixes several problems.
- Testing the reporter's theory before you believe it.
- Noticing when two symptoms share a trigger, and when they don't share a cause.
- Fixing a problem for people who already have it, not only for new users.
- Explaining your priorities.

This one is a bit harder than exercise 1.

## The prompt

This review is the top one in the store today. Your team lead forwards it and writes: "Can you look at this before lunch? The reviewer answers replies, so ask them if you need to."

You have one hour. Your last ten minutes are for explaining what you found, what you fixed and what you'd do next. You don't have to fix everything.

> ★☆☆☆☆ **Fine until you need it for real work**
>
> I fit kitchens. Small sums are fine. Then I'm standing in front of a customer, and the app says the whole job costs 1. ONE. I looked like an idiot.
>
> It also crashes all the time when I'm out on a job. It never happens at my desk, so I guess it can't handle a bad signal. Why does a calculator need the internet???
>
> And now the history doesn't open at all, the app just closes. My niece cleared the app's data, and it worked for one morning. Then the same thing again.
>
> One star, for the colours.

Write your questions down **before** you open the next block.

<details><summary>What the reviewer answers, if you ask</summary>

Open only the questions you really asked. If your question isn't here, the answer is "No idea".

<details><summary>Phone, Android version, app version?</summary>

"A normal Android phone, less than a year old. Newest version of everything."

</details>
<details><summary>What did you type when it said 1?</summary>

"Cabinets 1200 plus 50 for the handles. It said 1,250, which is right. Then I pressed plus 100 for delivery, and it said 1."

</details>
<details><summary>Does it always get that sum wrong?</summary>

"With my big jobs, yes. If I type the whole thing in one go, 1200 + 50 + 100, it's right."

</details>
<details><summary>What are you doing when it crashes on a job?</summary>

"I measure something, type the number, and walk to the van with the phone in my hand or in my pocket. Later I take the phone out, and the app starts from zero. Or I turn the phone sideways to show it to the customer, and it closes right in front of them."

</details>
<details><summary>Does it crash while you walk, or when you press something?</summary>

"Not while I walk, I think. It's when I turn it, or lock it, or go to another app."

</details>
<details><summary>Do you notice anything before the crash?</summary>

"The number I typed is often gone. Sometimes there's a small message at the bottom. I never read it in time."

</details>
<details><summary>Does it crash at your desk with the wifi off?</summary>

"I just tried it. No, it works fine."

</details>
<details><summary>Since when does the history not open?</summary>

"Since the first big job after my niece cleared it. That morning I only did small things, and it opened fine."

</details>
<details><summary>Does restarting the app or the phone help with the history?</summary>

"No. It closes every time I press History."

</details>
<details><summary>Which one is the worst for you?</summary>

"The wrong price. If the app closes, I know something is wrong. If the price is wrong, one day I won't notice."

</details>
</details>

<details><summary>Interviewer notes (open after the interview)</summary>

**How to run it.** Play the reviewer: annoyed, short answers, but fair. Hold on to the theory about the signal until the candidate gives a reason to drop it.

**What's misleading in the review**

- The network has nothing to do with it. The difference between the desk and a job is that the phone **moves**.
- "Crashes all the time" is two different crashes. The one on the job needs a shake first. The one in History happens every time.
- Clearing the data did help, for a reason: the bad entries were in the saved history.
- The wrong price and the History crash have the same trigger, a result of 1,000 or more. They are still different bugs.

**If they get stuck** (each nudge costs a little)

1. "What does a phone feel on the way to the van that it doesn't feel on a desk?"
2. "What's different about the text on the display after a small sum and after a big one?"
3. "Clearing the data helped. What does that tell you?"

To shake the emulator: `adb emu sensor set acceleration 0:40:0`, then `adb emu sensor set acceleration 0:9.81:0`. Tell the candidate this if they ask how to do it. Knowing the command isn't part of the test.

**Other bugs they may run into.** The display clears itself after 30 seconds (#30), rotating loses the input (#26), and entries appear twice after a rotation (#23). Writing them down is enough. #22 is different: it belongs to the History crash, see the answer key.

</details>

<details><summary>Answer key (open after the interview)</summary>

| Order | Symptom | Bug | Why this place |
|---|---|---|---|
| 1 | The price is 1 | #21 | A wrong number with no warning. A customer may pay it |
| 2 | History crashes every time | #36, and #22 after a restart | Always happens, and the only way out deletes all your data |
| 3 | Crash after moving the phone | #67 | Needs a shake first, and you lose one number |

A different order is fine if the reasons are good. "First what the user can't get out of" is a fair argument for History.

**The price (#21)**

- Steps: `1200+50=` shows `1,250`. Then `+100=` shows `1`.
- Cause: `Calculator.format` adds a comma, and that text goes back into the calculator. The tokenizer reads `1,250` as two numbers, `1` and `250`. The parser reads the first one and never checks that anything is left over.
- Fix: don't use display text as a value. The small version keeps commas out of what `evaluate` reads. The parser should also fail when tokens are left over, because `Error` is better than a wrong price.

**History (#36 and #22)**

- Steps: `1200+50=`, then open History. The app crashes with `NumberFormatException: For input string: "1,250"`.
- Cause: `HistoryStats` turns each result into a number inside `async`. The `try/catch` is around `await()`, but a failed child also cancels its parent, so the exception still gets out. Catch it inside the `async`, or wrap the three calls in `supervisorScope { }` with the `try/catch` around that. And read the numbers in a way that accepts what `format` writes.
- After a restart the crash is **different**: `IndexOutOfBoundsException`. History is saved as one string joined with commas, so `1200+50 = 1,250` comes back as two entries, `1200+50 = 1` and `250`. The second one has no ` = `. That's #22.
- This is the trap in the exercise. If you only remove the comma from `format`, both bugs seem to be gone on a fresh install. The reviewer already has broken entries on the phone, so for them History still crashes after the update. The fix has to survive bad saved data: skip or repair entries it can't read, and move to a real format.

**The crash on the job (#67)**

- Steps: type `23` and shake the phone. The display clears. Now rotate, or press Home. The app crashes with `IllegalStateException: MutableState(value=ClearedInput(…)) cannot be saved using the current SaveableStateRegistry`.
- Cause: `ShakeToClear` keeps a `ClearedInput` in `rememberSaveable`. That class can't go in a `Bundle`. Android only tries to save it when the app stops or rotates, so the crash comes long after the shake.
- Fix: save only the text, write a `Saver`, or make the class `@Parcelize`.
- Then ask the product question: should a calculator clear itself when somebody walks? The reviewer never wanted this feature. A higher threshold or a setting may help them more than the crash fix.

**What to answer in the store.** Something like: "Thank you, and sorry about that job. We found three problems: results over 1,000 were read wrongly in the next sum, they also broke the history, and the app could crash after the phone was shaken. The next update fixes all three, and you won't have to clear your data." Only promise what you've really tested.

</details>

<details><summary>Follow-up questions (open after the interview)</summary>

- Which of the three would show up in a crash report tool, and which one never would? How would you find that one?
- The wrong price and the History crash have the same trigger. How do you prove that they aren't the same bug?
- What's the difference between an exception in `launch` and one in `async`?
- How would you test the update from the old version with broken data on the phone?
- What can `rememberSaveable` hold, and why does the compiler not warn you?
- After your fix, what does a German user see for `1250`? Would it still work?
- You have time for one fix before today's release. Which one, and what do you tell the reviewer?

</details>

## Scoring

Score yourself on each row. In a real interview, strong questions and a clear explanation can make up for a bug you didn't have time to fix.

<details><summary>Rubric (open after the interview)</summary>

| | Weak | Good | Strong |
|---|---|---|---|
| Questions | Accepts the theory about the signal | Asks for the exact sum, and what happens just before the crash | Tests the theory, drops it, and says what really differs between the desk and a job |
| Reproducing | Only the History crash | The price and History | All three, and sees that History fails in a different way after a restart |
| Priorities | Any crash comes before a wrong number, without a reason | Explains the order by the harm to the user | Also sees that clearing the data is the only way out, and what that costs |
| Fixing | Removes the comma and stops | Fixes the causes of two of them | Also handles the entries already saved on the phone, and checks an update from the old version |
| Explaining | Describes the code | Explains the cause of each one | Explains why it looked like a signal problem, and gives an honest answer for the store |

</details>
