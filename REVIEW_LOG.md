# REVIEW_LOG

What the agent (Claude Code) got wrong while building A3, how it was noticed and fixed, and the rule that
prevents it next time. Format from the course: Generated / Why wrong / Found by / Fix / Rule.

Only real mistakes are listed. The agent had no emulator or phone of its own, so it checked its work
through GitHub Actions: the build and unit tests (`android.yml`), the Paparazzi screenshots that CI
publishes on the `screenshots` branch, and the UI tests on a CI emulator (`emulator.yml`, since removed so the students run the UI tests on their own computer).

## 1 · The time picker's AM/PM selector in Material's default pink
- **Generated:** the A2 colour schemes (`ui/theme/Theme.kt`) were kept as they were. They set primary,
  secondary and the surface roles, but not the four `tertiary` roles.
- **Why wrong:** A3 adds the Material 3 `TimePicker`, whose AM/PM selector uses `tertiaryContainer`. Left
  unset, it falls back to the Material baseline, so the selected "AM" was pink in light mode and maroon in
  dark mode, off the app's teal theme. (The same kind of mistake as entry 1 of the A2 log: a component that
  uses a colour role the custom scheme does not set.)
- **Found by:** looking at `08_time_picker_light.png` and `08_time_picker_dark.png` from the first CI
  screenshots run (commit `86c629f`).
- **Fix:** commit `a51961d` adds a muted blue `tertiary`, `onTertiary`, `tertiaryContainer` and
  `onTertiaryContainer` to both schemes; the next screenshots show a blue AM/PM selector.
- **Rule:** when a new Material component comes in, check which colour roles it uses, and look at its
  screenshot in light and dark.

## 2 · UI tests that need the window to have focus
- **Generated:** UI tests (`LostFoundFlowTest`) that used `Espresso.pressBack()` and
  `Espresso.closeSoftKeyboard()`, as the A2 tests did.
- **Why wrong:** both Espresso calls wait until the app's window has focus. On the first emulator run a
  "Pixel Launcher isn't responding" system dialog took focus from the app, so the six tests that called
  them timed out with `RootViewWithoutFocusException`; the three that did not call them passed. The app was
  not at fault, but the tests depended on something outside the app.
- **Found by:** the failing `Emulator UI tests` run on commit `86c629f`. The workflow's screen dump showed the
  dialog's text ("Pixel Launcher isn't responding", "Close app", "Wait") on top of the app.
- **Fix:** commit `1913165`: system back now goes through the Activity's `OnBackPressedDispatcher` (where the
  NavHost listens), the keyboard is left alone (Compose test clicks do not need it closed), and the workflow
  turns off error dialogs (`settings put global hide_error_dialogs 1`) and closes system dialogs before the
  tests.
- **Rule:** UI tests act on the app's own Compose tree; avoid calls that depend on window focus, and make CI
  emulators close system dialogs first.

## 3 · Tapping the clock dial through its semantic click action picked the wrong hour
- **Generated:** a test helper that picked an hour and a minute on the `TimePicker` dial by finding the number
  ("7 o'clock") and calling `performSemanticsAction(SemanticsActions.OnClick)` on it.
- **Why wrong:** on the CI emulator that action selected a different number: asking for 7 gave 5, asking for 9
  gave 6, so the saved times were wrong and the two tests that pick a time failed. The agent did not find
  out why the action lands on another number; a real touch avoids it.
- **Found by:** the `Emulator UI tests` run on commit `1913165` (`expected:<7> but was:<5>` and
  `expected:<9> but was:<6>`).
- **Fix:** commit `d343b09` taps the number with `performClick()`, a touch at the number's position that the
  dial turns into an angle, as with a finger. The next run passed all 9 UI tests.
- **Rule:** in UI tests, drive pickers and dials with touches, the way a user does, and assert the value that
  was saved, not only that the dialog closed.

## 4 · The Hebrew text never showed
- **Generated:** the Hebrew strings in `res/values-he/`.
- **Why wrong:** Android looks Hebrew up under its old code, `iw`. The layout turned right to left, but every text stayed in English.
- **Found by:** a later AI review that ran the app: proven on the emulator with the A1 app, which had the same folder.
- **Fix:** the folder is now `res/values-iw/`; `HebrewStringsTest` asks for a Hebrew string the way a Hebrew phone does.
- **Rule:** check a translation on a device or emulator, not only by reading the strings file.

## 5 · The UI tests could not run on a new emulator
- **Generated:** Espresso 3.6.1 in `gradle/libs.versions.toml`.
- **Why wrong:** it calls an Android method that is gone in API 37, so tests fail before the app is even checked. They had passed on API 34.
- **Found by:** an AI review that ran the A2 app's tests on an API 37 emulator (`NoSuchMethodException:
  InputManager.getInstance`). A3 had the same version.
- **Fix:** Espresso 3.7.0, with the matching test runner 1.7.0 and ext-junit 1.3.0.
- **Rule:** run the UI tests on the emulator you will demo on, not only on an older one.

## 6 · An empty strip above the keyboard
- **Generated:** `.padding(padding)` from the Scaffold and then `.imePadding()` in `ItemForm`.
- **Why wrong:** both include the navigation bar's height, so it was counted twice and left an empty strip above the keyboard.
- **Found by:** the same AI review, on the A2 app with the keyboard open. A3's forms had the same code.
- **Fix:** `.consumeWindowInsets(padding)` after the Scaffold's padding, on New item and Edit item.
- **Rule:** look at every form with the keyboard open.

## 7 · The time picker was crushed in landscape
- **Generated:** the Material `TimePicker` in an ordinary `AlertDialog`, checked only in portrait.
- **Why wrong:** in landscape the picker puts the dial next to the time, which needs more width than an ordinary dialog
  gets. The dial shrank to a thin strip with its numbers on top of the time. The date picker was too tall there and did
  not scroll, so the last weeks could not be reached.
- **Found by:** an AI review that rotated the emulator with each picker open.
- **Fix:** the time dialog uses `usePlatformDefaultWidth = false`, and both pickers scroll. `MainActivityTest` rotates the
  phone and checks both.
- **Rule:** rotate the phone with every dialog open, not only with every screen open.

## 8 · Times ignored the phone's 12 or 24 hour setting
- **Generated:** `ofLocalizedTime(FormatStyle.SHORT)` for every time shown.
- **Why wrong:** it follows the language only. The picker follows the phone's setting, so an English phone set to 24 hours
  picks 13:40 and then shows 1:40 PM.
- **Found by:** an AI code review, comparing the picker with `DateTimeText`.
- **Fix:** `timeText()` reads the same setting as the picker; `DateTimeTextTest` checks both formats.
- **Rule:** when two parts of a screen show the same value, check that they get its format from the same place.

## For the students
The brief asks for **at least 3** things the agent got wrong; the first three above are all the agent found in its
own build. Add your own findings below from reviewing the code and running the app on the emulator or a phone
(for example: rotation with a picker or the saved dialog open, process death with "Don't keep activities",
back from the saved dialog, Hebrew and RTL in the pickers, dark mode, TalkBack on the form fields).

<!-- Add your findings here, in the same format. -->
