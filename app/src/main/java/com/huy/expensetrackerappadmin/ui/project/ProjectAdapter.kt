package com.huy.expensetrackerappadmin.ui.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ItemProjectBinding
import com.huy.expensetrackerappadmin.model.Project
import java.text.NumberFormat
import java.util.Locale

class ProjectAdapter(
    projects: List<Project>,
    private val onClick: (Project) -> Unit,
    private val onEditClick: (Project) -> Unit,
    private val onDeleteClick: (Project) -> Unit
) : ListAdapter<Project, ProjectAdapter.ProjectViewHolder>(DiffCallback()) {

    init {
        submitList(projects)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(private val binding: ItemProjectBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(project: Project) {
            binding.textProjectName.text = project.projectName
            binding.textProjectCode.text = project.projectCode
            binding.textOwner.text = project.owner
            binding.textStatus.text = project.status
            binding.textBudget.text = formatCurrency(project.budget)
            binding.textSyncState.text = when {
                project.isDeleted -> binding.root.context.getString(R.string.project_sync_state_pending_delete)
                project.isSynced -> binding.root.context.getString(R.string.project_sync_state_synced)
                else -> binding.root.context.getString(R.string.project_sync_state_pending)
            }
            binding.textSyncState.background = ContextCompat.getDrawable(
                binding.root.context,
                when {
                    project.isDeleted -> R.drawable.chip_status_delete
                    project.isSynced -> R.drawable.chip_status_synced
                    else -> R.drawable.chip_status_pending
                }
            )
            binding.textSyncState.contentDescription = when {
                project.isDeleted -> binding.root.context.getString(R.string.project_sync_state_pending_delete_desc)
                project.isSynced -> binding.root.context.getString(R.string.project_sync_state_synced_desc)
                else -> binding.root.context.getString(R.string.project_sync_state_pending_desc)
            }
            binding.root.setOnClickListener { onClick(project) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Project>() {
        override fun areItemsTheSame(oldItem: Project, newItem: Project): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Project, newItem: Project): Boolean = oldItem == newItem
    }

    private fun formatCurrency(amount: Double): String {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount)
    }
}
