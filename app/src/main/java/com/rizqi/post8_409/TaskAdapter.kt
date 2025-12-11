package com.rizqi.post8_409

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rizqi.post8_409.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: List<Task>,
    private val onDelete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit,
    private val onCheckChanged: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description ?: ""
            binding.tvDate.text = task.date

            binding.cbComplete.setOnCheckedChangeListener(null)
            binding.cbComplete.isChecked = task.isCompleted

            binding.btnDelete.setOnClickListener { onDelete(task) }
            binding.root.setOnClickListener { onEdit(task) }

            binding.cbComplete.setOnCheckedChangeListener { _, isChecked ->
                onCheckChanged(task, isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size
}