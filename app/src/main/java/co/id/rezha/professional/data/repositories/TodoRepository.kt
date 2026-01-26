package co.id.rezha.professional.data.repositories

import co.id.rezha.professional.data.local.tables.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getAllTodos(): Flow<List<Todo>>
    suspend fun getTodoById(id: Int): Todo?
    suspend fun updateTodo(todo: Todo)
    suspend fun insertTodo(todo: Todo)
    suspend fun deleteTodo(id: Int)
}