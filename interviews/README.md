# Mock interviews

`todo.md` gives you one bug at a time, with exact steps and the expected result. Real interviews are often less tidy. You get a vague bug report, a pull request to review, a feature to build, or a design to discuss. These five exercises are for that.

| | Exercise | Time |
|---|---|---|
| 1 | [Bug report: a support ticket](01-bug-report.md) | 60 min |
| 2 | [Bug report: a store review](02-bug-report.md) | 60 min |
| 3 | [Code review](03-code-review.md) (with [`03-code-review.patch`](03-code-review.patch)) | 40 min |
| 4 | [Build a feature](04-feature.md) | 60 min |
| 5 | [Design discussion](05-design.md) | 45 min |

You can do them in any order, but each one only works once. If you're new to this app, do **Step 0** in [`todo.md`](../todo.md) first, so you know your way around the code.

## How to use them

1. **Pick one, and don't read ahead.** Read the file from the top and stop at the first closed block. The closed blocks hold the answers, and you can't forget them once you've read them. In 3, don't look at the patch before you start the timer either.
2. **Prepare.** Commit or stash any changes of your own first, because the cleanup at the end deletes them. Get the app running on an emulator, make a throwaway branch (see below), and clear the app's data with `adb shell pm clear com.interviewprep.brokencalc`.
3. **Set a timer** for the time in the table. Stop when it rings, even if you're not finished. Running out of time is useful information too.
4. **Talk out loud the whole time.** Say what you're looking for, what you expect to see, and why you changed your mind. Record yourself if you're alone.
5. **Score yourself.** When the time is up, open the answer key and the scoring table at the end of the file. Write down one thing to do differently next time.

Don't use `todo.md` or an AI assistant for answers during the interview. The official Android and Kotlin docs are fine, as in most real interviews.

## Your branch

Work on a branch you can throw away, so `main` stays as it is:

```bash
git switch main && git pull
git switch -c mock-01
```

**Have you already fixed some bugs on your `main`?** Then start 1, 2 and 3 from the original broken app, or there may be nothing left to find. Commit `f3f607f` has none of them fixed (any other commit of `main` from before your first fix works too):

```bash
git switch -c mock-01 f3f607f
```

That commit is older than this folder, so read the exercise on GitHub, or print it with `git show main:interviews/01-bug-report.md`. Exercise 4 works well on your fixed `main` too, and 5 needs no code.

When you're done, throw it all away. This deletes your changes for good, so commit anything you want to keep to another branch first:

```bash
git restore . && git clean -fd app
git switch main
git branch -D mock-01
```

## With an AI assistant as the interviewer

This is closer to the real thing, because you can ask questions and get pushed on your answers. Start a new chat in this repo and paste this, with the right file name:

> Read `AGENTS.md` and `interviews/01-bug-report.md`. Be the interviewer for that exercise. Show me the prompt, tell me the time limit, and wait. Stay in character. Answer only what I ask, and never show me the closed blocks or tell me how close I am. When I say "time", score me with the rubric and show me what I missed.

- If your branch is older than this folder, tell it to read the files with `git show main:interviews/…`.
- Tell it when you start, and how much time is left. It may not have a clock.
- Type or dictate what you're thinking. It can only judge what you tell it.
- If you're really stuck, ask for a nudge. It counts in the score, as it would in a real interview.

With a friend, do the same: they read the whole file, you only read the prompt.
