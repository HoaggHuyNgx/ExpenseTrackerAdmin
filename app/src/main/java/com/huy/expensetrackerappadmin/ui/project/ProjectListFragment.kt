package com.huy.expensetrackerappadmin.ui.project

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.FragmentProjectListBinding
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.gone
import com.huy.expensetrackerappadmin.util.showToast
import com.huy.expensetrackerappadmin.util.visible
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProjectListFragment : Fragment() {

    private var _binding: FragmentProjectListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProjectAdapter
    private val viewModel by lazy { ProjectListViewModel(requireContext()) }
    private var activeQuery: String? = null
    private var activeStatus: String? = null
    private var hasActiveFilters: Boolean = false
    private var searchJob: Job? = null
    private var searchWatcher: TextWatcher? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = ProjectAdapter(emptyList(), { openDetail(it.id) }, { openEdit(it.id) }, { confirmDelete(it.id) })
        binding.recyclerProjects.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerProjects.adapter = adapter
        binding.buttonAddProject.setOnClickListener { openAdd() }
        binding.buttonResetProjects.setOnClickListener { confirmReset() }
        binding.buttonSearch.setOnClickListener { applyFiltersFromUi() }
        binding.buttonClearFilters.setOnClickListener { clearFilters() }
        setupRealTimeSearch()
    }

    override fun onResume() {
        super.onResume()
        if (hasActiveFilters) {
            loadFilteredProjects()
        } else {
            loadAllProjects()
        }
    }

    private fun setupRealTimeSearch() {
        searchWatcher?.let { binding.editSearch.removeTextChangedListener(it) }
        searchWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    // A short delay keeps the list responsive while avoiding a database query on every keystroke.
                    delay(250)
                    activeQuery = s?.toString()?.trim().orEmpty().takeIf { it.isNotBlank() }
                    syncFilterStateFromUi()
                    loadFilteredProjects()
                }
            }
        }
        binding.editSearch.addTextChangedListener(searchWatcher)
    }

    private fun syncFilterStateFromUi() {
        activeStatus = binding.spinnerStatusFilter.selectedItem?.toString()?.takeIf { it.isNotBlank() }
        hasActiveFilters = !activeQuery.isNullOrBlank() || !activeStatus.isNullOrBlank() && activeStatus != getString(R.string.all_statuses)
    }

    private fun applyFiltersFromUi() {
        activeQuery = binding.editSearch.text?.toString()?.trim().orEmpty().takeIf { it.isNotBlank() }
        syncFilterStateFromUi()
        loadFilteredProjects()
    }

    private fun clearFilters() {
        searchJob?.cancel()
        binding.editSearch.setText("")
        binding.spinnerStatusFilter.setSelection(0)
        activeQuery = null
        activeStatus = null
        hasActiveFilters = false
        loadAllProjects()
    }

    private fun loadAllProjects() {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = viewModel.getAllProjects()
            renderProjects(items, isFiltered = false)
        }
    }

    private fun loadFilteredProjects() {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = if (hasActiveFilters) {
                viewModel.filterProjects(
                    query = activeQuery,
                    status = activeStatus,
                    owner = null,
                    startDate = null,
                    endDate = null
                )
            } else {
                viewModel.getAllProjects()
            }
            renderProjects(items, isFiltered = hasActiveFilters)
        }
    }

    private fun renderProjects(items: List<Project>, isFiltered: Boolean) {
        adapter.submitList(items)
        if (items.isEmpty()) {
            binding.layoutEmpty.visible()
            binding.recyclerProjects.gone()
            binding.textEmptyTitle.text = if (isFiltered) getString(R.string.no_search_results) else getString(R.string.projects_empty_title)
            binding.textEmptyMessage.text = if (isFiltered) getString(R.string.no_search_results) else getString(R.string.projects_empty_message)
        } else {
            binding.layoutEmpty.gone()
            binding.recyclerProjects.visible()
        }
    }

    private fun openAdd() {
        startActivity(Intent(requireContext(), AddEditProjectActivity::class.java))
    }

    private fun openEdit(id: Long) {
        startActivity(Intent(requireContext(), AddEditProjectActivity::class.java).putExtra(AddEditProjectActivity.EXTRA_PROJECT_ID, id))
    }

    private fun openDetail(id: Long) {
        startActivity(Intent(requireContext(), ProjectDetailActivity::class.java).putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, id))
    }

    private fun confirmDelete(id: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_project)
            .setMessage(R.string.confirm_delete_project)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.deleteProject(id)
                    if (hasActiveFilters) loadFilteredProjects() else loadAllProjects()
                    requireContext().showToast(getString(R.string.project_deleted))
                }
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.reset_projects)
            .setMessage(R.string.confirm_reset_projects)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.resetProjects()
                    activeQuery = null
                    activeStatus = null
                    hasActiveFilters = false
                    searchJob?.cancel()
                    binding.editSearch.setText("")
                    binding.spinnerStatusFilter.setSelection(0)
                    loadAllProjects()
                }
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        searchWatcher?.let { binding.editSearch.removeTextChangedListener(it) }
        searchWatcher = null
        _binding = null
        super.onDestroyView()
    }
}
