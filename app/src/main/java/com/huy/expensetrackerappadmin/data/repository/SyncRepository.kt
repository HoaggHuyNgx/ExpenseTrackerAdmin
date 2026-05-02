package com.huy.expensetrackerappadmin.data.repository

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.NetworkUtils
import com.huy.expensetrackerappadmin.viewmodel.SyncResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SyncRepository(context: Context) {

    private val appContext = context.applicationContext
    private val projectRepository = ProjectRepository(appContext)
    private val expenseRepository = ExpenseRepository(appContext)
    private val firebaseDatabase by lazy {
        // Local IDs are used as Firebase keys so the same node is updated in place on edits,
        // which keeps the cloud tree aligned with SQLite without needing a separate mapping table.
        FirebaseDatabase.getInstance()
    }

    suspend fun syncAllLocalChanges(): SyncResult = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            return@withContext SyncResult.NoNetwork
        }

        val uploadedProjects = syncActiveUnsyncedProjectsInternal()
        if (uploadedProjects is SyncResult.Error) return@withContext uploadedProjects

        val uploadedExpenses = syncActiveUnsyncedExpensesInternal()
        if (uploadedExpenses is SyncResult.Error) return@withContext uploadedExpenses

        val deletedExpenses = syncDeletedExpensesInternal()
        if (deletedExpenses is SyncResult.Error) return@withContext deletedExpenses

        val deletedProjects = syncDeletedProjectsInternal()
        if (deletedProjects is SyncResult.Error) return@withContext deletedProjects

        SyncResult.Success(
            uploadedProjectCount = (uploadedProjects as? SyncResult.Success)?.uploadedProjectCount ?: 0,
            uploadedExpenseCount = (uploadedExpenses as? SyncResult.Success)?.uploadedExpenseCount ?: 0,
            deletedExpenseCount = (deletedExpenses as? SyncResult.Success)?.deletedExpenseCount ?: 0,
            deletedProjectCount = (deletedProjects as? SyncResult.Success)?.deletedProjectCount ?: 0
        )
    }

    suspend fun syncActiveUnsyncedProjects(): SyncResult = syncActiveUnsyncedProjectsInternal()

    private suspend fun syncActiveUnsyncedProjectsInternal(): SyncResult {
        val projects = projectRepository.getAllProjects().filter { !it.isDeleted && !it.isSynced }
        if (projects.isEmpty()) {
            return SyncResult.NoPendingData
        }

        var uploadedProjectCount = 0
        try {
            for (project in projects) {
                uploadProject(project)
                projectRepository.markProjectSynced(project.id)
                uploadedProjectCount++
            }
            return SyncResult.Success(uploadedProjectCount = uploadedProjectCount)
        } catch (e: Exception) {
            return SyncResult.Error(e.message ?: "Failed to sync projects")
        }
    }

    private suspend fun syncActiveUnsyncedExpensesInternal(): SyncResult {
        val expenses = expenseRepository.getUnsyncedExpenses().filter { !it.isDeleted }
        if (expenses.isEmpty()) {
            return SyncResult.NoPendingData
        }

        var uploadedExpenseCount = 0
        try {
            for (expense in expenses) {
                uploadExpense(expense)
                expenseRepository.markExpenseSynced(expense.id)
                uploadedExpenseCount++
            }
            return SyncResult.Success(uploadedExpenseCount = uploadedExpenseCount)
        } catch (e: Exception) {
            return SyncResult.Error(e.message ?: "Failed to sync expenses")
        }
    }

    private suspend fun syncDeletedExpensesInternal(): SyncResult {
        val deletedExpenses = expenseRepository.getDeletedUnsyncedExpenses()
        if (deletedExpenses.isEmpty()) {
            return SyncResult.NoPendingData
        }

        var deletedExpenseCount = 0
        try {
            for (expense in deletedExpenses) {
                deleteExpenseFromFirebase(expense)
                expenseRepository.permanentlyDeleteExpense(expense.id)
                deletedExpenseCount++
            }
            return SyncResult.Success(deletedExpenseCount = deletedExpenseCount)
        } catch (e: Exception) {
            return SyncResult.Error(e.message ?: "Failed to delete expenses from Firebase")
        }
    }

    private suspend fun syncDeletedProjectsInternal(): SyncResult {
        val deletedProjects = projectRepository.getDeletedUnsyncedProjects()
        if (deletedProjects.isEmpty()) {
            return SyncResult.NoPendingData
        }

        var deletedProjectCount = 0
        try {
            for (project in deletedProjects) {
                deleteProjectFromFirebase(project)
                expenseRepository.permanentlyDeleteExpensesForProject(project.id)
                projectRepository.permanentlyDeleteProject(project.id)
                deletedProjectCount++
            }
            return SyncResult.Success(deletedProjectCount = deletedProjectCount)
        } catch (e: Exception) {
            return SyncResult.Error(e.message ?: "Failed to delete projects from Firebase")
        }
    }

    private suspend fun uploadProject(project: Project) {
        val projectData = mapOf(
            "projectCode" to project.projectCode,
            "projectName" to project.projectName,
            "projectDescription" to project.description,
            "startDate" to project.startDate,
            "endDate" to project.endDate,
            "owner" to project.owner,
            "status" to project.status,
            "budget" to project.budget,
            "specialRequirements" to project.specialRequirements,
            "clientInfo" to project.clientInfo,
            "createdAt" to project.createdAt,
            "updatedAt" to project.updatedAt
        )
        firebaseDatabase.reference.child("projects").child(project.id.toString()).setValue(projectData).await()
    }

    private suspend fun uploadExpense(expense: Expense) {
        val expenseData = mapOf(
            "localId" to expense.id,
            "projectId" to expense.projectId,
            "expenseId" to expense.expenseId,
            "dateOfExpense" to expense.dateOfExpense,
            "amount" to expense.amount,
            "currency" to expense.currency,
            "typeOfExpense" to expense.typeOfExpense,
            "paymentMethod" to expense.paymentMethod,
            "claimant" to expense.claimant,
            "paymentStatus" to expense.paymentStatus,
            "description" to expense.description,
            "location" to expense.location,
            "createdAt" to expense.createdAt,
            "updatedAt" to expense.updatedAt
        )
        firebaseDatabase.reference
            .child("expenses")
            .child(expense.projectId.toString())
            .child(expense.id.toString())
            .setValue(expenseData)
            .await()
    }

    private suspend fun deleteExpenseFromFirebase(expense: Expense) {
        firebaseDatabase.reference
            .child("expenses")
            .child(expense.projectId.toString())
            .child(expense.id.toString())
            .removeValue()
            .await()
    }

    private suspend fun deleteProjectFromFirebase(project: Project) {
        firebaseDatabase.reference.child("projects").child(project.id.toString()).removeValue().await()
        firebaseDatabase.reference.child("expenses").child(project.id.toString()).removeValue().await()
    }
}
