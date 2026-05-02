package com.huy.expensetrackerappadmin.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huy.expensetrackerappadmin.data.repository.ProjectRepository
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.ValidationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProjectViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext
    private val repository = ProjectRepository(appContext)

    sealed class ActionResult {
        data class Success(val message: String) : ActionResult()
        data class Error(val message: String) : ActionResult()
    }

    private fun repositoryContext(): Context = appContext

    suspend fun validate(project: Project): String? = withContext(Dispatchers.Default) {
        ValidationUtils.validateProject(repositoryContext(), project)
    }

    suspend fun getLatestProjectCode(): String? = repository.getLatestProjectCode()
    suspend fun isProjectCodeExists(projectCode: String, excludeId: Long = 0L): Boolean = repository.isProjectCodeExists(projectCode, excludeId)

    suspend fun saveProject(project: Project): ActionResult {
        val validationError = ValidationUtils.validateProject(repositoryContext(), project)
        if (validationError != null) return ActionResult.Error(validationError)

        if (project.id == 0L) {
            if (isProjectCodeExists(project.projectCode)) {
                return ActionResult.Error("Project code already exists")
            }
            val id = repository.addProject(project)
            return if (id > 0) ActionResult.Success("Project saved successfully") else ActionResult.Error("Unable to save project")
        }

        if (isProjectCodeExists(project.projectCode, project.id)) {
            return ActionResult.Error("Project code already exists")
        }
        val rows = repository.updateProject(project)
        return if (rows > 0) ActionResult.Success("Project updated successfully") else ActionResult.Error("Unable to update project")
    }

    suspend fun deleteProject(projectId: Long): ActionResult {
        val rows = repository.deleteProject(projectId)
        return if (rows > 0) ActionResult.Success("Project deleted") else ActionResult.Error("Unable to delete project")
    }

    suspend fun getProjectById(projectId: Long): Project? = repository.getProjectById(projectId)
    suspend fun getAllProjects(): List<Project> = repository.getAllProjects()
    suspend fun searchProjects(query: String): List<Project> = repository.searchProjects(query)
    suspend fun filterProjects(
        query: String?,
        status: String?,
        owner: String?,
        startDate: String?,
        endDate: String?
    ): List<Project> = repository.filterProjects(query, status, owner, startDate, endDate)
    suspend fun resetProjects(): ActionResult {
        repository.resetProjects()
        return ActionResult.Success("Project database reset")
    }
}
