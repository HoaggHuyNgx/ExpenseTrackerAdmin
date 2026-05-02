package com.huy.expensetrackerappadmin.ui.project

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ActivityAddEditProjectBinding
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.ValidationUtils
import com.huy.expensetrackerappadmin.util.showToast
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditProjectActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_ID = "extra_project_id"
    }

    private lateinit var binding: ActivityAddEditProjectBinding
    private val viewModel by lazy { com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel(this) }
    private var projectId: Long = 0L
    private var startDate: String = ""
    private var endDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusSpinner()
        projectId = intent.getLongExtra(EXTRA_PROJECT_ID, 0L)
        if (projectId != 0L) {
            title = getString(R.string.project_edit_title)
            loadProject()
            binding.buttonSave.text = getString(R.string.update_project)
        } else {
            title = getString(R.string.project_add_title)
            binding.buttonSave.text = getString(R.string.add_project)
            generateProjectCodeIfNeeded()
        }

        binding.buttonStartDate.setOnClickListener { pickDate(true) }
        binding.buttonEndDate.setOnClickListener { pickDate(false) }
        binding.buttonSave.setOnClickListener { confirmSave() }
    }

    private fun setupStatusSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.project_status_options,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter
        // Keep the first item as the prompt so validation can detect when the user has not chosen a real status yet.
        binding.spinnerStatus.setSelection(0)
    }

    private fun generateProjectCodeIfNeeded() {
        lifecycleScope.launch {
            // The code is generated from the latest stored project so users get a simple
            // PRJ-001, PRJ-002, ... sequence without manually typing codes.
            val latestCode = viewModel.getLatestProjectCode()
            val nextCode = buildNextProjectCode(latestCode)
            binding.editProjectCode.setText(nextCode)
        }
    }

    private fun buildNextProjectCode(latestCode: String?): String {
        val prefix = "PRJ-"
        // If the latest project code already follows PRJ-###, increment the numeric suffix;
        // otherwise fall back to the first code in the sequence.
        val latestNumber = latestCode
            ?.trim()
            ?.removePrefix(prefix)
            ?.toIntOrNull()
            ?: 0
        return String.format(Locale.getDefault(), "%s%03d", prefix, latestNumber + 1)
    }

    private fun pickDate(isStart: Boolean) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            val selected = Calendar.getInstance().apply { set(year, month, day) }
            val formatted = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selected.time)
            if (isStart) {
                startDate = formatted
                binding.buttonStartDate.text = formatted
            } else {
                endDate = formatted
                binding.buttonEndDate.text = formatted
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun confirmSave() {
        clearErrors()
        val project = readProjectFromForm()
        // Validation happens before the confirmation dialog so the user only reviews data that is already valid.
        val error = ValidationUtils.validateProject(this, project)
        if (error != null) {
            showFieldError(error)
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.project_confirm_save_title)
            .setMessage(buildConfirmationMessage(project))
            .setPositiveButton(R.string.yes) { _, _ -> saveProject(project) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun saveProject(project: Project) {
        lifecycleScope.launch {
            // The ViewModel decides whether this is an insert or an update based on the project id,
            // so the Activity can stay focused on UI and validation only.
            when (val result = viewModel.saveProject(project.copy(id = projectId))) {
                is com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel.ActionResult.Success -> {
                    showToast(result.message)
                    finish()
                }
                is com.huy.expensetrackerappadmin.viewmodel.ProjectViewModel.ActionResult.Error -> showToast(result.message)
            }
        }
    }

    private fun loadProject() {
        lifecycleScope.launch {
            // Edit mode reuses the same form, so the previously saved values are loaded back into
            // the controls for review and update.
            val project = viewModel.getProjectById(projectId) ?: return@launch
            binding.editProjectCode.setText(project.projectCode)
            binding.editProjectName.setText(project.projectName)
            binding.editDescription.setText(project.description)
            startDate = project.startDate
            endDate = project.endDate
            binding.buttonStartDate.text = project.startDate
            binding.buttonEndDate.text = project.endDate
            binding.editOwner.setText(project.owner)
            binding.editBudget.setText(project.budget.toString())
            binding.editSpecialRequirements.setText(project.specialRequirements)
            binding.editClientInfo.setText(project.clientInfo)
            val normalizedStatus = normalizeStatus(project.status)
            val statusOptions = resources.getStringArray(R.array.project_status_options)
            val position = statusOptions.indexOf(normalizedStatus)
            binding.spinnerStatus.setSelection(if (position >= 0) position else 0)
        }
    }

    private fun readProjectFromForm(): Project {
        return Project(
            id = projectId,
            projectCode = binding.editProjectCode.text?.toString().orEmpty().trim(),
            projectName = binding.editProjectName.text?.toString().orEmpty().trim(),
            description = binding.editDescription.text?.toString().orEmpty().trim(),
            startDate = startDate,
            endDate = endDate,
            owner = binding.editOwner.text?.toString().orEmpty().trim(),
            status = binding.spinnerStatus.selectedItem?.toString().orEmpty(),
            budget = binding.editBudget.text?.toString().orEmpty().toDoubleOrNull() ?: 0.0,
            specialRequirements = binding.editSpecialRequirements.text?.toString()?.trim().orEmpty().ifBlank { null },
            clientInfo = binding.editClientInfo.text?.toString()?.trim().orEmpty().ifBlank { null }
        )
    }

    private fun clearErrors() {
        binding.editProjectCode.error = null
        binding.editProjectName.error = null
        binding.editDescription.error = null
        binding.editOwner.error = null
        binding.editBudget.error = null
    }

    private fun showFieldError(message: String) {
        when (message) {
            getString(R.string.project_code_required) -> binding.editProjectCode.error = message
            getString(R.string.project_name_required) -> binding.editProjectName.error = message
            getString(R.string.project_description_required) -> binding.editDescription.error = message
            getString(R.string.project_start_date_required) -> showToast(message)
            getString(R.string.project_end_date_required) -> showToast(message)
            getString(R.string.project_owner_required) -> binding.editOwner.error = message
            getString(R.string.project_status_required) -> showToast(message)
            getString(R.string.project_budget_required) -> binding.editBudget.error = message
            getString(R.string.project_budget_invalid) -> binding.editBudget.error = message
            getString(R.string.project_end_before_start) -> showToast(message)
            else -> showToast(message)
        }
    }

    private fun buildConfirmationMessage(project: Project): String {
        return buildString {
            appendLine(getString(R.string.project_confirm_code_format, project.projectCode))
            appendLine(getString(R.string.project_confirm_name_format, project.projectName))
            appendLine(getString(R.string.project_confirm_description_format, project.description))
            appendLine(getString(R.string.project_confirm_start_format, project.startDate))
            appendLine(getString(R.string.project_confirm_end_format, project.endDate))
            appendLine(getString(R.string.project_confirm_owner_format, project.owner))
            appendLine(getString(R.string.project_confirm_status_format, normalizeStatus(project.status)))
            appendLine(getString(R.string.project_confirm_budget_format, project.budget.toString()))
            project.specialRequirements?.takeIf { it.isNotBlank() }?.let {
                appendLine(getString(R.string.project_confirm_special_format, it))
            }
            project.clientInfo?.takeIf { it.isNotBlank() }?.let {
                appendLine(getString(R.string.project_confirm_client_format, it))
            }
        }.trim()
    }

    private fun normalizeStatus(status: String): String {
        return when (status.trim()) {
            "Planned" -> getString(R.string.project_status_planned_legacy)
            else -> status
        }
    }
}
