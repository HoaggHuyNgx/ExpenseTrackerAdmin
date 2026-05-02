package com.huy.expensetrackerappadmin.ui.expense

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ItemExpenseBinding
import com.huy.expensetrackerappadmin.model.Expense
import com.huy.expensetrackerappadmin.util.toCurrencyString

class ExpenseAdapter(
    private var items: List<Expense>,
    private val onItemClick: (Expense) -> Unit,
    private val onEditClick: (Expense) -> Unit,
    private val onDeleteClick: (Expense) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    fun submitList(newItems: List<Expense>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ExpenseViewHolder(private val binding: ItemExpenseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(expense: Expense) {
            binding.textExpenseCode.text = expense.expenseId
            binding.textExpenseDate.text = expense.dateOfExpense
            binding.textAmount.text = expense.amount.toCurrencyString(expense.currency)
            binding.textExpenseType.text = expense.typeOfExpense
            binding.textPaymentStatus.text = expense.paymentStatus
            binding.textClaimant.text = expense.claimant
            binding.textSyncState.text = when {
                expense.isDeleted -> binding.root.context.getString(R.string.expense_sync_state_pending_delete)
                expense.isSynced -> binding.root.context.getString(R.string.expense_sync_state_synced)
                else -> binding.root.context.getString(R.string.expense_sync_state_pending)
            }
            binding.textSyncState.background = ContextCompat.getDrawable(
                binding.root.context,
                when {
                    expense.isDeleted -> R.drawable.chip_status_delete
                    expense.isSynced -> R.drawable.chip_status_synced
                    else -> R.drawable.chip_status_pending
                }
            )
            binding.textSyncState.contentDescription = when {
                expense.isDeleted -> binding.root.context.getString(R.string.expense_sync_state_pending_delete_desc)
                expense.isSynced -> binding.root.context.getString(R.string.expense_sync_state_synced_desc)
                else -> binding.root.context.getString(R.string.expense_sync_state_pending_desc)
            }
            binding.textLocationState.text = if (expense.latitude != null && expense.longitude != null) {
                binding.root.context.getString(R.string.location_saved)
            } else {
                binding.root.context.getString(R.string.location_not_saved)
            }

            binding.root.setOnClickListener { onItemClick(expense) }
            binding.buttonEdit.setOnClickListener { onEditClick(expense) }
            binding.buttonDelete.setOnClickListener { onDeleteClick(expense) }
        }
    }
}
