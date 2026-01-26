package co.id.rezha.professional.ui.todo.adapter

import co.id.rezha.professional.data.local.tables.Todo


interface OnTodoItemClickListener {
    fun onTodoClick(todo: Todo)
    fun onTodoEdit(todo: Todo)
    fun onTodoDelete(todo: Todo)
}