# Cursor Planning Specification
# ExpenseTrackerAppAdmin - Native Android Kotlin Admin App

## 0. Mandatory Instruction for Cursor

Before writing or modifying any code, Cursor MUST first create a clear implementation plan.

Do NOT start coding immediately.

Cursor must first inspect the current Android project structure and then produce a planning response containing:

1. Current project diagnosis
   - Existing Gradle setup
   - Existing package name
   - Existing Activity/Fragment structure
   - Existing XML layout/resource files
   - Existing database/Firebase files if any

2. Proposed architecture
   - Confirm MVVM-style architecture
   - Confirm package/folder structure
   - Confirm which files will be created
   - Confirm which files will be modified
   - Confirm which files should not be touched

3. Feature roadmap
   - Phase 1: Base app shell + Bottom Navigation
   - Phase 2: Project CRUD with SQLite
   - Phase 3: Expense CRUD under selected project
   - Phase 4: Search and filtering
   - Phase 5: Firebase upload/sync
   - Phase 6: Extra features
   - Phase 7: UI polish and coursework evidence

4. Risk check
   - Warn about breaking changes
   - Warn if package names do not match
   - Warn if Gradle dependencies are missing
   - Warn if ViewBinding is not enabled
   - Warn if Firebase config is missing

5. Only after the plan is shown, proceed with implementation phase by phase.

Important:
- Do not implement all phases at once.
- Implement in small safe phases.
- Every phase must compile before moving to the next one.
- Avoid duplicate classes, unused imports, dead code, and inconsistent package declarations.

---

## 1. Project Identity

App name:

ExpenseTrackerAppAdmin

Package name:

com.huy.expensetrackerappadmin

App type:

Native Android Admin App for Project Expense Tracking.

Language:

Kotlin.

UI technology:

XML layouts, not Jetpack Compose.

Architecture:

MVVM-style architecture.

Local database:

SQLite using SQLiteOpenHelper.

Cloud database:

Firebase Realtime Database for later sync/upload.

Navigation:

Bottom Navigation with three main tabs:

1. HOME
2. Project
3. Sync

---

## 2. Coursework Context

This app is the Admin App for a Project Expense Tracker coursework.

The Admin App must allow managers/admin users to create projects, manage expenses under projects, store all data locally on the device, search projects, and upload/sync local data to a cloud service.

Core Admin App features:

A. Enter details of a project and overall app design
B. Store, view, edit, delete project details or reset the database
C. Manage expenses under a selected project
D. Search projects
E. Upload/sync local data to a cloud-based web service
F. Add additional feature(s), such as automatic location or dark mode

The app must be clean, stable, easy to use, and suitable for coursework demonstration and screenshots.

---

## 3. Required Main Navigation

The app must use Bottom Navigation with exactly these three main destinations:

### 3.1 HOME

Purpose:

Dashboard/overview screen.

Must show:
- App title
- Summary cards:
  - Total projects
  - Active projects
  - Total expenses
  - Unsynced records
- Quick actions:
  - Add Project
  - View Projects
  - Sync Data
- Brief coursework-style explanation of what the app does

HOME should be simple and visually clean.

### 3.2 Project

Purpose:

Main project management area.

Must support:
- List all projects
- Add new project
- View project detail
- Edit project
- Delete project
- Reset local database
- Open expenses for a selected project
- Search/filter projects

### 3.3 Sync

Purpose:

Cloud upload/synchronisation area.

Must support eventually:
- Check network status
- Show local unsynced projects
- Show local unsynced expenses
- Upload all local data to Firebase Realtime Database
- Sync changed local records to cloud
- Delete cloud records when local records are deleted, where possible
- Show meaningful sync status messages

Phase 1 may create Sync screen as a placeholder, but the structure must be ready for Firebase later.

---

## 4. Required Features

## Feature A - Enter Project Details and Overall Design

Users must be able to enter project details.

### Required Project Fields

The following fields are mandatory:

1. Project ID/Code
2. Project Name
3. Project Description
4. Start Date
5. End Date
6. Project Manager/Owner
7. Project Status
8. Project Budget

The following fields are optional:

1. Special Requirements
2. Client/Department Information
3. Additional creative field if useful, such as priority or risk level

