# Lost & Found App, navigation (A3)

Assignment 3 of Mobile Application Development (681180), Colman College. The next version of the A2 app;
A4 builds on this one.

A lost and found board in Jetpack Compose and Material 3. People report items they lost or found, with the
date and time; see every item in a list with its picture, title, id and a **Returned** checkbox; open an
item's details; edit every field or delete it. The data lives in memory while the app runs, as in class.

In A3 the app has **one Activity** with a **Navigation Compose** `NavHost` and type-safe routes, and
**each screen has its own ViewModel**.

See [SPEC.md](SPEC.md) for the behaviour and acceptance checks, [CLAUDE.md](CLAUDE.md) for the agent's rules
and [REVIEW_LOG.md](REVIEW_LOG.md) for what was caught in review.

## Screen recording
▶ **Screen recording:** [1–3 minute demo](ADD-LINK-HERE) <!-- Students: replace ADD-LINK-HERE with the link to your recording (not the video file). -->

## Requirements
- Android Studio (current stable). Gradle 8.11.1 needs JDK 17 to 23. Newer Android Studio versions bundle JDK 25, and
  the first sync then fails with "Incompatible Gradle JVM version". Choose a JDK 17 or 21 in **Settings › Build,
  Execution, Deployment › Build Tools › Gradle › Gradle JDK** and sync again.
- An emulator or phone on **Android 8.0 (API 26) or newer**.

## Run it
1. Clone the repo and open the folder in Android Studio (**File › Open**).
2. Let Gradle sync, pick an emulator or a phone, and press **Run ▶**.

From a terminal:
```
./gradlew assembleDebug               # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest           # ViewModel, repository and route tests, plus the Paparazzi renders
./gradlew :app:recordPaparazziDebug   # optional: screenshots in app/src/test/snapshots/images
```
On Windows use `gradlew.bat` instead of `./gradlew`.

The app starts with three sample items. Everything you add is gone when the app process ends.

## What changed from A2, mapped to the brief
| Brief | In the app |
|---|---|
| One Activity, Navigation Compose with type-safe routes | `MainActivity` → `ui/navigation/LostFoundNavHost.kt`; routes in `ui/navigation/Routes.kt`: `ItemList`, `NewItem`, `ItemDetails(key)`, `EditItem(key)` |
| Pass the item's id, not the item | `ItemDetails` and `EditItem` hold only `key: Long`; the ViewModel reads it with `savedStateHandle.toRoute<…>()` and loads the item |
| A ViewModel per screen | `ItemListViewModel`, `ItemDetailsViewModel`, `NewItemViewModel`, `EditItemViewModel`, each with one `uiState: StateFlow` and one `onEvent(event)` |
| "+" in the list's top app bar | `ItemListScreen` top bar action |
| "Edit" in the details top app bar | `ItemDetailsScreen` top bar action |
| AlertDialog after every save | `SavedDialog` in `ui/common/Dialogs.kt`, shown by New item and Edit item while the form state is `FormStep.Saved` |
| Date and time with pickers | `ItemDatePickerDialog` (Material 3 `DatePickerDialog`) and `ItemTimePickerDialog` (Material 3 `TimePicker` in an `AlertDialog`) |
| Every field looks like the date field | `LabeledField` and `PickerField` in `ui/common/Fields.kt`: outlined field, label, leading icon; date and time are read-only with a trailing button |
| In-memory model | `data/ItemRepository.kt` (interface, `Flow`), `data/InMemoryItemRepository.kt`, created once in `LostFoundApplication`'s `AppContainer` |

Everything from A2 still works: the list with picture, title, id and returned checkbox; details; edit with
update and delete; every field editable, the id too. Material 3 light and dark theme, English and Hebrew.

## How the screens are built (as in lecture 7)
- Each screen has a stateful `XxxRoute(viewModel, …)` that collects `uiState` with
  `collectAsStateWithLifecycle()`, and a stateless `XxxScreen(state, onEvent, …)` that previews and
  screenshot tests render.
- Sealed states where cases exclude each other: `Loading` / `NotFound` / `Content` on details,
  `Loading` / `NotFound` / `Editing` / `Deleted` on edit, and `FormStep.Editing` / `Saved` / `Done` on the forms.
- Errors and dialogs are part of the state. **Ask with an event, leave because of the state:** the screen
  sends `Save`; the ViewModel saves and moves to `Saved` (the dialog shows); OK sends
  `SavedDialogDismissed`, the state becomes `Done`, and only then does the screen navigate back.
- Form input is kept in `SavedStateHandle`, so it survives rotation and process death.
- ViewModels get the repository through their constructor, from a `viewModelFactory { initializer { … } }`
  that reads the app container. No `Context` in a ViewModel.

## Tests and CI
- `app/src/test/.../ui/`: unit tests for every ViewModel (load, not found, validation errors, save shows the
  dialog state, closing it leads to `Done`, returned toggle, delete), with a real `InMemoryItemRepository`
  and a `SavedStateHandle` built like the route's.
- `app/src/test/.../data/`: repository and validation tests. `.../ui/navigation/RoutesTest.kt` checks that
  the details and edit routes hold only the key.
- `app/src/test/.../screenshots/ScreenshotTest.kt`: Paparazzi renders of each stateless screen, light and dark,
  including the saved dialog, the delete confirmation and the date and time pickers.
- `app/src/androidTest/.../LostFoundFlowTest.kt`: instrumented UI tests on the real `LostFoundNavHost`:
  the list, "+" → New item, filling every field and picking a date and a time, the saved dialog, OK back to
  the list; a row → details (and the route carries only the key); "Edit" → change every field including the
  id, date and time → dialog → details and list updated; delete with confirmation; the returned checkbox;
  back navigation. `MainActivityTest.kt` checks that the app starts on
  the list, and rotates the phone with the pickers and the saved dialog open.
- GitHub Actions: `.github/workflows/android.yml` runs `assembleDebug` and `testDebugUnitTest` on every push
  and publishes the Paparazzi screenshots on the `screenshots` branch. The UI tests run on your own emulator or
  phone (see below); they passed 9 of 9 on an API 34 emulator in CI before that emulator job was removed.

### Run the UI tests yourself
The UI tests need a running emulator or a phone with USB debugging on (Android 8.0, API 26, or newer), in
English (the date and time pickers are found by their English labels). Each test resets the in-memory
items to the three samples, so they can run in any order.
- **Android Studio:** open `app/src/androidTest/java/com/example/lostfound/LostFoundFlowTest.kt`, pick the
  emulator or phone in the device list, and press the green ▶ next to the class (all tests) or a test.
- **Terminal:** with one device connected (`adb devices` lists it), run
  ```
  ./gradlew connectedDebugAndroidTest
  ```
  The HTML report (`index.html`) is under `app/build/reports/androidTests/connected/`. Gradle installs the
  app and the test app, runs the tests and uninstalls both at the end.

## Submission
Public repo, tag `a3` on the submitted commit, link on the course Moodle. See [AI_DECLARATION.md](AI_DECLARATION.md).
