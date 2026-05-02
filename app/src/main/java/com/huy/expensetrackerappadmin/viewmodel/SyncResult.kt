package com.huy.expensetrackerappadmin.viewmodel

sealed class SyncResult {
    data class Success(
        val uploadedProjectCount: Int = 0,
        val uploadedExpenseCount: Int = 0,
        val deletedProjectCount: Int = 0,
        val deletedExpenseCount: Int = 0
    ) : SyncResult()
    data object NoNetwork : SyncResult()
    data object NoPendingData : SyncResult()
    data class Error(val message: String) : SyncResult()
}