### Required Project Status Options

Use Spinner or another controlled selection component.

Options:

- Active
- Completed
- On Hold

Do not allow users to type status manually.

### Required Validation

The app must validate:

- Project ID/Code must not be empty
- Project Name must not be empty
- Project Description must not be empty
- Start Date must not be empty
- End Date must not be empty
- Project Manager/Owner must not be empty
- Project Status must be selected
- Project Budget must be a valid positive number
- End Date should not be earlier than Start Date

### Required UX

- Use DatePicker for Start Date and End Date
- Use Spinner for Project Status
- Use meaningful error messages
- Show confirmation dialog before saving
- Allow the user to go back and edit before final save
- Provide success feedback after saving

---

## Feature B - Store, View, Edit, Delete Project Details and Reset Database

All project data must be stored locally using SQLite.

Required operations:

- Insert project
- View all projects
- View project detail
- Edit project
- Delete one project
- Reset local database

### Project List

Project list must show:

- Project name
- Project code
- Owner
- Status
- Budget
- Sync state if available

### Project Detail

Project detail must show all fields in read-only mode.

Actions:

- Edit
- Delete
- View Expenses
- Back

### Delete Behaviour

Before deleting:

- Show confirmation dialog

After deleting:

- Remove project from SQLite
- Remove related expenses if using cascade-style logic
- Mark for cloud deletion later if sync is already implemented
- Show success message

### Reset Database

Before reset:

- Show strong confirmation dialog

After reset:

- Clear local projects and expenses
- Refresh UI
- Show success message

---

## Feature C - Manage Expenses Under Project

Each project can have multiple expenses.

### Required Expense Fields

Mandatory fields:

1. Expense ID
2. Date of Expense
3. Amount
4. Currency
5. Type of Expense
6. Payment Method
7. Claimant
8. Payment Status

Optional fields:

1. Description
2. Location

### Required Expense Type Options

Use Spinner.

Options:

- Travel
- Equipment
- Materials
- Services
- Software/Licenses
- Labour Costs
- Utilities
- Miscellaneous

### Required Payment Method Options

Use Spinner.

Options:

- Cash
- Credit Card
- Bank Transfer
- Cheque

### Required Payment Status Options

Use Spinner.

Options:

- Paid
- Pending
- Reimbursed

### Required Currency Options

Use Spinner.

Suggested options:

- GBP
- USD
- EUR
- VND

### Required Expense Validation

The app must validate:

- Expense ID must not be empty
- Expense Date must not be empty
- Amount must be a valid positive number
- Currency must be selected
- Type of Expense must be selected
- Payment Method must be selected
- Claimant must not be empty
- Payment Status must be selected

### Required Expense UX

- Use DatePicker for Expense Date
- Use Spinner for Currency
- Use Spinner for Expense Type
- Use Spinner for Payment Method
- Use Spinner for Payment Status
- Show expenses only for the selected project
- Allow add/edit/delete expense
- Show meaningful validation errors
- Show confirmation before delete

---

## Feature D - Search Projects

The app must allow project search.

Basic search:

- Search by project name
- Search by project description

Advanced search:

- Search/filter by date
- Search/filter by status
- Search/filter by owner

Required behaviour:

- Allow searching by first few letters
- Display all matching results
- Selecting a result opens full project detail
- If no result is found, show a friendly empty-state message instead of crashing

---

## Feature E - Upload/Sync to Firebase Realtime Database

Firebase sync must be implemented after local SQLite CRUD is stable.

### Required Sync Behaviour

The app must:

- Check network status before upload
- Show clear message if there is no network
- Upload all projects stored in SQLite
- Upload all expenses stored in SQLite
- Keep project-expense relationship in cloud
- Mark records as synced after successful upload
- Mark records as unsynced when edited locally
- If a local project or expense is deleted, reflect deletion in cloud where possible

### Firebase Data Structure

Use a clean JSON tree.

Suggested structure:

```text
projects
  projectId
    project fields...

expenses
  projectId
    expenseId
      expense fields...
```

Alternative acceptable structure:

```text
projects
  projectId
    project fields...
    expenses
      expenseId
        expense fields...
```

Choose the structure that makes sync easier and document why in comments.

