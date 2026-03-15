package com.example.keepnote.for_todo

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ToDo::class],
    version = 2,
    exportSchema = false
)
abstract class ToDoDatabase : RoomDatabase() {
    abstract fun todoDao(): ToDoDao
    companion object {
        @Volatile
        private var INSTANCE: ToDoDatabase? = null

        fun getDatabase(context: Context): ToDoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ToDoDatabase::class.java,
                    "todo_database"
                )
                .fallbackToDestructiveMigration() // <--- Add this line here
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}