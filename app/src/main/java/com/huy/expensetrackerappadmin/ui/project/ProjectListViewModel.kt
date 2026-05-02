package com.huy.expensetrackerappadmin.ui.project

import android.content.Context
import com.huy.expensetrackerappadmin.data.repository.ProjectRepository
import com.huy.expensetrackerappadmin.model.Project

class ProjectListViewModel(context: Context) {
    private val repository = ProjectRepository(context.applicationContext)
    suspend fun getAllProjects(): List<Project> = repository.getAllProjects()
    suspend fun deleteProject(projectId: Long): Int = repository.deleteProject(projectId)
    suspend fun resetProjects() = repository.resetProjects()
    suspend fun filterProjects(
        query: String?,
        status: String?,
        owner: String?,
        startDate: String?,
        endDate: String?
    ): List<Project> = repository.filterProjects(query, status, owner, startDate, endDate)
}