### Sync Screen

The Sync tab must show:

- Network status
- Last sync time
- Number of unsynced projects
- Number of unsynced expenses
- Sync button
- Status/progress message

---

## Feature F - Extra Features

Implement extra features only after the core features work.

Recommended extra features:

### Extra Feature 1 - GPS Location for Expense

Add button:

Use Current Location

Behaviour:

- Request foreground location permission at runtime
- Only request permission when the user taps the location button
- Use FusedLocationProviderClient
- Store latitude
- Store longitude
- Store optional location label
- Show meaningful error if permission is denied
- Show meaningful error if location is unavailable

Use this for the optional Location field in Expense.

### Extra Feature 2 - Dark Mode / Theme Support

Use theme attributes instead of hard-coded colors.

Example:

- ?attr/colorPrimary
- ?attr/colorOnSurface
- ?attr/colorSurface

Support consistent light/dark styling through themes.xml.

### Extra Feature 3 - Better Dashboard

HOME screen can show:

- Total project budget
- Total paid expenses
- Total pending expenses
- Budget remaining per project
- Number of active projects

### Extra Feature 4 - Export or Share Summary

Optional only.

Allow user to share/export a text summary of one project and its expenses.

---

## 5. Kotlin Code Quality Standards

The code must clearly demonstrate Kotlin skills.

### 5.1 Data Classes

Use Kotlin data classes for models.

Required models:

- Project
- Expense

Example style:

```kotlin
data class Project(
    val id: Long = 0L,
    val projectCode: String,
    val projectName: String,
    val description: String,
    val startDate: String,
    val endDate: String,
    val owner: String,
    val status: String,
    val budget: Double,
    val specialRequirements: String? = null,
    val clientInfo: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
```

### 5.2 Coroutines

Use Kotlin Coroutines for database and Firebase operations.

Required:

- Do not use AsyncTask
- Do not use raw Thread for normal database/Firebase work
- Do not block UI thread
- Use Dispatchers.IO for database and network work
- Switch back to main thread for UI updates

Important comment requirement:

Where Coroutines are used, include a meaningful comment explaining why.

Example:

```kotlin
// Coroutines keep SQLite work off the main thread, preventing UI freezes while still
// allowing the Activity lifecycle to cancel work safely when the screen is destroyed.
```

### 5.3 Null Safety

Use Kotlin null safety carefully.

Required:

- Prefer nullable types where data can be absent
- Use safe calls: ?.
- Use Elvis operator: ?:
- Avoid !! unless there is a clear reason
- Do not allow NullPointerException-prone code

### 5.4 ViewBinding

ViewBinding must be enabled.

Gradle requirement:

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

Rules:

- Do not use findViewById
- Use binding objects in Activities/Fragments
- Clear binding correctly if using Fragments

### 5.5 Extension Functions

Use extension functions to avoid duplicated code.

Suggested file:

util/Extensions.kt

Examples:

- Double.toCurrencyString(currency: String)
- String.toDateTimestamp()
- Long.toDisplayDate()
- Context.showToast(message: String)
- EditText.textValue()
- View.visible()
- View.gone()

### 5.6 Result Wrappers

Use sealed classes where helpful.

Example:

```kotlin
sealed class SaveResult {
    data object Success : SaveResult()
    data class Error(val message: String) : SaveResult()
}
```

Use result wrappers for:

- Validation result
- Save result
- Sync result

### 5.7 DRY Principle

Avoid repeated code.

Do not duplicate:

- Date formatting logic
- Currency formatting logic
- Validation logic
- SQLite cursor mapping logic
- Toast/snackbar logic
- Dialog creation logic if reusable

### 5.8 Naming Standards

Follow Kotlin naming conventions:

- Classes: PascalCase
- Functions: camelCase
- Variables: camelCase
- Constants: UPPER_SNAKE_CASE
- XML IDs: lower_snake_case or clear descriptive names

Examples:

Good:

```kotlin
ProjectRepository
getAllProjects()
selectedProjectId
DATABASE_NAME
```

Bad:

```kotlin
projectrepository
Getallproject()
x1
btn1
```

### 5.9 Meaningful Comments

Use comments to explain why, not what.

Good comment:

