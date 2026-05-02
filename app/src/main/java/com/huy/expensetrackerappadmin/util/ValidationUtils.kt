package com.huy.expensetrackerappadmin.util

import android.content.Context
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.model.Project
import java.time.LocalDate
import java.time.format.DateTimeParseException

object ValidationUtils {

    fun validateProject(context: Context, project: Project): String? {
        if (project.projectCode.isBlank()) return context.getString(R.string.project_code_required)
        if (project.projectName.isBlank()) return context.getString(R.string.project_name_required)
        if (project.description.isBlank()) return context.getString(R.string.project_description_required)
        if (project.startDate.isBlank()) return context.getString(R.string.project_start_date_required)
        if (project.endDate.isBlank()) return context.getString(R.string.project_end_date_required)
        if (project.owner.isBlank()) return context.getString(R.string.project_owner_required)
        if (project.status.isBlank() || project.status == context.getString(R.string.project_status_prompt)) return context.getString(R.string.project_status_required)
        if (project.budget <= 0.0) return context.getString(R.string.project_budget_invalid)

        val start = parseDateOrNull(project.startDate)
        val end = parseDateOrNull(project.endDate)
        if (start != null && end != null && end.isBefore(start)) return context.getString(R.string.project_end_before_start)
        return null
    }

    fun validateExpense(context: Context, expense: Expense): String? {
        if (expense.expenseId.isBlank()) return context.getString(R.string.expense_id_invalid)
        if (expense.dateOfExpense.isBlank()) return context.getString(R.string.expense_date_invalid)
        if (expense.amount <= 0.0) return context.getString(R.string.expense_amount_invalid)
        if (expense.currency.isBlank() || expense.currency == context.getString(R.string.expense_currency_prompt)) return context.getString(R.string.expense_currency_invalid)
        if (expense.typeOfExpense.isBlank() || expense.typeOfExpense == context.getString(R.string.expense_type_prompt)) return context.getString(R.string.expense_type_invalid)
        if (expense.paymentMethod.isBlank() || expense.paymentMethod == context.getString(R.string.payment_method_prompt)) return context.getString(R.string.payment_method_invalid)
        if (expense.claimant.isBlank()) return context.getString(R.string.claimant_invalid)
        if (expense.paymentStatus.isBlank() || expense.paymentStatus == context.getString(R.string.payment_status_prompt)) return context.getString(R.string.payment_status_invalid)
        return null
    }

    private fun parseDateOrNull(value: String): LocalDate? {
        return try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            null
        }
    }
}
