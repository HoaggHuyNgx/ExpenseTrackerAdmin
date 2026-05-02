package com.huy.expensetrackerappadmin.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.huy.expensetrackerappadmin.data.repository.ExpenseRepository
import com.huy.expensetrackerappadmin.data.repository.ProjectRepository
import com.huy.expensetrackerappadmin.data.repository.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SyncViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext
    private val syncRepository = SyncRepository(appContext)
    private val projectRepository = ProjectRepository(appContext)
    private val expenseRepository = ExpenseRepository(appContext)

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    init {
        refreshCounts()
    }

    fun refreshCounts() {
        viewModelScope.launch {
            // Counts are loaded on Dispatchers.IO so the Sync tab can update without blocking
            // the main thread while SQLite is queried.
            val projectCount = withContext(Dispatchers.IO) { projectRepository.getUnsyncedProjectCount() }
            val expenseCount = withContext(Dispatchers.IO) { expenseRepository.getUnsyncedExpenseCount() }
            val pendingDeletes = withContext(Dispatchers.IO) {
                projectRepository.getDeletedUnsyncedProjects().size + expenseRepository.getDeletedUnsyncedExpenses().size
            }
            _uiState.value = _uiState.value.copy(
                unsyncedProjects = projectCount,
                unsyncedExpenses = expenseCount,
                pendingDeletes = pendingDeletes
            )
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, statusMessage = "")
            val result = syncRepository.syncAllLocalChanges()
            val newState = when (result) {
                is SyncResult.Success -> {
                    val message = buildSuccessMessage(result)
                    _uiState.value.copy(
                        isLoading = false,
                        statusMessage = message,
                        lastSyncTime = formatNow(),
                        unsyncedProjects = 0,
                        unsyncedExpenses = 0,
                        pendingDeletes = 0
                    )
                }
                SyncResult.NoNetwork -> _uiState.value.copy(
                    isLoading = false,
                    statusMessage = "No internet connection. Please connect and try again."
                )
                SyncResult.NoPendingData -> _uiState.value.copy(
                    isLoading = false,
                    statusMessage = "All local data is already synced."
                )
                is SyncResult.Error -> _uiState.value.copy(
                    isLoading = false,
                    statusMessage = result.message
                )
            }
            _uiState.value = newState
            refreshCounts()
        }
    }

    private fun buildSuccessMessage(result: SyncResult.Success): String {
        return "Sync completed: ${result.uploadedProjectCount} projects uploaded, ${result.uploadedExpenseCount} expenses uploaded, ${result.deletedProjectCount} projects deleted, ${result.deletedExpenseCount} expenses deleted."
    }

    private fun formatNow(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }

    data class SyncUiState(
        val unsyncedProjects: Int = 0,
        val unsyncedExpenses: Int = 0,
        val pendingDeletes: Int = 0,
        val lastSyncTime: String = "",
        val statusMessage: String = "",
        val isLoading: Boolean = false
    )

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SyncViewModel(context) as T
        }
    }
}
