package com.huy.expensetrackerappadmin.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.util.Constants

class ExpenseDao(context: Context) {

    private val helper = DatabaseHelper(context.applicationContext)

    fun insertExpense(expense: Expense): Long {
        // Local inserts are marked unsynced so the later Firebase sync phase can upload
        // only records that have not yet been pushed.
        val newExpense = expense.copy(
            isSynced = false,
            isDeleted = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return helper.writableDatabase.insert(Constants.TABLE_EXPENSES, null, newExpense.toContentValues())
    }

    fun updateExpense(expense: Expense): Int {
        // Edited local records are marked unsynced so SyncRepository can upload changed records later.
        val updatedExpense = expense.copy(isSynced = false, updatedAt = System.currentTimeMillis())
        return helper.writableDatabase.update(
            Constants.TABLE_EXPENSES,
            updatedExpense.toContentValues(),
            "${Constants.COLUMN_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(updatedExpense.id.toString())
        )
    }

    fun softDeleteExpense(expenseId: Long): Int {
        // Soft delete preserves the row so a later sync pass can still delete the matching
        // Firebase record without losing the local audit trail.
        val values = ContentValues().apply {
            put(Constants.COLUMN_IS_DELETED, 1)
            put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis())
            put(Constants.COLUMN_IS_SYNCED, 0)
        }
        return helper.writableDatabase.update(
            Constants.TABLE_EXPENSES,
            values,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(expenseId.toString())
        )
    }

    fun permanentlyDeleteExpense(expenseId: Long): Int {
        val db = helper.writableDatabase
        return db.delete(
            Constants.TABLE_EXPENSES,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(expenseId.toString())
        )
    }

