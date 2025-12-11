package com.dimas.post8_081

import android.app.DatePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import com.dimas.post8_081.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val keyToEdit: String? = null,
    private val taskToEdit: Task? = null
) {
    private val isEditMode = keyToEdit != null && taskToEdit != null

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        if (isEditMode) {
            dialogBinding.etTaskTitle.setText(taskToEdit?.title)
            dialogBinding.etTaskDescription.setText(taskToEdit?.description)
            dialogBinding.tvDeadline.text = taskToEdit?.deadline
        }

        val saveButtonText = if (isEditMode) "Update" else "Simpan"

        dialogBinding.tvDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            if (isEditMode && taskToEdit?.deadline != null && taskToEdit.deadline != "Deadline") {
                try {
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val parsedDate = dateFormat.parse(taskToEdit.deadline)
                    if (parsedDate != null) {
                        calendar.time = parsedDate
                    }
                } catch (e: Exception) {
                    Log.e("AddTaskDialog", "Gagal parse tanggal: ${e.message}")
                }
            }

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

                    dialogBinding.tvDeadline.text = dateFormat.format(selectedCalendar.time)
                },
                year, month, day
            )

            datePickerDialog.datePicker.minDate = System.currentTimeMillis()

            datePickerDialog.show()
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(null)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnSave.text = saveButtonText
        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etTaskTitle.text.toString()
            val description = dialogBinding.etTaskDescription.text.toString()
            val deadlineText = dialogBinding.tvDeadline.text.toString()

            if (title.isEmpty() || deadlineText == "Deadline" || deadlineText.isEmpty()) {
                Toast.makeText(context, "Judul dan Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
            } else {
                val finalDescription = if (description.isEmpty()) "" else description

                if (isEditMode) {
                    updateDataToFirebase(keyToEdit!!, title, finalDescription, deadlineText)
                } else {
                    saveDataToFirebase(title, finalDescription, deadlineText)
                }
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun saveDataToFirebase(title: String, description: String, deadline: String) {
        val id = tasksRef.push().key
        val newTask = Task(title = title, description = description, deadline = deadline)

        id?.let {
            tasksRef.child(it).setValue(newTask)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Log.e("FIREBASE_WRITE", "Gagal: ${error.message}")
                    Toast.makeText(context, "Gagal menambahkan tugas: ${error.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun updateDataToFirebase(key: String, title: String, description: String, deadline: String) {
        val originalCompleted = taskToEdit?.completed ?: false

        val updateMap = mutableMapOf<String, Any>()
        updateMap["title"] = title!!
        updateMap["description"] = description
        updateMap["deadline"] = deadline
        updateMap["completed"] = originalCompleted

        tasksRef.child(key).updateChildren(updateMap)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_WRITE", "Gagal Update: ${error.message}")
                Toast.makeText(context, "Gagal memperbarui tugas: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}