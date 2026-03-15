package com.example.keepnote.for_note

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.core.content.edit
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.keepnote.databinding.FragmentNoteBinding
import kotlinx.coroutines.launch

class NoteFragment : Fragment() {

    // View Binding in Fragments requires a nullable backing property
    private var _binding: FragmentNoteBinding? = null
    private val binding get() = _binding!!

    private var list = mutableListOf<Note>()
    private lateinit var adapter: NoteAdapter
    private lateinit var db: NoteDatabase
    private var selectedOption: String = "newest"
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = NoteDatabase.getDatabase(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("NOTE_DATA", Context.MODE_PRIVATE)

        selectedOption = sharedPreferences.getString("selectedOption", "newest") ?: "newest"

        setupRecyclerView()
        setupListeners()

        checkList()
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(list) { note ->
            deleteNote(note)
        }
        binding.recyclerView.layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        // Spinner logic
        binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedOption = when (position) {
                    0 -> "newest"
                    1 -> "oldest"
                    2 -> "title"
                    else -> "newest"
                }
                loadNotes()
                sharedPreferences.edit { putString("selectedOption", selectedOption) }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Search logic
        binding.searchString.addTextChangedListener { text ->
            val query = text.toString().trim()
            viewLifecycleOwner.lifecycleScope.launch {
                val notes = if (query.isEmpty()) loadFromDbByFilter() else db.noteDao().searchNotes(query)
                updateList(notes)
                checkList(notes)
            }
        }

        // Add Note FAB
        binding.addNote.setOnClickListener {
            startActivity(Intent(requireContext(), AddNote::class.java))
        }
    }

    private fun loadNotes() {
        viewLifecycleOwner.lifecycleScope.launch {
            val notes = loadFromDbByFilter()
            updateList(notes)
            checkList(notes)
        }
    }

    private suspend fun loadFromDbByFilter(): List<Note> {
        return when (selectedOption) {
            "newest" -> db.noteDao().getNewNotes()
            "oldest" -> db.noteDao().getNotesOld()
            "title" -> db.noteDao().getNotesByTitle()
            else -> db.noteDao().getNewNotes()
        }
    }

    private fun checkList(list: List<Note> = this.list) {
        binding.message.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateList(newList: List<Note>) {
        list.clear()
        list.addAll(newList)
        adapter.notifyDataSetChanged()
    }

    private fun deleteNote(note: Note) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.noteDao().delete(note)
            val position = list.indexOf(note)
            if (position != -1) {
                list.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
            Toast.makeText(requireContext(), "Note deleted", Toast.LENGTH_SHORT).show()
            checkList()
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Avoid memory leaks by clearing the binding
        _binding = null
    }
}