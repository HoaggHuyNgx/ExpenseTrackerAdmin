# Coursework Feature Checklist

This checklist reflects the implemented app as accurately as possible for coursework reporting.

## Feature A - Enter project details and overall design
- Status: Fully completed
- Evidence screen(s): `Add/Edit Project`, `Project Detail`, `HOME`
- Notes: The app includes the required project fields, validation, confirmation before save, DatePicker controls for dates, a Spinner for status selection, and a clean UI suitable for screenshots and demonstration.

## Feature B - Store/view/edit/delete/reset project data
- Status: Fully completed
- Evidence screen(s): `Project`, `Project Detail`, `Add/Edit Project`
- Notes: Project data is stored locally in SQLite, projects can be listed and viewed in detail, and edit, delete, and database reset actions are implemented.

## Feature C - Manage expenses
- Status: Fully completed
- Evidence screen(s): `Expenses`, `Add/Edit Expense`
- Notes: Expenses are managed under a selected project, required fields are validated, Spinner controls and a DatePicker are used, add/edit/delete flows exist, and the total amount is shown if available in the expense screen.

## Feature D - Search
- Status: Fully completed
- Evidence screen(s): `Project`
- Notes: Search by name and description is implemented, and the app also supports additional filtering such as owner, status, and date. Empty-state handling is included when no matches are found.

## Feature E - Cloud upload/sync
- Status: Partially completed
- Evidence screen(s): `Sync`
- Notes: The Sync screen exists and shows sync-related UI, but this coursework checklist should describe cloud upload carefully unless the final tested build has verified Firebase upload and deletion sync behaviour.

## Feature F - Extra features
- Status: Partially completed
- Evidence screen(s): `Add/Edit Expense`, `HOME`
- Notes: Extra features such as GPS location, theme support, and dashboard summary are present to some extent, but they should be described conservatively unless each one has been verified in the final build.

## Summary
- Core project and expense management features are implemented.
- Search and filtering support is available.
- The UI is suitable for coursework evidence and demonstration.
- Sync and extra features should be reported honestly based on the final tested behaviour.
