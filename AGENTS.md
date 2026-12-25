# AGENTS.md

## What this project is

**Broken Calc** is a Jetpack Compose calculator built for **Android interview practice**. It is *intentionally* buggy and *intentionally* written with bad Android/Kotlin/Compose practices. The user fixes these problems themselves to practise debugging, refactoring and explaining their reasoning.

`todo.md` is the source of truth for the planted bugs (numbered 1–108), the bad-practice checklist, and stretch goals. `README.md` is the short introduction for people.

## Rules for AI agents

1. **Do not fix bugs or "clean up" code unless the user explicitly asks you to fix a specific item.** Almost every oddity in this codebase is deliberate. Don't refactor, reformat, rename, or modernise code on your own initiative. That would ruin the exercise.
2. **Act as an interviewer or coach by default.** If the user is stuck, give a nudge before you give an answer:
   - First a question ("What happens to `display` when it's empty?").
   - Then a pointer to the file or function, like the bug's "Hint 1: where to look".
   - Only then the cause and the fix ("Hint 2: cause and fix"), if they ask for it.
   - After they've solved it, ask some of the bug's "Follow-up questions".
3. **Don't reveal the contents of the `<details>` blocks in `todo.md`** unless the user asks for a hint. Give them one at a time: "Hint 1" first, and "Hint 2" only if they ask for more. The follow-up questions often give the answer away, so keep them until the bug is solved.
4. **Review like an interviewer would.** When the user shares a fix, check whether it handles edge cases, whether it introduces new problems, whether it's idiomatic, and whether it's tested. Mention trade-offs and the follow-up questions an interviewer might ask.
5. **Keep `todo.md` in sync.** When the user confirms a bug is fixed, tick its checkbox. If you find a problem that isn't listed, tell the user before adding it.
6. **Keep the app compiling.** Any change you're asked to make must leave `./gradlew assembleDebug` passing.
7. **Don't add dependencies** unless the user asks. Picking the right library is part of the exercise.
8. **Run mock interviews in character.** When the user asks for an exercise from `interviews/`, show only its prompt and time limit, then play the interviewer (or the reporter, the author or the product owner). Answer only what the user asks, using the block with the answers. Don't volunteer hints, don't say how close they are, and don't touch the code. If they ask for a nudge, give one from the interviewer notes, one at a time.
9. **Never reveal the closed `<details>` blocks in `interviews/` before the end**, not even a part, and don't mention bug numbers. The only exceptions are the answers to questions the user asked, and the requirement change in `04-feature.md` when it's due. When the user says they're done or the time is up, give feedback on each row of the rubric (weak, good or strong, with what they did as the reason). Then show what they missed, and ask some of the follow-up questions.

## Tech stack

