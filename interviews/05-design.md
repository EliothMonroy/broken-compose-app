# 5. Design discussion

**Time limit:** 45 minutes. A good split is 10 for questions, 20 for the main design, and 15 for details.

**What's being assessed**

- Turning one sentence into clear requirements.
- Designing how data moves through an app, from the screen to the server and back.
- Thinking about what goes wrong: no network, two devices, old app versions.
- Choosing between options and saying what each one costs.
- Leading a conversation, and drawing while you talk.

You don't write code. Use paper or a whiteboard, and draw boxes and arrows as you talk.

## The prompt

> Our calculator keeps a history of calculations on the phone. Many people now have a phone and a tablet, and they want **the same history on both**.
>
> Design it. The app must keep working without a network, exactly as it does today.
>
> Focus on the Android app. You can decide what the server's API looks like, and assume that a backend team will build it.

The app has a small **Cloud sync** dialog already. It talks to a pretend server and is only there for the bugs in `todo.md`. Ignore it, and start from nothing.

Start with your questions. Write them down **before** you open the next block.

<details><summary>What the interviewer answers, if you ask</summary>

Open only the questions you really asked. If your question isn't here, choose something sensible and say it out loud.

<details><summary>How many users, and how much history?</summary>

"About 1 million people a month, and 10% will turn this on. Most do 20 calculations a day. A few heavy users have 50,000 in total."

</details>
<details><summary>How fast must a calculation show up on the other device?</summary>

"Within about a minute if both are online and the app is open. If the app is closed, the next time it's opened is fine."

</details>
<details><summary>What can people change?</summary>

"They can add a calculation, delete one, and clear everything. They can't edit a calculation. We'd like to add notes to calculations next year, and those can be edited."

</details>
<details><summary>If I delete something on one device, does it disappear on the other?</summary>

"Yes. And it must not come back."

</details>
<details><summary>Do people need an account?</summary>

"Only if they want sync. Without one, everything works as it does today."

</details>
<details><summary>What happens to the history that's already on both devices?</summary>

"It's put together. Nobody should lose anything on the day they turn it on."

</details>
<details><summary>Is the data sensitive?</summary>

"Treat it as private. People calculate salaries and debts. They must be able to delete everything on our server."

</details>
<details><summary>Which Android versions? Is there an iPhone app or a website?</summary>

"The same minimum as today, API 24. An iPhone app may come later, so don't build something that only Android can use."

</details>
</details>

<details><summary>Interviewer notes (open after the interview)</summary>

**How to run it.** Let the candidate lead. If they talk for ten minutes about only one area, say: "Good. Let's assume that works. What's next?" Pick two or three deep dives (below) that fit what they said.

**The areas to cover.** A good candidate gets to most of these without help: requirements, the data on the device, the API, what happens on a conflict, background work, errors, testing, and how to release it.

**What to listen for**

- The screen reads only from the local database. The network only updates the database.
- Every calculation gets an ID on the device, before any server has seen it.
- They notice that deleting is harder than adding.
- They say what the current app can't do yet, instead of starting from an empty page.

**If they get stuck**

1. "I do a calculation in airplane mode. Walk me through what happens, until it's on my tablet."
2. "I delete it on the tablet, while the phone is off. Then I turn on the phone."
3. "The request reached the server, but the answer got lost. What happens now?"

</details>

<details><summary>Expected areas (open after the interview)</summary>

There's more than one good design. This one is simple, and it fits the answers above.

