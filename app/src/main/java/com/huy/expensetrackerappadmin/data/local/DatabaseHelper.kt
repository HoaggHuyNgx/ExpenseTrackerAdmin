package com.huy.expensetrackerappadmin.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.huy.expensetrackerappadmin.util.Constants

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    Constants.DATABASE_NAME,
    null,
    Constants.DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
                CREATE TABLE ${Constants.TABLE_PROJECTS} (
                    ${Constants.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                    ${Constants.COLUMN_PROJECT_CODE} TEXT NOT NULL,
                    ${Constants.COLUMN_PROJECT_NAME} TEXT NOT NULL,
                    ${Constants.COLUMN_DESCRIPTION} TEXT NOT NULL,
                    ${Constants.COLUMN_START_DATE} TEXT NOT NULL,
                    ${Constants.COLUMN_END_DATE} TEXT NOT NULL,
                    ${Constants.COLUMN_OWNER} TEXT NOT NULL,
                    ${Constants.COLUMN_STATUS} TEXT NOT NULL,
                    ${Constants.COLUMN_BUDGET} REAL NOT NULL,
                    ${Constants.COLUMN_SPECIAL_REQUIREMENTS} TEXT,
                    ${Constants.COLUMN_CLIENT_INFO} TEXT,
                    ${Constants.COLUMN_CREATED_AT} INTEGER NOT NULL,
                    ${Constants.COLUMN_UPDATED_AT} INTEGER NOT NULL,
                    ${Constants.COLUMN_IS_SYNCED} INTEGER NOT NULL DEFAULT 0,
                    ${Constants.COLUMN_IS_DELETED} INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent()
        )

        // Sync flags are stored now so future Firebase/cloud sync can track local changes,
        // prevent duplicate uploads, and soft-delete records without losing history.
        db.execSQL(
            """
                CREATE TABLE ${Constants.TABLE_EXPENSES} (
                    ${Constants.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                    ${Constants.COLUMN_PROJECT_ID} INTEGER NOT NULL,
                    ${Constants.COLUMN_EXPENSE_ID} TEXT NOT NULL,
                    ${Constants.COLUMN_EXPENSE_CODE} TEXT NOT NULL,
                    ${Constants.COLUMN_EXPENSE_DATE} TEXT NOT NULL,
                    ${Constants.COLUMN_AMOUNT} REAL NOT NULL,
                    ${Constants.COLUMN_CURRENCY} TEXT NOT NULL,
                    ${Constants.COLUMN_EXPENSE_TYPE} TEXT NOT NULL,
                    ${Constants.COLUMN_PAYMENT_METHOD} TEXT NOT NULL,
                    ${Constants.COLUMN_CLAIMANT} TEXT NOT NULL,
                    ${Constants.COLUMN_PAYMENT_STATUS} TEXT NOT NULL,
                    ${Constants.COLUMN_EXPENSE_DESCRIPTION} TEXT,
                    ${Constants.COLUMN_LOCATION} TEXT,
                    ${Constants.COLUMN_ADDRESS} TEXT,
                    ${Constants.COLUMN_LATITUDE} REAL,
                    ${Constants.COLUMN_LONGITUDE} REAL,
                    ${Constants.COLUMN_FIREBASE_KEY} TEXT,
                    ${Constants.COLUMN_CREATED_AT} INTEGER NOT NULL,
                    ${Constants.COLUMN_UPDATED_AT} INTEGER NOT NULL,
                    ${Constants.COLUMN_IS_SYNCED} INTEGER NOT NULL DEFAULT 0,
                    ${Constants.COLUMN_IS_DELETED} INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 4) {
            ensureProjectSyncColumns(db)
            ensureExpenseColumns(db)
        }
        if (oldVersion < 3) {
            ensureExpenseColumns(db)
        }
        if (oldVersion < 2) {
            ensureProjectSyncColumns(db)
        }
    }

    private fun ensureExpenseColumns(db: SQLiteDatabase) {
        addColumnIfMissing(db, Constants.TABLE_EXPENSES, Constants.COLUMN_EXPENSE_ID, "TEXT")
        addColumnIfMissing(db, Constants.TABLE_EXPENSES, Constants.COLUMN_FIREBASE_KEY, "TEXT")
        addColumnIfMissing(db, Constants.TABLE_EXPENSES, Constants.COLUMN_ADDRESS, "TEXT")
    }

    private fun ensureProjectSyncColumns(db: SQLiteDatabase) {
        addColumnIfMissing(db, Constants.TABLE_PROJECTS, Constants.COLUMN_IS_SYNCED, "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, Constants.TABLE_PROJECTS, Constants.COLUMN_IS_DELETED, "INTEGER NOT NULL DEFAULT 0")
    }

    private fun addColumnIfMissing(db: SQLiteDatabase, table: String, column: String, definition: String) {
        if (!columnExists(db, table, column)) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
        }
    }

    private fun columnExists(db: SQLiteDatabase, table: String, column: String): Boolean {
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                if (name == column) return true
            }
        }
        return false
    }
}
