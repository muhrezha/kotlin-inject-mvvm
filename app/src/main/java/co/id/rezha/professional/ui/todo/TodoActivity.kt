package co.id.rezha.professional.ui.todo


import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import co.id.rezha.professional.R
import co.id.rezha.professional.data.local.tables.Todo
import co.id.rezha.professional.ui.todo.adapter.OnTodoItemClickListener
import co.id.rezha.professional.ui.todo.adapter.TodoAdapter
import com.google.android.material.textfield.TextInputEditText
import java.util.Date
import java.util.UUID

@AndroidEntryPoint
class TodoActivity : AppCompatActivity(), OnTodoItemClickListener {

    private val viewModel: TodoViewModel by viewModels()
    private lateinit var adapter: TodoAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_todo)

        initViews()
        setupObservers()

        // Add sample data jika kosong
        addSampleTodosIfEmpty()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)

        adapter = TodoAdapter(this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fabAdd.setOnClickListener {
            showAddTodoDialog()
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.todosState.collect { todos ->
                adapter.submitList(todos)
                println("DEBUG: Loaded ${todos.size} todos")
            }
        }

        lifecycleScope.launch {
            viewModel.selectedTodo.collect { todo ->
                todo?.let {
                    showTodoDetails(it)
                    viewModel.clearSelection()
                }
            }
        }
    }

    private fun addSampleTodosIfEmpty() {
        lifecycleScope.launch {
            viewModel.todosState.collect { todos ->
                if (todos.isEmpty()) {
                    // Tambahkan sample data
                    val sampleTodos = listOf(
                        Todo(
                            id = 1,
                            title = "Belajar Kotlin",
                            completed = false,
                            userId = 1
                        ),
                        Todo(
                            id = 2,
                            title = "Membuat Android App",
                            completed = true,
                            userId = 1
                        ),
                        Todo(
                            id = 3,
                            title = "Testing Retrofit",
                            completed = false,
                            userId = 1
                        )
                    )

                    sampleTodos.forEach { todo ->
                        viewModel.addTodo(todo)
                    }

                    Toast.makeText(this@TodoActivity, "Sample todos added", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showAddTodoDialog() {
        // Inflate view terlebih dahulu
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_todo, null)

        // Dapatkan reference dari view yang sudah diinflate
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTodoTitle)

        // Buat dialog dengan view yang sudah diinflate
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Add New Todo")
            .setMessage("Enter todo title:")
            .setView(dialogView) // Gunakan dialogView, bukan R.layout.dialog_add_todo
            .setPositiveButton("Add", null) // Set null dulu, kita handle manual
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        // Handle positive button secara manual
        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val title = etTitle.text.toString().trim()

                if (title.isEmpty()) {
                    etTitle.error = "Title tidak boleh kosong"
                    // Fokus ke input field
                    etTitle.requestFocus()
                    // Tampilkan Toast jika perlu
                    Toast.makeText(this, "Title tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    // JANGAN dismiss dialog di sini
                    return@setOnClickListener
                }

                // Jika valid, tambahkan todo
                val newTodo = Todo(
                    id = (1000..9999).random(),
                    title = "[New] $title ${System.currentTimeMillis()}",
                    completed = false,
                    okelah = "okelah",
                    finish_upgrade = "finish_upgrade",
                    userId = 1
                )
                viewModel.addTodo(newTodo)
                Toast.makeText(this, "Todo added", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()

        // Fokus ke input field saat dialog muncul
        etTitle.requestFocus()

        // Optional: Handle Enter key
        etTitle.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                true
            } else {
                false
            }
        }
    }
    override fun onTodoClick(todo: Todo) {
        viewModel.selectTodo(todo)
    }

    override fun onTodoEdit(todo: Todo) {
        showEditTodoDialog(todo)
    }

    override fun onTodoDelete(todo: Todo) {
        showDeleteConfirmationDialog(todo)
    }

    private fun showTodoDetails(todo: Todo) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Todo Details")
            .setMessage("Title: ${todo.title}\nCompleted: ${todo.completed}\nUser ID: ${todo.userId}")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showEditTodoDialog(todo: Todo) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Todo")
            .setMessage("Mark '${todo.title}' as ${if (todo.completed) "incomplete" else "complete"}?")
            .setPositiveButton("Yes") { dialog, _ ->
                val updatedTodo = todo.copy(completed = !todo.completed)
                viewModel.updateTodo(updatedTodo)
                Toast.makeText(this, "Todo updated", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(todo: Todo) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Todo")
            .setMessage("Are you sure you want to delete '${todo.title}'?")
            .setPositiveButton("Delete") { dialog, _ ->
                viewModel.deleteTodo(todo.id)
                Toast.makeText(this, "Todo deleted", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}