```kotlin
// The local record is marked unsynced after editing so the Sync screen can later
// detect and upload only changed records instead of uploading the full database every time.
```

Bad comment:

```kotlin
// Set text
binding.title.text = project.projectName
```

---

## 6. MVVM Architecture Requirements

Use MVVM-style structure.

Recommended package structure:

```text
com.huy.expensetrackerappadmin

data
  local
    DatabaseHelper.kt
    ProjectDao.kt
    ExpenseDao.kt
  repository
    ProjectRepository.kt
    ExpenseRepository.kt
    SyncRepository.kt

model
  Project.kt
  Expense.kt

ui
  main
    MainActivity.kt
  home
    HomeFragment.kt
  project
    ProjectListFragment.kt
    AddEditProjectActivity.kt
    ProjectDetailActivity.kt
    ProjectAdapter.kt
  expense
    ExpenseListActivity.kt
    AddEditExpenseActivity.kt
    ExpenseAdapter.kt
  sync
    SyncFragment.kt

viewmodel
  HomeViewModel.kt
  ProjectViewModel.kt
  ExpenseViewModel.kt
  SyncViewModel.kt

util
  Constants.kt
  DateUtils.kt
  ValidationUtils.kt
  Extensions.kt
```

### 6.1 View Layer

Activities/Fragments must:

- Display UI
- Collect user input
- Show validation messages
- Navigate between screens
- Observe or call ViewModel methods

Activities/Fragments must not:

- Contain SQL queries
- Directly manage ContentValues
- Directly contain business rules
- Directly upload Firebase data except through ViewModel/Repository

### 6.2 ViewModel Layer

ViewModels must:

- Hold screen logic
- Call repositories
- Run Coroutines
- Return UI state/result
- Validate data using ValidationUtils

### 6.3 Repository Layer

Repositories must:

- Coordinate data operations
- Call DAOs
- Call Firebase later
- Hide data source details from ViewModel

### 6.4 DAO Layer

DAO classes must:

- Contain SQLite CRUD operations
- Map Cursor to model
- Map model to ContentValues
- Avoid duplicated mapping code

---

## 7. Database Requirements

Use SQLiteOpenHelper.

### 7.1 Projects Table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
project_code TEXT NOT NULL
project_name TEXT NOT NULL
description TEXT NOT NULL
start_date TEXT NOT NULL
end_date TEXT NOT NULL
owner TEXT NOT NULL
status TEXT NOT NULL
budget REAL NOT NULL
special_requirements TEXT
client_info TEXT
created_at INTEGER NOT NULL
updated_at INTEGER NOT NULL
is_synced INTEGER NOT NULL DEFAULT 0
is_deleted INTEGER NOT NULL DEFAULT 0
```

### 7.2 Expenses Table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
project_id INTEGER NOT NULL
expense_code TEXT NOT NULL
expense_date TEXT NOT NULL
amount REAL NOT NULL
currency TEXT NOT NULL
expense_type TEXT NOT NULL
payment_method TEXT NOT NULL
claimant TEXT NOT NULL
payment_status TEXT NOT NULL
description TEXT
location TEXT
latitude REAL
longitude REAL
created_at INTEGER NOT NULL
updated_at INTEGER NOT NULL
is_synced INTEGER NOT NULL DEFAULT 0
is_deleted INTEGER NOT NULL DEFAULT 0
```

### 7.3 Sync Columns

Use:

- is_synced
- is_deleted
- updated_at

Reason:

These fields make it easier to know which records need upload, update, or cloud deletion.

Add a meaningful comment in code explaining this.

---

## 8. UI and XML Layout Standards

### 8.1 HCI and UX Standards

The app must be:

- Clean
- Simple to navigate
- Consistent across screens
- Responsive
- Stable
- Usable without a manual

The UI must:

- Minimize typing
- Use selection controls where possible
- Use DatePicker for dates
- Use Spinner for dropdown options
- Provide default values where appropriate
- Show meaningful validation errors
- Show feedback after add/edit/delete/sync
- Show confirmation before destructive actions
- Keep screen layout consistent

### 8.2 No Hard-Coding in XML

Do not hard-code user-facing strings in XML.

Bad:

```xml
android:text="Add Project"
```

