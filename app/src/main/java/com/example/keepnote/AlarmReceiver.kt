package com.example.keepnote

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import androidx.core.app.NotificationCompat
import com.example.keepnote.for_note.NoteDatabase
import com.example.keepnote.for_todo.ToDo
import com.example.keepnote.for_todo.ToDoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {

        val todo: ToDo = (if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("TODO", ToDo::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<ToDo>("TODO")
        })!!

        // 1. Show the Notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "todo_reminders"

        if (SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(channelId, "Reminders", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.logo) // Use your icon
            .setContentTitle("To-Do Reminder")
            .setContentText(todo.title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)

//        val db = ToDoDatabase.getDatabase(context)
//        CoroutineScope(Dispatchers.IO).launch {
//            db.todoDao().delete(todo)
//        }
    }
}