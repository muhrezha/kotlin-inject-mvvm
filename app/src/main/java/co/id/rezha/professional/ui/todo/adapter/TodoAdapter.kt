package co.id.rezha.professional.ui.todo.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import co.id.rezha.professional.R
import co.id.rezha.professional.data.local.tables.Todo

class TodoAdapter(
    private val listener: OnTodoItemClickListener
) : ListAdapter<Todo, TodoAdapter.TodoViewHolder>(TodoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = getItem(position)
        holder.bind(todo, listener)
    }

    class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvOk: TextView = itemView.findViewById(R.id.tvOk)
        private val tvCompleted: TextView = itemView.findViewById(R.id.tvCompleted)
        private val ivEdit: ImageView = itemView.findViewById(R.id.ivEdit)
        private val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)

        fun bind(todo: Todo, listener: OnTodoItemClickListener) {
            tvTitle.text = todo.title
            tvOk.text = todo.okelah
            tvCompleted.text = if (todo.completed) "Completed" else "Not Completed"

            itemView.setOnClickListener {
                listener.onTodoClick(todo)
            }

            ivEdit.setOnClickListener {
                listener.onTodoEdit(todo)
            }

            ivDelete.setOnClickListener {
                listener.onTodoDelete(todo)
            }
        }
    }

    class TodoDiffCallback : DiffUtil.ItemCallback<Todo>() {
        override fun areItemsTheSame(oldItem: Todo, newItem: Todo): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Todo, newItem: Todo): Boolean {
            return oldItem == newItem
        }
    }
}