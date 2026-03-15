package com.example.keepnote.for_note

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
import com.example.keepnote.databinding.CustomDialogueBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter(
    private val noteList: List<Note>,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

     class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val title: TextView = itemView.findViewById(R.id.title)

        val content: TextView = itemView.findViewById(R.id.content)
        val date: TextView = itemView.findViewById(R.id.date)
        val delete: ImageView = itemView.findViewById(R.id.delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.note_item, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = noteList[position]
        holder.title.text = note.title
        holder.content.text = note.content
        holder.date.text = formatDate(note.date)

        holder.delete.setOnClickListener {
            AppUtil.showExitDialog(
                holder.itemView.context,
                "Delete Note",
                "Are you sure want to delete this note"){
                onDeleteClick(note)
            }
        }
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddNote::class.java)
            intent.putExtra("note", note)
            holder.itemView.context.startActivity(intent)

        }
    }

    override fun getItemCount(): Int = noteList.size

    fun formatDate(timestampString: String): String {
        val timestamp = timestampString.toLong()
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}