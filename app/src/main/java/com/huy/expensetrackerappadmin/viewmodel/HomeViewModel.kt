package com.huy.expensetrackerappadmin.viewmodel

import android.content.Context
import com.huy.expensetrackerappadmin.data.repository.ProjectRepository
import com.huy.expensetrackerappadmin.model.Project

class HomeViewModel(context: Context) {

    private val repository = ProjectRepository(context.applicationContext)

    suspend fun getRecentProjects(limit: Int): List<Project> = repository.getRecentProjects(limit)
}
