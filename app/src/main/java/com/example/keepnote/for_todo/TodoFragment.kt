package com.example.keepnote.for_todo

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.keepnote.AlarmReceiver
import com.example.keepnote.R
import com.example.keepnote.databinding.FragmentTodoBinding
import com.example.keepnote.for_note.AddNote
import com.example.keepnote.for_note.Note
import com.example.keepnote.for_note.NoteAdapter
import com.example.keepnote.for_note.NoteDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TodoFragment : Fragment() {
    private var _binding: FragmentTodoBinding? = null // Using your provided XML binding
    private val binding get() = _binding!!

    private var list = mutableListOf<ToDo>()
    private lateinit var adapter: TodoAdapter
    private lateinit var db: ToDoDatabase
    private var selectedOption: String = "newest"
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTodoBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = ToDoDatabase.getDatabase(requireContext())
        sharedPreferences = requireContext().getSharedPreferences("TODO_DATA", Context.MODE_PRIVATE)

        selectedOption = sharedPreferences.getString("selectedOption", "newest") ?: "newest"

        setupRecyclerView()
        setupListeners()

        checkList()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter(list,
            onItemClick = { todo ->
                showAddTodoDialog(todo)
            },
            onDeleteClick = { todo ->
                deleteTodo(todo)
            }

        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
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
                loadTodos()
                sharedPreferences.edit { putString("selectedOption", selectedOption) }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Search logic
        binding.searchString.addTextChangedListener { text ->
            val query = text.toString().trim()
            viewLifecycleOwner.lifecycleScope.launch {
                val todos = if (query.isEmpty()) loadFromDbByFilter() else db.todoDao().searchToDos(query)
                updateList(todos)
                checkList(todos)
            }
        }

        binding.addNote.setOnClickListener {
            showAddTodoDialog()
        }
    }

    private fun loadTodos() {
        viewLifecycleOwner.lifecycleScope.launch {
            val notes = loadFromDbByFilter()
            updateList(notes)
            checkList(notes)
        }
    }

    private suspend fun loadFromDbByFilter(): List<ToDo> {
        return when (selectedOption) {
            "newest" -> db.todoDao().getNewToDos()
            "oldest" -> db.todoDao().getToDosOld()
            "title" -> db.todoDao().getToDosByTitle()
            else -> db.todoDao().getNewToDos()
        }
    }

    private fun checkList(list: List<ToDo> = this.list) {
        binding.message.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateList(newList: List<ToDo>) {
        list.clear()
        list.addAll(newList)
        setupRecyclerView()
    }

    private fun deleteTodo(todo: ToDo) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.todoDao().delete(todo)
            val position = list.indexOf(todo)
            if (position != -1) {
                list.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
            Toast.makeText(requireContext(), "To-Do deleted", Toast.LENGTH_SHORT).show()
            checkList()
        }
    }

    @SuppressLint("MissingInflatedId")
    private fun showAddTodoDialog(todo: ToDo? = null) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialogue_add_todo, null)

        val builder = AlertDialog.Builder(requireContext()) // Style for rounded corners
        builder.setView(dialogView)
        builder.setCancelable(false)
        val dialog = builder.create()

        val cancelIcon = dialogView.findViewById<ImageView>(R.id.cancel) // Add IDs to your XML if missing
        val saveTodo = dialogView.findViewById<Button>(R.id.saveTodo) // This is your 'done' icon
        val todoInput = dialogView.findViewById<EditText>(R.id.editTextView)
        val notifyMe = dialogView.findViewById<ImageView>(R.id.notifyMe)
        val notifyMeText = dialogView.findViewById<TextView>(R.id.notifyMeText)
        notifyMeText.visibility = View.GONE


        if (todo != null) {
            todoInput.text = Editable.Factory.getInstance().newEditable(todo.title)
        }
        if (todo?.notifyTime != null){
            notifyMe.visibility = View.GONE
            notifyMeText.visibility = View.VISIBLE
            notifyMeText.text = "Will be Notified " + formatDate(todo.notifyTime.toString())
        }

        var dateTime: Long? = null
        notifyMe.setOnClickListener {
            showDateTimePicker { selectedDateTime ->
                notifyMe.visibility = View.GONE
                notifyMeText.visibility = View.VISIBLE
                notifyMeText.text = "Will be Notified " + formatDate(selectedDateTime.toString())
                dateTime = selectedDateTime
            }
        }
        saveTodo.setOnClickListener {
            val taskText = todoInput.text.toString().trim()
            if (taskText.isNotEmpty()&&dateTime!=null) {
                saveTodo(taskText, todo?.id ?: 0,dateTime)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Please enter a task And Select Date and Time", Toast.LENGTH_SHORT).show()
            }
        }
        cancelIcon.setOnClickListener {
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show()
    }
    private fun saveTodo(title: String, id: Int = 0,notifyTime: Long? = null) {

        val todo = ToDo(
            id = id,
            title = title,
            isCompleted = false,
            notifyTime = notifyTime,
            date = System.currentTimeMillis().toString()
        )

        viewLifecycleOwner.lifecycleScope.launch {
            db.todoDao().insert(todo)
            loadTodos()
            Toast.makeText(requireContext(),
                if (id == 0) "Added" else "Updated",
                Toast.LENGTH_SHORT).show()
            scheduleNotification(todo)
        }
    }

    fun formatDate(timestampString: String): String {
        val timestamp = timestampString.toLong()
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    private fun showDateTimePicker(onDateTimeSelected: (Long) -> Unit) {
        val currentCalendar = Calendar.getInstance()
        val startYear = currentCalendar.get(Calendar.YEAR)
        val startMonth = currentCalendar.get(Calendar.MONTH)
        val startDay = currentCalendar.get(Calendar.DAY_OF_MONTH)

        // 1. Start with Date Picker
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val pickedDateTime = Calendar.getInstance()
            pickedDateTime.set(year, month, day)

            // 2. Immediately show Time Picker after Date is picked
            val startHour = currentCalendar.get(Calendar.HOUR_OF_DAY)
            val startMinute = currentCalendar.get(Calendar.MINUTE)

            TimePickerDialog(requireContext(), { _, hour, minute ->
                pickedDateTime.set(Calendar.HOUR_OF_DAY, hour)
                pickedDateTime.set(Calendar.MINUTE, minute)
                pickedDateTime.set(Calendar.SECOND, 0)
                pickedDateTime.set(Calendar.MILLISECOND, 0)

                // 3. Return the final Long timestamp
                onDateTimeSelected(pickedDateTime.timeInMillis)

            }, startHour, startMinute, false).show()

        }, startYear, startMonth, startDay).show()
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleNotification(todo: ToDo) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Check if we have permission to set exact alarms (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // If not, redirect user to system settings to allow it
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
                Toast.makeText(requireContext(), "Please allow exact alarms for reminders", Toast.LENGTH_LONG).show()
                return
            }
        }

        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("TODO", todo)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            todo.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Now it is safe to call
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            todo.notifyTime!!,
            pendingIntent
        )
    }
    override fun onResume() {
        super.onResume()
        loadTodos()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}