package co.id.rezha.professional.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.id.rezha.professional.data.local.tables.Todo
import co.id.rezha.professional.data.repositories.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository
) : ViewModel() {

    private val _todosState = MutableStateFlow<List<Todo>>(emptyList())
    val todosState: StateFlow<List<Todo>> = _todosState.asStateFlow()

    private val _selectedTodo = MutableStateFlow<Todo?>(null)
    val selectedTodo: StateFlow<Todo?> = _selectedTodo.asStateFlow()

    init {
        loadTodos()
    }

    private fun loadTodos() {
        viewModelScope.launch {
            todoRepository.getAllTodos().collect { todos ->
                _todosState.value = todos
            }
        }
    }

    fun selectTodo(todo: Todo) {
        _selectedTodo.value = todo
    }

    fun updateTodo(todo: Todo) {
        viewModelScope.launch {
            todoRepository.updateTodo(todo)
        }
    }

    fun addTodo(todo: Todo) {
        viewModelScope.launch {
            todoRepository.insertTodo(todo)
        }
    }

    fun deleteTodo(id: Int) {
        viewModelScope.launch {
            todoRepository.deleteTodo(id)
        }
    }

    fun clearSelection() {
        _selectedTodo.value = null
    }
}