Good:

```xml
android:text="@string/add_project"
```

Do not hard-code common colors in XML.

Bad:

```xml
android:textColor="#00FF00"
```

Good:

```xml
android:textColor="?attr/colorPrimary"
```

or:

```xml
android:textColor="@color/success_green"
```

### 8.3 Required Resource Files

Maintain these files:

```text
res/values/strings.xml
res/values/colors.xml
res/values/themes.xml
res/values/styles.xml
res/values/arrays.xml
```

### 8.4 Strings

All visible text must go in strings.xml.

Include strings for:

- Navigation labels
- Buttons
- Field labels
- Error messages
- Confirmation messages
- Empty states
- Sync messages
- Toast/snackbar messages

### 8.5 Arrays

Use arrays.xml for Spinner options.

Required arrays:

- project_status_options
- expense_type_options
- payment_method_options
- payment_status_options
- currency_options

### 8.6 Colors

Common colors must go in colors.xml.

Use semantic names.

Examples:

```xml
<color name="color_primary">...</color>
<color name="color_primary_dark">...</color>
<color name="color_accent">...</color>
<color name="success_green">...</color>
<color name="error_red">...</color>
<color name="warning_orange">...</color>
<color name="surface_light">...</color>
```

### 8.7 Styles

Use styles to reduce repeated XML.

Required style examples:

- AppTextTitle
- AppTextSubtitle
- AppTextBody
- AppButtonPrimary
- AppButtonSecondary
- AppInputLayout
- AppCard
- AppToolbarTitle

### 8.8 Style Inheritance

Use parent styles where appropriate.

Example:

```xml
<style name="AppTextBase">
    <item name="android:fontFamily">sans</item>
    <item name="android:textColor">?attr/colorOnSurface</item>
</style>

<style name="AppTextTitle" parent="@style/AppTextBase">
    <item name="android:textSize">22sp</item>
    <item name="android:textStyle">bold</item>
</style>

<style name="AppTextBody" parent="@style/AppTextBase">
    <item name="android:textSize">14sp</item>
</style>
```

### 8.9 Themes

Apply the main app theme in AndroidManifest.xml.

Use theme attributes where possible:

- ?attr/colorPrimary
- ?attr/colorOnPrimary
- ?attr/colorSurface
- ?attr/colorOnSurface
- ?attr/colorError

This allows easier dark mode support later.

---

## 9. Required Screens

### 9.1 MainActivity

Purpose:

Host Bottom Navigation.

Must include:

- Fragment container
- Bottom Navigation View
- Navigation items:
  - Home
  - Project
  - Sync

MainActivity should not contain business logic.

### 9.2 HomeFragment

Must show:

- Dashboard summary
- Quick actions
- Clean cards
- Empty/default state if no data exists

### 9.3 ProjectListFragment

Must show:

- RecyclerView of projects
- Add project action
- Search action
- Empty state
- Delete confirmation
- Reset database action
- Click project to open detail
- Edit project action

### 9.4 AddEditProjectActivity

Must support:

- Add mode
- Edit mode
- ViewBinding
- Required field validation
- DatePicker for dates
- Spinner for status
- Confirmation before save
- Save through ViewModel
- Success/failure feedback

### 9.5 ProjectDetailActivity

Must show:

- All project details
- Edit button
- Delete button
- View Expenses button
- Sync status
- Back navigation

### 9.6 ExpenseListActivity

Must show:

- Project context/header
- RecyclerView of expenses for selected project
- Add expense action
- Empty state
- Edit/delete actions
- Total expense amount if useful

### 9.7 AddEditExpenseActivity

Must support:

- Add mode
- Edit mode
- DatePicker
- Spinner controls
- Required validation
- Optional location field
- Optional GPS button later
- Confirmation before save

### 9.8 SyncFragment

Must show:

- Network status
- Unsynced project count
- Unsynced expense count
- Last sync time
- Upload/sync button
- Sync progress/status messages

---

## 10. Firebase and google-services.json

Firebase should not be implemented until local features compile and work.

When implementing Firebase:

- Use the existing google-services.json if available
- Expected file path:

```text
D:\AndroidStudioProjects\ExpenseTrackerAppAdmin\app\google-services.json
```

