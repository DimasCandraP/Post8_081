package com.dimas.post8_081

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dimas.post8_081.databinding.ItemTaskBinding

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskEdit: (Task) -> Unit,
    private val onTaskDelete: (String) -> Unit,
    private val onTaskToggleComplete: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(
        private val binding: ItemTaskBinding,
        private val onTaskEdit: (Task) -> Unit,
        private val onTaskDelete: (String) -> Unit,
        private val onTaskToggleComplete: (Task, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task){
            binding.tvTitle.text = task.title
            if (!task.description.isNullOrEmpty()) {
                binding.tvDescription.text = task.description
                binding.tvDescription.visibility = View.VISIBLE
            } else {
                binding.tvDescription.visibility = View.GONE
            }
            binding.tvDeadline.text = task.deadline

            binding.taskCheckbox.isChecked = task.completed
            applyStrikethrough(task.completed)

            binding.taskCheckbox.setOnCheckedChangeListener(null)

            binding.taskCheckbox.setOnClickListener {
                val newCompletedState = binding.taskCheckbox.isChecked

                onTaskToggleComplete(task, newCompletedState)

            }

            binding.root.setOnClickListener {
                onTaskEdit(task)
            }

            binding.ivDelete.setOnClickListener {
                task.key?.let { key ->
                    onTaskDelete(key)
                }
            }
        }

        private fun applyStrikethrough(completed: Boolean) {
            val flag = Paint.STRIKE_THRU_TEXT_FLAG
            if (completed) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or flag
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags or flag
                binding.tvDeadline.paintFlags = binding.tvDeadline.paintFlags or flag
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and flag.inv()
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags and flag.inv()
                binding.tvDeadline.paintFlags = binding.tvDeadline.paintFlags and flag.inv()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding, onTaskEdit, onTaskDelete, onTaskToggleComplete)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task)
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged()
    }
}