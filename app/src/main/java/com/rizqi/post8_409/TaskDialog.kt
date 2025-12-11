package com.rizqi.post8_409

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.rizqi.post8_409.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskDialog(
    private val context: Context,
    private val dbRef: DatabaseReference,
    private val taskToEdit: Task? = null
) {

    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        if (taskToEdit != null) {
            binding.tvDialogTitle.text = "Edit Tugas"
            binding.etTitle.setText(taskToEdit.title)
            binding.etDescription.setText(taskToEdit.description)
            binding.etDate.setText(taskToEdit.date)
        } else {
            binding.tvDialogTitle.text = "Tambah Tugas Baru"
        }

        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
                calendar.set(year, month, day)
                val format = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                binding.etDate.setText(format.format(calendar.time))
            }
            val datePickerDialog = DatePickerDialog(
                context,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = binding.etTitle.text.toString()
                val desc = binding.etDescription.text.toString()
                val date = binding.etDate.text.toString()

                if (title.isNotEmpty() && date.isNotEmpty()) {
                    if (taskToEdit == null) {
                        saveData(title, desc, date)
                    } else {
                        updateData(taskToEdit.id!!, title, desc, date, taskToEdit.isCompleted)
                    }
                } else {
                    Toast.makeText(context, "Judul dan Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveData(title: String, desc: String, date: String) {
        val id = dbRef.push().key
        val newTask = Task(id, title, desc, date, false)
        if (id != null) {
            dbRef.child(id).setValue(newTask)
                .addOnSuccessListener { Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun updateData(id: String, title: String, desc: String, date: String, isCompleted: Boolean) {
        val updatedTask = Task(id, title, desc, date, isCompleted)
        dbRef.child(id).setValue(updatedTask)
            .addOnSuccessListener { Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show() }
    }
}