    fun getExpenseById(expenseId: Long): Expense? {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(expenseId.toString()),
            null,
            null,
            null
        )
        cursor.use { return if (it.moveToFirst()) it.toExpense() else null }
    }

    fun getExpensesByProjectId(projectId: Long): List<Expense> {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_PROJECT_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(projectId.toString()),
            null,
            null,
            "${Constants.COLUMN_CREATED_AT} DESC"
        )
        cursor.use {
            val expenses = mutableListOf<Expense>()
            while (it.moveToNext()) expenses.add(it.toExpense())
            return expenses
        }
    }

    fun getExpenseCountByProjectId(projectId: Long): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${Constants.TABLE_EXPENSES} WHERE ${Constants.COLUMN_PROJECT_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(projectId.toString())
        )
        cursor.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun markExpenseSynced(expenseId: Long): Int {
        val values = ContentValues().apply {
            put(Constants.COLUMN_IS_SYNCED, 1)
            put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis())
        }
        return helper.writableDatabase.update(
            Constants.TABLE_EXPENSES,
            values,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(expenseId.toString())
        )
    }

    fun getTotalExpenseAmountByProjectId(projectId: Long): Double {
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT SUM(${Constants.COLUMN_AMOUNT}) FROM ${Constants.TABLE_EXPENSES} WHERE ${Constants.COLUMN_PROJECT_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(projectId.toString())
        )
        cursor.use {
            return if (it.moveToFirst() && !it.isNull(0)) it.getDouble(0) else 0.0
        }
    }

    fun getTotalExpenseAmount(): Double {
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT SUM(${Constants.COLUMN_AMOUNT}) FROM ${Constants.TABLE_EXPENSES} WHERE ${Constants.COLUMN_IS_DELETED} = 0",
            null
        )
        cursor.use {
            return if (it.moveToFirst() && !it.isNull(0)) it.getDouble(0) else 0.0
        }
    }

    fun getUnsyncedExpenses(): List<Expense> {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_IS_SYNCED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_UPDATED_AT} DESC"
        )
        cursor.use {
            val expenses = mutableListOf<Expense>()
            while (it.moveToNext()) expenses.add(it.toExpense())
            return expenses
        }
    }

    fun getDeletedUnsyncedExpenses(): List<Expense> {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_IS_DELETED} = 1 AND ${Constants.COLUMN_IS_SYNCED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_UPDATED_AT} DESC"
        )
        cursor.use {
            val expenses = mutableListOf<Expense>()
            while (it.moveToNext()) expenses.add(it.toExpense())
            return expenses
        }
    }

    fun getActiveUnsyncedExpenses(): List<Expense> {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_IS_DELETED} = 0 AND ${Constants.COLUMN_IS_SYNCED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_UPDATED_AT} DESC"
        )
        cursor.use {
            val expenses = mutableListOf<Expense>()
            while (it.moveToNext()) expenses.add(it.toExpense())
            return expenses
        }
    }

    fun getUnsyncedExpensesByProjectId(projectId: Long): List<Expense> {
        val cursor = helper.readableDatabase.query(
            Constants.TABLE_EXPENSES,
            null,
            "${Constants.COLUMN_PROJECT_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0 AND ${Constants.COLUMN_IS_SYNCED} = 0",
            arrayOf(projectId.toString()),
            null,
            null,
            "${Constants.COLUMN_UPDATED_AT} DESC"
        )
        cursor.use {
            val expenses = mutableListOf<Expense>()
            while (it.moveToNext()) expenses.add(it.toExpense())
            return expenses
        }
    }

    fun getUnsyncedExpenseCount(): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${Constants.TABLE_EXPENSES} WHERE ${Constants.COLUMN_IS_SYNCED} = 0",
            null
        )
        cursor.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun resetExpensesForProject(projectId: Long): Int {
        val values = ContentValues().apply {
            put(Constants.COLUMN_IS_DELETED, 1)
            put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis())
            put(Constants.COLUMN_IS_SYNCED, 0)
        }
        return helper.writableDatabase.update(
            Constants.TABLE_EXPENSES,
            values,
            "${Constants.COLUMN_PROJECT_ID} = ?",
            arrayOf(projectId.toString())
        )
    }

    fun permanentlyDeleteExpensesForProject(projectId: Long): Int {
        val db = helper.writableDatabase
        return db.delete(
            Constants.TABLE_EXPENSES,
            "${Constants.COLUMN_PROJECT_ID} = ?",
            arrayOf(projectId.toString())
        )
    }

    private fun Cursor.toExpense(): Expense {
        return Expense(
            id = getLong(getColumnIndexOrThrow(Constants.COLUMN_ID)),
            projectId = getLong(getColumnIndexOrThrow(Constants.COLUMN_PROJECT_ID)),
            expenseId = getString(getColumnIndexOrThrow(Constants.COLUMN_EXPENSE_ID)),
            dateOfExpense = getString(getColumnIndexOrThrow(Constants.COLUMN_EXPENSE_DATE)),
            amount = getDouble(getColumnIndexOrThrow(Constants.COLUMN_AMOUNT)),
            currency = getString(getColumnIndexOrThrow(Constants.COLUMN_CURRENCY)),
            expenseType = getString(getColumnIndexOrThrow(Constants.COLUMN_EXPENSE_TYPE)),
            paymentMethod = getString(getColumnIndexOrThrow(Constants.COLUMN_PAYMENT_METHOD)),
            claimant = getString(getColumnIndexOrThrow(Constants.COLUMN_CLAIMANT)),
            paymentStatus = getString(getColumnIndexOrThrow(Constants.COLUMN_PAYMENT_STATUS)),
            description = getStringOrNull(Constants.COLUMN_EXPENSE_DESCRIPTION),
            location = getStringOrNull(Constants.COLUMN_LOCATION),
            address = getStringOrNull(Constants.COLUMN_ADDRESS),
            latitude = getDoubleOrNull(Constants.COLUMN_LATITUDE),
            longitude = getDoubleOrNull(Constants.COLUMN_LONGITUDE),
            createdAt = getLong(getColumnIndexOrThrow(Constants.COLUMN_CREATED_AT)),
            updatedAt = getLong(getColumnIndexOrThrow(Constants.COLUMN_UPDATED_AT)),
            isSynced = getInt(getColumnIndexOrThrow(Constants.COLUMN_IS_SYNCED)) == 1,
            isDeleted = getInt(getColumnIndexOrThrow(Constants.COLUMN_IS_DELETED)) == 1
        )
    }

    private fun Expense.toContentValues(): ContentValues {
        return ContentValues().apply {
            put(Constants.COLUMN_PROJECT_ID, projectId)
            put(Constants.COLUMN_EXPENSE_ID, expenseId)
            put(Constants.COLUMN_EXPENSE_CODE, expenseCode)
            put(Constants.COLUMN_EXPENSE_DATE, dateOfExpense)
            put(Constants.COLUMN_AMOUNT, amount)
            put(Constants.COLUMN_CURRENCY, currency)
            put(Constants.COLUMN_EXPENSE_TYPE, expenseType)
            put(Constants.COLUMN_PAYMENT_METHOD, paymentMethod)
            put(Constants.COLUMN_CLAIMANT, claimant)
            put(Constants.COLUMN_PAYMENT_STATUS, paymentStatus)
            put(Constants.COLUMN_EXPENSE_DESCRIPTION, description)
            put(Constants.COLUMN_LOCATION, location)
            put(Constants.COLUMN_ADDRESS, address)
            put(Constants.COLUMN_LATITUDE, latitude)
            put(Constants.COLUMN_LONGITUDE, longitude)
            put(Constants.COLUMN_CREATED_AT, createdAt)
            put(Constants.COLUMN_UPDATED_AT, updatedAt)
            put(Constants.COLUMN_IS_SYNCED, if (isSynced) 1 else 0)
            put(Constants.COLUMN_IS_DELETED, if (isDeleted) 1 else 0)
        }
    }

    private fun Cursor.getStringOrNull(column: String): String? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getString(index) else null
    }

    private fun Cursor.getDoubleOrNull(column: String): Double? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getDouble(index) else null
    }
}
