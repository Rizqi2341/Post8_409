package com.rizqi.post8_409

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.google.firebase.database.DatabaseReference
import com.rizqi.post8_409.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbRef: DatabaseReference
    private lateinit var taskList: MutableList<Task>
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("tasks")

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        taskList = mutableListOf()

        adapter = TaskAdapter(taskList,
            onDelete = { task -> deleteTask(task) },
            onEdit = { task ->
                val dialog = TaskDialog(this, dbRef, task)
                dialog.show()
            },
            onCheckChanged = { task, isChecked ->
                updateTaskStatus(task, isChecked)
            }
        )
        binding.rvTasks.adapter = adapter

        fetchData()

        binding.fabAddTask.setOnClickListener {
            val dialog = TaskDialog(this, dbRef)
            dialog.show()
        }
    }

    private fun fetchData() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()
                if (snapshot.exists()) {
                    for (snap in snapshot.children) {
                        val task = snap.getValue(Task::class.java)
                        task?.let { taskList.add(it) }
                    }

                    binding.rvTasks.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                } else {
                    binding.rvTasks.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteTask(task: Task) {
        if (task.id != null) {
            dbRef.child(task.id!!).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateTaskStatus(task: Task, isChecked: Boolean) {
        if (task.id != null) {
            dbRef.child(task.id!!).child("completed").setValue(isChecked)
        }
    }
}