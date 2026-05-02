package com.huy.expensetrackerappadmin.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.data.repository.ExpenseRepository
import com.huy.expensetrackerappadmin.data.repository.ProjectRepository
import com.huy.expensetrackerappadmin.databinding.FragmentHomeBinding
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.ui.project.AddEditProjectActivity
import com.huy.expensetrackerappadmin.ui.project.ProjectDetailActivity
import com.huy.expensetrackerappadmin.util.gone
import com.huy.expensetrackerappadmin.util.visible
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var recentProjectsAdapter: RecentProjectAdapter
    private val projectRepository by lazy { ProjectRepository(requireContext()) }
    private val expenseRepository by lazy { ExpenseRepository(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recentProjectsAdapter = RecentProjectAdapter { openProjectDetail(it.id) }
        binding.recyclerRecentProjects.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerRecentProjects.adapter = recentProjectsAdapter
        binding.buttonAddProjectShortcut.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditProjectActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
        loadRecentProjects()
    }

    private fun loadDashboardData() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Dashboard totals are loaded off the main thread so the HOME screen stays responsive.
            val projects = projectRepository.getAllProjects()
            val totalExpenses = expenseRepository.getTotalExpenseAmount()
            binding.textTotalProjects.text = projects.size.toString()
            binding.textActiveProjects.text = projects.count { it.status.equals("Active", ignoreCase = true) }.toString()
            binding.textTotalExpenses.text = getString(R.string.expense_amount_currency_format, totalExpenses.toString(), getString(R.string.expense_currency_usd))
            binding.textUnsyncedRecords.text = projects.count { !it.isSynced }.toString()
        }
    }

    private fun loadRecentProjects() {
        viewLifecycleOwner.lifecycleScope.launch {
            val recentProjects = projectRepository.getRecentProjects(5)
            renderRecentProjects(recentProjects)
        }
    }

    private fun renderRecentProjects(items: List<Project>) {
        recentProjectsAdapter.submitList(items)
        if (items.isEmpty()) {
            binding.layoutRecentEmpty.visible()
            binding.recyclerRecentProjects.gone()
            binding.textRecentEmptyMessage.text = getString(R.string.recent_projects_empty_message)
        } else {
            binding.layoutRecentEmpty.gone()
            binding.recyclerRecentProjects.visible()
        }
    }

    private fun openProjectDetail(projectId: Long) {
        startActivity(
            Intent(requireContext(), ProjectDetailActivity::class.java)
                .putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, projectId)
        )
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
