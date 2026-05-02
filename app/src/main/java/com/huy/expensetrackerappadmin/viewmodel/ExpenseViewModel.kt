package com.huy.expensetrackerappadmin.viewmodel

import android.content.Context
import com.huy.expensetrackerappadmin.data.repository.ExpenseRepository
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.util.ValidationUtils

class ExpenseViewModel(context: Context) {

    private val appContext = context.applicationContext
    private val repository = ExpenseRepository(appContext)

    sealed class ActionResult {
        data class Success(val message: String) : ActionResult()
        data class Error(val message: String) : ActionResult()
    }

    suspend fun addExpense(expense: Expense): ActionResult {
        ValidationUtils.validateExpense(appContext, expense)?.let { return ActionResult.Error(it) }
        val id = repository.addExpense(expense)
        return if (id > 0) ActionResult.Success("Expense saved successfully") else ActionResult.Error("Failed to save expense")
    }

    suspend fun updateExpense(expense: Expense): ActionResult {
        ValidationUtils.validateExpense(appContext, expense)?.let { return ActionResult.Error(it) }
        val rows = repository.updateExpense(expense)
        return if (rows > 0) ActionResult.Success("Expense updated successfully") else ActionResult.Error("Failed to update expense")
    }

    suspend fun deleteExpense(expenseId: Long): ActionResult {
        val rows = repository.deleteExpense(expenseId)
        return if (rows > 0) ActionResult.Success("Expense deleted") else ActionResult.Error("Failed to delete expense")
    }

    suspend fun getExpenseById(expenseId: Long): Expense? = repository.getExpenseById(expenseId)
    suspend fun getExpensesByProjectId(projectId: Long) = repository.getExpensesByProjectId(projectId)
    suspend fun getTotalExpenseAmountByProjectId(projectId: Long) = repository.getTotalExpenseAmountByProjectId(projectId)
    suspend fun getExpenseCountByProjectId(projectId: Long) = repository.getExpenseCountByProjectId(projectId)
    suspend fun getUnsyncedExpenses() = repository.getUnsyncedExpenses()
    suspend fun getUnsyncedExpenseCount() = repository.getUnsyncedExpenseCount()
    suspend fun markExpenseSynced(expenseId: Long) = repository.markExpenseSynced(expenseId)
    suspend fun resetExpensesForProject(projectId: Long): ActionResult {
        val rows = repository.resetExpensesForProject(projectId)
        return if (rows >= 0) ActionResult.Success("Expenses reset") else ActionResult.Error("Failed to reset expenses")
    }
}