**What has to change in the app first.** Today the history is one string in `SharedPreferences`, joined with commas (#22). An entry has no ID and no date, and other screens find it by its text (#48). None of that can be synced well. So step one is to move the history to Room, with real rows, and release it **without** sync.

**Data model**

- `id`: a UUID made on the device, so it also works offline, and two devices never create the same one.
- `expression` and `result`, saved as plain values and not as display text.
- `createdAt`, for showing and sorting. A phone's clock can be wrong, so never use it to decide what still has to be synced.
- `deletedAt`, empty until it's deleted. The row stays as a marker, often called a *tombstone*.
- `pending`: true until the server has confirmed the last change. A separate table of changes to send (an *outbox*) also works, and is better once there are more kinds of changes.

**Moving data**

- *Writing:* save the row in Room as pending, and show it. Then schedule a sync. The user never waits for the network.
- *Push:* send pending rows in batches. The server uses the ID to recognise a row it already has, so sending it twice is harmless (*idempotent*). (In #115 the entries have no ID, and a retry saves them twice.)
- *Pull:* ask for "everything after this cursor". The cursor comes from the server and grows with every change it stores. Don't use a time from the device. Save the new rows and the new cursor in **one** database transaction, or a crash in between skips data.
- Read in pages. 50,000 rows don't fit in one response.

**Conflicts**

- Calculations are never edited, so two devices that add things have no conflict: keep both.
- Delete wins over everything. Without the marker, a phone that was offline would send the row again, and it would come back.
- "Clear everything" needs a decision. A calculation made on the tablet a minute earlier, and not synced yet: does it survive? Clearing "all the entries this device knows about" is easy to explain and loses the least.
- The server can remove old markers after some time, for example 90 days. A device that was away for longer has to start again with a full download, and must not upload old rows as if they were new.
- For notes next year, "last write wins" is a common start. Say what it costs: one of two edits is lost without a word. The server should decide the order, because phone clocks aren't reliable.
- The first merge: both devices upload all they have. `2+2 = 4` on both devices is two calculations, so it shows twice. Removing "duplicates" by their text would delete real entries.

**Background work**

- WorkManager with unique work, so ten calculations don't start ten syncs. (#74 shows what happens without it.) Use a network constraint. The default retry policy is exponential backoff that starts at 30 seconds.
- Watch the policy. With `KEEP`, a change made while a sync is already running doesn't start a new one, so it can be left waiting. Let the worker check for pending rows again before it ends. `APPEND_OR_REPLACE` also works: it adds a run after the current one, but ten changes then add ten runs.
- Sync when the app opens, after a change (with a short wait to collect several), and on a push message. A periodic job, every few hours, is only the safety net. The shortest period WorkManager allows is 15 minutes.
- The worker reads from Room. It must not depend on something a screen has loaded into memory (#77), and its input is only for small things like IDs (#76).
- To be fast while the app is open: a push message through FCM that only says "there's something new", and then a normal pull. Normal priority is right for this. FCM may lower the priority of high-priority messages that don't show the user anything. Messages can also arrive late or not at all, so the app must be correct without them.

**Errors**

- No network, a timeout, or a 5xx: try again later, with backoff, and respect `Retry-After` (#116). The user doesn't need to see it.
- 401: refresh the token once, and never from two requests at the same time (#114). If that fails, ask the user to sign in again. Keep the pending rows.
- 400 or 422 for one row: trying again won't help. Set that row aside and report it, so it doesn't block everything behind it.
- Show the state quietly: "Last synced 5 minutes ago", and an error only if the user has to do something.

**Privacy and accounts**

- HTTPS, no calculations in logs or analytics, and "delete my data" that works on the server too.
- On sign-out, ask: keep the history on this device, or remove it? What about rows that aren't uploaded yet?
- Android's Auto Backup includes databases and `SharedPreferences` by default. If a cursor or a device ID is restored on a new phone, sync can skip data or mix up two devices. Leave those out of the backup, or start again with a full download after a restore.

**Testing**

- The merge rules as plain functions with plain unit tests.
- Two fake devices and one fake server in a JVM test. Make changes in random order, drop some answers, sync until nothing is left, and check that both devices have the same rows.
- `MockWebServer` for the API, `MigrationTestHelper` for Room, and `TestListenableWorkerBuilder` for the worker.
- The old `SharedPreferences` string, with real broken examples, for the first import.

**Rollout**

- Three releases: Room without sync, then sync for a small group behind a remote flag, then everyone in steps.
- The flag must also be able to turn sync **off** without losing local data.
- Measure how many syncs succeed, how old the oldest pending row is, how long a calculation takes to get to the other device, and crashes.
- Old app versions stay around for years. The server can only add fields, and the app must ignore fields it doesn't know.

</details>

<details><summary>Deep-dive questions (open after the interview)</summary>

- Draw what happens when the server saves a row but the answer never arrives.
- Two devices are offline for a week. One clears the history, the other adds 30 calculations. What does each one show after they sync? Who decided that?
- Why is "give me everything since 14:05" a bad cursor? Find a case that loses data.
- One row makes the server answer 500 every time. What happens to the rows after it?
- A user has 50,000 calculations on a new phone. What do they see in the first 10 seconds?
- What changes in your design when notes can be edited? Which part stays the same?
- You could use Firestore, which already has an offline cache and sync. What do you win, and what do you give up?
- You could encrypt the history so that the server can't read it. What gets harder?
- After the release, support gets "my history came back after I deleted it". What do you look at first?
- You have two weeks instead of two months. What do you build?

</details>

## Scoring

<details><summary>Rubric (open after the interview)</summary>

| | Weak | Good | Strong |
|---|---|---|---|
| Requirements | Starts drawing at once | Asks about speed, deletes and accounts | Also asks about the history that already exists, and writes down what is out of scope |
| Data and API | "We send the list to the server" | IDs from the device, local database first, a cursor | Explains why each one is needed, with an example that breaks without it |
| Conflicts | "Last write wins", for everything | Sees that adding has no conflict, and handles deletes with a marker | Also covers Clear history, old markers and the first merge |
| Background work and errors | A timer, or a sync on every screen | Unique work, a constraint and backoff | Separates errors that can be retried from the others, and works without push messages |
| Testing and release | "We test it by hand" | A fake server, and a release in steps | Tests with two devices and lost answers, can switch it off, and knows what to measure |
| Communication | Needs a question for every step | Leads, and explains the choices | Says what each choice costs, checks in with the interviewer, and manages the time |

</details>
