package com.huy.expensetrackerappadmin.model

data class Project(
    val id: Long = 0L,
    val projectCode: String,
    val projectName: String,
    val description: String,
    val startDate: String,
    val endDate: String,
    val owner: String,
    val status: String,
    val budget: Double,
    val specialRequirements: String? = null,
    val clientInfo: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false
)
