# Demo Video Script

Estimated duration: around 10 minutes.

This script is designed for a clear coursework-style walkthrough of the Admin App.

## 1. Opening the app
- Start by showing the app launch from the home screen.
- Say that this is the ExpenseTrackerAppAdmin coursework app for managing projects and related expenses.
- Point out the three main tabs in the bottom navigation: HOME, Project, and Sync.

## 2. HOME dashboard explanation
- Open the HOME tab.
- Explain the dashboard summary cards and quick actions.
- Mention that the screen provides a simple overview of the app and supports coursework presentation.
- If demo data is present, briefly highlight the totals shown on screen.

## 3. Add project
- Open the Project tab and tap Add Project.
- Explain the required project fields:
  - Project code
  - Project name
  - Description
  - Start date
  - End date
  - Owner
  - Status
  - Budget
- Show the date picker and spinner controls.
- Enter one demo project, such as P001 Office Renovation, Active, Owner Huy, Budget 5000.

## 4. Validate project fields
- Try saving the form with one or more required fields empty.
- Explain that the app shows validation messages to prevent invalid entries.
- If available, show the end-date validation or budget validation.
- Return to the form and complete the missing values.

## 5. Save project successfully
- Show the confirmation step if it appears.
- Save the project successfully.
- Mention that the project is stored locally in SQLite.
- Return to the project list and show the newly saved item.

## 6. View, edit, and delete project
- Open the saved project detail screen.
- Explain that the detail page shows all stored information in read-only form.
- Tap Edit and show that the existing data is loaded for changes.
- Make a small change and save it if needed.
- Mention the delete option and show the confirmation dialog if demonstrating deletion.
- If you do delete, explain that deletion is intentional and confirmed first.

## 7. Add expense under a project
- Open Expenses for the selected project.
- Explain that expenses belong to one project.
- Tap Add Expense.
- Show the required expense fields and the controlled inputs such as dropdowns and date picker.
- Enter one demo expense, such as E001 Travel, 100 GBP, Paid, Claimant Huy.

## 8. Validate expense fields
- Try saving the expense with missing mandatory information.
- Explain that validation prevents incomplete expense entries.
- Fill the missing values and continue.
- Save the expense successfully and return to the expense list.

## 9. Search and filter project
- Return to the Project list.
- Demonstrate search by project name or description.
- If available, show filtering by status or other criteria.
- Explain the empty-state behaviour when no result is found.

## 10. Sync to Firebase if implemented
- Open the Sync tab.
- Explain the sync status area, unsynced counts, and network-related messaging.
- If Firebase upload is implemented in the final build, demonstrate the upload action and show the result.
- If it is not available in the tested build, state that sync is prepared for coursework reporting but not demonstrated live.

## 11. GPS location feature if implemented
- If the expense form includes location capture, show the location button and the captured location fields.
- Explain that this is an optional extra feature for expense context.
- If it is not available in the tested build, skip this section.

## 12. Final summary
- Finish by summarizing the app as a native Android coursework admin app for managing projects and expenses.
- Mention the main strengths:
  - SQLite storage
  - project and expense management
  - search/filter support
  - sync-ready screen
  - clean UI for demonstration
- End the video by saying the app is ready for coursework screenshots and evaluation.

## Suggested pacing
- Opening and HOME: 1 minute
- Add project and validation: 2 minutes
- View/edit/delete project: 1.5 minutes
- Add expense and validation: 2 minutes
- Search/filter: 1 minute
- Sync and extras: 1.5 minutes
- Final summary: 30 seconds
