# SPEC: Lost & Found App, navigation (A3)

**Course:** Mobile Application Development (681180), Colman College. Assignment 3, the next version of the
A2 app. A4 builds on this one.

## What it is
The same lost and found board as A2: people report items they lost or found, see every item in a list,
open an item's details, edit or delete it and mark it as returned. A3 changes how the app is built
(one Activity, Navigation Compose, a ViewModel per screen) and adds the date and time of each report.

## What changes from A2
| A2 | A3 |
|---|---|
| Four Activities opened with Intents carrying the item's key | **One Activity** (`MainActivity`) with a Navigation Compose `NavHost` and type-safe `@Serializable` routes. A route carries only the item's key, never the item. |
| Screens read the shared repository object directly | **Each screen has its own ViewModel.** Screens get state from it and send it events. |
| `ItemRepository.shared` singleton | An `ItemRepository` **interface** that exposes a `Flow`, an `InMemoryItemRepository`, and a small app container in the `Application` class that injects it into the ViewModels through their factories. |
| Add button is a floating action button | **"+"** button in the list screen's top app bar. |
| Edit button in the details top bar | **"Edit"** in the details top app bar (kept). |
| Save goes straight back | An **AlertDialog** is shown after every save (new item and edit). OK closes it and leaves the screen. |
| Title, id, phone, location | Plus **date** and **time** of the report, each picked with a Material 3 picker (`DatePickerDialog`, `TimePicker`). |
| Plain text fields | **Every input field has the same design as the date field**: an `OutlinedTextField` with a label and a leading icon. The date and time fields are read-only and have a trailing button that opens the picker. |

Everything A2 required still holds: the list with picture, title, id and returned checkbox; details; edit
with update and delete; every field editable including the id; data in memory only.

## Data
| Field | Type | Notes |
|---|---|---|
| key | `Long` | Internal identity, assigned once by the repository, never changes. Routes carry it. |
| id | text | Required, visible, editable. Two items cannot share an id (ignoring case and surrounding spaces). |
| title | text | Required. |
| phone | text | Optional. |
| location | text | Optional. |
| date | `java.time.LocalDate` | Required. The day the item was lost or found. Picked with `DatePickerDialog`. |
| time | `java.time.LocalTime` | Required. The time of day. Picked with `TimePicker` in an `AlertDialog`. |
| returned | yes / no | Starts as no. |

The app starts with three sample items, with fixed dates and times. All data is in memory and is gone when
the process ends.

## Navigation graph
One `NavHost` in `MainActivity`, start destination `ItemList`.

```kotlin
@Serializable data object ItemList
@Serializable data object NewItem
@Serializable data class ItemDetails(val key: Long)
@Serializable data class EditItem(val key: Long)
```

```
ItemList ──"+"──────────────► NewItem ──save, dialog OK──► (pop) ItemList
   │
   └──row────► ItemDetails(key) ──"Edit"──► EditItem(key) ──save, dialog OK──► (pop) ItemDetails(key)
                                               └──delete, confirm──► (pop up to) ItemList
```
- System back and the top bar's back arrow pop the current screen.
- After a delete, both Edit and Details leave the back stack, so back from the list exits the app.

## Screens, ViewModels, state and events
Each screen is split into a stateful `XxxRoute(viewModel, navigation lambdas)` and a stateless
`XxxScreen(state, onEvent)`. The ViewModel has private mutable state, one read-only
`uiState: StateFlow<XxxUiState>` and one `onEvent(XxxEvent)`.

### Items list: `ItemListViewModel`
- State: `sealed interface ItemListUiState { Loading; Content(items) }` (an empty list shows a hint).
- Events: `ReturnedChanged(key, isReturned)`.
- Navigation (not events, no state change): row → `ItemDetails(key)`, "+" → `NewItem`.

### Item details: `ItemDetailsViewModel`
- Reads `ItemDetails` from `SavedStateHandle` with `toRoute()`, then follows that item in the repository.
- State: `sealed interface ItemDetailsUiState { Loading; NotFound; Content(item) }`.
- Events: `ToggleReturned` (tapping the returned/not returned status chip).
- Navigation: "Edit" → `EditItem(key)`; back.

### New item: `NewItemViewModel`
- State: `ItemFormState(fields, errors, step)`, the form state it shares with Edit item, where
  `step` is `sealed interface FormStep { Editing; Saved; Done }`: Saved means the "saved" dialog is
  showing, Done means the user closed it and the screen should leave.
- Events: `TitleChanged`, `IdChanged`, `PhoneChanged`, `LocationChanged`, `DateChanged`, `TimeChanged`,
  `Save`, `SavedDialogDismissed`.
- The form's input is kept in `SavedStateHandle`, so it survives process death.

### Edit item: `EditItemViewModel`
- Reads `EditItem` from `SavedStateHandle` with `toRoute()`.
- State: `sealed interface EditItemUiState { Loading; NotFound; Editing(form, confirmDelete); Deleted }`.
- Events: the field events above plus `ReturnedChanged`, `Save`, `SavedDialogDismissed`, `DeleteClicked`,
  `DeleteConfirmed`, `DeleteDismissed`.
- The form's input is kept in `SavedStateHandle`; it is loaded from the repository only the first time.

### Ask with an event, leave because of the state
The screen sends `Save` or `DeleteConfirmed` and does not navigate. The ViewModel saves; the state becomes
`step = Saved` and the screen shows the AlertDialog. OK sends `SavedDialogDismissed`; the state becomes
`step = Done`, and only then does the screen navigate back. A delete ends in `Deleted`, and the screen goes
back to the list. Errors and the dialog are part of the state, never one-off events.

## Validation
- Title, id, date and time are required. An id another item uses is rejected.
- Errors show under the fields only after a Save. A rejected Save keeps the form and shows no dialog.

## Look and feel
Material 3, light and dark, English and Hebrew strings, as in A2. Every screen is a `Scaffold` with a
`TopAppBar`. All six form fields share one field design (label, leading icon, error under the field).

## Acceptance
1. The app has one Activity. Every screen is a destination in one `NavHost` with a `@Serializable` route;
   the details and edit routes hold only the item's key.
2. Each of the four screens has its own ViewModel exposing one `StateFlow` and one `onEvent`.
3. The list shows each item's picture, title, id and a returned checkbox; the checkbox flips the status at once.
4. "+" in the list's top bar opens New item. "Edit" in the details top bar opens Edit item.
5. New item has title, id, phone, location, date and time; the date and time open a date picker and a time
   picker. Saving shows an AlertDialog; OK returns to the list, which shows the new item.
6. Edit item changes every field, the id, date and time too; saving shows an AlertDialog; OK returns to
   details, and details and the list show the new values. The item keeps its key.
7. Delete asks for confirmation, removes the item and returns to the list.
8. Missing title, id, date or time, or a duplicate id, blocks the save and shows the error under the field.
9. All input fields look the same as the date field.
10. `./gradlew assembleDebug` and `./gradlew testDebugUnitTest` pass on a clean clone, and the instrumented
    tests (`connectedDebugAndroidTest`) pass on an emulator.

## Out of scope (A4)
A real database, the camera or gallery, the network, login.
