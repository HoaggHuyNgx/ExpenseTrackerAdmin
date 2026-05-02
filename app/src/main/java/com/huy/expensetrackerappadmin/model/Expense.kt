package com.huy.expensetrackerappadmin.model

data class Expense(
    val id: Long = 0L,
    val projectId: Long,
    val expenseId: String = "",
    val dateOfExpense: String = "",
    val amount: Double,
    val currency: String,
    val typeOfExpense: String = "",
    val paymentMethod: String,
    val claimant: String,
    val paymentStatus: String,
    val description: String? = null,
    val location: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,
    val firebaseKey: String? = null,
    val expenseCode: String = expenseId,
    val expenseDate: String = dateOfExpense,
    val expenseType: String = typeOfExpense
)
