package com.huy.expensetrackerappadmin.ui.sync

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.huy.expensetrackerappadmin.databinding.FragmentSyncBinding
import com.huy.expensetrackerappadmin.viewmodel.SyncViewModel
import kotlinx.coroutines.launch

class SyncFragment : Fragment() {

    private var _binding: FragmentSyncBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: SyncViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSyncBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this, SyncViewModel.Factory(requireContext()))[SyncViewModel::class.java]
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonSync.setOnClickListener { viewModel.syncNow() }
        observeState()
        viewModel.refreshCounts()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.textUnsyncedProjects.text = getString(com.huy.expensetrackerappadmin.R.string.sync_pending_projects_format, state.unsyncedProjects)
                binding.textUnsyncedExpenses.text = getString(com.huy.expensetrackerappadmin.R.string.sync_pending_expenses_format, state.unsyncedExpenses)
                binding.textPendingDeletes.text = getString(com.huy.expensetrackerappadmin.R.string.sync_pending_deletes_format, state.pendingDeletes)
                binding.textLastSyncTime.text = if (state.lastSyncTime.isBlank()) {
                    getString(com.huy.expensetrackerappadmin.R.string.last_sync_time)
                } else {
                    getString(com.huy.expensetrackerappadmin.R.string.sync_last_time_format, state.lastSyncTime)
                }
                binding.textSyncState.text = if (state.statusMessage.isBlank()) {
                    getString(com.huy.expensetrackerappadmin.R.string.sync_ready)
                } else {
                    state.statusMessage
                }
                binding.buttonSync.isEnabled = !state.isLoading
                binding.buttonSync.text = if (state.isLoading) {
                    getString(com.huy.expensetrackerappadmin.R.string.sync_loading)
                } else {
                    getString(com.huy.expensetrackerappadmin.R.string.sync_button)
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