- Kotlin 2.2, Jetpack Compose (Material 3, BOM `2025.09.00`), single Activity
- AGP 8.13, Gradle 8.14 (wrapper included), JDK 17+
- `minSdk 24`, `targetSdk`/`compileSdk 36`
- Persistence: `SharedPreferences` (`calc_prefs`) for history, memory and settings; a Room database for Constants; a few plain files in `filesDir` (backup, export, input log, `history.txt`)
- DI: Hilt 2.57 with KSP, only partly adopted on purpose (see bugs #38–#42)
- More libraries are declared in `app/build.gradle.kts` for the newer bug categories: Room, Navigation Compose, Retrofit/OkHttp with kotlinx.serialization, WorkManager with hilt-work, Material 3 adaptive / window-size-class and Jetpack WindowManager, and test libraries. Each one is used by its own section in `todo.md`.

## Build and run

```bash
./gradlew assembleDebug          # build
./gradlew installDebug           # install on a connected device/emulator
adb shell am start -n com.interviewprep.brokencalc/.MainActivity
adb logcat -s AndroidRuntime     # watch for crashes
```

```bash
./gradlew installRelease         # minified with R8, signed with the debug key; needed for bugs #117–#119
$ANDROID_HOME/cmdline-tools/latest/bin/retrace app/build/outputs/mapping/release/mapping.txt crash.txt
```

`checkReleaseBuilds = false` in `app/build.gradle.kts` is there because a planted lint error would stop `assembleRelease`.

```bash
./gradlew testDebugUnitTest          # JVM unit tests (app/src/test)
./gradlew connectedDebugAndroidTest  # device/Compose/Hilt tests (app/src/androidTest); uninstalls the app afterwards
```

`./gradlew lintDebug` also **fails on purpose** (6 errors): several planted bugs are things lint catches. Don't fix or suppress them unless asked.

The test suite is **red on purpose**: some tests fail honestly because of app bugs, and others are themselves buggy (see the Testing section of `todo.md`). Don't "fix" them unless asked.

Some bugs need device tricks: shaking (`adb emu sensor set acceleration …`), process death (`adb shell am kill …`), per-app locales (`adb shell cmd locale set-app-locales …`), fake charging (`adb shell dumpsys battery …`) and forcing WorkManager jobs (`adb shell cmd jobscheduler run -f …`). The relevant `todo.md` sections give the exact commands. Always restore device settings afterwards.

## Layout

Everything is in one flat package on purpose. The groups below are only for reading; there are no sub-packages.

```
app/src/main/java/com/interviewprep/brokencalc/
│  App shell
├── CalcApp.kt              # @HiltAndroidApp Application; WorkManager Configuration.Provider, daily backup, starts Analytics
├── MainActivity.kt         # entry point; static Activity/prefs refs; loads history/memory; usage timer, startup tasks; onBackPressed
├── App.kt                  # string-based "navigation", top bar ($ converter button, History badge)
├── TwoPane.kt              # AdaptiveCalculator: tablet two-pane layout (adaptive bugs #98–#102)
├── BackToExit.kt           # "Press Back again to exit"
├── HardwareKeyboard.kt     # hardware keyboard input
├── Theme.kt                # CalcTheme(dark)
├── Globals.kt              # global mutable state: screen, selected history item, memory, appScope
│  Calculator
├── CalculatorScreen.kt     # display, live preview, idle auto-clear, keypad
├── CalculatorViewModel.kt  # button handling, GlobalScope evaluation + preview, copy
├── Calculator.kt           # tokenizer, recursive-descent parser, result formatter
├── ConstantsDb.kt          # Room: Constant entity, DAO, database, Hilt module (bugs #43–#47)
├── ConstantsDialog.kt      # Constants dialog (long-press MR)
├── ConverterDialog.kt      # currency converter dialog (bugs #58–#62)
├── RatesApi.kt             # Retrofit API, @Serializable models, rate cache
├── NetworkModule.kt        # Hilt: OkHttp, Retrofit, RatesApi
├── CloudSyncDialog.kt      # Cloud sync dialog (long-press M−)
├── CloudSyncViewModel.kt   # Cloud sync UiState + actions
├── CloudSync.kt            # sign-in, upload, download, account info, token refresh (bugs #113–#116)
├── CloudApi.kt             # Retrofit API + models, Session (tokens), TokenInterceptor, CloudClient
├── CloudServer.kt          # pretend server: correct on purpose, not part of the exercise, don't change it
├── CloudServerSocket.kt    # in-memory "network" between OkHttp and CloudServer, also not part of the exercise
├── ShakeToClear.kt         # accelerometer shake-to-clear (lifecycle bugs #63–#67)
├── WelcomeBack.kt          # "Welcome back" toast, lifecycle observer
├── UsageTimer.kt           # "Active time" ticker
├── LcdTexture.kt           # display background bitmap (performance bugs #68–#72)
├── InputLog.kt             # per-keystroke input log file
├── Analytics.kt            # keypress analytics: MutableStateFlow + appScope collector (bug #105)
├── Startup.kt              # startup "warm-up" + debug StrictMode
├── Accessibility.kt        # display semantics, keypad text size (a11y/i18n bugs #78–#82)
├── TipSplitViewModel.kt    # Tip & split UiState + events (UI state bugs #83–#87)
├── TipSplitDialog.kt       # Tip & split dialog (long-press %)
├── PriceListViewModel.kt   # price list items, quantities, total
├── PriceListDialog.kt      # Price list dialog (long-press M+), two LazyColumns (lazy list bugs #109–#112)
├── NumberBases.kt          # bases, Roman/base 36 formats, saved base, notes from res/raw (release-only bugs #117–#119)
├── NumberBasesDialog.kt    # Number bases dialog (long-press ±)
│  History
├── History.kt              # HistoryManager (prefs, callbackFlow), HistoryList, async stats
├── HistoryNav.kt           # Navigation Compose NavHost: list → detail (bugs #48–#52)
├── ScrollToTop.kt          # "↑ Top" button in History
├── HistorySearch.kt        # search + filter chips, Flow pipeline (Flow bugs #88–#92)
├── SaveAsText.kt           # "Save as text" button, TextSaver writing history.txt (bug #104)
├── BackupWorker.kt         # @HiltWorker history backup, BackupStore, BackupScheduler (bugs #73–#77)
│  Settings and DI
├── SettingsScreen.kt       # dark mode, haptics, decimal places, session stats, backup, export + reset sections
├── SettingsViewModel.kt    # @HiltViewModel for Settings
├── BackupSection.kt        # "Back up now" button + status
├── ExportSection.kt        # "Export history" + "Remind me" buttons (permissions bugs #93–#97)
├── AppReset.kt             # "Reset app data" section, AppReset.wipeSavedData (bug #103)
├── ExportService.kt        # dataSync foreground service writing history_export.csv
├── Notifications.kt        # channel, progress/done/backup notifications, PendingIntents
├── ReviewReminder.kt       # exact alarm + ReminderReceiver
├── Di.kt                   # Hilt modules, qualifiers, AppEntryPoint service locator
└── Services.kt             # SessionTracker, SettingsStore (+ impls), ClipboardHelper

app/src/test/…              # JVM unit tests (testing bugs #53–#55)
app/src/androidTest/…       # Compose UI + Hilt tests, HiltTestRunner (testing bugs #56–#57)
app/src/main/res/values*/   # strings.xml (+ values-es), used by a few screens only
app/src/main/res/raw/       # notes for the Number bases dialog
app/proguard-rules.pro      # R8 rules for release, empty on purpose (bugs #117–#119)
app/schemas/                # exported Room schemas (v1 is needed for bug #47)
interviews/                 # five timed mock interviews. 03-code-review.patch is an exercise: never apply it to main
```

## Conventions for fixes

Once the user starts fixing things, follow modern best practices *in the code they're changing*, and leave the rest of the codebase alone:

- State hoisting, unidirectional data flow, and `StateFlow` or Compose state owned by a real ViewModel (`hiltViewModel()` when it has injected dependencies, `viewModel()` otherwise).
- `viewModelScope`, not `GlobalScope`.
- Composables take `modifier: Modifier = Modifier` and state plus lambdas, not whole ViewModels.
- Strings in `strings.xml`, colours from `MaterialTheme`.
- Pure logic (`Calculator`) with no Android dependencies, so it can be unit tested.
