package com.example.keepnote.for_note

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.keepnote.for_note.Note
import com.example.keepnote.for_note.NoteDatabase
import com.example.keepnote.R
import com.example.keepnote.databinding.ActivityAddNoteBinding
import kotlinx.coroutines.launch

class AddNote :  AppCompatActivity() {
    private lateinit var binding: ActivityAddNoteBinding
    private lateinit var db: NoteDatabase

    private var isNewNote = true
    private lateinit var existingNote: Note


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        //enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        db = NoteDatabase.getDatabase(this)

        val note = intent.getParcelableExtra<Note>("note")

        if (note != null) {
            binding.title.setText(note.title)
            binding.content.setText(note.content)
            isNewNote = false
            existingNote = intent.getParcelableExtra("note")!!

        }
        else{
            isNewNote = true
        }

        binding.saveNote.setOnClickListener {
            saveNote()
        }

        binding.back.setOnClickListener {
            onBackPressed()
        }


    }
    private fun saveNote() {

        val title = binding.title.text.toString()
        val desc = binding.content.text.toString()

        if (title.isEmpty()) {
            binding.title.error = "Required"
            return
        }
        if (desc.isEmpty()) {
            binding.content.error = "Required"
            return
        }

        val note = if (isNewNote) {
            Note(
                title = title,
                content = desc,
                date = System.currentTimeMillis().toString()
            )
        } else {
            existingNote.copy(
                title = title,
                content = desc,
                date = System.currentTimeMillis().toString()
            )
        }

        lifecycleScope.launch {
            if (isNewNote) {
                db.noteDao().insert(note)
            } else {
                db.noteDao().update(note)
            }
            setResult(RESULT_OK)
            finish()
        }
    }



}