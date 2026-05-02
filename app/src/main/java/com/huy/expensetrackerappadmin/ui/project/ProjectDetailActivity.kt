package com.huy.expensetrackerappadmin.ui.project

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ActivityProjectDetailBinding
import com.huy.expensetrackerappadmin.ui.expense.ExpenseListActivity
import com.huy.expensetrackerappadmin.util.gone
import com.huy.expensetrackerappadmin.util.showToast
import com.huy.expensetrackerappadmin.util.toCurrencyString
import com.huy.expensetrackerappadmin.util.visible
import kotlinx.coroutines.launch

class ProjectDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_ID = com.huy.expensetrackerappadmin.util.Constants.EXTRA_PROJECT_ID
    }

    private lateinit var binding: ActivityProjectDetailBinding
    private val viewModel by lazy { com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel(this) }
    private var projectId: Long = 0L
    private var projectName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupToolbar()

        projectId = intent.getLongExtra(EXTRA_PROJECT_ID, 0L)
        binding.buttonEdit.setOnClickListener { openEdit() }
        binding.buttonDelete.setOnClickListener { confirmDelete() }
        binding.buttonAddExpense.setOnClickListener { openExpenses() }
        loadProject()
    }

    private fun loadProject() {
        lifecycleScope.launch {
            val project = viewModel.getProjectById(projectId) ?: return@launch
            projectName = project.projectName
            binding.textProjectHeadline.text = project.projectName
            binding.textProjectSubhead.text = getString(R.string.project_detail_code_format, project.projectCode)
            val syncLabel = when {
                project.isDeleted -> getString(R.string.project_sync_state_pending_delete)
                project.isSynced -> getString(R.string.project_sync_state_synced)
                else -> getString(R.string.project_sync_state_pending)
            }
            binding.textSyncStatus.text = syncLabel
            binding.textSyncStatus.background = ContextCompat.getDrawable(
                this@ProjectDetailActivity,
                when {
                    project.isDeleted -> R.drawable.chip_status_delete
                    project.isSynced -> R.drawable.chip_status_synced
                    else -> R.drawable.chip_status_pending
                }
            )
            binding.textSyncStatus.contentDescription = when {
                project.isDeleted -> getString(R.string.project_sync_state_pending_delete_desc)
                project.isSynced -> getString(R.string.project_sync_state_synced_desc)
                else -> getString(R.string.project_sync_state_pending_desc)
            }

            setDetailRow(binding.detailRowCode, R.id.textRowLabelCode, R.id.textRowValueCode, getString(R.string.project_detail_code_label), project.projectCode)
            setDetailRow(binding.detailRowName, R.id.textRowLabelName, R.id.textRowValueName, getString(R.string.project_detail_name_label), project.projectName)
            setDetailRow(binding.detailRowDescription, R.id.textRowLabelDescription, R.id.textRowValueDescription, getString(R.string.project_detail_description_label), project.description)
            setDetailRow(binding.detailRowStartDate, R.id.textRowLabelStartDate, R.id.textRowValueStartDate, getString(R.string.project_detail_start_label), project.startDate)
            setDetailRow(binding.detailRowEndDate, R.id.textRowLabelEndDate, R.id.textRowValueEndDate, getString(R.string.project_detail_end_label), project.endDate)
            setDetailRow(binding.detailRowOwner, R.id.textRowLabelOwner, R.id.textRowValueOwner, getString(R.string.project_detail_owner_label), project.owner)
            setDetailRow(binding.detailRowStatus, R.id.textRowLabelStatus, R.id.textRowValueStatus, getString(R.string.project_detail_status_label), normalizeStatus(project.status))
            setDetailRow(binding.detailRowBudget, R.id.textRowLabelBudget, R.id.textRowValueBudget, getString(R.string.project_detail_budget_label), project.budget.toCurrencyString())

            val hasSpecial = !project.specialRequirements.isNullOrBlank()
            val hasClient = !project.clientInfo.isNullOrBlank()
            if (hasSpecial || hasClient) {
                binding.cardExtraDetails.visible()
                binding.textRowLabelSpecialRequirements.text = getString(R.string.project_detail_special_label)
                binding.textRowValueSpecialRequirements.text = project.specialRequirements.orEmpty().ifBlank { getString(R.string.project_detail_not_provided) }
                binding.textRowLabelClientInfo.text = getString(R.string.project_detail_client_label)
                binding.textRowValueClientInfo.text = project.clientInfo.orEmpty().ifBlank { getString(R.string.project_detail_not_provided) }
            } else {
                binding.cardExtraDetails.gone()
            }
        }
    }

    private fun openEdit() {
        startActivity(Intent(this, AddEditProjectActivity::class.java).putExtra(AddEditProjectActivity.EXTRA_PROJECT_ID, projectId))
    }

    private fun openExpenses() {
        startActivity(
            Intent(this, ExpenseListActivity::class.java)
                .putExtra(ExpenseListActivity.EXTRA_PROJECT_ID, projectId)
                .putExtra(ExpenseListActivity.EXTRA_PROJECT_NAME, projectName)
        )
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.project_delete_title)
            .setMessage(R.string.project_delete_message)
            .setPositiveButton(R.string.delete) { _, _ -> deleteProject() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun deleteProject() {
        lifecycleScope.launch {
            when (val result = viewModel.deleteProject(projectId)) {
                is com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel.ActionResult.Success -> {
                    showToast(result.message)
                    finish()
                }
                is com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel.ActionResult.Error -> showToast(result.message)
            }
        }
    }

    private fun setDetailRow(rowView: android.view.View, labelViewId: Int, valueViewId: Int, label: String, value: String) {
        rowView.findViewById<android.widget.TextView>(labelViewId).text = label
        rowView.findViewById<android.widget.TextView>(valueViewId).text = value
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun normalizeStatus(status: String): String {
        return when (status.trim()) {
            "Planned" -> getString(R.string.project_status_planned_legacy)
            else -> status
        }
    }
}
