package com.huy.expensetrackerappadmin.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ItemRecentProjectBinding
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.toCurrencyString

class RecentProjectAdapter(
    private val onClick: (Project) -> Unit
) : ListAdapter<Project, RecentProjectAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemRecentProjectBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(project: Project) {
            binding.textProjectName.text = project.projectName
            binding.textProjectCode.text = project.projectCode
            binding.textProjectMeta.text = buildString {
                append(project.status)
                append(" • ")
                append(project.owner)
            }
            binding.textProjectBudget.text = project.budget.toCurrencyString()
            binding.root.setOnClickListener { onClick(project) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Project>() {
        override fun areItemsTheSame(oldItem: Project, newItem: Project): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Project, newItem: Project): Boolean = oldItem == newItem
    }
}