Rules:

- Do not commit secret keys into random files
- Do not hard-code Firebase URLs in Activities
- Put Firebase constants in Constants.kt or repository layer
- Firebase code must be isolated in SyncRepository.kt

---

## 11. Build and Testing Requirements

After each phase, Cursor must:

1. List all files changed
2. Explain what was implemented
3. Explain how to test
4. Mention any known limitation
5. Ensure the app compiles

Testing checklist:

### Phase 1 - App Shell

- App launches
- Bottom navigation works
- HOME tab opens
- Project tab opens
- Sync tab opens
- No crash when switching tabs

### Phase 2 - Project CRUD

- Add project
- Empty required fields show errors
- Invalid budget shows error
- End date earlier than start date shows error
- Saved project appears in list
- Project still exists after app restart
- View detail works
- Edit works
- Delete works
- Reset database works

### Phase 3 - Expense CRUD

- Open expenses from selected project
- Add expense
- Validate required fields
- Invalid amount shows error
- Saved expense appears under correct project
- Edit expense works
- Delete expense works
- Expenses persist after app restart

### Phase 4 - Search

- Search by name
- Search by description
- Filter by status
- Filter by owner
- Filter by date
- No results state works
- Selecting result opens detail

### Phase 5 - Sync

- No network message works
- Upload projects works
- Upload expenses works
- Edited records become unsynced
- Synced records become synced after upload
- Deleted local records are handled in cloud where possible

---

## 12. Cursor Implementation Rules

Cursor must obey:

1. Plan before coding.
2. Do not implement all features in one response.
3. Keep each phase small and compile-safe.
4. Use Kotlin, not Java.
5. Use XML layouts, not Compose.
6. Use MVVM-style architecture.
7. Use SQLiteOpenHelper, not Room unless explicitly approved.
8. Use Coroutines for background operations.
9. Use ViewBinding, not findViewById.
10. Use data classes for models.
11. Use null safety properly.
12. Use extension functions to reduce repeated code.
13. Use meaningful comments explaining why important choices were made.
14. Use resource files for strings, colors, arrays, styles, and themes.
15. Do not hard-code visible text in XML.
16. Do not hard-code common colors in XML.
17. Use Spinner for fixed options.
18. Use DatePicker for date input.
19. Use confirmation dialogs before destructive actions.
20. Use meaningful validation messages.
21. Keep UI consistent across screens.
22. Avoid unused imports.
23. Avoid duplicate classes.
24. Avoid dead code.
25. Explain how to test after every phase.

---

## 13. First Task for Cursor

Start with Phase 1 only.

Phase 1 goal:

Create the clean base app shell using Kotlin, XML, MVVM-style structure, ViewBinding, and Bottom Navigation.

Phase 1 must implement:

1. Confirm Gradle Kotlin setup
2. Enable ViewBinding
3. Add required dependencies for:
   - AppCompat
   - Material Components
   - ConstraintLayout
   - RecyclerView
   - Kotlin Coroutines
4. Create package structure
5. Create MainActivity
6. Create HomeFragment
7. Create ProjectListFragment placeholder
8. Create SyncFragment placeholder
9. Create bottom navigation menu
10. Create clean XML layouts
11. Create initial resource files:
    - strings.xml
    - colors.xml
    - themes.xml
    - styles.xml
    - arrays.xml
12. Ensure no hard-coded user-facing strings in XML
13. Ensure app compiles
14. List changed files
15. Explain how to test Phase 1

Do not implement Project CRUD yet.
Do not implement SQLite yet.
Do not implement Firebase yet.
Do not implement Expense yet.
Do not implement GPS yet.

---

## 14. First Prompt to Give Cursor

Use this prompt after placing this file at:

D:\AndroidStudioProjects\ExpenseTrackerAppAdmin\Spec\Cursor.md

```text
Read D:\AndroidStudioProjects\ExpenseTrackerAppAdmin\Spec\Cursor.md carefully.

Do not code yet.

First inspect the current project, then produce a planning response for Phase 1 only:
- current project diagnosis
- files to create
- files to modify
- package structure
- Gradle changes needed
- risks
- exact implementation steps

After the plan, wait for my approval before coding.
```
