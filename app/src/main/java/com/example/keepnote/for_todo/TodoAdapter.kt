package com.example.keepnote.for_todo

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.keepnote.AppUtil
import com.example.keepnote.CustomConfirmDialog
import com.example.keepnote.MainActivity
import com.example.keepnote.R
import com.example.keepnote.for_note.AddNote
import com.example.keepnote.for_note.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class TodoAdapter(
    private val todoList: List<ToDo>,
    private val onItemClick: (ToDo) -> Unit,
    private val onDeleteClick: (ToDo) -> Unit
) : RecyclerView.Adapter<TodoAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val title: TextView = itemView.findViewById(R.id.title)

//        val content: TextView = itemView.findViewById(R.id.content)
//        val date: TextView = itemView.findViewById(R.id.date)
        val delete: ImageView = itemView.findViewById(R.id.delete)
        val notifyData: TextView = itemView.findViewById(R.id.notifyDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_todo, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val todo = todoList[position]
        holder.title.text = todo.title
//        holder.date.text = formatDate(note.date)

        holder.notifyData.text = formatDate(todo.notifyTime.toString())

        holder.delete.setOnClickListener {
            AppUtil.showExitDialog(
                holder.itemView.context,
                "Delete To-Do",
                "Are you sure want to delete this to_do"){
                onDeleteClick(todo)
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(todo)
        }
    }

    override fun getItemCount(): Int = todoList.size

    fun formatDate(timestampString: String): String {
        val timestamp = timestampString.toLong()
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

}