package bg.pu.mobileapps.tasks.ui.list

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import bg.pu.mobileapps.tasks.R
import bg.pu.mobileapps.tasks.data.Priority
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.databinding.ItemTaskBinding

class TaskAdapter(
    private val onClick: (Task) -> Unit,
    private val onToggleDone: (Task) -> Unit,
    private val onShare: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            val context = binding.root.context
            binding.taskTitle.text = task.title
            binding.taskTitle.paintFlags = if (task.isDone) {
                binding.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            binding.taskDescription.text = task.description
            binding.taskDescription.isVisible = task.description.isNotBlank()
            binding.taskPriority.text = context.getString(
                R.string.priority_format,
                context.getString(priorityLabel(task.priority))
            )
            binding.checkDone.isChecked = task.isDone

            binding.root.setOnClickListener { onClick(task) }
            binding.checkDone.setOnClickListener { onToggleDone(task) }
            binding.shareButton.setOnClickListener { onShare(task) }
        }
    }

    private fun priorityLabel(priority: Priority): Int = when (priority) {
        Priority.LOW -> R.string.priority_low
        Priority.MEDIUM -> R.string.priority_medium
        Priority.HIGH -> R.string.priority_high
    }

    private object DiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
    }
}