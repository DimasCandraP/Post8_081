package com.dimas.post8_081

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.dimas.post8_081.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter
    private val database = FirebaseDatabase.getInstance()
    private val taskRef = database.getReference("tasks")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        taskAdapter = TaskAdapter(
            tasks = emptyList(),
            onTaskEdit = { task -> handleTaskEdit(task) },
            onTaskDelete = { key -> handleDeleteTask(key) },
            onTaskToggleComplete = { task, isChecked -> handleToggleComplete(task, isChecked) }
        )

        binding.rvTasks.adapter = taskAdapter
        binding.rvTasks.layoutManager = LinearLayoutManager(this)

        loadTasksFromDatabase()
        setupAddButton()
    }


    private fun handleToggleComplete(task: Task, isCompleted: Boolean) {
        if (task.key != null) {
            taskRef.child(task.key).child("completed").setValue(isCompleted)
                .addOnFailureListener { e ->
                    Log.e("MainActivity", "Gagal update completion status: ${e.message}", e)
                }
        }
    }

    private fun loadTasksFromDatabase() {
        taskRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val rawTasks = mutableListOf<Task>()

                if (snapshot.exists() && snapshot.childrenCount > 0) {
                    binding.rvTasks.visibility = android.view.View.VISIBLE
                    binding.emptyStateView.visibility = android.view.View.GONE
                } else {
                    binding.rvTasks.visibility = android.view.View.GONE
                    binding.emptyStateView.visibility = android.view.View.VISIBLE
                }

                for (taskSnapshot in snapshot.children) {
                    val task = taskSnapshot.getValue(Task::class.java)?.copy(key = taskSnapshot.key)
                    task?.let { rawTasks.add(it) }
                }

                val sortedTasks = sortTasks(rawTasks)

                taskAdapter.updateTasks(sortedTasks)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MainActivity", "Gagal membaca database: ${error.message}")
            }
        })
    }

    private fun sortTasks(taskList: List<Task>): List<Task> {
        return taskList.sortedWith(compareBy { it.completed })
    }


    private fun handleTaskEdit(task: Task) {
        AddTaskDialog(
            context = this,
            tasksRef = taskRef,
            keyToEdit = task.key,
            taskToEdit = task
        ).show()
    }

    private fun handleDeleteTask(key: String) {
        taskRef.child(key).removeValue()
        Log.d("MainActivity", "Delete Task Key: $key")
    }

    private fun setupAddButton() {
        binding.fabAddTask.setOnClickListener {
            AddTaskDialog(
                context = this,
                tasksRef = taskRef,
                keyToEdit = null,
                taskToEdit = null
            ).show()
        }
    }
}