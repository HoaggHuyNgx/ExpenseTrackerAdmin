package com.huy.expensetrackerappadmin.data.repository

import android.content.Context
import com.huy.expensetrackerappadmin.data.local.ProjectDao
import com.huy.expensetrackerappadmin.model.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProjectRepository(context: Context) {

    private val projectDao = ProjectDao(context.applicationContext)

    // Coroutines keep SQLite work off the main thread so the UI stays responsive and avoids ANRs.
    suspend fun addProject(project: Project): Long = withContext(Dispatchers.IO) {
        projectDao.insertProject(project)
    }

    suspend fun updateProject(project: Project): Int = withContext(Dispatchers.IO) {
        projectDao.updateProject(project)
    }

    suspend fun deleteProject(projectId: Long): Int = withContext(Dispatchers.IO) {
        projectDao.softDeleteProject(projectId)
    }

    suspend fun permanentlyDeleteProject(projectId: Long): Int = withContext(Dispatchers.IO) {
        projectDao.permanentlyDeleteProject(projectId)
    }

    suspend fun getProjectById(projectId: Long): Project? = withContext(Dispatchers.IO) {
        projectDao.getProjectById(projectId)
    }

    suspend fun getAllProjects(): List<Project> = withContext(Dispatchers.IO) {
        projectDao.getAllProjects()
    }

    suspend fun getRecentProjects(limit: Int): List<Project> = withContext(Dispatchers.IO) {
        projectDao.getRecentProjects(limit)
    }

    suspend fun getLatestProjectCode(): String? = withContext(Dispatchers.IO) {
        projectDao.getLatestProjectCode()
    }

    suspend fun getUnsyncedProjects(): List<Project> = withContext(Dispatchers.IO) {
        projectDao.getUnsyncedProjects()
    }

    suspend fun getDeletedUnsyncedProjects(): List<Project> = withContext(Dispatchers.IO) {
        projectDao.getDeletedUnsyncedProjects()
    }

    suspend fun getActiveUnsyncedProjects(): List<Project> = withContext(Dispatchers.IO) {
        projectDao.getActiveUnsyncedProjects()
    }

    suspend fun getUnsyncedProjectCount(): Int = withContext(Dispatchers.IO) {
        projectDao.getUnsyncedProjectCount()
    }

    suspend fun markProjectSynced(projectId: Long): Int = withContext(Dispatchers.IO) {
        projectDao.markProjectSynced(projectId)
    }

    suspend fun isProjectCodeExists(projectCode: String, excludeId: Long = 0L): Boolean = withContext(Dispatchers.IO) {
        projectDao.isProjectCodeExists(projectCode, excludeId)
    }

    suspend fun searchProjects(query: String): List<Project> = withContext(Dispatchers.IO) {
        projectDao.searchProjects(query)
    }

    suspend fun filterProjects(
        query: String?,
        status: String?,
        owner: String?,
        startDate: String?,
        endDate: String?
    ): List<Project> = withContext(Dispatchers.IO) {
        projectDao.filterProjects(query, status, owner, startDate, endDate)
    }

    suspend fun resetProjects() = withContext(Dispatchers.IO) {
        projectDao.resetProjects()
    }
}
