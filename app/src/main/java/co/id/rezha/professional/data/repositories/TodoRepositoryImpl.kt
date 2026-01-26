package co.id.rezha.professional.data.repositories

import co.id.rezha.professional.data.local.dao.TodoDao
import co.id.rezha.professional.data.local.tables.Todo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun getAllTodos(): Flow<List<Todo>> = todoDao.getAllTodos()

    override suspend fun getTodoById(id: Int): Todo? = todoDao.getTodoById(id)

    override suspend fun updateTodo(todo: Todo) = todoDao.updateTodo(todo)

    override suspend fun insertTodo(todo: Todo) = todoDao.insertTodo(todo)

    override suspend fun deleteTodo(id: Int) = todoDao.deleteTodo(id)
}