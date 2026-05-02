# Report Notes

## A. Kotlin language features used
- Data classes for structured app models such as project and expense records.
- Coroutines for SQLite and sync-related background work.
- Null safety with safe calls and Elvis handling where data may be absent.
- ViewBinding for type-safe access to XML views.
- Extension functions to reduce repeated UI and formatting code.
- Sealed result classes where used to represent success and error states cleanly.

## B. Architecture
- MVVM-style structure separates screen UI from business and data logic.
- Activities and Fragments act as the View layer.
- ViewModels hold screen logic and coordinate user actions.
- Repositories isolate data operations from the UI layer.
- DAO classes handle SQLite CRUD and cursor-to-model mapping.

## C. UI/HCI
- Bottom navigation provides clear access to HOME, Project, and Sync.
- DatePicker is used for date input instead of manual typing.
- Spinner controls are used for fixed-choice fields.
- Validation messages help users correct missing or invalid input.
- Screens follow a consistent layout style for coursework presentation.
- Strings, colors, styles, and themes are stored in resources where possible.
- Hard-coded visible text and colors are avoided where practical.

## D. Persistence
- SQLiteOpenHelper is used for local storage.
- A projects table stores project details and sync state fields.
- An expenses table stores expense records linked to a project.
- Data remains available after app restart because it is saved locally.

## E. Firebase sync
- The app contains a Sync screen and sync-tracking fields for local records.
- is_synced and is_deleted support future cloud upload and deletion tracking.
- Firebase sync should be described carefully if it is only partially implemented or not fully verified in the final build.
- Limitations should be stated honestly in the report if cloud upload is incomplete.

## F. GPS extra feature
- The app includes GPS-related support for expense location in the UI/resources.
- Runtime permission behaviour should be explained if location capture is demonstrated.
- If GPS capture is not fully verified, the report should say it is prepared or partial rather than fully complete.

## G. Security/live deployment improvements
- User authentication would be needed before public deployment.
- Firebase security rules are required to protect cloud data.
- Input sanitisation should be strengthened for production use.
- Sensitive data may need encrypted storage if the app handles private records.
- Error handling and logging should be stronger in a live release.
- Production API restrictions and safer sync rules would be needed before deployment.

## H. Screen-size/responsiveness
- The UI uses XML layouts rather than Compose.
- Scrollable forms help on smaller devices.
- dp and sp units support scalable layouts and readable text.
- Tablet and landscape refinements could improve spacing and multi-column use.

## Short report summary
This app demonstrates a native Android coursework admin solution with local persistence, structured UI navigation, validation, search, and sync-ready tracking. Any partially implemented cloud or GPS features should be described honestly based on the final tested build.
