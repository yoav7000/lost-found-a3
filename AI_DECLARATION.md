# AI declaration: A3 Lost & Found App, navigation

> **Draft. To be completed by the students before submission.** The "What the AI did" section below was
> written by the AI and states what it did. Everything marked with `_…_` or `____` is for the students to
> write; the declaration and signatures are yours alone.

**Course:** Mobile Application Development (681180), Colman College
**Assignment:** A3, Lost & Found App, navigation
**Students (pair):** _name, ID_ · _name, ID_

## Tools used
- Claude Code (Anthropic), model Claude Opus 5.5
- _Android Studio version, emulator or phone you tested on_
- _anything else_

## What the AI did
- Wrote `SPEC.md` (what changes from A2, screens, navigation graph and routes, ViewModels with their state
  and events, acceptance checks) and `CLAUDE.md` (stack, structure and the lecture 7 ViewModel rules),
  committed before any code. The AI could not open the A3 brief page itself in this session; it worked
  from a summary of the brief it was given and from the A2 app.
- Copied the finished A2 app in as the starting point, in its own commit.
- Wrote all of the A3 changes: the single `MainActivity` with a Navigation Compose `NavHost` and
  `@Serializable` routes; a ViewModel per screen with its sealed state and events; the `ItemRepository`
  interface, `InMemoryItemRepository` and the app container; the date and time fields with the Material 3
  date and time pickers; the shared field design; the "saved" AlertDialog and the delete confirmation;
  English and Hebrew strings; the clock icon.
- Wrote the unit tests (every ViewModel, the repository, validation, the routes, the saved form state), the
  Paparazzi screenshot tests and the instrumented UI tests, and adapted the two GitHub Actions workflows.
- The AI had no Android SDK or emulator in its environment. It checked the build and all tests only through
  GitHub Actions (including the UI tests on a CI emulator) and the layout through the Paparazzi
  screenshots that CI rendered. It did not run the app on a phone.
- Wrote `README.md`, `REVIEW_LOG.md` (its own mistakes during the build) and this draft.

## What we did
_Fill in: what each of you reviewed, changed, tested on the emulator or a phone, and decided._

## What we verified ourselves, and how
_Fill in: e.g. ran the app on the emulator, went through every acceptance check in SPEC.md, rotated the
phone on the forms and with a picker open, tried "Don't keep activities" for process death, tried Hebrew
and dark mode, read every file._

## What we changed after review
_See REVIEW_LOG.md; add your own findings._

## Prompts or sessions we can show
_Where the session history is, if asked._

## Declaration
_Your own statement, in the course's wording, that you can explain every line without the agent._

Signed: __________________  Date: __________

Signed: __________________  Date: __________
