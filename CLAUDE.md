# CLAUDE.md: Lost & Found App (A3)

Rules for the coding agent in this repo. Read SPEC.md first; it is the source of truth for behaviour.

## Stack
- Kotlin, Jetpack Compose, Material 3. Icons from `material-icons-core` only (anything else as a drawable).
- **One Activity** (`MainActivity`) with a Navigation Compose `NavHost`. No other Activities, no Fragments,
  no XML layouts.
- Type-safe routes: `@Serializable` objects and data classes in `ui/navigation/Routes.kt`. A route holds
  only the item's key (`Long`), never the item.
- ViewModels from `lifecycle-viewmodel-compose`; state collected with `collectAsStateWithLifecycle()`.
- No Room, no network (A4). Package `com.example.lostfound`. minSdk 26, compileSdk/targetSdk 35, Java 17.
- Every version lives in `gradle/libs.versions.toml`. Don't add libraries outside it without asking.

## Structure
- `data/`: pure Kotlin. `LostItem`, `ItemFields`, `ItemRepository` (interface, exposes `Flow`),
  `InMemoryItemRepository`, `validate()`, `SampleItems`. No Android imports.
- `LostFoundApplication` holds `AppContainer`, which creates the one `ItemRepository`.
- `ui/navigation/`: routes and `LostFoundNavHost`.
- `ui/<screen>/`: `list`, `details`, `newitem`, `edit`. Each has `XxxViewModel`, `XxxUiState`/`XxxEvent`,
  a stateful `XxxRoute` and a stateless `XxxScreen`.
- `ui/form/`: the shared form state, events helper and form composable; `ui/common/`: shared composables
  (top bar, picture, the one field design, dialogs, date/time formatting).

## ViewModel rules (lecture 7, "code as taught")
- Private `MutableStateFlow`; expose one read-only `uiState: StateFlow<XxxUiState>` and one
  `fun onEvent(event: XxxEvent)`. Events are a `sealed interface`.
- Use a sealed state where cases exclude each other (`Loading` / `NotFound` / `Content`).
- Get the route with `savedStateHandle.toRoute<ItemDetails>()`. Keep form input in `SavedStateHandle`.
- Messages (field errors, the "saved" dialog, the delete confirmation) are part of the state. The UI tells
  the ViewModel when the user closed a dialog. No `SharedFlow`/`Channel` one-off events.
- Ask with an event, leave because of the state: the screen sends `Save`; it navigates only when the
  state says the save finished and the dialog was closed (`FormStep.Done`) or the item was deleted.
- Constructor injection: `ViewModel(savedStateHandle, repository)`, built by a companion
  `Factory = viewModelFactory { initializer { ... } }` that reads the container from `APPLICATION_KEY`.
  No `Context` in a ViewModel.
- Navigation calls stay in the Route/NavHost, never in a ViewModel.

## UI rules
- Colours and type from `MaterialTheme` only; raw colours only in `ui/theme/Color.kt`.
- Every string in `res/values/strings.xml` and `res/values-he/strings.xml`.
- All form fields use `LabeledField` (OutlinedTextField + label + leading icon); date and time use
  `PickerField` (same field, read-only, trailing button). Touch targets at least 48 dp. `start`/`end` only.
- `LazyColumn` items keyed by `item.key`.

## Tests
- `app/src/test`: ViewModel tests (`kotlinx-coroutines-test`, `MainDispatcherRule`, a real
  `InMemoryItemRepository`, `SavedStateHandle(mapOf("key" to …))`), repository and validation tests,
  Paparazzi tests of every stateless `XxxScreen` (light and dark).
- `app/src/androidTest`: flows on the real `LostFoundNavHost`.

## Commands
```
./gradlew assembleDebug                 # build the APK
./gradlew testDebugUnitTest             # unit tests and Paparazzi checks
./gradlew :app:recordPaparazziDebug     # write screenshots to app/src/test/snapshots/images
./gradlew connectedDebugAndroidTest     # UI tests on a running emulator or phone
```

## Don't
- Don't commit secrets, `local.properties`, keystores or build output.
- Don't change SPEC.md acceptance criteria to make code pass.

## Before you say done
`assembleDebug`, `testDebugUnitTest` and `connectedDebugAndroidTest` (on your own emulator or phone) pass on the same commit, and you list what
still needs a check on a real device.
