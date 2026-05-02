package com.huy.expensetrackerappadmin.data.repository

import android.content.Context
import com.huy.expensetrackerappadmin.data.local.ExpenseDao
import com.huy.expensetrackerappadmin.model.Expense
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExpenseRepository(context: Context) {

    private val expenseDao = ExpenseDao(context.applicationContext)

    // Coroutines keep expense database work off the main thread so scrolling, typing,
    // and dialogs remain smooth while SQLite reads and writes execute in the background.
    suspend fun addExpense(expense: Expense): Long = withContext(Dispatchers.IO) {
        expenseDao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense): Int = withContext(Dispatchers.IO) {
        expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpense(expenseId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.softDeleteExpense(expenseId)
    }

    suspend fun getExpenseById(expenseId: Long): Expense? = withContext(Dispatchers.IO) {
        expenseDao.getExpenseById(expenseId)
    }

    suspend fun getExpensesByProjectId(projectId: Long): List<Expense> = withContext(Dispatchers.IO) {
        expenseDao.getExpensesByProjectId(projectId)
    }

    suspend fun getExpenseCountByProjectId(projectId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.getExpenseCountByProjectId(projectId)
    }

    suspend fun getTotalExpenseAmountByProjectId(projectId: Long): Double = withContext(Dispatchers.IO) {
        expenseDao.getTotalExpenseAmountByProjectId(projectId)
    }

    suspend fun getTotalExpenseAmount(): Double = withContext(Dispatchers.IO) {
        expenseDao.getTotalExpenseAmount()
    }

    suspend fun getUnsyncedExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        expenseDao.getUnsyncedExpenses()
    }

    suspend fun getDeletedUnsyncedExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        expenseDao.getDeletedUnsyncedExpenses()
    }

    suspend fun getActiveUnsyncedExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        expenseDao.getActiveUnsyncedExpenses()
    }

    suspend fun getUnsyncedExpensesByProjectId(projectId: Long): List<Expense> = withContext(Dispatchers.IO) {
        expenseDao.getUnsyncedExpensesByProjectId(projectId)
    }

    suspend fun getUnsyncedExpenseCount(): Int = withContext(Dispatchers.IO) {
        expenseDao.getUnsyncedExpenseCount()
    }

    suspend fun markExpenseSynced(expenseId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.markExpenseSynced(expenseId)
    }

    suspend fun resetExpensesForProject(projectId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.resetExpensesForProject(projectId)
    }

    suspend fun permanentlyDeleteExpense(expenseId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.permanentlyDeleteExpense(expenseId)
    }

    suspend fun permanentlyDeleteExpensesForProject(projectId: Long): Int = withContext(Dispatchers.IO) {
        expenseDao.permanentlyDeleteExpensesForProject(projectId)
    }
}
