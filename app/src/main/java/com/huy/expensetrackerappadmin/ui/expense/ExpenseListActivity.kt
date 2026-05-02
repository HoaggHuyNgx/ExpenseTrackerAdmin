package com.huy.expensetrackerappadmin.ui.expense

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ActivityExpenseListBinding
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.util.gone
import com.huy.expensetrackerappadmin.util.showToast
import com.huy.expensetrackerappadmin.util.toCurrencyString
import com.huy.expensetrackerappadmin.util.visible
import kotlinx.coroutines.launch

class ExpenseListActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_ID = com.huy.expensetrackerappadmin.util.Constants.EXTRA_PROJECT_ID
        const val EXTRA_PROJECT_NAME = "extra_project_name"
    }

    private lateinit var binding: ActivityExpenseListBinding
    private val viewModel by lazy { com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel(this) }
    private lateinit var adapter: ExpenseAdapter
    private var projectId: Long = 0L
    private var projectName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpenseListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        projectId = intent.getLongExtra(EXTRA_PROJECT_ID, 0L)
        projectName = intent.getStringExtra(EXTRA_PROJECT_NAME).orEmpty()
        binding.textProjectHeader.text = projectName
        setupRecyclerView()
        binding.buttonAddExpense.setOnClickListener {
            openAddExpense()
        }
        binding.buttonResetExpenses.setOnClickListener {
            confirmReset()
        }
    }

    override fun onResume() {
        super.onResume()
        loadExpenses()
    }

    private fun setupRecyclerView() {
        adapter = ExpenseAdapter(
            emptyList(),
            onItemClick = { openEdit(it) },
            onEditClick = { openEdit(it) },
            onDeleteClick = { confirmDelete(it) }
        )
        binding.recyclerExpenses.layoutManager = LinearLayoutManager(this)
        binding.recyclerExpenses.adapter = adapter
    }

    private fun openAddExpense() {
        startActivity(
            Intent(this, AddEditExpenseActivity::class.java)
                .putExtra(com.huy.expensetrackerappadmin.util.Constants.EXTRA_PROJECT_ID, projectId)
                .putExtra(com.huy.expensetrackerappadmin.util.Constants.EXTRA_IS_EDIT_MODE, false)
        )
    }

    private fun loadExpenses() {
        lifecycleScope.launch {
            val expenses = viewModel.getExpensesByProjectId(projectId)
            adapter.submitList(expenses)
            val total = viewModel.getTotalExpenseAmountByProjectId(projectId)
            binding.textProjectHeader.text = if (projectName.isBlank()) {
                getString(R.string.expense_project_unavailable)
            } else {
                getString(R.string.expense_project_format, projectName)
            }
            binding.textTotalExpenses.text = getString(R.string.expense_total_format, total.toCurrencyString())
            if (expenses.isEmpty()) {
                binding.layoutEmpty.visible()
                binding.recyclerExpenses.gone()
            } else {
                binding.layoutEmpty.gone()
                binding.recyclerExpenses.visible()
            }
        }
    }

    private fun openEdit(expense: Expense) {
        startActivity(
            Intent(this, AddEditExpenseActivity::class.java)
                .putExtra(com.huy.expensetrackerappadmin.util.Constants.EXTRA_PROJECT_ID, projectId)
                .putExtra(com.huy.expensetrackerappadmin.util.Constants.EXTRA_EXPENSE_ID, expense.id)
                .putExtra(com.huy.expensetrackerappadmin.util.Constants.EXTRA_IS_EDIT_MODE, true)
        )
    }

    private fun confirmDelete(expense: Expense) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_expense_title)
            .setMessage(R.string.delete_expense_message)
            .setPositiveButton(R.string.delete) { _, _ -> deleteExpense(expense.id) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun deleteExpense(expenseId: Long) {
        lifecycleScope.launch {
            when (val result = viewModel.deleteExpense(expenseId)) {
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Success -> {
                    showToast(result.message)
                    loadExpenses()
                }
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Error -> showToast(result.message)
            }
        }
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle(R.string.reset_expenses)
            .setMessage(R.string.confirm_reset_expenses)
            .setPositiveButton(R.string.yes) { _, _ -> resetExpenses() }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun resetExpenses() {
        lifecycleScope.launch {
            when (val result = viewModel.resetExpensesForProject(projectId)) {
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Success -> {
                    showToast(result.message)
                    loadExpenses()
                }
                is com.huy.expensetrackerappadmin.viewmodel.ExpenseViewModel.ActionResult.Error -> showToast(result.message)
            }
        }
    }
}
